package com.example.kosku.util;

import com.example.kosku.model.Kos;
import com.example.kosku.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Recommendation logic: matches each kos against the user's preferences
 * (city, kos type, budget, and facilities).
 */
public final class KosMatcher {

    private KosMatcher() { }

    /** A "Mixed" kos accepts anyone; otherwise the type must be the same. */
    public static boolean isTypeCompatible(String kosType, String wantedType) {
        return Kos.TYPE_MIXED.equals(kosType) || kosType.equals(wantedType);
    }

    public static boolean isWithinBudget(Kos kos, User user) {
        return kos.getPrice() <= user.getMaxBudget();
    }

    /** A kos is recommended when the city, type, and budget all match. */
    public static boolean isRecommended(Kos kos, User user) {
        return kos.getCity().equals(user.getCity())
                && isTypeCompatible(kos.getType(), user.getKosType())
                && isWithinBudget(kos, user);
    }

    /** How many of the user's wanted facilities this kos has. */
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
     * Returns matching kos, sorted by most matching facilities first,
     * then by the cheaper price.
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
}
