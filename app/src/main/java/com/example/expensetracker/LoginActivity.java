package com.example.expensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin, btnRegister;
    private DBHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        dbHelper = new DBHelper(this);
        sharedPreferences = getSharedPreferences("session", MODE_PRIVATE);

        // Auto-login if session already exists
        if (sharedPreferences.getBoolean("loggedIn", false)) {
            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
            finish();
        }

        btnLogin.setOnClickListener(v -> loginUser());
        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void loginUser() {
        String usernameInput = etUsername.getText().toString().trim();
        String passwordInput = etPassword.getText().toString().trim();

        if (usernameInput.isEmpty() || passwordInput.isEmpty()) {
            Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Run DB operations in a background thread to avoid ANR
        new Thread(() -> {
            boolean isValid = false;
            int userId = -1;
            String userEmail = null;

            try {
                // Normal DBHelper instance (no try-with-resources)
                DBHelper db = new DBHelper(LoginActivity.this);
                isValid = db.checkUserCaseInsensitive(usernameInput, passwordInput);

                if (isValid) {
                    userId = db.getUserIdByUsername(usernameInput);
                    userEmail = db.getUserEmailById(userId);
                }

                // Close DBHelper manually
                db.close();

            } catch (Exception e) {
                Log.e(TAG, "Database error during login", e);
                runOnUiThread(() ->
                        Toast.makeText(LoginActivity.this, "Database error occurred", Toast.LENGTH_SHORT).show());
                return;
            }

            boolean finalIsValid = isValid;
            int finalUserId = userId;
            String finalUserEmail = userEmail;

            runOnUiThread(() -> {
                if (finalIsValid && finalUserId != -1) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("loggedIn", true);
                    editor.putString("username", usernameInput);
                    editor.putInt("userId", finalUserId);

                    if (finalUserEmail != null) {
                        editor.putString("email", finalUserEmail);
                    }
                    editor.apply();

                    Log.d(TAG, "Login successful → Username: " + usernameInput
                            + " | User ID: " + finalUserId
                            + " | Email: " + finalUserEmail);

                    startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                    finish();
                } else {
                    Log.d(TAG, "Invalid credentials for: " + usernameInput);
                    Toast.makeText(LoginActivity.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
