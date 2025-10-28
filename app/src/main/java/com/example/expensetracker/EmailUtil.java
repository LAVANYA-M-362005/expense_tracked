package com.example.expensetracker;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

public class EmailUtil {

    /**
     * Prepares an email intent for the user to send.
     */
    public static void sendBudgetWarningEmail(Context context, String recipientEmail, double monthlySpent, double monthlyBudget, double excessAmount) {

        String subject = "🚨 Budget Alert: You've Exceeded Your Monthly Limit! 🚨";
        String body = String.format(
                "Dear user,\n\n" +
                        "This is an automated warning from your Expense Tracker App.\n\n" +
                        "**Current Month Spending Status:**\n" +
                        "• Monthly Budget: ₹%.2f\n" +
                        "• Total Spent: ₹%.2f\n" +
                        "• Amount Over Budget: ₹%.2f\n\n" +
                        "Please review your recent expenses and consider reducing further spending this month.\n\n" +
                        "Thank you,\n" +
                        "Expense Tracker Team",
                monthlyBudget, monthlySpent, excessAmount
        );

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        // Use mailto URI for plain text email
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipientEmail});
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);

        // Check if an email app is available
        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(Intent.createChooser(intent, "Choose Email Client"));
        } else {
            Toast.makeText(context, "No email client installed.", Toast.LENGTH_SHORT).show();
        }
    }
}