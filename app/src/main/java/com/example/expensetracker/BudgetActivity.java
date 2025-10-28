package com.example.expensetracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {

    EditText etMonthlyBudget;
    Button btnSaveBudget;
    DBHelper dbHelper;
    SharedPreferences sharedPreferences;
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure you create R.layout.activity_budget
        setContentView(R.layout.activity_budget);

        sharedPreferences = getSharedPreferences("session", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("userId", -1);
        dbHelper = new DBHelper(this);

        if (currentUserId == -1) {
            Toast.makeText(this, "Session invalid. Please log in.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Assuming your layout has these IDs
        etMonthlyBudget = findViewById(R.id.etMonthlyBudget);
        btnSaveBudget = findViewById(R.id.btnSaveBudget);

        loadCurrentBudget();

        btnSaveBudget.setOnClickListener(v -> saveBudget());
    }

    private void loadCurrentBudget() {
        // Get current month in YYYY-MM format
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Calendar.getInstance().getTime());

        // Load existing budget for the current month
        double budget = dbHelper.getBudgetForUserAndMonth(currentUserId, currentMonth);

        if (budget > 0) {
            etMonthlyBudget.setText(String.valueOf(budget));
        }
    }

    private void saveBudget() {
        String budgetStr = etMonthlyBudget.getText().toString().trim();
        if (budgetStr.isEmpty()) {
            Toast.makeText(this, "Please enter a budget amount", Toast.LENGTH_SHORT).show();
            return;
        }

        double budgetAmount;
        try {
            budgetAmount = Double.parseDouble(budgetStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid budget amount", Toast.LENGTH_SHORT).show();
            return;
        }

        // The budget must be a positive number
        if (budgetAmount <= 0) {
            Toast.makeText(this, "Budget must be greater than zero.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current month in YYYY-MM format
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Calendar.getInstance().getTime());

        // Call the method in DBHelper (which you already implemented)
        boolean success = dbHelper.setMonthlyBudget(currentUserId, currentMonth, budgetAmount);

        if (success) {
            Toast.makeText(this, "Monthly budget saved successfully! 🎉", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to save budget.", Toast.LENGTH_LONG).show();
        }
    }
}