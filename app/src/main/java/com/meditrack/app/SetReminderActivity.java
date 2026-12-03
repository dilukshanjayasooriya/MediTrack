package com.meditrack.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class SetReminderActivity extends AppCompatActivity {

    private int medId;
    private String medName, dosage, timeStr;
    private int hour, minute;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_reminder);

        dbHelper = new DatabaseHelper(this);

        medId = getIntent().getIntExtra("med_id", 1);
        medName = getIntent().getStringExtra("med_name");
        dosage = getIntent().getStringExtra("dosage");
        timeStr = getIntent().getStringExtra("time");
        hour = getIntent().getIntExtra("hour", 8);
        minute = getIntent().getIntExtra("minute", 0);

        if (medName == null) medName = "Paracetamol";
        if (dosage == null) dosage = "500mg";
        if (timeStr == null) timeStr = "08:00 AM";

        TextView tvName = findViewById(R.id.tvRemMedName);
        TextView tvDosage = findViewById(R.id.tvRemDosage);
        TextView tvTimePicker = findViewById(R.id.tvReminderTimePicker);
        LinearLayout layoutSuccess = findViewById(R.id.layoutSuccessMsg);

        tvName.setText(medName);
        tvDosage.setText(dosage);
        tvTimePicker.setText(timeStr);

        findViewById(R.id.btnBackReminder).setOnClickListener(v -> finish());

        tvTimePicker.setOnClickListener(v -> {
            TimePickerDialog dialog = new TimePickerDialog(this, (view, h, m) -> {
                hour = h;
                minute = m;
                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.HOUR_OF_DAY, h);
                cal.set(Calendar.MINUTE, m);
                timeStr = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.getTime());
                tvTimePicker.setText(timeStr);
                dbHelper.updateMedicineTime(medId, timeStr);
            }, hour, minute, false);
            dialog.show();
        });

        findViewById(R.id.btnConfirmReminder).setOnClickListener(v -> {
            scheduleAlarm(medId, medName, dosage, hour, minute);
            layoutSuccess.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Reminder Set Successfully!", Toast.LENGTH_SHORT).show();

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                startActivity(new Intent(this, DailyScheduleActivity.class));
                finish();
            }, 1500);
        });
    }

    private void scheduleAlarm(int requestCode, String name, String dose, int h, int m) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("med_name", name);
        intent.putExtra("dosage", dose);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, h);
        calendar.set(Calendar.MINUTE, m);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DATE, 1);
        }

        if (alarmManager != null) {
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
            );
        }
    }
}
