package com.example.expensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "expense_tracker.db";
    private static final int DB_VERSION = 1;
    private static final String TAG = "DBHelper";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // User table
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE, password TEXT, email TEXT)");

        // Categories table
        db.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE)");

        // Expenses table
        db.execSQL("CREATE TABLE expenses (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, category_id INTEGER, amount REAL, date TEXT, note TEXT, receipt_path TEXT)");

        // Budgets table
        db.execSQL("CREATE TABLE budgets (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, month TEXT, amount REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS categories");
        db.execSQL("DROP TABLE IF EXISTS expenses");
        db.execSQL("DROP TABLE IF EXISTS budgets");
        onCreate(db);
    }

    // ==========================
    // --- USER MANAGEMENT ---
    // ==========================

    public boolean insertUser(String username, String password, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username.trim());
        values.put("password", password.trim());
        values.put("email", email.trim());

        long result = db.insert("users", null, values);
        db.close();
        return result != -1;
    }

    // Case-insensitive login
    public boolean checkUserCaseInsensitive(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE LOWER(username)=? AND password=?",
                new String[]{username.toLowerCase().trim(), password.trim()}
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public int getUserIdByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        int userId = -1;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT id FROM users WHERE username=?", new String[]{username.trim()});
            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex("id");
                if (idIndex != -1) userId = cursor.getInt(idIndex);
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return userId;
    }

    public String getUserEmailById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String email = null;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT email FROM users WHERE id=?", new String[]{String.valueOf(userId)});
            if (cursor != null && cursor.moveToFirst()) {
                int emailIndex = cursor.getColumnIndex("email");
                if (emailIndex != -1) email = cursor.getString(emailIndex);
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return email;
    }

    // ==========================
    // --- PROFILE METHODS ---
    // ==========================

    public Cursor getUserDetailsById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT id, username, email FROM users WHERE id=?",
                new String[]{String.valueOf(userId)}
        );
    }

    // ==========================
    // --- BUDGET METHODS ---
    // ==========================

    public boolean setMonthlyBudget(int userId, String month, double amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("month", month);
        values.put("amount", amount);

        int rowsAffected = db.update("budgets", values, "user_id=? AND month=?", new String[]{String.valueOf(userId), month});
        if (rowsAffected == 0) {
            long result = db.insertWithOnConflict("budgets", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            db.close();
            return result != -1;
        }
        db.close();
        return true;
    }

    public double getBudgetForUserAndMonth(int userId, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        double budget = 0.0;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT amount FROM budgets WHERE user_id=? AND month=?", new String[]{String.valueOf(userId), month});
            if (cursor != null && cursor.moveToFirst()) {
                int amountIndex = cursor.getColumnIndex("amount");
                if (amountIndex != -1) budget = cursor.getDouble(amountIndex);
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return budget;
    }

    // ==========================
    // --- EXPENSE METHODS ---
    // ==========================

    // Add more expense-related methods here as needed
}
