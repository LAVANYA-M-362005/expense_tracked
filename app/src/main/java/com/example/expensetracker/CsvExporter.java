package com.example.expensetracker;

import android.content.Context;
import android.os.Environment;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvExporter {

    public static File exportCategoryReport(Context context, List<CategoryTotal> data) {
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(downloadsDir, "CategoryReport.csv");

        try (FileWriter writer = new FileWriter(file)) {
            writer.append("Category,Total\n");
            for (CategoryTotal ct : data) {
                writer.append(ct.category).append(",").append(String.valueOf(ct.total)).append("\n");
            }
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return file;
    }

    public static File exportMonthlyReport(Context context, List<MonthTotal> data) {
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(downloadsDir, "MonthlyReport.csv");

        try (FileWriter writer = new FileWriter(file)) {
            writer.append("Month,Total\n");
            for (MonthTotal mt : data) {
                writer.append(mt.month).append(",").append(String.valueOf(mt.total)).append("\n");
            }
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return file;
    }
}
