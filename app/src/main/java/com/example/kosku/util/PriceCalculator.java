package com.example.kosku.util;

/**
 * Calculates the rental cost. Long stays get a discount:
 * 6–11 months = 5%, 12 months = 10%. A kos deal takes a fixed amount off the first month.
 */
public final class PriceCalculator {

    private PriceCalculator() { }

    public static int discountPercent(int months) {
        if (months >= 12) {
            return 10;
        }
        if (months >= 6) {
            return 5;
        }
        return 0;
    }

    public static long subtotal(long pricePerMonth, int months) {
        return pricePerMonth * months;
    }

    public static long discount(long pricePerMonth, int months) {
        return subtotal(pricePerMonth, months) * discountPercent(months) / 100;
    }

    public static long total(long pricePerMonth, int months) {
        return subtotal(pricePerMonth, months) - discount(pricePerMonth, months);
    }

    /** The first-month deal, never more than one month of rent. */
    public static long promo(long pricePerMonth, long promoDiscount) {
        return Math.max(0, Math.min(promoDiscount, pricePerMonth));
    }

    /** Rent after the long-stay discount and the first-month deal. */
    public static long total(long pricePerMonth, int months, long promoDiscount) {
        return total(pricePerMonth, months) - promo(pricePerMonth, promoDiscount);
    }
}
