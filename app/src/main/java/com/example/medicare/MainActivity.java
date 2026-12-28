package com.example.medicare;

import android.Manifest;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Button btnAddMedicine;
    ListView medicineList;

    DatabaseHelper databaseHelper;

    ArrayList<String> medicines = new ArrayList<>();
    ArrayList<Integer> medicineIds = new ArrayList<>();

    boolean askedExactAlarm = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        btnAddMedicine =
                findViewById(R.id.btnAddMedicine);

        medicineList =
                findViewById(R.id.medicineList);

        databaseHelper = new DatabaseHelper(this);

        ReminderReceiver.createChannel(this);

        btnAddMedicine.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AddMedicineActivity.class);

            startActivity(intent);
        });

        medicineList.setOnItemClickListener(
                (parent, view, position, id) -> {

                    int medicineId =
                            medicineIds.get(position);

                    new AlertDialog.Builder(this)
                            .setTitle("Manage Medicine")
                            .setItems(
                                    new String[]{
                                            "Mark as Taken",
                                            "Delete Medicine"
                                    },
                                    (dialog, which) -> {

                                        if (which == 0) {

                                            databaseHelper.markTaken(
                                                    medicineId,
                                                    LocalDate.now()
                                                            .toString());

                                            loadMedicines();

                                        } else {

                                            confirmDelete(medicineId);
                                        }
                                    })
                            .show();
                });

        requestPermissionsIfNeeded();
    }

    private void requestPermissionsIfNeeded() {

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(
                        Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{
                            Manifest.permission.POST_NOTIFICATIONS
                    }, 100);

        } else {
            requestExactAlarmAccess();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == 100) {
            requestExactAlarmAccess();
        }
    }

    private void requestExactAlarmAccess() {

        if (Build.VERSION.SDK_INT >= 31) {

            AlarmManager manager =
                    getSystemService(AlarmManager.class);

            if (!manager.canScheduleExactAlarms()
                    && !askedExactAlarm) {

                askedExactAlarm = true;

                new AlertDialog.Builder(this)
                        .setTitle("Reminder Permission")
                        .setMessage(
                                "Allow exact alarms for more timely " +
                                        "medicine reminders. Without this " +
                                        "permission reminders may be delayed.")
                        .setPositiveButton("Open Settings",
                                (dialog, which) -> {

                                    Intent intent = new Intent(
                                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                            Uri.parse("package:" +
                                                    getPackageName()));

                                    startActivity(intent);
                                })
                        .setNegativeButton("Later", null)
                        .show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadMedicines();

        try (Cursor cursor =
                     databaseHelper.getAllMedicines()) {

            while (cursor.moveToNext()) {

                AlarmScheduler.schedule(
                        this,
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("hour")),
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("minute")));
            }
        }
    }

    private void loadMedicines() {

        medicines.clear();
        medicineIds.clear();

        String today = LocalDate.now().toString();

        try (Cursor cursor =
                     databaseHelper.getAllMedicines()) {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("name"));

                String dose = cursor.getString(
                        cursor.getColumnIndexOrThrow("dose"));

                int hour = cursor.getInt(
                        cursor.getColumnIndexOrThrow("hour"));

                int minute = cursor.getInt(
                        cursor.getColumnIndexOrThrow("minute"));

                String takenDate = cursor.getString(
                        cursor.getColumnIndexOrThrow("taken_date"));

                String time = String.format(
                        Locale.getDefault(),
                        "%02d:%02d", hour, minute);

                String status = today.equals(takenDate)
                        ? "Taken today"
                        : "Pending";

                medicines.add(
                        name + "\nDosage: " + dose +
                                " | Time: " + time +
                                "\nStatus: " + status);

                medicineIds.add(id);
            }
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        medicines);

        medicineList.setAdapter(adapter);
    }

    private void confirmDelete(int id) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Medicine")
                .setMessage("Delete this medicine reminder?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    databaseHelper.deleteMedicine(id);

                    AlarmScheduler.cancel(this, id);

                    android.app.NotificationManager manager =
                            getSystemService(
                                    android.app.NotificationManager.class);

                    manager.cancel(id);

                    loadMedicines();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}
