package com.example.kosku.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.kosku.model.Booking;
import com.example.kosku.model.Facilities;
import com.example.kosku.model.Kos;
import com.example.kosku.model.Review;
import com.example.kosku.model.User;
import com.example.kosku.util.PasswordUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * KosKu SQLite database with 4 tables:
 * users, kos, favorites, bookings.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "KosKu.db";
    private static final int DATABASE_VERSION = 2; // 2: reviews table

    // ---------- users table ----------
    public static final String TABLE_USERS = "users";
    public static final String USER_ID = "id";
    public static final String USER_NAME = "name";
    public static final String USER_EMAIL = "email";
    public static final String USER_PHONE = "phone";
    public static final String USER_PASSWORD = "password_hash";
    public static final String USER_AREA = "area";
    public static final String USER_KOS_TYPE = "kos_type";
    public static final String USER_FACILITIES = "facilities";
    public static final String USER_MAX_BUDGET = "max_budget";

    // ---------- kos table ----------
    public static final String TABLE_KOS = "kos";
    public static final String KOS_ID = "id";
    public static final String KOS_NAME = "name";
    public static final String KOS_AREA = "area";
    public static final String KOS_ADDRESS = "address";
    public static final String KOS_TYPE = "type";
    public static final String KOS_PRICE = "price";
    public static final String KOS_FACILITIES = "facilities";
    public static final String KOS_DISTANCE = "distance_m";
    public static final String KOS_DESCRIPTION = "description";
    public static final String KOS_OWNER_NAME = "owner_name";
    public static final String KOS_OWNER_PHONE = "owner_phone";
    public static final String KOS_LAT = "latitude";
    public static final String KOS_LNG = "longitude";
    public static final String KOS_RATING = "rating";
    public static final String KOS_ROOMS = "rooms_available";
    public static final String KOS_COLOR = "color_index";

    // ---------- favorites table ----------
    public static final String TABLE_FAVORITES = "favorites";
    public static final String FAV_USER_ID = "user_id";
    public static final String FAV_KOS_ID = "kos_id";

    // ---------- bookings table ----------
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String BOOK_ID = "id";
    public static final String BOOK_USER_ID = "user_id";
    public static final String BOOK_KOS_ID = "kos_id";
    public static final String BOOK_START_DATE = "start_date";
    public static final String BOOK_DURATION = "duration_months";
    public static final String BOOK_PAYMENT = "payment_method";
    public static final String BOOK_NOTE = "note";
    public static final String BOOK_TOTAL = "total_price";
    public static final String BOOK_STATUS = "status";
    public static final String BOOK_CREATED_AT = "created_at";

    // ---------- reviews table ----------
    public static final String TABLE_REVIEWS = "reviews";
    public static final String REVIEW_ID = "id";
    public static final String REVIEW_KOS_ID = "kos_id";
    public static final String REVIEW_AUTHOR = "author";
    public static final String REVIEW_RATING = "rating";
    public static final String REVIEW_COMMENT = "comment";
    public static final String REVIEW_DATE = "review_date";

    private static DatabaseHelper instance;

    /** One DatabaseHelper instance is shared by every Activity. */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + USER_NAME + " TEXT NOT NULL, "
                + USER_EMAIL + " TEXT NOT NULL UNIQUE, "
                + USER_PHONE + " TEXT NOT NULL, "
                + USER_PASSWORD + " TEXT NOT NULL, "
                + USER_AREA + " TEXT NOT NULL, "
                + USER_KOS_TYPE + " TEXT NOT NULL, "
                + USER_FACILITIES + " TEXT, "
                + USER_MAX_BUDGET + " INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_KOS + " ("
                + KOS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + KOS_NAME + " TEXT NOT NULL, "
                + KOS_AREA + " TEXT NOT NULL, "
                + KOS_ADDRESS + " TEXT NOT NULL, "
                + KOS_TYPE + " TEXT NOT NULL, "
                + KOS_PRICE + " INTEGER NOT NULL, "
                + KOS_FACILITIES + " TEXT, "
                + KOS_DISTANCE + " INTEGER, "
                + KOS_DESCRIPTION + " TEXT, "
                + KOS_OWNER_NAME + " TEXT, "
                + KOS_OWNER_PHONE + " TEXT, "
                + KOS_LAT + " REAL, "
                + KOS_LNG + " REAL, "
                + KOS_RATING + " REAL, "
                + KOS_ROOMS + " INTEGER NOT NULL DEFAULT 0, "
                + KOS_COLOR + " INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE " + TABLE_FAVORITES + " ("
                + FAV_USER_ID + " INTEGER NOT NULL, "
                + FAV_KOS_ID + " INTEGER NOT NULL, "
                + "PRIMARY KEY (" + FAV_USER_ID + ", " + FAV_KOS_ID + "), "
                + "FOREIGN KEY (" + FAV_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + FAV_KOS_ID + ") REFERENCES " + TABLE_KOS + "(" + KOS_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLE_BOOKINGS + " ("
                + BOOK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + BOOK_USER_ID + " INTEGER NOT NULL, "
                + BOOK_KOS_ID + " INTEGER NOT NULL, "
                + BOOK_START_DATE + " TEXT NOT NULL, "
                + BOOK_DURATION + " INTEGER NOT NULL, "
                + BOOK_PAYMENT + " TEXT NOT NULL, "
                + BOOK_NOTE + " TEXT, "
                + BOOK_TOTAL + " INTEGER NOT NULL, "
                + BOOK_STATUS + " TEXT NOT NULL, "
                + BOOK_CREATED_AT + " TEXT NOT NULL, "
                + "FOREIGN KEY (" + BOOK_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + BOOK_KOS_ID + ") REFERENCES " + TABLE_KOS + "(" + KOS_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLE_REVIEWS + " ("
                + REVIEW_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + REVIEW_KOS_ID + " INTEGER NOT NULL, "
                + REVIEW_AUTHOR + " TEXT NOT NULL, "
                + REVIEW_RATING + " INTEGER NOT NULL, "
                + REVIEW_COMMENT + " TEXT NOT NULL, "
                + REVIEW_DATE + " TEXT NOT NULL, "
                + "FOREIGN KEY (" + REVIEW_KOS_ID + ") REFERENCES " + TABLE_KOS + "(" + KOS_ID + ") ON DELETE CASCADE)");

        // Insert sample kos and review data when the database is first created.
        KosSeeder.seed(db);
        ReviewSeeder.seed(db, KosSeeder.COUNT);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REVIEWS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_KOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // =====================================================================
    //  USER (register, login, profile)
    // =====================================================================

    public boolean isEmailRegistered(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_USERS
                + " WHERE " + USER_EMAIL + " = ?", new String[]{normalizeEmail(email)})) {
            return cursor.moveToFirst();
        }
    }

    /** @return the new user id, or -1 on failure (e.g. the email is already used). */
    public long registerUser(User user, String password) {
        ContentValues values = userToValues(user);
        values.put(USER_EMAIL, normalizeEmail(user.getEmail()));
        values.put(USER_PASSWORD, PasswordUtils.hash(password));
        return getWritableDatabase().insert(TABLE_USERS, null, values);
    }

    /** @return the user if the email and password are correct, otherwise null. */
    public User login(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS
                        + " WHERE " + USER_EMAIL + " = ? AND " + USER_PASSWORD + " = ?",
                new String[]{normalizeEmail(email), PasswordUtils.hash(password)})) {
            return cursor.moveToFirst() ? cursorToUser(cursor) : null;
        }
    }

    public User getUserById(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS
                + " WHERE " + USER_ID + " = ?", new String[]{String.valueOf(userId)})) {
            return cursor.moveToFirst() ? cursorToUser(cursor) : null;
        }
    }

    /** Update the profile. newPassword may be null if the password is unchanged. */
    public boolean updateUser(User user, String newPassword) {
        ContentValues values = userToValues(user);
        if (newPassword != null && !newPassword.isEmpty()) {
            values.put(USER_PASSWORD, PasswordUtils.hash(newPassword));
        }
        int rows = getWritableDatabase().update(TABLE_USERS, values,
                USER_ID + " = ?", new String[]{String.valueOf(user.getId())});
        return rows > 0;
    }

    private ContentValues userToValues(User user) {
        ContentValues values = new ContentValues();
        values.put(USER_NAME, user.getName());
        values.put(USER_PHONE, user.getPhone());
        values.put(USER_AREA, user.getArea());
        values.put(USER_KOS_TYPE, user.getKosType());
        values.put(USER_FACILITIES, Facilities.join(user.getFacilities()));
        values.put(USER_MAX_BUDGET, user.getMaxBudget());
        return values;
    }

    private User cursorToUser(Cursor c) {
        return new User(
                c.getLong(c.getColumnIndexOrThrow(USER_ID)),
                c.getString(c.getColumnIndexOrThrow(USER_NAME)),
                c.getString(c.getColumnIndexOrThrow(USER_EMAIL)),
                c.getString(c.getColumnIndexOrThrow(USER_PHONE)),
                c.getString(c.getColumnIndexOrThrow(USER_AREA)),
                c.getString(c.getColumnIndexOrThrow(USER_KOS_TYPE)),
                Facilities.split(c.getString(c.getColumnIndexOrThrow(USER_FACILITIES))),
                c.getLong(c.getColumnIndexOrThrow(USER_MAX_BUDGET)));
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    // =====================================================================
    //  KOS
    // =====================================================================

    public List<Kos> getAllKos() {
        List<Kos> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_KOS
                + " ORDER BY " + KOS_RATING + " DESC", null)) {
            while (cursor.moveToNext()) {
                list.add(cursorToKos(cursor));
            }
        }
        return list;
    }

    public Kos getKosById(long kosId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_KOS
                + " WHERE " + KOS_ID + " = ?", new String[]{String.valueOf(kosId)})) {
            return cursor.moveToFirst() ? cursorToKos(cursor) : null;
        }
    }

    private Kos cursorToKos(Cursor c) {
        return new Kos(
                c.getLong(c.getColumnIndexOrThrow(KOS_ID)),
                c.getString(c.getColumnIndexOrThrow(KOS_NAME)),
                c.getString(c.getColumnIndexOrThrow(KOS_AREA)),
                c.getString(c.getColumnIndexOrThrow(KOS_ADDRESS)),
                c.getString(c.getColumnIndexOrThrow(KOS_TYPE)),
                c.getLong(c.getColumnIndexOrThrow(KOS_PRICE)),
                Facilities.split(c.getString(c.getColumnIndexOrThrow(KOS_FACILITIES))),
                c.getInt(c.getColumnIndexOrThrow(KOS_DISTANCE)),
                c.getString(c.getColumnIndexOrThrow(KOS_DESCRIPTION)),
                c.getString(c.getColumnIndexOrThrow(KOS_OWNER_NAME)),
                c.getString(c.getColumnIndexOrThrow(KOS_OWNER_PHONE)),
                c.getDouble(c.getColumnIndexOrThrow(KOS_LAT)),
                c.getDouble(c.getColumnIndexOrThrow(KOS_LNG)),
                c.getDouble(c.getColumnIndexOrThrow(KOS_RATING)),
                c.getInt(c.getColumnIndexOrThrow(KOS_ROOMS)),
                c.getInt(c.getColumnIndexOrThrow(KOS_COLOR)));
    }

    // =====================================================================
    //  FAVORITES
    // =====================================================================

    public boolean isFavorite(long userId, long kosId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_FAVORITES
                        + " WHERE " + FAV_USER_ID + " = ? AND " + FAV_KOS_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(kosId)})) {
            return cursor.moveToFirst();
        }
    }

    /** Add if not a favorite yet, remove if it is. @return the new favorite state. */
    public boolean toggleFavorite(long userId, long kosId) {
        SQLiteDatabase db = getWritableDatabase();
        if (isFavorite(userId, kosId)) {
            db.delete(TABLE_FAVORITES, FAV_USER_ID + " = ? AND " + FAV_KOS_ID + " = ?",
                    new String[]{String.valueOf(userId), String.valueOf(kosId)});
            return false;
        }
        ContentValues values = new ContentValues();
        values.put(FAV_USER_ID, userId);
        values.put(FAV_KOS_ID, kosId);
        return db.insert(TABLE_FAVORITES, null, values) != -1;
    }

    public Set<Long> getFavoriteIds(long userId) {
        Set<Long> ids = new HashSet<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT " + FAV_KOS_ID + " FROM " + TABLE_FAVORITES
                + " WHERE " + FAV_USER_ID + " = ?", new String[]{String.valueOf(userId)})) {
            while (cursor.moveToNext()) {
                ids.add(cursor.getLong(0));
            }
        }
        return ids;
    }

    public List<Kos> getFavoriteKos(long userId) {
        List<Kos> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT k.* FROM " + TABLE_KOS + " k"
                + " JOIN " + TABLE_FAVORITES + " f ON f." + FAV_KOS_ID + " = k." + KOS_ID
                + " WHERE f." + FAV_USER_ID + " = ?"
                + " ORDER BY k." + KOS_NAME, new String[]{String.valueOf(userId)})) {
            while (cursor.moveToNext()) {
                list.add(cursorToKos(cursor));
            }
        }
        return list;
    }

    public int countFavorites(long userId) {
        return countRows(TABLE_FAVORITES, FAV_USER_ID, userId);
    }

    // =====================================================================
    //  BOOKING
    // =====================================================================

    public boolean hasPendingBooking(long userId, long kosId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_BOOKINGS
                        + " WHERE " + BOOK_USER_ID + " = ? AND " + BOOK_KOS_ID + " = ? AND "
                        + BOOK_STATUS + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(kosId), Booking.STATUS_PENDING})) {
            return cursor.moveToFirst();
        }
    }

    /**
     * Save a rental request and decrease the kos's available rooms.
     * Both changes run in one transaction so they always succeed or fail together.
     * @return the new booking id, or -1 on failure / when the kos is full.
     */
    public long createBooking(Booking booking) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Kos kos = getKosById(booking.getKosId());
            if (kos == null || kos.isFull()) {
                return -1;
            }
            ContentValues values = new ContentValues();
            values.put(BOOK_USER_ID, booking.getUserId());
            values.put(BOOK_KOS_ID, booking.getKosId());
            values.put(BOOK_START_DATE, booking.getStartDate());
            values.put(BOOK_DURATION, booking.getDurationMonths());
            values.put(BOOK_PAYMENT, booking.getPaymentMethod());
            values.put(BOOK_NOTE, booking.getNote());
            values.put(BOOK_TOTAL, booking.getTotalPrice());
            values.put(BOOK_STATUS, Booking.STATUS_PENDING);
            values.put(BOOK_CREATED_AT, now());
            long id = db.insert(TABLE_BOOKINGS, null, values);
            if (id == -1) {
                return -1;
            }
            db.execSQL("UPDATE " + TABLE_KOS + " SET " + KOS_ROOMS + " = " + KOS_ROOMS + " - 1"
                    + " WHERE " + KOS_ID + " = ?", new Object[]{booking.getKosId()});
            db.setTransactionSuccessful();
            return id;
        } finally {
            db.endTransaction();
        }
    }

    public List<Booking> getBookings(long userId) {
        List<Booking> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT b.*, k." + KOS_NAME + " AS kos_name, k." + KOS_AREA + " AS kos_area, "
                + "k." + KOS_COLOR + " AS kos_color"
                + " FROM " + TABLE_BOOKINGS + " b"
                + " JOIN " + TABLE_KOS + " k ON k." + KOS_ID + " = b." + BOOK_KOS_ID
                + " WHERE b." + BOOK_USER_ID + " = ?"
                + " ORDER BY b." + BOOK_ID + " DESC";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                Booking b = new Booking();
                b.setId(c.getLong(c.getColumnIndexOrThrow(BOOK_ID)));
                b.setUserId(c.getLong(c.getColumnIndexOrThrow(BOOK_USER_ID)));
                b.setKosId(c.getLong(c.getColumnIndexOrThrow(BOOK_KOS_ID)));
                b.setKosName(c.getString(c.getColumnIndexOrThrow("kos_name")));
                b.setKosArea(c.getString(c.getColumnIndexOrThrow("kos_area")));
                b.setKosColorIndex(c.getInt(c.getColumnIndexOrThrow("kos_color")));
                b.setStartDate(c.getString(c.getColumnIndexOrThrow(BOOK_START_DATE)));
                b.setDurationMonths(c.getInt(c.getColumnIndexOrThrow(BOOK_DURATION)));
                b.setPaymentMethod(c.getString(c.getColumnIndexOrThrow(BOOK_PAYMENT)));
                b.setNote(c.getString(c.getColumnIndexOrThrow(BOOK_NOTE)));
                b.setTotalPrice(c.getLong(c.getColumnIndexOrThrow(BOOK_TOTAL)));
                b.setStatus(c.getString(c.getColumnIndexOrThrow(BOOK_STATUS)));
                b.setCreatedAt(c.getString(c.getColumnIndexOrThrow(BOOK_CREATED_AT)));
                list.add(b);
            }
        }
        return list;
    }

    /** Cancel a request and give the room back to the kos. */
    public boolean cancelBooking(long bookingId, long kosId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(BOOK_STATUS, Booking.STATUS_CANCELLED);
            int rows = db.update(TABLE_BOOKINGS, values,
                    BOOK_ID + " = ? AND " + BOOK_STATUS + " = ?",
                    new String[]{String.valueOf(bookingId), Booking.STATUS_PENDING});
            if (rows == 0) {
                return false;
            }
            db.execSQL("UPDATE " + TABLE_KOS + " SET " + KOS_ROOMS + " = " + KOS_ROOMS + " + 1"
                    + " WHERE " + KOS_ID + " = ?", new Object[]{kosId});
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    /** Delete a booking from history (only cancelled ones). */
    public boolean deleteBooking(long bookingId) {
        int rows = getWritableDatabase().delete(TABLE_BOOKINGS,
                BOOK_ID + " = ? AND " + BOOK_STATUS + " = ?",
                new String[]{String.valueOf(bookingId), Booking.STATUS_CANCELLED});
        return rows > 0;
    }

    // =====================================================================
    //  REVIEWS
    // =====================================================================

    /** Reviews of one kos, newest first. */
    public List<Review> getReviews(long kosId) {
        List<Review> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_REVIEWS, null, REVIEW_KOS_ID + " = ?",
                new String[]{String.valueOf(kosId)}, null, null, REVIEW_DATE + " DESC")) {
            while (c.moveToNext()) {
                list.add(new Review(
                        c.getLong(c.getColumnIndexOrThrow(REVIEW_ID)),
                        c.getLong(c.getColumnIndexOrThrow(REVIEW_KOS_ID)),
                        c.getString(c.getColumnIndexOrThrow(REVIEW_AUTHOR)),
                        c.getInt(c.getColumnIndexOrThrow(REVIEW_RATING)),
                        c.getString(c.getColumnIndexOrThrow(REVIEW_COMMENT)),
                        c.getString(c.getColumnIndexOrThrow(REVIEW_DATE))));
            }
        }
        return list;
    }

    public int countBookings(long userId) {
        return countRows(TABLE_BOOKINGS, BOOK_USER_ID, userId);
    }

    // =====================================================================
    //  Helper
    // =====================================================================

    private int countRows(String table, String column, long value) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + table
                + " WHERE " + column + " = ?", new String[]{String.valueOf(value)})) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
    }
}
