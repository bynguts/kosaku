package com.example.kosku.util;

/**
 * Calculates the rental cost. Long stays get a discount:
 * 6–11 months = 5%, 12 months = 10%.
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
}
