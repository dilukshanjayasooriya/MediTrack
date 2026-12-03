package com.meditrack.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginRegisterActivity extends AppCompatActivity {

    private boolean isLoginMode = true;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_register);

        dbHelper = new DatabaseHelper(this);

        Button btnTabLogin = findViewById(R.id.btnTabLogin);
        Button btnTabRegister = findViewById(R.id.btnTabRegister);
        EditText etFullName = findViewById(R.id.etFullName);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnSubmit = findViewById(R.id.btnSubmitAuth);
        TextView tvForgot = findViewById(R.id.tvForgotPassword);

        btnTabLogin.setOnClickListener(v -> {
            isLoginMode = true;
            etFullName.setVisibility(View.GONE);
            btnSubmit.setText("Login");
            btnTabLogin.setBackgroundColor(Color.parseColor("#0B57D0"));
            btnTabLogin.setTextColor(Color.WHITE);
            btnTabRegister.setBackgroundColor(Color.WHITE);
            btnTabRegister.setTextColor(Color.parseColor("#1A1C1E"));
        });

        btnTabRegister.setOnClickListener(v -> {
            isLoginMode = false;
            etFullName.setVisibility(View.VISIBLE);
            btnSubmit.setText("Register");
            btnTabRegister.setBackgroundColor(Color.parseColor("#0B57D0"));
            btnTabRegister.setTextColor(Color.WHITE);
            btnTabLogin.setBackgroundColor(Color.WHITE);
            btnTabLogin.setTextColor(Color.parseColor("#1A1C1E"));
        });

        btnSubmit.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isLoginMode) {
                String userName = dbHelper.loginUser(email, password);
                if (userName != null) {
                    saveSessionAndGo(userName, email);
                } else {
                    // Demo fallback if user hasn't registered yet
                    if (email.equals("john.doe@gmail.com") && password.equals("123456")) {
                        saveSessionAndGo("John Doe", email);
                    } else {
                        Toast.makeText(this, "Invalid email or password. Try Registering first!", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                String fullName = etFullName.getText().toString().trim();
                if (fullName.isEmpty()) {
                    Toast.makeText(this, "Please enter your full name", Toast.LENGTH_SHORT).show();
                    return;
                }
                boolean success = dbHelper.registerUser(fullName, email, password);
                if (success) {
                    Toast.makeText(this, "Account Created Successfully!", Toast.LENGTH_SHORT).show();
                    saveSessionAndGo(fullName, email);
                } else {
                    Toast.makeText(this, "Email already registered!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvForgot.setOnClickListener(v ->
                Toast.makeText(this, "Password reset link sent to your email!", Toast.LENGTH_SHORT).show()
        );
    }

    private void saveSessionAndGo(String name, String email) {
        SharedPreferences prefs = getSharedPreferences("MediTrackPrefs", MODE_PRIVATE);
        prefs.edit()
                .putBoolean("isLoggedIn", true)
                .putString("userName", name)
                .putString("userEmail", email)
                .apply();
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
