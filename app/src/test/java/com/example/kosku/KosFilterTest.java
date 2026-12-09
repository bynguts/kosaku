package com.example.kosku;

import com.example.kosku.model.Kos;
import com.example.kosku.model.KosFeatures;
import com.example.kosku.util.KosFilter;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class KosFilterTest {

    private static List<Kos> sample() {
        Kos a = KosMatcherTest.kos(1, "Jakarta Barat", Kos.TYPE_MALE, 1_200_000);
        a.setRoomFacilities(Arrays.asList(KosFeatures.AC, KosFeatures.PRIVATE_BATH));
        a.setParking(Arrays.asList(KosFeatures.MOTORBIKE));
        a.setVerified(true);
        a.setRating(4.6);
        a.setPlaceNames("Binus Kemanggisan|Stasiun Palmerah");

        Kos b = KosMatcherTest.kos(2, "Bandung", Kos.TYPE_FEMALE, 2_500_000);
        b.setRoomFacilities(Arrays.asList(KosFeatures.AC));
        b.setRules(Arrays.asList(KosFeatures.PETS));
        b.setPromoDiscount(200_000);
        b.setWeeklyPrice(700_000);
        b.setRating(4.9);

        Kos c = KosMatcherTest.kos(3, "Jakarta Barat", Kos.TYPE_MIXED, 5_500_000);
        c.setRoomsAvailable(0);
        c.setRating(4.2);
        return Arrays.asList(a, b, c);
    }

    @Test
    public void emptyFilterKeepsEverything() {
        assertEquals(3, new KosFilter().apply(sample()).size());
    }

    @Test
    public void cityTypeAndPrice() {
        KosFilter f = new KosFilter();
        f.city = "Jakarta Barat";
        assertEquals(2, f.apply(sample()).size());
        f.type = Kos.TYPE_MALE;
        assertEquals(1, f.apply(sample()).size());

        KosFilter price = new KosFilter();
        price.maxPrice = 2_000_000;
        assertEquals(1, price.apply(sample()).size());
        // The top of the slider means "and above": the Rp5.5M kos still shows
        KosFilter top = new KosFilter();
        top.minPrice = 3_000_000;
        assertEquals(3, top.apply(sample()).get(0).getId());
    }

    @Test
    public void featuresMustAllBePresent() {
        KosFilter f = new KosFilter();
        f.features.add(KosFeatures.AC);
        assertEquals(2, f.apply(sample()).size());
        f.features.add(KosFeatures.MOTORBIKE);
        assertEquals(1, f.apply(sample()).size());
        assertEquals(2, f.countSheetFilters());
    }

    @Test
    public void togglesAndQuery() {
        KosFilter f = new KosFilter();
        f.availableOnly = true;
        assertEquals(2, f.apply(sample()).size());
        f.promoOnly = true;
        assertEquals(2, f.apply(sample()).get(0).getId());

        KosFilter landmark = new KosFilter();
        landmark.query = "binus";
        assertEquals(1, landmark.apply(sample()).get(0).getId());
        landmark.query = "palmerah jakarta";
        assertEquals(1, landmark.apply(sample()).size());
        landmark.query = "surabaya";
        assertTrue(landmark.apply(sample()).isEmpty());
    }

    @Test
    public void sortOrders() {
        KosFilter f = new KosFilter();
        f.sort = KosFilter.SORT_PRICE_LOW;
        assertEquals(1, f.apply(sample()).get(0).getId());
        f.sort = KosFilter.SORT_PRICE_HIGH;
        assertEquals(3, f.apply(sample()).get(0).getId());
        f.sort = KosFilter.SORT_RATING;
        assertEquals(2, f.apply(sample()).get(0).getId());
        // Recommended: full kos last, verified before unverified
        f.sort = KosFilter.SORT_RECOMMENDED;
        List<Kos> result = f.apply(sample());
        assertEquals(1, result.get(0).getId());
        assertEquals(3, result.get(2).getId());
    }

    @Test
    public void resetSheetKeepsCityAndSort() {
        KosFilter f = new KosFilter();
        f.city = "Bandung";
        f.sort = KosFilter.SORT_RATING;
        f.verifiedOnly = true;
        f.features.add(KosFeatures.AC);
        KosFilter copy = f.copy();
        f.resetSheet();
        assertEquals(0, f.countSheetFilters());
        assertEquals("Bandung", f.city);
        assertEquals(KosFilter.SORT_RATING, f.sort);
        // The copy is independent
        assertTrue(copy.verifiedOnly);
        assertFalse(copy.features.isEmpty());
    }

    @Test
    public void matchesListAlsoShowsMixedKos() {
        KosFilter f = new KosFilter();
        f.city = "Jakarta Barat";
        f.type = Kos.TYPE_FEMALE;
        assertEquals(0, f.apply(sample()).size());
        // A Mixed kos accepts everyone, so a user's matches include it
        f.orMixed = true;
        assertEquals(1, f.apply(sample()).size());
        assertEquals(3, f.apply(sample()).get(0).getId());
    }
}
