package com.meditrack.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DailyScheduleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_schedule);

        findViewById(R.id.btnBackSchedule).setOnClickListener(v -> finish());

        RecyclerView rvSchedule = findViewById(R.id.rvDailySchedule);
        rvSchedule.setLayoutManager(new LinearLayoutManager(this));

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<Medicine> meds = dbHelper.getAllMedicines();

        ScheduleAdapter adapter = new ScheduleAdapter(this, meds, dbHelper);
        rvSchedule.setAdapter(adapter);
    }
}
