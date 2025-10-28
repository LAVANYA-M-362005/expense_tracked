package com.example.expensetracker;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class JavaMailAPI extends AsyncTask<Void, Void, Boolean> {

    private static final String TAG = "JavaMailAPI";

    private Context context;
    private String email, subject, message;

    // 💡 Change these to your app’s sending account (App password required)
    private static final String SENDER_EMAIL = "lavanyamatada36@gmail.com";
    private static final String SENDER_PASSWORD = "azxrclsqvslsnzeb";

    public JavaMailAPI(Context context, String email, String subject, String message) {
        this.context = context;
        this.email = email;
        this.subject = subject;
        this.message = message;
    }

    @Override
    protected Boolean doInBackground(Void... voids) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            MimeMessage mimeMessage = new MimeMessage(session);
            mimeMessage.setFrom(new InternetAddress(SENDER_EMAIL, "Expense Tracker App"));
            mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
            mimeMessage.setSubject(subject, "UTF-8");

            // 🌟 Styled HTML email
            String htmlMessage = "<html>" +
                    "<body style='font-family: Arial, sans-serif; background-color: #f9f9f9; padding: 20px;'>" +
                    "<div style='max-width:600px; margin:auto; background:#ffffff; border-radius:10px; box-shadow:0 2px 6px rgba(0,0,0,0.1); padding:20px;'>" +
                    "<h2 style='color:#2196F3; text-align:center;'>🚨 Budget Alert</h2>" +
                    "<p style='font-size:16px; color:#333;'>Hello,</p>" +
                    "<p style='font-size:15px; color:#444;'>You’ve exceeded your monthly spending limit. Please review your details below:</p>" +
                    "<table style='width:100%; border-collapse:collapse; margin-top:15px;'>" +
                    "<tr style='background:#2196F3; color:white;'><th style='padding:8px;'>Category</th><th style='padding:8px;'>Amount (₹)</th></tr>" +
                    "<tr style='background:#f2f2f2;'><td style='padding:8px;'>Monthly Budget</td><td style='padding:8px; text-align:right;'>" + extractValue("Monthly Budget", message) + "</td></tr>" +
                    "<tr><td style='padding:8px;'>Total Spent</td><td style='padding:8px; text-align:right;'>" + extractValue("Total Spent", message) + "</td></tr>" +
                    "<tr style='background:#ffe5e5; color:#d32f2f;'><td style='padding:8px;'>Extra Spent</td><td style='padding:8px; text-align:right;'>" + extractValue("Extra Spent", message) + "</td></tr>" +
                    "</table>" +
                    "<p style='font-size:14px; color:#666; margin-top:20px;'>💡 Tip: You can adjust your spending or update your budget in the app.</p>" +
                    "<hr style='border:none; border-top:1px solid #ddd; margin:20px 0;'/>" +
                    "<p style='font-size:13px; color:#999; text-align:center;'>This is an automated message from <strong>Expense Tracker App</strong>.<br>" +
                    "Do not reply to this email.</p>" +
                    "</div></body></html>";

            mimeMessage.setContent(htmlMessage, "text/html; charset=utf-8");

            Transport.send(mimeMessage);
            Log.d(TAG, "✅ Email sent successfully to " + email);
            return true;

        } catch (Exception e) {
            Log.e(TAG, "❌ Email sending failed", e);
            return false;
        }
    }

    // 🔍 Helper to extract numeric values for table
    private String extractValue(String label, String text) {
        try {
            int start = text.indexOf(label + ": ₹") + (label.length() + 3);
            int end = text.indexOf("\n", start);
            if (end == -1) end = text.length();
            return text.substring(start, end).trim();
        } catch (Exception e) {
            return "-";
        }
    }

    @Override
    protected void onPostExecute(Boolean success) {
        super.onPostExecute(success);
        Toast.makeText(context,
                success ? "📧 Email sent successfully!" :
                        "⚠️ Failed to send email. Check credentials or internet connection.",
                Toast.LENGTH_LONG).show();
    }
}
