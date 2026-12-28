package com.example.medicare;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        String action = intent.getAction();

        if (!Intent.ACTION_BOOT_COMPLETED.equals(action)
                && !Intent.ACTION_TIME_CHANGED.equals(action)
                && !Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                && !"android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
                .equals(action)) {
            return;
        }

        DatabaseHelper db = new DatabaseHelper(context);

        try (Cursor cursor = db.getAllMedicines()) {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                int hour = cursor.getInt(
                        cursor.getColumnIndexOrThrow("hour"));

                int minute = cursor.getInt(
                        cursor.getColumnIndexOrThrow("minute"));

                AlarmScheduler.schedule(
                        context, id, hour, minute);
            }

        } finally {
            db.close();
        }
    }
}
