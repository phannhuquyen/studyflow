package com.example.studyflow.ui.schedule;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyflow.R;
import com.example.studyflow.data.model.Schedule;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.kizitonwose.calendar.core.WeekDay;
import com.kizitonwose.calendar.view.ViewContainer;
import com.kizitonwose.calendar.view.WeekCalendarView;
import com.kizitonwose.calendar.view.WeekDayBinder;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

public class ScheduleFragment extends Fragment {

    private static final String TAG = "ScheduleFetch";

    private ScheduleViewModel viewModel;
    private ScheduleAdapter adapter;
    private UpcomingDeadlineAdapter upcomingDeadlineAdapter;
    private WeekCalendarView calendarView;
    private LocalDate selectedDate = LocalDate.now();
    private java.util.Map<LocalDate, Integer> scheduleCounts = new java.util.HashMap<>();

    private final ActivityResultLauncher<Intent> addScheduleLauncher =
        registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null && data.hasExtra("savedDateMillis")) {
                        long savedMillis = data.getLongExtra("savedDateMillis", -1);
                        if (savedMillis != -1) {
                            LocalDate oldDate = selectedDate;

                            // Chuyển millis thành LocalDate để cập nhật trạng thái giao diện lịch tuần
                            selectedDate = java.time.Instant.ofEpochMilli(savedMillis)
                                    .atZone(java.time.ZoneId.systemDefault())
                                    .toLocalDate();

                            // Cập nhật lại giao diện widget lịch (đổi màu highlight ngày chọn)
                            calendarView.notifyDateChanged(oldDate);
                            calendarView.notifyDateChanged(selectedDate);
                            calendarView.scrollToDate(selectedDate);

                            // LOGIC QUAN TRỌNG:
                            // Nếu ngày bị thay đổi, ta bắt buộc phải gọi fetch để cấu hình lại Listener mới trong ViewModel
                            if (!oldDate.equals(selectedDate)) {
                                fetchSchedulesForDate(selectedDate);
                            }
                            // Nếu TRÙNG NGÀY CŨ: Không cần làm gì cả!
                            // Toàn bộ dữ liệu tự nhảy nhờ SnapshotListener phía sau hậu trường.
                        }
                    }
                }
            }
        );

    public ScheduleFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ScheduleViewModel.class);

        setupRecyclerView(view);
        setupUpcomingDeadlines(view);
        setupCalendar(view);
        setupFAB(view);
        observeViewModel();

        // Initial load for today
        fetchSchedulesForDate(selectedDate);

        // Bắt đầu lắng nghe danh sách ngày có lịch trình để hiển thị chấm chỉ báo
        viewModel.listenToAllSchedules();
    }

    // ---- RecyclerView ----

    private void setupRecyclerView(View view) {
        RecyclerView rv = view.findViewById(R.id.rv_schedules);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ScheduleAdapter(requireContext());
        adapter.setOnItemClickListener(schedule -> openEditScreen(schedule));
        rv.setAdapter(adapter);
    }

    // ---- Upcoming Deadlines RecyclerView (cuộn ngang) ----

    private void setupUpcomingDeadlines(View view) {
        RecyclerView rvDeadlines = view.findViewById(R.id.rv_upcoming_deadlines);
        rvDeadlines.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        upcomingDeadlineAdapter = new UpcomingDeadlineAdapter();
        rvDeadlines.setAdapter(upcomingDeadlineAdapter);
    }

    private void openEditScreen(Schedule schedule) {
        Intent intent = new Intent(requireContext(), AddScheduleActivity.class);
        intent.putExtra("scheduleId", schedule.getId());
        intent.putExtra("title",      schedule.getTitle());
        intent.putExtra("type",       schedule.getType() != null ? schedule.getType().name() : "LECTURE");
        intent.putExtra("location",   schedule.getLocation());
        intent.putExtra("startTime",  schedule.getStartTime());
        intent.putExtra("endTime",    schedule.getEndTime());
        intent.putExtra("dateMillis", schedule.getDate());
        intent.putExtra("selectedDate", selectedDate.toEpochDay());
        addScheduleLauncher.launch(intent);
    }

    // ---- Calendar ----

    private void setupCalendar(View view) {
        calendarView = view.findViewById(R.id.calendarView);

        calendarView.setDayBinder(new WeekDayBinder<DayViewContainer>() {
            @NonNull
            @Override
            public DayViewContainer create(@NonNull View v) {
                return new DayViewContainer(v);
            }

            @Override
            public void bind(@NonNull DayViewContainer container, WeekDay data) {
                LocalDate date = data.getDate();
                container.tvDayNumber.setText(String.valueOf(date.getDayOfMonth()));

                // Đổi định dạng từ "Th 4" thành "T4" cho giống ảnh mẫu
                String dayName = "T" + (date.getDayOfWeek().getValue() + 1);
                if (date.getDayOfWeek() == DayOfWeek.SUNDAY) dayName = "CN";
                container.tvDayName.setText(dayName);

                boolean isSelected = date.equals(selectedDate);
                if (isSelected) {
                    container.tvDayNumber.setBackgroundResource(R.drawable.bg_date_selected);
                    container.tvDayNumber.setTextColor(Color.WHITE);
                    container.tvDayName.setTextColor(
                            requireContext().getResources().getColor(R.color.primary, null));
                    // Làm đậm chữ thứ khi được chọn
                    container.tvDayName.setTypeface(null, android.graphics.Typeface.BOLD);
                    
                    // Tạo hiệu ứng đổ bóng màu xanh giống hệt ảnh mẫu
                    container.tvDayNumber.setElevation(12f);
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                        int primaryColor = requireContext().getResources().getColor(R.color.primary, null);
                        container.tvDayNumber.setOutlineAmbientShadowColor(primaryColor);
                        container.tvDayNumber.setOutlineSpotShadowColor(primaryColor);
                    }
                } else {
                    // Xóa background thay vì đặt TRANSPARENT để không bị lỗi bóng mờ
                    container.tvDayNumber.setBackgroundResource(0); 
                    container.tvDayNumber.setTextColor(
                            requireContext().getResources().getColor(R.color.text_primary, null));
                    container.tvDayName.setTextColor(
                            requireContext().getResources().getColor(R.color.text_secondary, null));
                    // Reset lại font chữ bình thường
                    container.tvDayName.setTypeface(null, android.graphics.Typeface.NORMAL);
                    container.tvDayNumber.setElevation(0f);
                }

                // Xử lý hiện Chấm cam và Số lượng lịch
                Integer count = scheduleCounts.get(date);
                if (count != null && count > 0) {
                    container.layoutEventIndicator.setVisibility(View.VISIBLE);
                    container.tvEventCount.setText(String.valueOf(count));
                } else {
                    container.layoutEventIndicator.setVisibility(View.INVISIBLE);
                }

                container.getView().setOnClickListener(v -> {
                    LocalDate oldDate = selectedDate;
                    selectedDate = date;
                    calendarView.notifyDateChanged(oldDate);
                    calendarView.notifyDateChanged(selectedDate);
                    fetchSchedulesForDate(selectedDate);
                });
            }
        });

        LocalDate today = LocalDate.now();
        calendarView.setup(today.minusMonths(3), today.plusMonths(3), DayOfWeek.MONDAY);
        calendarView.scrollToDate(today);

        ImageButton btnPrev = view.findViewById(R.id.btn_prev_week);
        ImageButton btnNext = view.findViewById(R.id.btn_next_week);
        TextView tvTitle = view.findViewById(R.id.tv_schedule_title);

        btnPrev.setOnClickListener(v -> {
            WeekDay first = calendarView.findFirstVisibleDay();
            if (first != null) calendarView.smoothScrollToDate(first.getDate().minusDays(7));
        });
        btnNext.setOnClickListener(v -> {
            WeekDay first = calendarView.findFirstVisibleDay();
            if (first != null) calendarView.smoothScrollToDate(first.getDate().plusDays(7));
        });
        tvTitle.setOnClickListener(v -> {
            LocalDate todayDate = LocalDate.now();
            if (!selectedDate.equals(todayDate)) {
                LocalDate oldDate = selectedDate;
                selectedDate = todayDate;

                // Cập nhật giao diện thư viện lịch
                calendarView.notifyDateChanged(oldDate);
                calendarView.notifyDateChanged(selectedDate);
                calendarView.smoothScrollToDate(selectedDate);

                // Lấy lại dữ liệu của ngày hôm nay
                fetchSchedulesForDate(selectedDate);
            }
        });
    }

    // ---- FAB ----

    private void setupFAB(View view) {
        ExtendedFloatingActionButton fab = view.findViewById(R.id.fab_add_schedule);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddScheduleActivity.class);
            intent.putExtra("selectedDate", selectedDate.toEpochDay());
            addScheduleLauncher.launch(intent);
        });
    }

    // ---- Data ----

    private void fetchSchedulesForDate(LocalDate date) {
        // Convert the selected date to epoch-millis at midnight (local timezone)
        long epochMilli = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        long endOfDay = epochMilli + 24 * 60 * 60 * 1000L;
        Log.d(TAG, "fetchSchedulesForDate: selectedDate=" + date
                + ", startOfDay=" + epochMilli
                + ", endOfDay=" + endOfDay);
        viewModel.fetchSchedulesByDate(epochMilli);
    }

    private void observeViewModel() {
        View layoutEmpty = requireView().findViewById(R.id.layout_empty_state);

        viewModel.getSchedulesLiveData().observe(getViewLifecycleOwner(), schedules -> {
            if (schedules != null) {
                Log.d(TAG, "observeViewModel: received " + schedules.size() + " schedule(s)");
                for (Schedule s : schedules) {
                    Log.d(TAG, "  -> title=" + s.getTitle()
                            + ", date=" + s.getDate()
                            + ", userId=" + s.getUserId());
                }
                adapter.setSchedules(schedules);   // calls notifyDataSetChanged() internally

                // Nếu danh sách trống thì hiện Empty State, ngược lại thì ẩn
                if (schedules.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                }
            }
        });

        // Lắng nghe số lượng lịch trình theo ngày để vẽ chấm chỉ báo và số đếm
        viewModel.getScheduleCountsLiveData().observe(getViewLifecycleOwner(), counts -> {
            if (counts != null) {
                scheduleCounts.clear();
                scheduleCounts.putAll(counts);
                calendarView.notifyCalendarChanged();
            }
        });

        // Lắng nghe danh sách Deadline sắp tới (7 ngày tới)
        TextView tvDeadlineTitle = requireView().findViewById(R.id.tv_upcoming_deadline_title);
        RecyclerView rvDeadlines = requireView().findViewById(R.id.rv_upcoming_deadlines);

        viewModel.getUpcomingDeadlinesLiveData().observe(getViewLifecycleOwner(), deadlines -> {
            if (deadlines != null && !deadlines.isEmpty()) {
                tvDeadlineTitle.setVisibility(View.VISIBLE);
                rvDeadlines.setVisibility(View.VISIBLE);
                upcomingDeadlineAdapter.setDeadlines(deadlines);
            } else {
                tvDeadlineTitle.setVisibility(View.GONE);
                rvDeadlines.setVisibility(View.GONE);
            }
        });
    }

    // ---- Inner ViewContainer ----

    static class DayViewContainer extends ViewContainer {
        final TextView tvDayName, tvDayNumber, tvEventCount;
        final View dayLayout, viewEventIndicator, layoutEventIndicator;

        DayViewContainer(@NonNull View view) {
            super(view);
            tvDayName   = view.findViewById(R.id.tv_day_name);
            tvDayNumber = view.findViewById(R.id.tv_day_number);
            dayLayout   = view.findViewById(R.id.day_layout);
            viewEventIndicator = view.findViewById(R.id.view_event_indicator);
            tvEventCount = view.findViewById(R.id.tv_event_count);
            layoutEventIndicator = view.findViewById(R.id.layout_event_indicator);
        }
    }
}