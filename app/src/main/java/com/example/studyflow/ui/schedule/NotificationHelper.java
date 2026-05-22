package com.example.studyflow.ui.schedule;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class NotificationHelper {

    public static final String CHANNEL_ID = "schedule_alerts";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Lịch trình & Deadline";
            String description = "Thông báo nhắc nhở lịch học và hạn chót";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public static void scheduleDeadlineNotification(Context context, String title, long deadlineMillis) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, ScheduleAlarmReceiver.class);
        intent.putExtra("title", title);

        int requestCode = (int) System.currentTimeMillis();
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Calculate time 1 day before
        long oneDayBefore = deadlineMillis - (24 * 60 * 60 * 1000L);
        // Calculate time 1 hour before
        long oneHourBefore = deadlineMillis - (60 * 60 * 1000L);

        long now = System.currentTimeMillis();

        if (oneDayBefore > now) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, oneDayBefore, pendingIntent);
        }

        if (oneHourBefore > now) {
            PendingIntent pendingIntent1Hour = PendingIntent.getBroadcast(
                    context,
                    requestCode + 1,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, oneHourBefore, pendingIntent1Hour);
        }
    }
}
