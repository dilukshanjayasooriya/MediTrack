package com.meditrack.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddMedicineActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int selectedHour = 8, selectedMinute = 0;
    private String selectedTimeStr = "";
    private String startDateStr = "";
    private String endDateStr = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        dbHelper = new DatabaseHelper(this);

        EditText etMedName = findViewById(R.id.etMedName);
        EditText etDosage = findViewById(R.id.etDosage);
        EditText etInstructions = findViewById(R.id.etInstructions);
        TextView tvSelectTime = findViewById(R.id.tvSelectTime);
        TextView tvStartDate = findViewById(R.id.tvStartDate);
        TextView tvEndDate = findViewById(R.id.tvEndDate);

        findViewById(R.id.btnBackAdd).setOnClickListener(v -> finish());

        tvSelectTime.setOnClickListener(v -> {
            TimePickerDialog dialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                selectedHour = hourOfDay;
                selectedMinute = minute;
                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
                cal.set(Calendar.MINUTE, minute);
                selectedTimeStr = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.getTime());
                tvSelectTime.setText(selectedTimeStr);
            }, 8, 0, false);
            dialog.show();
        });

        tvStartDate.setOnClickListener(v -> showDatePicker(date -> {
            startDateStr = date;
            tvStartDate.setText(date);
        }));

        tvEndDate.setOnClickListener(v -> showDatePicker(date -> {
            endDateStr = date;
            tvEndDate.setText(date);
        }));

        findViewById(R.id.btnSaveMedicine).setOnClickListener(v -> {
            String name = etMedName.getText().toString().trim();
            String dosage = etDosage.getText().toString().trim();
            String instructions = etInstructions.getText().toString().trim();

            if (name.isEmpty() || dosage.isEmpty() || selectedTimeStr.isEmpty() || startDateStr.isEmpty()) {
                Toast.makeText(this, "Please fill Name, Dosage, Time, and Start Date", Toast.LENGTH_SHORT).show();
                return;
            }

            long medId = dbHelper.addMedicine(name, dosage, instructions, selectedTimeStr, startDateStr, endDateStr);
            if (medId != -1) {
                Intent intent = new Intent(this, SetReminderActivity.class);
                intent.putExtra("med_id", (int) medId);
                intent.putExtra("med_name", name);
                intent.putExtra("dosage", dosage);
                intent.putExtra("time", selectedTimeStr);
                intent.putExtra("hour", selectedHour);
                intent.putExtra("minute", selectedMinute);
                startActivity(intent);
                finish();
            }
        });
    }

    private interface OnDateSelected {
        void onSelected(String date);
    }

    private void showDatePicker(OnDateSelected callback) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth);
            String formatted = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(chosen.getTime());
            callback.onSelected(formatted);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }
}
