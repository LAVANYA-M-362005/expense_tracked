package com.example.expensetracker;

import android.content.Context;
import android.os.Environment;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

public class PdfExporter {

    public static File exportReport(Context context, List<CategoryTotal> categories, List<MonthTotal> months) {
        File downloadsDir = context.getExternalFilesDir("Downloads");
        if (!downloadsDir.exists()) downloadsDir.mkdirs();

        File file = new File(downloadsDir, "ExpenseReport.pdf");

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            document.add(new Paragraph("Category Report:"));
            for (CategoryTotal ct : categories) {
                document.add(new Paragraph(ct.category + ": ₹" + ct.total));
            }

            document.add(new Paragraph("\nMonthly Report:"));
            for (MonthTotal mt : months) {
                document.add(new Paragraph(mt.month + ": ₹" + mt.total));
            }

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return file;
    }
}
