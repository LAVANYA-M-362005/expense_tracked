package com.example.expensetracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// FIX: ADD THE MISSING IMPORTS
import com.example.expensetracker.DBHelper; // <-- FIX: This line resolves the "cannot find symbol" error
import com.example.expensetracker.EmailUtil; // <-- Required for budget notification logic

public class AddExpenseActivity extends AppCompatActivity {

    EditText etDescription, etAmount, etCategory;
    Button btnSave;

    // FIELDS
    SharedPreferences sharedPreferences;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        // INITIALIZATION
        sharedPreferences = getSharedPreferences("session", MODE_PRIVATE);
        dbHelper = new DBHelper(this);

        etDescription = findViewById(R.id.etDescription);
        etAmount = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void saveExpense() {
        // CRITICAL STEP 1: Get userId from session
        int userId = sharedPreferences.getInt("userId", -1);
        if (userId == -1) {
            Toast.makeText(this, "Error: User not logged in. Please log in again.", Toast.LENGTH_LONG).show();
            return;
        }

        String desc = etDescription.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = etCategory.getText().toString().trim();

        if (desc.isEmpty() || amountStr.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // CRITICAL STEP 2: Save the expense
        Expense expense = new Expense(userId, desc, amount, category, date);
        ExpenseDatabase.getInstance(this).expenseDao().insertExpense(expense);

        Toast.makeText(this, "Expense saved!", Toast.LENGTH_SHORT).show();

        // Check budget after saving the expense
        checkBudgetAndNotify(userId);

        finish(); // Go back to Dashboard
    }

    private void checkBudgetAndNotify(int userId) {
        // 1. Get current month
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        ExpenseDao expenseDao = ExpenseDatabase.getInstance(this).expenseDao();

        // 2. Fetch data
        double monthlySpent = expenseDao.getMonthlySpent(userId, currentMonth);
        double monthlyBudget = dbHelper.getBudgetForUserAndMonth(userId, currentMonth);
        String userEmail = dbHelper.getUserEmailById(userId);

        if (monthlyBudget > 0 && monthlySpent > monthlyBudget) {
            if (userEmail != null && !userEmail.isEmpty()) {
                double excessAmount = monthlySpent - monthlyBudget;
                // 3. Trigger the email utility
                EmailUtil.sendBudgetWarningEmail(this, userEmail, monthlySpent, monthlyBudget, excessAmount);
            } else {
                Toast.makeText(this, "BUDGET EXCEEDED! (Email not found or set).", Toast.LENGTH_LONG).show();
            }
        }
    }
}