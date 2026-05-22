package com.example.studyflow.ui.focus;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.studyflow.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FocusStatsFragment extends Fragment {

    private TextView txtStatsToday, txtStatsWeek, txtStatsMonth, txtStatsStreak, txtCompletedSessions;
    private BarChart barChartPerformance;

    private FirebaseFirestore firestore;
    private String currentUserId;

    public FocusStatsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_focus_stats, container, false);

        initViews(view);
        initFirebase();
        fetchDataFromFirestore();

        return view;
    }

    private void initViews(View view) {
        txtStatsToday = view.findViewById(R.id.txtStatsToday);
        txtStatsWeek = view.findViewById(R.id.txtStatsWeek);
        txtStatsMonth = view.findViewById(R.id.txtStatsMonth);
        txtStatsStreak = view.findViewById(R.id.txtStatsStreak);
        txtCompletedSessions = view.findViewById(R.id.txtCompletedSessions);
        barChartPerformance = view.findViewById(R.id.barChartPerformance);
    }

    private void initFirebase() {
        firestore = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            currentUserId = "sample_user_id";
        }
    }

    private void fetchDataFromFirestore() {
        firestore.collection("sessions")
                .whereEqualTo("userId", currentUserId)
                .addSnapshotListener((value, error) -> {
                    // Kiểm tra an toàn xem Fragment còn hoạt động hay không
                    if (!isAdded() || getContext() == null) return;

                    if (error != null) {
                        Log.e("StudyFlow", "Lỗi tải Firestore: ", error);
                        Toast.makeText(getContext(), "Lỗi dữ liệu: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value == null || value.isEmpty()) {
                        // Nếu chưa có dữ liệu nào, hiển thị mặc định sạch sẽ tránh crash
                        displayEmptyStats();
                        return;
                    }

                    int totalMinutesToday = 0;
                    int totalMinutesWeek = 0;
                    int totalMinutesMonth = 0;
                    int completedCount = 0;

                    float[] weeklyDurationsHours = new float[7];

                    Calendar calNow = Calendar.getInstance();
                    int currentDayOfYear = calNow.get(Calendar.DAY_OF_YEAR);
                    int currentWeekOfYear = calNow.get(Calendar.WEEK_OF_YEAR);
                    int currentMonth = calNow.get(Calendar.MONTH);
                    int currentYear = calNow.get(Calendar.YEAR);

                    for (QueryDocumentSnapshot doc : value) {
                        try {
                            // Ép kiểu an toàn bằng cách lấy Object rồi kiểm tra tránh lỗi định dạng số trên Firebase
                            Object durationObj = doc.get("durationInMinutes");
                            Date startTime = doc.getDate("startTime");
                            Boolean completed = doc.getBoolean("completed");

                            if (durationObj == null || startTime == null) continue;

                            int duration = 0;
                            if (durationObj instanceof Long) {
                                duration = ((Long) durationObj).intValue();
                            } else if (durationObj instanceof Double) {
                                duration = ((Double) durationObj).intValue();
                            } else if (durationObj instanceof String) {
                                duration = Integer.parseInt((String) durationObj);
                            }

                            Calendar calSession = Calendar.getInstance();
                            calSession.setTime(startTime);

                            boolean isSameYear = calSession.get(Calendar.YEAR) == currentYear;

                            // 1. Thống kê Hôm nay
                            if (isSameYear && calSession.get(Calendar.DAY_OF_YEAR) == currentDayOfYear) {
                                totalMinutesToday += duration;
                            }

                            // 2. Thống kê Tuần này
                            if (isSameYear && calSession.get(Calendar.WEEK_OF_YEAR) == currentWeekOfYear) {
                                totalMinutesWeek += duration;

                                int dayOfWeek = calSession.get(Calendar.DAY_OF_WEEK);
                                int index = 0;
                                if (dayOfWeek == Calendar.SUNDAY) {
                                    index = 6;
                                } else {
                                    index = dayOfWeek - 2;
                                }
                                weeklyDurationsHours[index] += (duration / 60f);
                            }

                            // 3. Thống kê Tháng này
                            if (isSameYear && calSession.get(Calendar.MONTH) == currentMonth) {
                                totalMinutesMonth += duration;
                            }

                            // 4. Tổng phiên hoàn thành
                            if (completed != null && completed) {
                                completedCount++;
                            }
                        } catch (Exception e) {
                            Log.e("StudyFlow", "Lỗi xử lý 1 dòng tài liệu: ", e);
                        }
                    }

                    // Sửa triệt để lỗi String Format (%đ thành %d)
                    txtStatsToday.setText(String.format(Locale.getDefault(), "%dh %dp", totalMinutesToday / 60, totalMinutesToday % 60));
                    txtStatsWeek.setText(String.format(Locale.getDefault(), "%.1f giờ", totalMinutesWeek / 60f));
                    txtStatsMonth.setText(String.format(Locale.getDefault(), "%.1f giờ", totalMinutesMonth / 60f));
                    txtCompletedSessions.setText(String.format(Locale.getDefault(), "%d phiên", completedCount));
                    txtStatsStreak.setText(String.format(Locale.getDefault(), "%d ngày", totalMinutesToday > 0 ? 1 : 0));

                    ArrayList<BarEntry> barEntries = new ArrayList<>();
                    for (int i = 0; i < 7; i++) {
                        barEntries.add(new BarEntry(i, weeklyDurationsHours[i]));
                    }
                    setupBarChart(barEntries);
                });
    }

    private void displayEmptyStats() {
        txtStatsToday.setText("0h 0p");
        txtStatsWeek.setText("0.0 giờ");
        txtStatsMonth.setText("0.0 giờ");
        txtCompletedSessions.setText("0 phiên");
        txtStatsStreak.setText("0 ngày");

        ArrayList<BarEntry> emptyEntries = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            emptyEntries.add(new BarEntry(i, 0f));
        }
        setupBarChart(emptyEntries);
    }

    private void setupBarChart(ArrayList<BarEntry> entries) {
        if (barChartPerformance == null) return;

        BarDataSet dataSet = new BarDataSet(entries, "Thời gian học (Giờ)");

        int[] pastelColors = new int[]{
                Color.parseColor("#93C5FD"), // T2
                Color.parseColor("#60A5FA"), // T3
                Color.parseColor("#A7F3D0"), // T4
                Color.parseColor("#34D399"), // T5
                Color.parseColor("#C4B5FD"), // T6
                Color.parseColor("#A78BFA"), // T7
                Color.parseColor("#CBD5E1")  // CN
        };
        dataSet.setColors(pastelColors);

        dataSet.setValueTextColor(Color.parseColor("#475569"));
        dataSet.setValueTextSize(11f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return value > 0 ? String.format(Locale.getDefault(), "%.1fh", value) : "";
            }
        });

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);
        barChartPerformance.setData(barData);

        barChartPerformance.getDescription().setEnabled(false);
        barChartPerformance.setDrawGridBackground(false);
        barChartPerformance.setDrawBarShadow(false);
        barChartPerformance.animateY(1000);

        String[] daysOfWeek = new String[]{"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
        XAxis xAxis = barChartPerformance.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(daysOfWeek));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(Color.parseColor("#64748B"));
        xAxis.setTextSize(12f);
        xAxis.setYOffset(8f);

        YAxis leftAxis = barChartPerformance.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#F1F5F9"));
        leftAxis.setTextColor(Color.parseColor("#64748B"));
        leftAxis.setAxisMinimum(0f);

        barChartPerformance.getAxisRight().setEnabled(false);

        Legend legend = barChartPerformance.getLegend();
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setTextColor(Color.parseColor("#475569"));
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);

        barChartPerformance.invalidate();
    }
}