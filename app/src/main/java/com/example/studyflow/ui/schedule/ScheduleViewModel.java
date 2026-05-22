package com.example.studyflow.ui.schedule;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.studyflow.data.model.Schedule;
import com.example.studyflow.data.repo.ScheduleRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class ScheduleViewModel extends ViewModel {

    private ListenerRegistration schedulesListenerRegistration = null;
    private ListenerRegistration allSchedulesListenerRegistration = null;
    private final ScheduleRepository repository;
    private final MutableLiveData<List<Schedule>> schedulesLiveData;
    private final MutableLiveData<String> errorLiveData;
    private final MutableLiveData<Boolean> loadingLiveData;
    private final MutableLiveData<Boolean> saveSuccessLiveData;
    private final MutableLiveData<Map<LocalDate, Integer>> scheduleCountsLiveData;
    private final MutableLiveData<List<Schedule>> upcomingDeadlinesLiveData;

    public ScheduleViewModel() {
        repository = new ScheduleRepository();
        schedulesLiveData = new MutableLiveData<>();
        errorLiveData = new MutableLiveData<>();
        loadingLiveData = new MutableLiveData<>();
        saveSuccessLiveData = new MutableLiveData<>();
        scheduleCountsLiveData = new MutableLiveData<>(new HashMap<>());
        upcomingDeadlinesLiveData = new MutableLiveData<>(new ArrayList<>());
    }

    public LiveData<List<Schedule>> getSchedulesLiveData() {
        return schedulesLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<Boolean> getSaveSuccessLiveData() {
        return saveSuccessLiveData;
    }

    public LiveData<Map<LocalDate, Integer>> getScheduleCountsLiveData() {
        return scheduleCountsLiveData;
    }

    public LiveData<List<Schedule>> getUpcomingDeadlinesLiveData() {
        return upcomingDeadlinesLiveData;
    }

    public void fetchSchedulesByDate(long date) {
        String userId = getCurrentUserId();
        if (userId == null) {
            errorLiveData.setValue("User not logged in");
            return;
        }

        // BƯỚC 1: Hủy listener của ngày cũ (nếu có) để tránh rò rỉ bộ nhớ và tính phí read lặp lại
        if (schedulesListenerRegistration != null) {
            Log.d("ScheduleVM", "Hủy listener cũ trước khi đổi ngày.");
            schedulesListenerRegistration.remove();
            schedulesListenerRegistration = null;
        }

        loadingLiveData.setValue(true);

        // BƯỚC 2: Đăng ký listener real-time mới cho ngày được chọn
        schedulesListenerRegistration = repository.registerSchedulesListener(userId, date, (queryDocumentSnapshots, e) -> {
            loadingLiveData.setValue(false);

            if (e != null) {
                errorLiveData.setValue(e.getMessage());
                return;
            }

            if (queryDocumentSnapshots != null) {
                List<Schedule> schedules = new ArrayList<>();
                for (DocumentSnapshot doc : queryDocumentSnapshots) {
                    Schedule schedule = doc.toObject(Schedule.class);
                    if (schedule != null) {
                        schedule.setId(doc.getId());
                        schedules.add(schedule);
                    }
                }
                Log.d("ScheduleVM", "Real-time Update: Nhận " + schedules.size() + " lịch trình.");
                schedulesLiveData.setValue(schedules);
            }
        });
    }

    public void listenToAllSchedules() {
        String userId = getCurrentUserId();
        if (userId == null || allSchedulesListenerRegistration != null) return;

        // Tính toán mốc thời gian lọc: từ 3 tháng trước đến 3 tháng sau so với ngày hiện tại
        LocalDate today = LocalDate.now();
        long startMillis = today.minusMonths(3).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        long endMillis = today.plusMonths(3).atTime(23, 59, 59, 999999999).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();

        allSchedulesListenerRegistration = repository.registerAllSchedulesListener(userId, startMillis, endMillis, (querySnapshot, e) -> {
            if (e != null) {
                Log.e("ScheduleVM", "Lỗi lắng nghe khoảng lịch trình", e);
                return;
            }
            if (querySnapshot != null) {
                Map<LocalDate, Integer> counts = new HashMap<>();
                List<Schedule> allSchedules = new ArrayList<>();
                for (DocumentSnapshot doc : querySnapshot) {
                    Long dateMillis = doc.getLong("date");
                    if (dateMillis != null) {
                        LocalDate localDate = Instant.ofEpochMilli(dateMillis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate();
                        // Cộng dồn số lượng lịch cho ngày đó
                        counts.put(localDate, counts.getOrDefault(localDate, 0) + 1);
                    }
                    // Parse thành Schedule object để lọc Deadline
                    Schedule schedule = doc.toObject(Schedule.class);
                    if (schedule != null) {
                        schedule.setId(doc.getId());
                        allSchedules.add(schedule);
                    }
                }
                Log.d("ScheduleVM", "Real-time Event Dots: Đã tải " + counts.size() + " ngày có lịch.");
                scheduleCountsLiveData.setValue(counts);

                // Lọc và đẩy danh sách Deadline sắp tới
                filterUpcomingDeadlines(allSchedules);
            }
        });
    }

    /**
     * Lọc ra các Deadline nằm trong khoảng 7 ngày tới (tính từ hôm nay),
     * sắp xếp theo ngày tăng dần, rồi đẩy vào upcomingDeadlinesLiveData.
     */
    private void filterUpcomingDeadlines(List<Schedule> allSchedules) {
        long todayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        long next7DaysEnd = todayStart + (8L * 24 * 60 * 60 * 1000); // Cộng thêm 7 ngày (bao gồm cả ngày thứ 7)

        List<Schedule> upcomingList = new ArrayList<>();

        for (Schedule s : allSchedules) {
            // Lọc: Chỉ lấy DEADLINE và nằm trong khoảng từ hôm nay đến 7 ngày tới
            if (s.getType() == Schedule.ScheduleType.DEADLINE
                    && s.getDate() >= todayStart
                    && s.getDate() <= next7DaysEnd) {
                upcomingList.add(s);
            }
        }

        // Sắp xếp theo ngày tăng dần (deadline gần nhất lên đầu)
        Collections.sort(upcomingList, Comparator.comparingLong(Schedule::getDate));

        Log.d("ScheduleVM", "Upcoming Deadlines: Tìm thấy " + upcomingList.size() + " deadline trong 7 ngày tới.");
        upcomingDeadlinesLiveData.setValue(upcomingList);
    }

    public void fetchAllSchedules() {
        String userId = getCurrentUserId();
        if (userId == null) {
            errorLiveData.setValue("User not logged in");
            return;
        }

        loadingLiveData.setValue(true);
        repository.getSchedulesByUserId(userId)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Schedule> schedules = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Schedule schedule = doc.toObject(Schedule.class);
                        if (schedule != null) {
                            schedule.setId(doc.getId());
                            schedules.add(schedule);
                        }
                    }
                    schedulesLiveData.setValue(schedules);
                    loadingLiveData.setValue(false);
                })
                .addOnFailureListener(e -> {
                    errorLiveData.setValue(e.getMessage());
                    loadingLiveData.setValue(false);
                });
    }

    public void addSchedule(Schedule schedule) {
        String userId = getCurrentUserId();
        if (userId == null) {
            errorLiveData.setValue("User not logged in");
            return;
        }
        schedule.setUserId(userId);
        loadingLiveData.setValue(true);
        repository.addSchedule(schedule)
                .addOnSuccessListener(documentReference -> {
                    schedule.setId(documentReference.getId());
                    repository.updateSchedule(schedule).addOnCompleteListener(task -> {
                         loadingLiveData.setValue(false);
                         saveSuccessLiveData.setValue(true);
                    });
                })
                .addOnFailureListener(e -> {
                    errorLiveData.setValue(e.getMessage());
                    loadingLiveData.setValue(false);
                });
    }

    public void updateSchedule(Schedule schedule) {
        String userId = getCurrentUserId();
        if (userId == null) {
            errorLiveData.setValue("User not logged in");
            return;
        }
        schedule.setUserId(userId);
        loadingLiveData.setValue(true);
        repository.updateSchedule(schedule)
                .addOnSuccessListener(aVoid -> {
                    loadingLiveData.setValue(false);
                    saveSuccessLiveData.setValue(true);
                })
                .addOnFailureListener(e -> {
                    errorLiveData.setValue(e.getMessage());
                    loadingLiveData.setValue(false);
                });
    }
    
    public void deleteSchedule(String scheduleId) {
        loadingLiveData.setValue(true);
        repository.deleteSchedule(scheduleId)
                .addOnSuccessListener(aVoid -> {
                    loadingLiveData.setValue(false);
                    saveSuccessLiveData.setValue(true);
                })
                .addOnFailureListener(e -> {
                    errorLiveData.setValue(e.getMessage());
                    loadingLiveData.setValue(false);
                });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (schedulesListenerRegistration != null) {
            Log.d("ScheduleVM", "ViewModel onCleared: Giải phóng hoàn toàn Listener chọn ngày.");
            schedulesListenerRegistration.remove();
            schedulesListenerRegistration = null;
        }
        if (allSchedulesListenerRegistration != null) {
            Log.d("ScheduleVM", "ViewModel onCleared: Giải phóng hoàn toàn Listener khoảng lịch trình.");
            allSchedulesListenerRegistration.remove();
            allSchedulesListenerRegistration = null;
        }
    }

    private String getCurrentUserId() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            return FirebaseAuth.getInstance().getCurrentUser().getUid();
        }
        return null; // For testing or if not logged in
    }
}
