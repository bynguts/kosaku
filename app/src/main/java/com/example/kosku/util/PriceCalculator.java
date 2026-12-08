package com.example.kosku.util;

/**
 * Hitung biaya sewa. Sewa panjang dapat diskon:
 * 6–11 bulan = 5%, 12 bulan = 10%.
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
