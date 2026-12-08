package com.example.kosku;

import com.example.kosku.model.Kos;
import com.example.kosku.model.User;
import com.example.kosku.util.KosMatcher;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class KosMatcherTest {

    static Kos kos(long id, String city, String type, long price, String... facilities) {
        Kos kos = new Kos();
        kos.setId(id);
        kos.setName("Kos " + id);
        kos.setArea("Area " + id);
        kos.setCity(city);
        kos.setAddress("Example Street " + id);
        kos.setType(type);
        kos.setPrice(price);
        kos.setFacilities(Arrays.asList(facilities));
        kos.setRating(4.5);
        kos.setRoomsAvailable(3);
        return kos;
    }

    private static User user(String city, String type, long budget, String... facilities) {
        return new User(1, "Budi Santoso", "budi@mail.com", "081234567890",
                city, type, Arrays.asList(facilities), budget);
    }

    @Test
    public void campurKosAcceptsEveryone() {
        assertTrue(KosMatcher.isTypeCompatible(Kos.TYPE_MIXED, Kos.TYPE_MALE));
        assertTrue(KosMatcher.isTypeCompatible(Kos.TYPE_MALE, Kos.TYPE_MALE));
        assertFalse(KosMatcher.isTypeCompatible(Kos.TYPE_FEMALE, Kos.TYPE_MALE));
    }

    @Test
    public void recommendFiltersByCityTypeAndBudget() {
        User budi = user("Jakarta Barat", Kos.TYPE_MALE, 2_000_000);
        List<Kos> all = Arrays.asList(
                kos(1, "Jakarta Barat", Kos.TYPE_MALE, 1_500_000),   // match
                kos(2, "Jakarta Barat", Kos.TYPE_FEMALE, 1_500_000),   // different type
                kos(3, "Tangerang", Kos.TYPE_MALE, 1_500_000),   // different city
                kos(4, "Jakarta Barat", Kos.TYPE_MALE, 2_500_000),   // over budget
                kos(5, "Jakarta Barat", Kos.TYPE_MIXED, 2_000_000)); // match (mixed, exactly on budget)

        List<Kos> result = KosMatcher.recommend(all, budi);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(5, result.get(1).getId());
    }

    @Test
    public void recommendSortsByMatchedFacilitiesThenPrice() {
        User budi = user("Jakarta Barat", Kos.TYPE_MALE, 3_000_000, "AC", "WiFi");
        Kos cheapNoFacility = kos(1, "Jakarta Barat", Kos.TYPE_MALE, 900_000);
        Kos withAc = kos(2, "Jakarta Barat", Kos.TYPE_MALE, 1_800_000, "AC");
        Kos withBoth = kos(3, "Jakarta Barat", Kos.TYPE_MALE, 2_500_000, "AC", "WiFi");

        List<Kos> result = KosMatcher.recommend(Arrays.asList(cheapNoFacility, withAc, withBoth), budi);
        assertEquals(3, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        assertEquals(1, result.get(2).getId());
        assertEquals(2, KosMatcher.countMatchedFacilities(withBoth, budi.getFacilities()));
    }

    @Test
    public void userInitialsAndFirstName() {
        User budi = user("Jakarta Barat", Kos.TYPE_MALE, 2_000_000);
        assertEquals("BS", budi.getInitials());
        assertEquals("Budi", budi.getFirstName());
    }
}
