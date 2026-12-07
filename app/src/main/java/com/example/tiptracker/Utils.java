package com.example.tiptracker;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Helper methods used by several screens: money formatting,
 * date ranges (this week / this month) and screen padding.
 */
public class Utils {

    private static final SimpleDateFormat DB_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    /** 12.5 -> "$12.50" */
    public static String money(double amount) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(amount);
    }

    /** 6.5 -> "6.5", 6.0 -> "6" */
    public static String hours(double h) {
        if (h == Math.floor(h)) {
            return String.valueOf((long) h);
        }
        return String.format(Locale.US, "%.2f", h).replaceAll("0+$", "");
    }

    public static String toDbDate(Calendar c) {
        return DB_FORMAT.format(c.getTime());
    }

    public static String today() {
        return toDbDate(Calendar.getInstance());
    }

    public static Calendar parseDbDate(String date) {
        Calendar c = Calendar.getInstance();
        try {
            Date d = DB_FORMAT.parse(date);
            if (d != null) {
                c.setTime(d);
            }
        } catch (ParseException ignored) {
            // keep today's date if parsing fails
        }
        return c;
    }

    /** "2026-11-28" -> "Sat 11/28/26" */
    public static String displayDate(String dbDate) {
        return new SimpleDateFormat("EEE M/d/yy", Locale.US)
                .format(parseDbDate(dbDate).getTime());
    }

    /** "2026-11-28" -> "Saturday" */
    public static String dayName(String dbDate) {
        return new SimpleDateFormat("EEEE", Locale.US)
                .format(parseDbDate(dbDate).getTime());
    }

    /** Returns {start, end} of the current week, Monday to Sunday. */
    public static String[] thisWeek() {
        Calendar c = Calendar.getInstance();
        int dayOfWeek = c.get(Calendar.DAY_OF_WEEK);   // Sunday = 1 ... Saturday = 7
        int daysSinceMonday = (dayOfWeek + 5) % 7;     // Monday = 0 ... Sunday = 6
        c.add(Calendar.DAY_OF_YEAR, -daysSinceMonday);
        String start = toDbDate(c);
        c.add(Calendar.DAY_OF_YEAR, 6);
        String end = toDbDate(c);
        return new String[]{start, end};
    }

    /** Returns {start, end} of the current month. */
    public static String[] thisMonth() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        String start = toDbDate(c);
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        String end = toDbDate(c);
        return new String[]{start, end};
    }

    /** Keeps screen content from going under the status bar / nav bar. */
    public static void applySystemBarPadding(View root) {
        final int left = root.getPaddingLeft();
        final int top = root.getPaddingTop();
        final int right = root.getPaddingRight();
        final int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(left + bars.left, top + bars.top,
                    right + bars.right, bottom + bars.bottom);
            return insets;
        });
    }
}
