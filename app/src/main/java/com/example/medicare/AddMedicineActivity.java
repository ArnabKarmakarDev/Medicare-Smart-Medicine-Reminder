package com.example.medicare;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class AddMedicineActivity
        extends AppCompatActivity {

    EditText medicineName, medicineDose;
    Button btnSelectTime, btnSave;
    TextView selectedTime;

    int hour = -1;
    int minute = -1;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_medicine);

        medicineName = findViewById(R.id.medicineName);
        medicineDose = findViewById(R.id.medicineDose);

        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnSave = findViewById(R.id.btnSave);

        selectedTime = findViewById(R.id.selectedTime);

        databaseHelper = new DatabaseHelper(this);

        btnSelectTime.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            TimePickerDialog dialog =
                    new TimePickerDialog(
                            this,
                            (view, selectedHour, selectedMinute) -> {

                                hour = selectedHour;
                                minute = selectedMinute;

                                selectedTime.setText(
                                        String.format(
                                                Locale.getDefault(),
                                                "%02d:%02d",
                                                hour, minute));
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            false);

            dialog.show();
        });

        btnSave.setOnClickListener(v -> saveMedicine());
    }

    private void saveMedicine() {

        String name =
                medicineName.getText().toString().trim();

        String dose =
                medicineDose.getText().toString().trim();

        if (name.isEmpty()) {
            medicineName.setError("Enter medicine name");
            return;
        }

        if (dose.isEmpty()) {
            medicineDose.setError("Enter prescribed dosage");
            return;
        }

        if (hour == -1 || minute == -1) {
            Toast.makeText(this,
                    "Please select reminder time",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        long id = databaseHelper.addMedicine(
                name, dose, hour, minute);

        if (id != -1) {

            AlarmScheduler.schedule(
                    this, (int) id, hour, minute);

            Toast.makeText(this,
                    "Medicine saved successfully",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Failed to save medicine",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}
