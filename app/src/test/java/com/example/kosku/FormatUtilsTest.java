package com.example.kosku;

import com.example.kosku.model.Facilities;
import com.example.kosku.util.FormatUtils;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FormatUtilsTest {

    @Test
    public void rupiahUsesThousandSeparator() {
        assertEquals("Rp1,500,000", FormatUtils.rupiah(1_500_000));
        assertEquals("Rp500", FormatUtils.rupiah(500));
        assertEquals("-Rp435,000", FormatUtils.rupiah(-435_000));
    }

    @Test
    public void distanceInMetersOrKilometers() {
        assertEquals("350 m", FormatUtils.distance(350));
        assertEquals("1.2 km", FormatUtils.distance(1200));
    }

    @Test
    public void dbDateIsShownReadable() {
        assertEquals("15 Jan 2027", FormatUtils.displayDate("2027-01-15"));
        assertEquals("3 Aug 2027", FormatUtils.displayDate("2027-08-03"));
    }

    @Test
    public void facilitiesJoinAndSplit() {
        assertEquals("AC,WiFi", Facilities.join(Arrays.asList("AC", "WiFi")));
        assertEquals(Arrays.asList("AC", "WiFi"), Facilities.split("AC, WiFi"));
        assertTrue(Facilities.split("").isEmpty());
        assertEquals("", Facilities.join(Collections.emptyList()));
    }

    @Test
    public void shortRupiahForBadges() {
        assertEquals("Rp200k", FormatUtils.rupiahShort(200_000));
        assertEquals("Rp1.5M", FormatUtils.rupiahShort(1_500_000));
        assertEquals("Rp5M", FormatUtils.rupiahShort(5_000_000));
        assertEquals("Rp500", FormatUtils.rupiahShort(500));
    }
}
