package com.example.kosku.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Daftar fasilitas kos. Disimpan di database sebagai teks dipisah koma,
 * contoh: "AC,WiFi,KM Dalam".
 */
public final class Facilities {

    public static final String AC = "AC";
    public static final String WIFI = "WiFi";
    public static final String KM_DALAM = "KM Dalam";
    public static final String PARKIR = "Parkir Motor";
    public static final String DAPUR = "Dapur";
    public static final String LAUNDRY = "Laundry";

    public static final List<String> ALL = Collections.unmodifiableList(
            Arrays.asList(AC, WIFI, KM_DALAM, PARKIR, DAPUR, LAUNDRY));

    private Facilities() { }

    /** ["AC", "WiFi"] -> "AC,WiFi" */
    public static String join(List<String> facilities) {
        if (facilities == null || facilities.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String f : facilities) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(f);
        }
        return sb.toString();
    }

    /** "AC,WiFi" -> ["AC", "WiFi"] */
    public static List<String> split(String text) {
        List<String> result = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return result;
        }
        for (String part : text.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
