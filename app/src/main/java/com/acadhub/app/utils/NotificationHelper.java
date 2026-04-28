package com.acadhub.app.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationHelper {

    public static void scheduleAssignmentNotifications(Context context, String assignmentTitle, String deadlineStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
            Date deadlineDate = sdf.parse(deadlineStr);
            if (deadlineDate == null) return;

            long deadlineMs = deadlineDate.getTime();

            // Schedule 12 hours before
            scheduleNotification(context, assignmentTitle, "Deadline in 12 hours!", 
                    deadlineMs - (12 * 60 * 60 * 1000), (assignmentTitle + "12").hashCode());

            // Schedule 2 hours before
            scheduleNotification(context, assignmentTitle, "Hurry! Only 2 hours left to submit.", 
                    deadlineMs - (2 * 60 * 60 * 1000), (assignmentTitle + "2").hashCode());

        } catch (Exception e) {
            Log.e("NotificationHelper", "Error parsing date", e);
        }
    }

    private static void scheduleNotification(Context context, String title, String message, long triggerTimeMs, int requestCode) {
        if (triggerTimeMs <= System.currentTimeMillis()) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("title", title);
        intent.putExtra("message", message);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                // For Android 12+, handle permission if needed. 
                // For now, use setAndAllowWhileIdle for battery optimization.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMs, pendingIntent);
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMs, pendingIntent);
            }
        }
    }
}
