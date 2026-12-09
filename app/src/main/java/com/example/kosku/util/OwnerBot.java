package com.example.kosku.util;

import com.example.kosku.model.Booking;
import com.example.kosku.model.Kos;
import com.example.kosku.model.KosFeatures;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Kosaku is a sample app without real kos owners, so the owner's side of the chat is
 * simulated here. Answers come from the kos data (rooms left, price, rules, deposit...),
 * picked by simple keyword matching on the tenant's question.
 */
public final class OwnerBot {

    private OwnerBot() { }

    /** The owner's first message when a tenant opens the chat for the first time. */
    public static String greeting(Kos kos) {
        return "Hi! This is " + kos.getOwnerName() + ", the owner of " + kos.getName()
                + ". Ask me anything about the rooms, the price or the house rules.";
    }

    /** The owner's answer to one message from the tenant. */
    public static String reply(Kos kos, String question) {
        String q = question == null ? "" : question.toLowerCase(Locale.ROOT);

        // Specific topics come first: "Is parking available?" is about parking, not about free rooms
        if (has(q, "visit", "survey", "see the room", "view", "look", "lihat", "survei")) {
            return "Of course, you're welcome to visit first. Tap \"Schedule a visit\" on the kos page and pick a "
                    + "time, and I'll confirm it here.";
        }
        if (has(q, "electric", "listrik", "token", "power")) {
            return kos.isElectricityIncluded()
                    ? "Electricity is included in the rent, there is nothing extra to pay."
                    : "Electricity is not included. Each room has its own prepaid meter, most tenants spend about "
                    + "Rp150,000–250,000 a month.";
        }
        if (has(q, "deposit", "jaminan")) {
            return kos.getDeposit() > 0
                    ? "The deposit is " + FormatUtils.rupiah(kos.getDeposit())
                    + ", paid when you move in and returned in full when you move out."
                    : "No deposit needed here, you only pay the rent.";
        }
        if (has(q, "couple", "married", "pasutri", "wife", "husband")) {
            return kos.getRules().contains(KosFeatures.COUPLES)
                    ? "Yes, married couples are welcome. Please bring a copy of your marriage certificate when you move in."
                    : "Sorry, this kos doesn't accept couples.";
        }
        if (has(q, "pets", "kucing", "hewan") || hasWord(q, "pet", "cat", "cats", "dog", "dogs")) {
            return kos.getRules().contains(KosFeatures.PETS)
                    ? "Pets are welcome, as long as they stay in your room and the room is kept clean."
                    : "Sorry, pets aren't allowed here.";
        }
        if (has(q, "park", "motor", "mobil", "parkir") || hasWord(q, "car", "cars")) {
            return kos.getParking().isEmpty()
                    ? "There's no parking space here, but public transport is close by."
                    : "There is parking for: " + join(kos.getParking()).toLowerCase(Locale.ROOT) + ".";
        }
        if (has(q, "wifi", "internet", "signal")) {
            return kos.getSharedFacilities().contains(KosFeatures.WIFI)
                    ? "WiFi is included and reaches every room. Tenants use it for online classes and video calls."
                    : "There's no shared WiFi, most tenants use their phone data.";
        }
        if (has(q, "week", "mingguan", "daily", "short")) {
            return kos.getWeeklyPrice() > 0
                    ? "Yes, you can rent weekly for " + FormatUtils.rupiah(kos.getWeeklyPrice()) + " a week."
                    : "Sorry, we only rent per month, with discounts for 6 and 12 months.";
        }
        if (has(q, "price", "cost", "how much", "rent", "monthly payment", "harga", "discount", "promo",
                "cheaper", "nego")) {
            String answer = "The rent is " + FormatUtils.rupiah(kos.getPrice()) + " a month";
            if (kos.hasPromo()) {
                answer += ", and this month you get " + FormatUtils.rupiah(kos.getPromoDiscount())
                        + " off the first month";
            }
            return answer + ". Stay 6 months for 5% off, or 12 months for 10% off.";
        }
        if (has(q, "pay by", "pay with", "payment method", "bank transfer", "card", "e-wallet", "ewallet",
                "cash", "bayar", "qris", "gopay", "ovo")) {
            return "You can pay by bank transfer, e-wallet, or on site when you move in. Choose the method in "
                    + "your rental request, then pay from Bookings once I approve it.";
        }
        if (has(q, "available", "vacant", "empty", "room left", "rooms left", "still a room", "kamar", "kosong")) {
            if (kos.isFull()) {
                return "Sorry, all rooms are taken right now. Save the kos and I'll let you know when one is free.";
            }
            return kos.getRoomsAvailable() == 1
                    ? "Yes, one room is still free. It usually goes quickly, so request it soon if you like it."
                    : "Yes, " + kos.getRoomsAvailable() + " rooms are still free. Each room is "
                    + kos.getRoomSize() + ".";
        }
        if (has(q, "where", "address", "location", "nearby", "lokasi", "alamat") || hasWord(q, "near", "far")) {
            String answer = "We're at " + kos.getAddress() + ", " + kos.getArea() + ".";
            if (kos.getNearestPlace() != null) {
                answer += " " + kos.getNearestPlace() + " is " + FormatUtils.distance(kos.getNearestDistance()) + " away.";
            }
            return answer;
        }
        if (has(q, "guest", "friend", "visitor", "tamu")) {
            return kos.getRules().contains(KosFeatures.GUESTS_UNTIL_21)
                    ? "Guests are welcome in the lounge until 21:00. They can't stay overnight."
                    : "Guests are fine, just let the guard or me know if they stay late.";
        }
        if (hasWord(q, "hello", "hi", "halo", "hai", "good morning", "good evening", "pagi", "siang", "malam")) {
            return "Hello! How can I help you?";
        }
        if (has(q, "thank", "thanks", "makasih", "terima kasih")) {
            return "You're welcome! Message me any time.";
        }
        return "Thanks for asking! I'll check and get back to you soon. You can also call me at "
                + kos.getOwnerPhone() + ".";
    }

    /** Sent by the owner when a rental request is approved. */
    public static String bookingApproved(Booking booking) {
        return "Good news! Your request for " + booking.getKosName() + " from "
                + FormatUtils.displayDate(booking.getStartDate())
                + " is approved. Please pay within 24 hours from Bookings so I can get the room ready.";
    }

    /** Sent by the owner when a visit is confirmed. */
    public static String surveyConfirmed(String dbDate, String time) {
        return "See you on " + FormatUtils.displayDate(dbDate) + " at " + time
                + ". Message me when you arrive and I'll meet you at the gate.";
    }

    /** True when the text has a word starting with one of the keywords ("park" finds "parking"). */
    private static boolean has(String text, String... words) {
        for (String word : words) {
            if (Pattern.compile("\\b" + Pattern.quote(word)).matcher(text).find()) {
                return true;
            }
        }
        return false;
    }

    /** True when the text has one of the words on its own ("hi" does not match "which"). */
    private static boolean hasWord(String text, String... words) {
        for (String word : words) {
            if (Pattern.compile("\\b" + Pattern.quote(word) + "\\b").matcher(text).find()) {
                return true;
            }
        }
        return false;
    }

    private static String join(java.util.List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(i == items.size() - 1 ? " and " : ", ");
            }
            sb.append(items.get(i));
        }
        return sb.toString();
    }
}
