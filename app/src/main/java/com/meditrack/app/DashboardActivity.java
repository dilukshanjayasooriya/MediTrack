package com.meditrack.app;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvNextMedicine, tvGreeting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvNextMedicine = findViewById(R.id.tvNextMedicine);

        requestNotificationPermission();

        findViewById(R.id.cardTodaySchedule).setOnClickListener(v ->
                startActivity(new Intent(this, DailyScheduleActivity.class)));

        findViewById(R.id.btnNotifications).setOnClickListener(v ->
                startActivity(new Intent(this, DailyScheduleActivity.class)));

        findViewById(R.id.cardAddMedicine).setOnClickListener(v ->
                startActivity(new Intent(this, AddMedicineActivity.class)));

        findViewById(R.id.cardMedicineHistory).setOnClickListener(v ->
                startActivity(new Intent(this, MedicineHistoryActivity.class)));

        findViewById(R.id.cardDailyScheduleBtn).setOnClickListener(v ->
                startActivity(new Intent(this, DailyScheduleActivity.class)));

        findViewById(R.id.cardProfile).setOnClickListener(v ->
                startActivity(new Intent(this, UserProfileActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("MediTrackPrefs", MODE_PRIVATE);
        String name = prefs.getString("userName", "User");
        tvGreeting.setText("Hello, " + name + "!");

        List<Medicine> meds = dbHelper.getAllMedicines();
        if (!meds.isEmpty()) {
            Medicine latest = meds.get(0);
            tvNextMedicine.setText("✔ " + latest.getName() + " (" + latest.getDosage() + ") - " + latest.getTime());
        } else {
            tvNextMedicine.setText("No medicines scheduled yet. Tap Add Medicine!");
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }
}
