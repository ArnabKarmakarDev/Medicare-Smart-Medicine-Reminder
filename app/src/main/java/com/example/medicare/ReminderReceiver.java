package com.example.medicare;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID =
            "medicine_reminder";

    public static void createChannel(Context context) {

        NotificationChannel channel =
                new NotificationChannel(
                        CHANNEL_ID,
                        "Medicine Reminders",
                        NotificationManager.IMPORTANCE_HIGH);

        channel.setDescription(
                "Daily medicine reminder notifications");

        NotificationManager manager =
                context.getSystemService(
                        NotificationManager.class);

        manager.createNotificationChannel(channel);
    }

    @Override
    public void onReceive(Context context, Intent intent) {

        int id = intent.getIntExtra("id", -1);

        if (id == -1) return;

        DatabaseHelper db = new DatabaseHelper(context);

        try (Cursor cursor = db.getMedicine(id)) {

            if (!cursor.moveToFirst()) return;

            String name = cursor.getString(
                    cursor.getColumnIndexOrThrow("name"));

            String dose = cursor.getString(
                    cursor.getColumnIndexOrThrow("dose"));

            int hour = cursor.getInt(
                    cursor.getColumnIndexOrThrow("hour"));

            int minute = cursor.getInt(
                    cursor.getColumnIndexOrThrow("minute"));

            // Schedule the next day's reminder.
            AlarmScheduler.schedule(
                    context, id, hour, minute);

            createChannel(context);

            if (Build.VERSION.SDK_INT >= 33 &&
                    context.checkSelfPermission(
                            Manifest.permission.POST_NOTIFICATIONS)
                            != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            Intent openApp = new Intent(
                    context, MainActivity.class);

            openApp.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TOP);

            PendingIntent openPendingIntent =
                    PendingIntent.getActivity(
                            context, id, openApp,
                            PendingIntent.FLAG_UPDATE_CURRENT |
                                    PendingIntent.FLAG_IMMUTABLE);

            Notification notification =
                    new Notification.Builder(
                            context, CHANNEL_ID)
                            .setSmallIcon(
                                    android.R.drawable.ic_dialog_info)
                            .setContentTitle("Medicine Reminder")
                            .setContentText(name + " - " + dose)
                            .setStyle(new Notification.BigTextStyle()
                                    .bigText("Scheduled medicine: "
                                            + name + "\nDosage: " + dose))
                            .setContentIntent(openPendingIntent)
                            .setVisibility(
                                    Notification.VISIBILITY_PRIVATE)
                            .setAutoCancel(true)
                            .build();

            NotificationManager manager =
                    context.getSystemService(
                            NotificationManager.class);

            manager.notify(id, notification);

        } finally {
            db.close();
        }
    }
}
