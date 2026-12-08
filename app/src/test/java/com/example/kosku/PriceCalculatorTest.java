package com.example.kosku;

import com.example.kosku.util.PriceCalculator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PriceCalculatorTest {

    @Test
    public void noDiscountUnderSixMonths() {
        assertEquals(0, PriceCalculator.discountPercent(1));
        assertEquals(0, PriceCalculator.discountPercent(5));
        assertEquals(4_350_000, PriceCalculator.total(1_450_000, 3));
    }

    @Test
    public void fivePercentFromSixMonths() {
        assertEquals(5, PriceCalculator.discountPercent(6));
        assertEquals(5, PriceCalculator.discountPercent(11));
        // 1,450,000 x 6 = 8,700,000, 5% discount = 435,000
        assertEquals(435_000, PriceCalculator.discount(1_450_000, 6));
        assertEquals(8_265_000, PriceCalculator.total(1_450_000, 6));
    }

    @Test
    public void tenPercentForTwelveMonths() {
        assertEquals(10, PriceCalculator.discountPercent(12));
        // 2,000,000 x 12 = 24,000,000, 10% discount = 2,400,000
        assertEquals(21_600_000, PriceCalculator.total(2_000_000, 12));
    }

    @Test
    public void firstMonthDealComesOffTheTotal() {
        // 1,500,000 x 6 = 9,000,000, 5% = 450,000, deal 200,000
        assertEquals(200_000, PriceCalculator.promo(1_500_000, 200_000));
        assertEquals(8_350_000, PriceCalculator.total(1_500_000, 6, 200_000));
        // No deal: same as the plain total
        assertEquals(PriceCalculator.total(1_500_000, 3), PriceCalculator.total(1_500_000, 3, 0));
        // A deal is never more than one month of rent
        assertEquals(900_000, PriceCalculator.promo(900_000, 1_000_000));
    }
}
