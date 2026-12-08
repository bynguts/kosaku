package com.example.kosku;

import com.example.kosku.model.Kos;
import com.example.kosku.model.User;
import com.example.kosku.util.KosMatcher;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class KosMatcherTest {

    private static Kos kos(long id, String area, String type, long price, String... facilities) {
        return new Kos(id, "Kos " + id, area, "Example Street " + id, type, price,
                Arrays.asList(facilities), 500, "", "", "", 0, 0, 4.5, 3, 0);
    }

    private static User user(String area, String type, long budget, String... facilities) {
        return new User(1, "Budi Santoso", "budi@mail.com", "081234567890",
                area, type, Arrays.asList(facilities), budget);
    }

    @Test
    public void campurKosAcceptsEveryone() {
        assertTrue(KosMatcher.isTypeCompatible(Kos.TYPE_MIXED, Kos.TYPE_MALE));
        assertTrue(KosMatcher.isTypeCompatible(Kos.TYPE_MALE, Kos.TYPE_MALE));
        assertFalse(KosMatcher.isTypeCompatible(Kos.TYPE_FEMALE, Kos.TYPE_MALE));
    }

    @Test
    public void recommendFiltersByAreaTypeAndBudget() {
        User budi = user("Kemanggisan", Kos.TYPE_MALE, 2_000_000);
        List<Kos> all = Arrays.asList(
                kos(1, "Kemanggisan", Kos.TYPE_MALE, 1_500_000),   // match
                kos(2, "Kemanggisan", Kos.TYPE_FEMALE, 1_500_000),   // different type
                kos(3, "Alam Sutera", Kos.TYPE_MALE, 1_500_000),   // different area
                kos(4, "Kemanggisan", Kos.TYPE_MALE, 2_500_000),   // over budget
                kos(5, "Kemanggisan", Kos.TYPE_MIXED, 2_000_000)); // match (mixed, exactly on budget)

        List<Kos> result = KosMatcher.recommend(all, budi);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(5, result.get(1).getId());
    }

    @Test
    public void recommendSortsByMatchedFacilitiesThenPrice() {
        User budi = user("Kemanggisan", Kos.TYPE_MALE, 3_000_000, "AC", "WiFi");
        Kos cheapNoFacility = kos(1, "Kemanggisan", Kos.TYPE_MALE, 900_000);
        Kos withAc = kos(2, "Kemanggisan", Kos.TYPE_MALE, 1_800_000, "AC");
        Kos withBoth = kos(3, "Kemanggisan", Kos.TYPE_MALE, 2_500_000, "AC", "WiFi");

        List<Kos> result = KosMatcher.recommend(Arrays.asList(cheapNoFacility, withAc, withBoth), budi);
        assertEquals(3, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        assertEquals(1, result.get(2).getId());
        assertEquals(2, KosMatcher.countMatchedFacilities(withBoth, budi.getFacilities()));
    }

    @Test
    public void filterBySearchQueryAndType() {
        List<Kos> all = Arrays.asList(
                kos(1, "Kemanggisan", Kos.TYPE_MALE, 1_000_000),
                kos(2, "Bekasi", Kos.TYPE_FEMALE, 1_000_000));

        assertEquals(1, KosMatcher.filter(all, "bekasi", null).size());
        assertEquals(1, KosMatcher.filter(all, "", Kos.TYPE_MALE).size());
        assertEquals(2, KosMatcher.filter(all, "  ", null).size());
        assertTrue(KosMatcher.filter(all, "bekasi", Kos.TYPE_MALE).isEmpty());
        assertTrue(KosMatcher.filter(Collections.<Kos>emptyList(), "", null).isEmpty());
    }

    @Test
    public void userInitialsAndFirstName() {
        User budi = user("Kemanggisan", Kos.TYPE_MALE, 2_000_000);
        assertEquals("BS", budi.getInitials());
        assertEquals("Budi", budi.getFirstName());
    }
}
