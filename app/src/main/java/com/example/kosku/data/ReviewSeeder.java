package com.example.kosku.data;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

/**
 * Sample (fictional) reviews: three per kos, inserted when the database is created.
 * The texts are picked from a small pool so every kos gets a different mix.
 */
public final class ReviewSeeder {

    private static final String[] AUTHORS = {
            "Rizky", "Nadia", "Bima", "Salsa", "Dimas", "Ayu", "Fajar", "Citra", "Yoga", "Putri"
    };

    private static final String[] GOOD = {
            "Clean room and the owner replies fast on WhatsApp. Walking to campus takes a few minutes.",
            "Quiet at night, so studying is easy. The shared kitchen is kept tidy.",
            "Strong WiFi, good enough for online classes and gaming.",
            "Safe area with a gate and CCTV. The owner is friendly and helpful.",
            "Bright room with good airflow. Laundry service is cheap and quick.",
            "Price is fair for what you get. Water and electricity never had problems."
    };

    private static final String[] OKAY = {
            "Nice room, but the parking area gets full in the evening.",
            "Good location. The walls are a bit thin, so bring earplugs.",
            "Comfortable overall. Hot water sometimes takes a while in the morning.",
            "Close to food stalls and the minimarket. The room is smaller than the photos suggest."
    };

    private static final String[] DATES = {
            "2026-11-28", "2026-11-14", "2026-10-30", "2026-10-09", "2026-09-21", "2026-09-02"
    };

    private ReviewSeeder() { }

    public static void seed(SQLiteDatabase db, int kosCount) {
        for (int kos = 1; kos <= kosCount; kos++) {
            for (int i = 0; i < 3; i++) {
                int n = kos * 3 + i;
                boolean okay = i == 2 && kos % 2 == 0; // some kos get one mixed review
                ContentValues v = new ContentValues();
                v.put(DatabaseHelper.REVIEW_KOS_ID, kos);
                v.put(DatabaseHelper.REVIEW_AUTHOR, AUTHORS[n % AUTHORS.length]);
                v.put(DatabaseHelper.REVIEW_RATING, okay ? 4 : 5);
                v.put(DatabaseHelper.REVIEW_COMMENT, okay
                        ? OKAY[kos % OKAY.length]
                        : GOOD[(kos + i * 2) % GOOD.length]);
                v.put(DatabaseHelper.REVIEW_DATE, DATES[(kos + i) % DATES.length]);
                db.insert(DatabaseHelper.TABLE_REVIEWS, null, v);
            }
        }
    }
}
