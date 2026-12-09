package com.example.kosku;

import com.example.kosku.model.Kos;
import com.example.kosku.model.KosFeatures;
import com.example.kosku.util.OwnerBot;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertTrue;

public class OwnerBotTest {

    private static Kos kos() {
        Kos kos = KosMatcherTest.kos(1, "Jakarta Barat", Kos.TYPE_MIXED, 1_500_000);
        kos.setOwnerName("Mr. Hendra");
        kos.setOwnerPhone("081234567890");
        kos.setRoomSize("3 x 4 m");
        kos.setDeposit(500_000);
        kos.setRules(Arrays.asList(KosFeatures.COUPLES));
        return kos;
    }

    @Test
    public void answersFromTheKosData() {
        assertTrue(OwnerBot.reply(kos(), "Is a room still available?").contains("3 rooms"));
        assertTrue(OwnerBot.reply(kos(), "How much is the deposit?").contains("Rp500,000"));
        assertTrue(OwnerBot.reply(kos(), "Can a married couple stay?").startsWith("Yes"));
        assertTrue(OwnerBot.reply(kos(), "Can I bring my cat?").startsWith("Sorry"));
    }

    @Test
    public void fullKosSaysSo() {
        Kos full = kos();
        full.setRoomsAvailable(0);
        assertTrue(OwnerBot.reply(full, "any room available?").startsWith("Sorry"));
    }

    @Test
    public void greetingsMatchWholeWordsOnly() {
        assertTrue(OwnerBot.reply(kos(), "hi").startsWith("Hello"));
        // "which" contains "hi" but is not a greeting
        assertTrue(OwnerBot.reply(kos(), "which bus goes there").contains("081234567890"));
    }

    @Test
    public void shortKeywordsDoNotMatchInsideOtherWords() {
        // "card" starts with "car" but is about paying, not parking
        assertTrue(OwnerBot.reply(kos(), "Can I pay by card?").contains("bank transfer"));
        // "petrol" starts with "pet" but is not about pets
        assertTrue(OwnerBot.reply(kos(), "is there a petrol station").contains("081234567890"));
        assertTrue(OwnerBot.reply(kos(), "Where can I park my car?").startsWith("There"));
        // A question about the amount gets the price, not the payment methods
        assertTrue(OwnerBot.reply(kos(), "What's the monthly payment?").startsWith("The rent is"));
    }

    @Test
    public void availableAboutSomethingElseAnswersThatTopic() {
        // "available" is asked about parking or WiFi, not about free rooms
        assertTrue(OwnerBot.reply(kos(), "Is parking available for a motorbike?").startsWith("There"));
        assertTrue(OwnerBot.reply(kos(), "Is WiFi available?").contains("WiFi"));
        assertTrue(OwnerBot.reply(kos(), "Is a weekly rent available?").contains("per month"));
        assertTrue(OwnerBot.reply(kos(), "Is a discount available?").startsWith("The rent is"));
    }
}
