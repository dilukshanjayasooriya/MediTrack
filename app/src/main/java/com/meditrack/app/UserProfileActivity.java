package com.meditrack.app;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UserProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail;
    private SharedPreferences prefs;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        prefs = getSharedPreferences("MediTrackPrefs", MODE_PRIVATE);
        dbHelper = new DatabaseHelper(this);

        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);

        String currentName = prefs.getString("userName", "John Doe");
        String currentEmail = prefs.getString("userEmail", "john.doe@gmail.com");

        tvName.setText(currentName);
        tvEmail.setText(currentEmail);

        findViewById(R.id.btnBackProfile).setOnClickListener(v -> finish());

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            EditText input = new EditText(this);
            input.setText(tvName.getText().toString());
            new AlertDialog.Builder(this)
                    .setTitle("Edit Profile Name")
                    .setView(input)
                    .setPositiveButton("Save", (dialog, which) -> {
                        String updatedName = input.getText().toString().trim();
                        if (!updatedName.isEmpty()) {
                            tvName.setText(updatedName);
                            prefs.edit().putString("userName", updatedName).apply();
                            dbHelper.updateUserProfile(currentEmail, updatedName);
                            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        findViewById(R.id.btnSettings).setOnClickListener(v ->
                Toast.makeText(this, "Notification Sound & Vibration Enabled", Toast.LENGTH_SHORT).show());

        findViewById(R.id.btnAboutApp).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("About MediTrack")
                        .setMessage("MediTrack - Smart Medicine Reminder App v1.0\n\nDeveloped for HICT 31033 Individual Project.\nDisclaimer: MediTrack is a reminder and record-keeping tool and does not provide medical advice.")
                        .setPositiveButton("OK", null)
                        .show());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent intent = new Intent(this, LoginRegisterActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
