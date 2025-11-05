package com.example.expensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;


public class DashboardActivity extends AppCompatActivity {

    private Button btnLogout, btnDownload, btnViewMore, btnSetBudget;
    private ImageView btnAddExpense, btnHistory, btnProfile;
    private ToggleButton toggleMode;
    private TextView tvWelcome, tvTotalSpent, tvRemainingBudget, tvFooter;
    private PieChart pieChart;
    private LineChart lineChart;

    private SharedPreferences sharedPreferences;
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("session", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("userId", -1);

        boolean darkMode = sharedPreferences.getBoolean("darkMode", false);
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 100);
        }


        setContentView(R.layout.activity_dashboard);

        if (currentUserId == -1) {
            logoutUser();
            Toast.makeText(this, "Session expired, please log in.", Toast.LENGTH_LONG).show();
            return;
        }

        initUI();
        setupListeners();

        tvWelcome.setText("Welcome " + sharedPreferences.getString("username", "User"));
        tvFooter.setText("Expense Tracker App | Consultant: ABC Solutions | Contact: support@expensetracker.com");

        loadCharts();
        loadRecentExpenses();
        loadSummary();
    }

    private void initUI() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvRemainingBudget = findViewById(R.id.tvRemainingBudget);
        tvFooter = findViewById(R.id.tvFooter);

        btnLogout = findViewById(R.id.btnLogout);
        btnDownload = findViewById(R.id.btnDownload);
        btnViewMore = findViewById(R.id.btnViewMore);
        btnSetBudget = findViewById(R.id.btnSetBudget);

        btnAddExpense = findViewById(R.id.btnAddExpense);
        btnHistory = findViewById(R.id.btnHistory);
        btnProfile = findViewById(R.id.btnProfile);

        toggleMode = findViewById(R.id.toggleMode);
        pieChart = findViewById(R.id.pieChart);
        lineChart = findViewById(R.id.lineChart);

        toggleMode.setChecked(sharedPreferences.getBoolean("darkMode", false));
    }

    private void setupListeners() {
        toggleMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("darkMode", isChecked);
            editor.apply();

            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        btnLogout.setOnClickListener(v -> logoutUser());
        btnAddExpense.setOnClickListener(v -> startActivity(new Intent(this, AddExpenseActivity.class)));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        btnSetBudget.setOnClickListener(v -> startActivity(new Intent(this, BudgetActivity.class)));
        btnViewMore.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnDownload.setOnClickListener(v -> downloadReports());
    }

    private void logoutUser() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void loadSummary() {
        ExpenseDao expenseDao = ExpenseDatabase.getInstance(this).expenseDao();
        DBHelper dbHelper = new DBHelper(this);

        double totalSpent = expenseDao.getTotalSpent(currentUserId);
        tvTotalSpent.setText(String.format("Total Spent: ₹%.2f", totalSpent));

        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault())
                .format(Calendar.getInstance().getTime());
        double monthlyBudget = dbHelper.getBudgetForUserAndMonth(currentUserId, currentMonth);

        if (monthlyBudget == 0.0) {
            tvRemainingBudget.setText("Set a Budget!");
            tvRemainingBudget.setTextColor(Color.GRAY);
            tvRemainingBudget.setOnClickListener(v ->
                    startActivity(new Intent(this, BudgetActivity.class)));
            return;
        }

        double monthlySpent = expenseDao.getMonthlySpent(currentUserId, currentMonth);
        double remainingBudget = monthlyBudget - monthlySpent;

        tvRemainingBudget.setText(String.format("Remaining Budget: ₹%.2f", remainingBudget));
        tvRemainingBudget.setTextColor(remainingBudget < 0 ? Color.RED : Color.parseColor("#00675B"));

        if (remainingBudget < 0) {
            double extraSpent = Math.abs(remainingBudget);
            sendWarningEmail(monthlyBudget, monthlySpent, extraSpent);
        }
    }

    private void sendWarningEmail(double monthlyBudget, double monthlySpent, double extraSpent) {
        String email = sharedPreferences.getString("email", null);
        if (email == null || email.isEmpty()) {
            Toast.makeText(this, "No email found for this user.", Toast.LENGTH_SHORT).show();
            return;
        }

        String subject = "⚠️ Budget Alert: You’ve exceeded your limit!";
        String message = "Hello,\n\n" +
                "Your spending for this month has exceeded your set budget.\n" +
                "Monthly Budget: ₹" + String.format("%.2f", monthlyBudget) + "\n" +
                "Total Spent: ₹" + String.format("%.2f", monthlySpent) + "\n" +
                "Extra Spent: ₹" + String.format("%.2f", extraSpent) + "\n\n" +
                "Please review your expenses and plan accordingly.\n\n" +
                "— Expense Tracker App";

        new JavaMailAPI(this, email, subject, message).execute();
    }

    private void loadRecentExpenses() {
        List<Expense> expenses = ExpenseDatabase.getInstance(this).expenseDao().getRecentExpenses(currentUserId);
        RecyclerView recyclerRecent = findViewById(R.id.recyclerRecentExpenses);
        recyclerRecent.setLayoutManager(new LinearLayoutManager(this));
        recyclerRecent.setAdapter(new ExpenseAdapter(expenses));
    }

    private void loadCharts() {
        ExpenseDao dao = ExpenseDatabase.getInstance(this).expenseDao();

        List<CategoryTotal> categoryTotals = dao.getCategoryWiseSpending(currentUserId);
        List<PieEntry> pieEntries = new ArrayList<>();
        for (CategoryTotal ct : categoryTotals) {
            pieEntries.add(new PieEntry((float) ct.total, ct.category));
        }
        PieDataSet pieDataSet = new PieDataSet(pieEntries, "Category Spending");
        pieDataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        pieDataSet.setValueTextSize(12f);
        pieChart.setData(new PieData(pieDataSet));
        pieChart.getDescription().setEnabled(false);
        pieChart.animateY(1000);
        pieChart.invalidate();

        List<MonthTotal> monthTotals = dao.getMonthlySpending(currentUserId);
        List<Entry> lineEntries = new ArrayList<>();
        List<String> months = new ArrayList<>();
        int index = 0;
        for (MonthTotal mt : monthTotals) {
            lineEntries.add(new Entry(index, (float) mt.total));
            months.add(mt.month);
            index++;
        }

        LineDataSet lineDataSet = new LineDataSet(lineEntries, "Monthly Spending");
        lineDataSet.setColor(Color.BLUE);
        lineDataSet.setCircleColor(Color.RED);
        lineDataSet.setValueTextSize(10f);

        lineChart.setData(new LineData(lineDataSet));
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(months));

        lineChart.getDescription().setEnabled(false);
        lineChart.animateX(1000);
        lineChart.invalidate();
    }

    private void downloadReports() {
        ExpenseDao dao = ExpenseDatabase.getInstance(this).expenseDao();
        List<CategoryTotal> categoryData = dao.getCategoryWiseSpending(currentUserId);
        List<MonthTotal> monthData = dao.getMonthlySpending(currentUserId);

        File catFile = CsvExporter.exportCategoryReport(this, categoryData);
        File monthFile = CsvExporter.exportMonthlyReport(this, monthData);
        File pdfFile = PdfExporter.exportReport(this, categoryData, monthData);

        Toast.makeText(this, "Reports saved:\n"
                + catFile.getAbsolutePath() + "\n"
                + monthFile.getAbsolutePath() + "\n"
                + pdfFile.getAbsolutePath(), Toast.LENGTH_LONG).show();
    }
}
