package com.example.expensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileUsername, tvProfileEmail, tvMonthlyBudgetDisplay;
    private Button btnSetBudget; // Button to navigate to BudgetActivity
    private SharedPreferences sharedPreferences;
    private DBHelper dbHelper;
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sharedPreferences = getSharedPreferences("session", MODE_PRIVATE);
        dbHelper = new DBHelper(this);
        currentUserId = sharedPreferences.getInt("userId", -1);

        // Initialize UI elements (Ensure these IDs exist in your activity_profile.xml)
        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvMonthlyBudgetDisplay = findViewById(R.id.tvMonthlyBudgetDisplay);
        btnSetBudget = findViewById(R.id.btnSetBudget);

        if (currentUserId == -1) {
            Toast.makeText(this, "Session invalid.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Set up button listener
        btnSetBudget.setOnClickListener(v -> navigateToBudgetActivity());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load data every time the user comes back (after setting a budget)
        loadProfileData();
    }

    private void loadProfileData() {
        // --- Load User Details (Username & Email) ---
        Cursor cursor = dbHelper.getUserDetailsById(currentUserId);
        if (cursor != null && cursor.moveToFirst()) {
            // Retrieve data using column names
            String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
            String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            cursor.close();

            tvProfileUsername.setText("Username: " + username);
            tvProfileEmail.setText("Registered Email: " + email);
        } else {
            tvProfileUsername.setText("Username: N/A");
            tvProfileEmail.setText("Registered Email: N/A");
        }

        // --- Load Monthly Budget ---
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Calendar.getInstance().getTime());
        double monthlyBudget = dbHelper.getBudgetForUserAndMonth(currentUserId, currentMonth);

        if (monthlyBudget > 0) {
            // Display the current budget
            tvMonthlyBudgetDisplay.setText(String.format("Monthly Budget (%s): ₹%.2f", currentMonth, monthlyBudget));
        } else {
            // Prompt the user to set a budget
            tvMonthlyBudgetDisplay.setText("Monthly Budget: Not Set. 😟");
        }
    }

    // Navigate to the budget setting screen
    private void navigateToBudgetActivity() {
        Intent intent = new Intent(ProfileActivity.this, BudgetActivity.class);
        startActivity(intent);
    }
}