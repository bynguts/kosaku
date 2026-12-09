package com.example.kosku.util;

import com.example.kosku.model.Kos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Everything the Search screen can filter and sort on. Kept apart from the screen so the
 * rules can be unit tested, and Serializable so Home can send a ready-made filter in an Intent.
 */
public class KosFilter implements Serializable {

    public static final int SORT_RECOMMENDED = 0;
    public static final int SORT_PRICE_LOW = 1;
    public static final int SORT_PRICE_HIGH = 2;
    public static final int SORT_RATING = 3;

    public static final long PRICE_MIN = 500_000;
    public static final long PRICE_MAX = 5_000_000;

    public String query = "";
    /** null = every city */
    public String city;
    /** null = every type */
    public String type;
    /** With a type set: also show Mixed kos, which accept everyone (used for a user's matches). */
    public boolean orMixed;
    public long minPrice = PRICE_MIN;
    public long maxPrice = PRICE_MAX;
    /** Room facilities, shared facilities, parking and rules the kos must all have. */
    public Set<String> features = new LinkedHashSet<>();
    public boolean availableOnly;
    public boolean promoOnly;
    public boolean verifiedOnly;
    public boolean weeklyOnly;
    public int sort = SORT_RECOMMENDED;

    public KosFilter copy() {
        KosFilter f = new KosFilter();
        f.query = query;
        f.city = city;
        f.type = type;
        f.orMixed = orMixed;
        f.minPrice = minPrice;
        f.maxPrice = maxPrice;
        f.features = new LinkedHashSet<>(features);
        f.availableOnly = availableOnly;
        f.promoOnly = promoOnly;
        f.verifiedOnly = verifiedOnly;
        f.weeklyOnly = weeklyOnly;
        f.sort = sort;
        return f;
    }

    /** How many options are set in the filter sheet (shown as a badge on the Filters button). */
    public int countSheetFilters() {
        int count = features.size();
        if (type != null) count++;
        if (minPrice > PRICE_MIN || maxPrice < PRICE_MAX) count++;
        if (availableOnly) count++;
        if (promoOnly) count++;
        if (verifiedOnly) count++;
        if (weeklyOnly) count++;
        return count;
    }

    /** Clears the filter sheet options; the search text, city and sort order stay. */
    public void resetSheet() {
        type = null;
        orMixed = false;
        minPrice = PRICE_MIN;
        maxPrice = PRICE_MAX;
        features.clear();
        availableOnly = false;
        promoOnly = false;
        verifiedOnly = false;
        weeklyOnly = false;
    }

    public boolean matches(Kos kos) {
        if (city != null && !city.equals(kos.getCity())) return false;
        if (type != null && !type.equals(kos.getType())
                && !(orMixed && Kos.TYPE_MIXED.equals(kos.getType()))) return false;
        if (kos.getPrice() < minPrice) return false;
        // The top of the slider means "and above"
        if (maxPrice < PRICE_MAX && kos.getPrice() > maxPrice) return false;
        if (availableOnly && kos.isFull()) return false;
        if (promoOnly && !kos.hasPromo()) return false;
        if (verifiedOnly && !kos.isVerified()) return false;
        if (weeklyOnly && kos.getWeeklyPrice() <= 0) return false;
        if (!kos.hasAll(new ArrayList<>(features))) return false;
        return matchesQuery(kos);
    }

    /** The text matches the name, address, district, city or a landmark nearby. */
    private boolean matchesQuery(Kos kos) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            return true;
        }
        String haystack = (kos.getName() + " " + kos.getAddress() + " " + kos.getArea() + " "
                + kos.getCity() + " " + kos.getPlaceNames()).toLowerCase(Locale.ROOT);
        for (String word : q.split("\\s+")) {
            if (!haystack.contains(word)) {
                return false;
            }
        }
        return true;
    }

    public List<Kos> apply(List<Kos> all) {
        List<Kos> result = new ArrayList<>();
        for (Kos kos : all) {
            if (matches(kos)) {
                result.add(kos);
            }
        }
        sort(result);
        return result;
    }

    private void sort(List<Kos> list) {
        switch (sort) {
            case SORT_PRICE_LOW:
                Collections.sort(list, (a, b) -> Long.compare(a.getPrice(), b.getPrice()));
                break;
            case SORT_PRICE_HIGH:
                Collections.sort(list, (a, b) -> Long.compare(b.getPrice(), a.getPrice()));
                break;
            case SORT_RATING:
                Collections.sort(list, (a, b) -> Double.compare(b.getRating(), a.getRating()));
                break;
            default:
                // Recommended: rooms available and verified kos first, then the best rated
                Collections.sort(list, (a, b) -> {
                    int byRooms = Boolean.compare(a.isFull(), b.isFull());
                    if (byRooms != 0) return byRooms;
                    int byVerified = Boolean.compare(b.isVerified(), a.isVerified());
                    if (byVerified != 0) return byVerified;
                    return Double.compare(b.getRating(), a.getRating());
                });
                break;
        }
    }
}
