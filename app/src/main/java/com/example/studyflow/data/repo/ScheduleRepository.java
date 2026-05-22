package com.example.studyflow.data.repo;

import android.util.Log;

import com.example.studyflow.data.model.Schedule;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.ListenerRegistration;

public class ScheduleRepository {

    private static final String TAG = "ScheduleRepo";

    private final CollectionReference schedulesCollection;

    public ScheduleRepository() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        schedulesCollection = db.collection("schedules");
    }

    public Task<DocumentReference> addSchedule(Schedule schedule) {
        return schedulesCollection.add(schedule);
    }

    public Task<Void> updateSchedule(Schedule schedule) {
        return schedulesCollection.document(schedule.getId()).set(schedule);
    }

    public Task<Void> deleteSchedule(String scheduleId) {
        return schedulesCollection.document(scheduleId).delete();
    }

    public Task<QuerySnapshot> getSchedulesByUserId(String userId) {
        return schedulesCollection.whereEqualTo("userId", userId).get();
    }

    public Task<QuerySnapshot> getSchedulesByUserIdAndDate(String userId, long selectedDateMillis) {
        long startOfDay = selectedDateMillis;
        long endOfDay = startOfDay + 24 * 60 * 60 * 1000L;

        Log.d(TAG, "getSchedulesByUserIdAndDate: userId=" + userId
                + ", startOfDay=" + startOfDay
                + ", endOfDay=" + endOfDay);

        Task<QuerySnapshot> task = schedulesCollection
                .whereEqualTo("userId", userId)
                .whereGreaterThanOrEqualTo("date", startOfDay)
                .whereLessThan("date", endOfDay)
                .orderBy("date", Query.Direction.ASCENDING)
                .get();

        task.addOnSuccessListener(querySnapshot -> {
            Log.d(TAG, "getSchedulesByUserIdAndDate: query returned "
                    + querySnapshot.size() + " document(s)");
            for (DocumentSnapshot doc : querySnapshot) {
                Log.d(TAG, "  -> docId=" + doc.getId()
                        + ", title=" + doc.getString("title")
                        + ", date=" + doc.getLong("date")
                        + ", userId=" + doc.getString("userId"));
            }
        });

        task.addOnFailureListener(e -> {
            Log.e(TAG, "getSchedulesByUserIdAndDate: query FAILED", e);
        });

        return task;
    }

    public ListenerRegistration registerSchedulesListener(String userId, long selectedDateMillis, EventListener<QuerySnapshot> listener) {
        long startOfDay = selectedDateMillis;
        long endOfDay = startOfDay + 24 * 60 * 60 * 1000L;

        Log.d(TAG, "registerSchedulesListener: Đăng ký lắng nghe real-time cho userId=" + userId 
                + " từ " + startOfDay + " đến " + endOfDay);

        return schedulesCollection
                .whereEqualTo("userId", userId)
                .whereGreaterThanOrEqualTo("date", startOfDay)
                .whereLessThan("date", endOfDay)
                .orderBy("date", Query.Direction.ASCENDING)
                .addSnapshotListener(listener);
    }

    public ListenerRegistration registerAllSchedulesListener(String userId, long startMillis, long endMillis, EventListener<QuerySnapshot> listener) {
        Log.d(TAG, "registerAllSchedulesListener: Đăng ký lắng nghe toàn bộ lịch cho userId=" + userId + " từ " + startMillis + " đến " + endMillis);
        return schedulesCollection
                .whereEqualTo("userId", userId)
                .whereGreaterThanOrEqualTo("date", startMillis)
                .whereLessThanOrEqualTo("date", endMillis)
                .addSnapshotListener(listener);
    }
}
