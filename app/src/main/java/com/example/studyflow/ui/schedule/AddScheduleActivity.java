package com.example.studyflow.ui.schedule;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.studyflow.R;
import com.example.studyflow.data.model.Schedule;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddScheduleActivity extends AppCompatActivity {

    private static final String TAG = "ScheduleSave";

    // ── Views ──
    private TabLayout tabLayout;
    private EditText etSubject, etLocationNote;
    private TextView tvDate, tvStartTime, tvEndTime;
    private ExtendedFloatingActionButton fabSave;

    // Views for dynamic UI switching between Lecture / Deadline
    private TextView tvDateLabel, tvEndTimeLabel;
    private View layoutStartTime;

    // ── Formatters ──
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    // ── State ──
    private final Calendar calendar = Calendar.getInstance();
    private long selectedDateMillis;
    private Schedule.ScheduleType currentType = Schedule.ScheduleType.LECTURE;
    private String editScheduleId = null;

    // =========================================================================
    //  Lifecycle
    // =========================================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_schedule);

        initToolbar();
        initViews();
        readIntentExtras();
        initTabListener();
        initClickListeners();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // =========================================================================
    //  Options menu (delete action in edit mode)
    // =========================================================================

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        if (editScheduleId != null) {
            menu.add(0, R.id.action_delete, 0, "Xóa")
                    .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        }
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            deleteSchedule();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // =========================================================================
    //  Initialisation helpers (called from onCreate)
    // =========================================================================

    private void initToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void initViews() {
        tabLayout      = findViewById(R.id.tabLayout);
        etSubject      = findViewById(R.id.et_subject);
        etLocationNote = findViewById(R.id.et_location_note);
        tvDate         = findViewById(R.id.tv_date);
        tvStartTime    = findViewById(R.id.tv_start_time);
        tvEndTime      = findViewById(R.id.tv_end_time);
        fabSave        = findViewById(R.id.fab_save);

        // Dynamic UI views
        tvDateLabel     = findViewById(R.id.tv_date_label);
        tvEndTimeLabel  = findViewById(R.id.tv_end_time_label);
        layoutStartTime = findViewById(R.id.layout_start_time);
    }

    private void readIntentExtras() {
        // ── Selected date (epoch day → local start-of-day millis) ──
        long epochDay = getIntent().getLongExtra("selectedDate", -1);
        Log.d(TAG, "readIntentExtras: epochDay=" + epochDay);

        if (epochDay != -1) {
            LocalDate date = LocalDate.ofEpochDay(epochDay);
            long millis = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
            Log.d(TAG, "readIntentExtras: LocalDate=" + date + ", startOfDayMillis=" + millis);
            calendar.setTimeInMillis(millis);
        }

        // ── Edit mode ──
        editScheduleId = getIntent().getStringExtra("scheduleId");
        Log.d(TAG, "readIntentExtras: editScheduleId=" + editScheduleId);

        if (editScheduleId != null) {
            // Pre-fill fields from intent extras
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Chỉnh sửa");
            }

            etSubject.setText(getIntent().getStringExtra("title"));
            etLocationNote.setText(getIntent().getStringExtra("location"));
            tvStartTime.setText(getIntent().getStringExtra("startTime"));
            tvEndTime.setText(getIntent().getStringExtra("endTime"));

            long dateMillis = getIntent().getLongExtra("dateMillis", -1);
            Log.d(TAG, "readIntentExtras: edit dateMillis=" + dateMillis);
            if (dateMillis != -1) {
                calendar.setTimeInMillis(dateMillis);
            }

            String typeStr = getIntent().getStringExtra("type");
            if (typeStr != null) {
                try {
                    currentType = Schedule.ScheduleType.valueOf(typeStr);
                } catch (IllegalArgumentException ignored) { }
            }

            int tabIndex = (currentType == Schedule.ScheduleType.LECTURE) ? 0 : 1;
            tabLayout.post(() -> {
                if (tabLayout.getTabAt(tabIndex) != null) {
                    tabLayout.selectTab(tabLayout.getTabAt(tabIndex));
                }
            });
        } else {
            // Add mode — default start/end times
            tvStartTime.setText(timeFormat.format(calendar.getTime()));
            Calendar tempCal = (Calendar) calendar.clone();
            tempCal.add(Calendar.HOUR_OF_DAY, 1);
            tvEndTime.setText(timeFormat.format(tempCal.getTime()));
        }

        selectedDateMillis = calendar.getTimeInMillis();
        updateDateDisplay();
        updateUIForScheduleType();
    }

    private void initTabListener() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentType = (tab.getPosition() == 0)
                        ? Schedule.ScheduleType.LECTURE
                        : Schedule.ScheduleType.DEADLINE;
                updateUIForScheduleType();
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    private void initClickListeners() {
        tvDate.setOnClickListener(v -> showDatePicker());
        tvStartTime.setOnClickListener(v -> showTimePicker(true));
        tvEndTime.setOnClickListener(v -> showTimePicker(false));
        fabSave.setOnClickListener(v -> saveSchedule());
    }

    // =========================================================================
    //  Date / Time pickers
    // =========================================================================

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, day) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, day);
            selectedDateMillis = calendar.getTimeInMillis();
            updateDateDisplay();
        },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void showTimePicker(boolean isStart) {
        new TimePickerDialog(this, (view, hour, minute) -> {
            Calendar timeCal = Calendar.getInstance();
            timeCal.set(Calendar.HOUR_OF_DAY, hour);
            timeCal.set(Calendar.MINUTE, minute);
            String formatted = timeFormat.format(timeCal.getTime());
            if (isStart) {
                tvStartTime.setText(formatted);
            } else {
                tvEndTime.setText(formatted);
            }
        },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void updateDateDisplay() {
        tvDate.setText(dateFormat.format(calendar.getTime()));
    }

    // =========================================================================
    //  Save
    // =========================================================================

    private void saveSchedule() {
        String title     = etSubject.getText().toString().trim();
        String location  = etLocationNote.getText().toString().trim();
        String startTime = tvStartTime.getText().toString().trim();
        String endTime   = tvEndTime.getText().toString().trim();

        // Đồng bộ startTime cho Deadline để vượt qua bộ lọc validate trống dữ liệu
        if (currentType == Schedule.ScheduleType.DEADLINE) {
            startTime = endTime;
        }

        // ── Validate title ──
        if (title.isEmpty()) {
            etSubject.setError("Vui lòng nhập tên môn học");
            etSubject.requestFocus();
            return;
        }

        // ── Validate times ──
        if (startTime.isEmpty() || endTime.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn thời gian bắt đầu và kết thúc",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // ── Require authenticated user ──
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            return;
        }

        // ── Normalise date to midnight of the selected day ──
        Calendar dateCal = Calendar.getInstance();
        dateCal.setTimeInMillis(selectedDateMillis);
        dateCal.set(Calendar.HOUR_OF_DAY, 0);
        dateCal.set(Calendar.MINUTE, 0);
        dateCal.set(Calendar.SECOND, 0);
        dateCal.set(Calendar.MILLISECOND, 0);
        long dateMillis = dateCal.getTimeInMillis();

        Log.d(TAG, "saveSchedule: title=" + title
                + ", type=" + currentType.name()
                + ", dateMillis=" + dateMillis
                + ", startTime=" + startTime
                + ", endTime=" + endTime
                + ", userId=" + user.getUid());

        // Vô hiệu hóa nút để tránh người dùng double-tap gửi request trùng lặp
        fabSave.setEnabled(false);

        // ── Build document data ──
        Map<String, Object> data = new HashMap<>();
        data.put("title",     title);
        data.put("type",      currentType.name());
        data.put("date",      dateMillis);
        data.put("startTime", startTime);
        data.put("endTime",   endTime);
        data.put("location",  location);
        data.put("note",      "");
        data.put("userId",    user.getUid());
        data.put("priority",  0);

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // PHÂN LUỒNG 1: Nếu sự kiện hiện tại là Deadline -> Bỏ qua kiểm tra, cho phép trùng và lưu luôn
        if (currentType == Schedule.ScheduleType.DEADLINE) {
            executeFirestoreSave(db, data);
            return;
        }

        // PHÂN LUỒNG 2: Nếu là Lịch học/Lịch thi -> Tiến hành truy vấn kiểm tra trùng lịch trên Firestore
        String finalStartTime = startTime;
        db.collection("schedules")
                .whereEqualTo("userId", user.getUid())
                .whereEqualTo("date", dateMillis)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int newStart = timeToMinutes(finalStartTime);
                    int newEnd = timeToMinutes(endTime);
                    boolean isOverlapping = false;

                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        // Trường hợp sửa lịch: Bỏ qua chính tài liệu đang sửa đổi (tránh tự báo trùng với bản thân)
                        if (editScheduleId != null && doc.getId().equals(editScheduleId)) {
                            continue;
                        }

                        // Bỏ qua các tài liệu là DEADLINE (Deadline được phép nằm chồng lên lịch học thoải mái)
                        String type = doc.getString("type");
                        if ("DEADLINE".equals(type)) {
                            continue;
                        }

                        String exStartStr = doc.getString("startTime");
                        String exEndStr = doc.getString("endTime");

                        if (exStartStr != null && exEndStr != null) {
                            int exStart = timeToMinutes(exStartStr);
                            int exEnd = timeToMinutes(exEndStr);

                            // Thuật toán kiểm tra giao nhau giữa 2 dải thời gian công thức toán học
                            if (newStart < exEnd && exStart < newEnd) {
                                isOverlapping = true;
                                break;
                            }
                        }
                    }

                    if (isOverlapping) {
                        // Nếu phát hiện trùng lịch học: Hiện AlertDialog chữ nhật khóa màn hình, chỉ có nút OK
                        new androidx.appcompat.app.AlertDialog.Builder(AddScheduleActivity.this)
                                .setTitle("⚠\uFE0F Trùng lịch học")
                                .setMessage("Khung giờ bạn chọn đang bị trùng với một lịch học/lịch thi khác đã có sẵn trong ngày. Vui lòng kiểm tra và sửa lại thời gian!")
                                .setCancelable(false)
                                .setPositiveButton("OK", (dialog, which) -> {
                                    fabSave.setEnabled(true);
                                    dialog.dismiss();
                                })
                                .show();
                    } else {
                        // Không trùng lịch -> Thực hiện gọi hàm lưu xuống Database
                        executeFirestoreSave(db, data);
                    }
                })
                .addOnFailureListener(e -> {
                    fabSave.setEnabled(true);
                    Toast.makeText(this, "Lỗi kiểm tra trùng lịch: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // =========================================================================
    //  Delete
    // =========================================================================

    private void deleteSchedule() {
        if (editScheduleId == null) return;

        Log.d(TAG, "deleteSchedule: deleting docId=" + editScheduleId);

        FirebaseFirestore.getInstance()
                .collection("schedules")
                .document(editScheduleId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "deleteSchedule: SUCCESS, docId=" + editScheduleId);
                    Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();

                    // Normalise date to midnight of the selected day
                    Calendar dateCal = Calendar.getInstance();
                    dateCal.setTimeInMillis(selectedDateMillis);
                    dateCal.set(Calendar.HOUR_OF_DAY, 0);
                    dateCal.set(Calendar.MINUTE, 0);
                    dateCal.set(Calendar.SECOND, 0);
                    dateCal.set(Calendar.MILLISECOND, 0);
                    long dateMillis = dateCal.getTimeInMillis();

                    android.content.Intent data = new android.content.Intent();
                    data.putExtra("savedDateMillis", dateMillis);
                    setResult(RESULT_OK, data);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "deleteSchedule: FAILED, docId=" + editScheduleId, e);
                    Toast.makeText(this, "Lỗi xóa: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    // =========================================================================
    //  Save callbacks
    // =========================================================================

    private void onSaveSuccess() {
        Toast.makeText(this, "Đã lưu thành công", Toast.LENGTH_SHORT).show();

        if (currentType != Schedule.ScheduleType.LECTURE) {
            NotificationHelper.scheduleDeadlineNotification(
                    this,
                    "Hạn chót: " + etSubject.getText().toString(),
                    selectedDateMillis);
        }

        // Normalise date to midnight of the selected day
        Calendar dateCal = Calendar.getInstance();
        dateCal.setTimeInMillis(selectedDateMillis);
        dateCal.set(Calendar.HOUR_OF_DAY, 0);
        dateCal.set(Calendar.MINUTE, 0);
        dateCal.set(Calendar.SECOND, 0);
        dateCal.set(Calendar.MILLISECOND, 0);
        long dateMillis = dateCal.getTimeInMillis();

        android.content.Intent data = new android.content.Intent();
        data.putExtra("savedDateMillis", dateMillis);
        setResult(RESULT_OK, data);
        finish();
    }

    private void onSaveFailed(String msg) {
        fabSave.setEnabled(true);
        Toast.makeText(this, "Lỗi lưu: " + msg, Toast.LENGTH_SHORT).show();
    }

    // =========================================================================
    //  Dynamic UI: switch layout between Lecture ↔ Deadline
    // =========================================================================

    private void updateUIForScheduleType() {
        if (currentType == Schedule.ScheduleType.DEADLINE) {
            // Deadline mode: hide start-time, relabel fields
            layoutStartTime.setVisibility(View.GONE);
            tvDateLabel.setText("Ngày đến hạn");
            tvEndTimeLabel.setText("Giờ nộp bài (Hạn chót)");
        } else {
            // Lecture mode: show start-time, restore labels
            layoutStartTime.setVisibility(View.VISIBLE);
            tvDateLabel.setText("Ngày");
            tvEndTimeLabel.setText("Kết thúc");
        }
    }

    // =========================================================================
    //  Helper: convert "HH:mm" to minutes since midnight
    // =========================================================================

    // Quy đổi chuỗi "HH:mm" thành số phút tính từ 00:00
    private int timeToMinutes(String time) {
        if (time == null || time.isEmpty() || !time.contains(":")) return 0;
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    // =========================================================================
    //  Helper: execute Firestore save (create or update)
    // =========================================================================

    // Thực thi đẩy dữ liệu lên Firestore (giữ nguyên logic gốc của dự án)
    private void executeFirestoreSave(FirebaseFirestore db, Map<String, Object> data) {
        if (editScheduleId != null) {
            data.put("id", editScheduleId);
            Log.d(TAG, "saveSchedule: updating document id=" + editScheduleId);

            db.collection("schedules")
                    .document(editScheduleId)
                    .set(data)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "saveSchedule: update SUCCESS, docId=" + editScheduleId);
                        onSaveSuccess();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "saveSchedule: update FAILED, docId=" + editScheduleId, e);
                        onSaveFailed(e.getMessage());
                    });
        } else {
            Log.d(TAG, "saveSchedule: adding new document...");

            db.collection("schedules")
                    .add(data)
                    .addOnSuccessListener(ref -> {
                        String newId = ref.getId();
                        Log.d(TAG, "saveSchedule: add SUCCESS, newDocId=" + newId);

                        db.collection("schedules")
                                .document(newId)
                                .update("id", newId)
                                .addOnSuccessListener(v -> {
                                    Log.d(TAG, "saveSchedule: id write-back SUCCESS, docId=" + newId);
                                    onSaveSuccess();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "saveSchedule: id write-back FAILED, docId=" + newId, e);
                                    onSaveFailed(e.getMessage());
                                });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "saveSchedule: add FAILED", e);
                        onSaveFailed(e.getMessage());
                    });
        }
    }
}
