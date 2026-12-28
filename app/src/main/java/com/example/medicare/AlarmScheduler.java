package com.example.medicare;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

public class AlarmScheduler {

    public static void schedule(Context context,
                                int id, int hour, int minute) {

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE);

        Intent intent = new Intent(
                context, ReminderReceiver.class);

        intent.putExtra("id", id);

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context, id, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis()
                <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        long time = calendar.getTimeInMillis();

        boolean exactAllowed =
                Build.VERSION.SDK_INT < 31 ||
                        alarmManager.canScheduleExactAlarms();

        if (exactAllowed) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        time, pendingIntent);
                return;
            } catch (SecurityException ignored) {
                // Use inexact reminder if access is unavailable.
            }
        }

        alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                time, pendingIntent);
    }

    public static void cancel(Context context, int id) {

        AlarmManager manager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE);

        Intent intent = new Intent(
                context, ReminderReceiver.class);

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context, id, intent,
                        PendingIntent.FLAG_NO_CREATE |
                                PendingIntent.FLAG_IMMUTABLE);

        if (pendingIntent != null) {
            manager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }
}
