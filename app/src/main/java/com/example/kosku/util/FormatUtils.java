package com.example.kosku.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Format angka dan tanggal ke gaya Indonesia. */
public final class FormatUtils {

    public static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    public static final String DB_DATE_PATTERN = "yyyy-MM-dd";

    private FormatUtils() { }

    /** 1500000 -> "Rp1.500.000" */
    public static String rupiah(long amount) {
        String number = String.format(Locale.US, "%,d", Math.abs(amount)).replace(',', '.');
        return (amount < 0 ? "-Rp" : "Rp") + number;
    }

    /** 450 -> "450 m", 1200 -> "1,2 km" */
    public static String distance(int meters) {
        if (meters < 1000) {
            return meters + " m";
        }
        return String.format(Locale.US, "%.1f km", meters / 1000.0).replace('.', ',');
    }

    /** 4.75 -> "4,8" */
    public static String rating(double rating) {
        return String.format(Locale.US, "%.1f", rating).replace('.', ',');
    }

    /** Date -> "2027-01-15" (format penyimpanan di database) */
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
            return new SimpleDateFormat("d MMM yyyy", INDONESIA).format(date);
        } catch (ParseException e) {
            return dbDate;
        }
    }
}
