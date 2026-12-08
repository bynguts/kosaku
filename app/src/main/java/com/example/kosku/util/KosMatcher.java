package com.example.kosku.util;

import com.example.kosku.model.Kos;
import com.example.kosku.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Logika rekomendasi: mencocokkan kos dengan preferensi user
 * (area kampus, tipe kos, budget, dan fasilitas).
 */
public final class KosMatcher {

    private KosMatcher() { }

    /** Kos "Campur" menerima siapa saja; selain itu tipe harus sama. */
    public static boolean isTypeCompatible(String kosType, String wantedType) {
        return Kos.TYPE_CAMPUR.equals(kosType) || kosType.equals(wantedType);
    }

    public static boolean isWithinBudget(Kos kos, User user) {
        return kos.getPrice() <= user.getMaxBudget();
    }

    /** Kos direkomendasikan kalau area, tipe, dan budget sesuai. */
    public static boolean isRecommended(Kos kos, User user) {
        return kos.getArea().equals(user.getArea())
                && isTypeCompatible(kos.getType(), user.getKosType())
                && isWithinBudget(kos, user);
    }

    /** Berapa fasilitas yang diinginkan user yang dimiliki kos ini. */
    public static int countMatchedFacilities(Kos kos, List<String> wanted) {
        int count = 0;
        for (String facility : wanted) {
            if (kos.getFacilities().contains(facility)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Ambil kos yang cocok, diurutkan: fasilitas paling banyak cocok dulu,
     * kalau sama, yang lebih murah dulu.
     */
    public static List<Kos> recommend(List<Kos> all, User user) {
        List<Kos> result = new ArrayList<>();
        for (Kos kos : all) {
            if (isRecommended(kos, user)) {
                result.add(kos);
            }
        }
        final List<String> wanted = user.getFacilities();
        Collections.sort(result, (a, b) -> {
            int byFacility = Integer.compare(
                    countMatchedFacilities(b, wanted), countMatchedFacilities(a, wanted));
            if (byFacility != 0) {
                return byFacility;
            }
            return Long.compare(a.getPrice(), b.getPrice());
        });
        return result;
    }

    /** Filter berdasarkan kata kunci (nama/alamat/area) dan tipe. type null = semua tipe. */
    public static List<Kos> filter(List<Kos> source, String query, String type) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Kos> result = new ArrayList<>();
        for (Kos kos : source) {
            if (type != null && !kos.getType().equals(type)) {
                continue;
            }
            if (!q.isEmpty()
                    && !kos.getName().toLowerCase(Locale.ROOT).contains(q)
                    && !kos.getAddress().toLowerCase(Locale.ROOT).contains(q)
                    && !kos.getArea().toLowerCase(Locale.ROOT).contains(q)) {
                continue;
            }
            result.add(kos);
        }
        return result;
    }
}
