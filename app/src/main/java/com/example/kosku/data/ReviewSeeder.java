package com.example.kosku.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

/**
 * Sample (fictional) reviews: three to five per kos, inserted when the database is created.
 * Their stars are chosen so the average lands on the kos's target rating; afterwards the
 * kos rating is replaced by the real average of its reviews.
 */
public final class ReviewSeeder {

    private static final String[] AUTHORS = {
            "Rizky", "Nadia", "Bima", "Salsa", "Dimas", "Ayu", "Fajar", "Citra", "Yoga", "Putri",
            "Kevin", "Laras", "Hendra", "Intan", "Reza", "Tasya", "Galih", "Mega", "Arya", "Vina"
    };

    private static final String[] GREAT = {
            "Clean room and the owner replies fast on WhatsApp. Everything in the listing was true.",
            "Quiet at night, so studying or working late is easy. The shared areas are kept tidy.",
            "Strong WiFi, good enough for video calls and online classes.",
            "Safe area with a gate and CCTV. The owner is friendly and helpful.",
            "Bright room with good airflow. The laundry service is cheap and quick.",
            "The price is fair for what you get. Water and electricity never had problems.",
            "Moved in on the day I asked for. The room was cleaned and ready.",
            "Lots of food options within walking distance, and the minimarket is open late."
    };

    private static final String[] GOOD = {
            "Nice room, but the parking area gets full in the evening.",
            "Good location. The walls are a bit thin, so bring earplugs.",
            "Comfortable overall. Hot water sometimes takes a while in the morning.",
            "Close to food stalls and the minimarket. The room is smaller than the photos suggest.",
            "Good value. The WiFi slows down at night when everyone is home."
    };

    private static final String[] OKAY = {
            "It does the job for the price, but the bathroom could be cleaned more often.",
            "The room is fine, but it can get noisy on weekends.",
            "Okay for a short stay. Ask the owner about the water pressure before you move in."
    };

    private static final String[] DATES = {
            "2026-12-02", "2026-11-28", "2026-11-14", "2026-10-30", "2026-10-09",
            "2026-09-21", "2026-09-02", "2026-08-17", "2026-07-25"
    };

    private ReviewSeeder() { }

    public static void seed(SQLiteDatabase db) {
        try (Cursor c = db.rawQuery("SELECT " + DatabaseHelper.KOS_ID + ", " + DatabaseHelper.KOS_RATING
                + " FROM " + DatabaseHelper.TABLE_KOS, null)) {
            while (c.moveToNext()) {
                long kosId = c.getLong(0);
                int count = 3 + (int) (kosId % 3);
                int[] stars = starsFor(c.getDouble(1), count);
                for (int i = 0; i < count; i++) {
                    insertReview(db, kosId, i, stars[i]);
                }
            }
        }
        // The kos rating is now the real average of its reviews
        db.execSQL("UPDATE " + DatabaseHelper.TABLE_KOS + " SET " + DatabaseHelper.KOS_RATING
                + " = (SELECT ROUND(AVG(" + DatabaseHelper.REVIEW_RATING + "), 1) FROM "
                + DatabaseHelper.TABLE_REVIEWS + " r WHERE r." + DatabaseHelper.REVIEW_KOS_ID
                + " = " + DatabaseHelper.TABLE_KOS + "." + DatabaseHelper.KOS_ID + ")");
    }

    /** Whole stars (3–5) whose average is as close as possible to the target. */
    static int[] starsFor(double target, int count) {
        int total = (int) Math.round(target * count);
        int base = Math.max(3, Math.min(5, total / count));
        int extra = Math.max(0, Math.min(count, total - base * count));
        int[] stars = new int[count];
        for (int i = 0; i < count; i++) {
            stars[i] = Math.min(5, base + (i < extra ? 1 : 0));
        }
        return stars;
    }

    private static void insertReview(SQLiteDatabase db, long kosId, int index, int stars) {
        int n = (int) (kosId * 7 + index * 3);
        String comment;
        if (stars == 5) {
            comment = GREAT[(int) ((kosId + index * 3) % GREAT.length)];
        } else if (stars == 4) {
            comment = GOOD[(int) ((kosId + index) % GOOD.length)];
        } else {
            comment = OKAY[(int) ((kosId + index) % OKAY.length)];
        }
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.REVIEW_KOS_ID, kosId);
        v.put(DatabaseHelper.REVIEW_AUTHOR, AUTHORS[n % AUTHORS.length]);
        v.put(DatabaseHelper.REVIEW_RATING, stars);
        // Aspects stay within one star of the overall rating, in a different mix per review
        v.put(DatabaseHelper.REVIEW_CLEANLINESS, aspect(stars, n));
        v.put(DatabaseHelper.REVIEW_SAFETY, aspect(stars, n + 1));
        v.put(DatabaseHelper.REVIEW_COMFORT, aspect(stars, n + 2));
        v.put(DatabaseHelper.REVIEW_VALUE, aspect(stars, n + 3));
        v.put(DatabaseHelper.REVIEW_COMMENT, comment);
        v.put(DatabaseHelper.REVIEW_DATE, DATES[(int) ((kosId + index * 2) % DATES.length)]);
        db.insert(DatabaseHelper.TABLE_REVIEWS, null, v);
    }

    private static int aspect(int stars, int seed) {
        int delta = seed % 4 == 0 ? -1 : (seed % 5 == 0 ? 1 : 0);
        return Math.max(1, Math.min(5, stars + delta));
    }
}
