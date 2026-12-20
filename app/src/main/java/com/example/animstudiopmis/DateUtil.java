package com.example.animstudiopmis;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtil {

    // Stored format: 2026-12-19
    private static SimpleDateFormat iso() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    }

    public static String todayPlus(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        return iso().format(c.getTime());
    }

    // Shown format: Fri, 19 Dec 2026
    public static String pretty(String isoDate) {
        try {
            Date d = iso().parse(isoDate);
            return new SimpleDateFormat("EEE, d MMM yyyy", Locale.ENGLISH).format(d);
        } catch (Exception e) {
            return isoDate == null ? "Not set" : isoDate;
        }
    }

    // Days from today until the date (negative = already passed)
    public static int daysUntil(String isoDate) {
        try {
            Date d = iso().parse(isoDate);
            Calendar due = Calendar.getInstance();
            due.setTime(d);
            clearTime(due);
            Calendar now = Calendar.getInstance();
            clearTime(now);
            long diff = due.getTimeInMillis() - now.getTimeInMillis();
            return (int) Math.round(diff / 86400000.0);
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }

    public static String relative(int days) {
        if (days < -1) return "overdue by " + (-days) + " days";
        if (days == -1) return "overdue by 1 day";
        if (days == 0) return "due today";
        if (days == 1) return "due tomorrow";
        return "due in " + days + " days";
    }

    private static void clearTime(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }
}