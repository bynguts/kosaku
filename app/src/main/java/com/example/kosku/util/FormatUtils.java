package com.example.kosku.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Formats money, distances, ratings and dates for display. */
public final class FormatUtils {

    public static final String DB_DATE_PATTERN = "yyyy-MM-dd";
    public static final String DB_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private FormatUtils() { }

    /** 1500000 -> "Rp1,500,000" */
    public static String rupiah(long amount) {
        String number = String.format(Locale.US, "%,d", Math.abs(amount));
        return (amount < 0 ? "-Rp" : "Rp") + number;
    }

    /** 200000 -> "Rp200k", 1500000 -> "Rp1.5M" (for small badges) */
    public static String rupiahShort(long amount) {
        if (amount >= 1_000_000) {
            String millions = String.format(Locale.US, "%.1f", amount / 1_000_000.0);
            return "Rp" + (millions.endsWith(".0") ? millions.substring(0, millions.length() - 2) : millions) + "M";
        }
        if (amount >= 1_000) {
            return "Rp" + (amount / 1_000) + "k";
        }
        return "Rp" + amount;
    }

    /** 450 -> "450 m", 1200 -> "1.2 km" */
    public static String distance(int meters) {
        if (meters < 1000) {
            return meters + " m";
        }
        return String.format(Locale.US, "%.1f km", meters / 1000.0);
    }

    /** 4.75 -> "4.8" */
    public static String rating(double rating) {
        return String.format(Locale.US, "%.1f", rating);
    }

    /** Date -> "2027-01-15" (the format stored in the database) */
    public static String toDbDate(Date date) {
        return new SimpleDateFormat(DB_DATE_PATTERN, Locale.US).format(date);
    }

    /** "2027-01-15" -> "15 Jan 2027" */
    public static String displayDate(String dbDate) {
        if (dbDate == null) {
            return "";
        }
        try {
            Date date = new SimpleDateFormat(DB_DATE_PATTERN, Locale.US).parse(dbDate);
            return new SimpleDateFormat("d MMM yyyy", Locale.US).format(date);
        } catch (ParseException e) {
            return dbDate;
        }
    }

    /** "2027-01-15" -> "15 Jan" */
    public static String dayMonth(String dbDate) {
        return reformat(dbDate, "d MMM");
    }

    /** "2027-01-15" -> "2027" */
    public static String year(String dbDate) {
        return reformat(dbDate, "yyyy");
    }

    /**
     * "2026-12-09 14:05:00" -> "14:05" for today, "Yesterday" for yesterday,
     * otherwise "8 Dec". Used for chat times.
     */
    public static String chatTime(String dbDateTime, Date now) {
        if (dbDateTime == null) {
            return "";
        }
        try {
            Date date = new SimpleDateFormat(DB_DATE_TIME_PATTERN, Locale.US).parse(dbDateTime);
            String day = toDbDate(date);
            if (day.equals(toDbDate(now))) {
                return new SimpleDateFormat("HH:mm", Locale.US).format(date);
            }
            if (day.equals(toDbDate(new Date(now.getTime() - 24L * 60 * 60 * 1000)))) {
                return "Yesterday";
            }
            return new SimpleDateFormat("d MMM", Locale.US).format(date);
        } catch (ParseException e) {
            return dbDateTime;
        }
    }

    /** "2026-12-09 14:05:00" -> "9 Dec 2026, 14:05" */
    public static String displayDateTime(String dbDateTime) {
        if (dbDateTime == null) {
            return "";
        }
        try {
            Date date = new SimpleDateFormat(DB_DATE_TIME_PATTERN, Locale.US).parse(dbDateTime);
            return new SimpleDateFormat("d MMM yyyy, HH:mm", Locale.US).format(date);
        } catch (ParseException e) {
            return dbDateTime;
        }
    }

    /** "2026-12-09" -> "Wed, 9 Dec" */
    public static String weekdayDate(String dbDate) {
        return reformat(dbDate, "EEE, d MMM");
    }

    private static String reformat(String dbDate, String pattern) {
        if (dbDate == null) {
            return "";
        }
        try {
            Date date = new SimpleDateFormat(DB_DATE_PATTERN, Locale.US).parse(dbDate);
            return new SimpleDateFormat(pattern, Locale.US).format(date);
        } catch (ParseException e) {
            return dbDate;
        }
    }
}
