package com.example.expensetracker;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class PdfExporter {

    public static File exportReport(Context context, List<CategoryTotal> categories, List<MonthTotal> months) {
        PdfDocument pdf = new PdfDocument();
        Paint paint = new Paint();
        Paint titlePaint = new Paint();
        titlePaint.setTextSize(20f);
        titlePaint.setFakeBoldText(true);

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdf.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        int y = 50;
        canvas.drawText("Expense Tracker Report", 200, y, titlePaint);
        y += 40;

        paint.setTextSize(14f);
        canvas.drawText("Category-wise Spending", 50, y, titlePaint);
        y += 30;

        for (CategoryTotal ct : categories) {
            canvas.drawText(ct.category + " : ₹" + ct.total, 70, y, paint);
            y += 20;
        }

        y += 30;
        canvas.drawText("Monthly Spending", 50, y, titlePaint);
        y += 30;
        for (MonthTotal mt : months) {
            canvas.drawText(mt.month + " : ₹" + mt.total, 70, y, paint);
            y += 20;
        }

        pdf.finishPage(page);

        // Save to Downloads folder
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!downloadsDir.exists()) downloadsDir.mkdirs();
        File file = new File(downloadsDir, "ExpenseReport.pdf");

        try (FileOutputStream fos = new FileOutputStream(file)) {
            pdf.writeTo(fos);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Failed to export PDF report.", Toast.LENGTH_LONG).show();
        }

        pdf.close();
        return file;
    }
}
