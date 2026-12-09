package com.example.kosku.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.kosku.model.Booking;
import com.example.kosku.model.ChatMessage;
import com.example.kosku.model.Conversation;
import com.example.kosku.model.Facilities;
import com.example.kosku.model.Kos;
import com.example.kosku.model.NearbyPlace;
import com.example.kosku.model.Review;
import com.example.kosku.model.ReviewSummary;
import com.example.kosku.model.Survey;
import com.example.kosku.model.User;
import com.example.kosku.util.OwnerBot;
import com.example.kosku.util.PasswordUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Kosaku SQLite database with 8 tables:
 * users, kos, places, favorites, bookings, surveys, messages, reviews.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "KosKu.db";
    // 2: reviews table. 3: kos in more cities, places, surveys, chat, booking steps, review aspects.
    private static final int DATABASE_VERSION = 3;

    /** How long the (simulated) owner takes to answer a rental request or a visit. */
    public static final int OWNER_REPLY_SECONDS = 15;

    // ---------- users table ----------
    public static final String TABLE_USERS = "users";
    public static final String USER_ID = "id";
    public static final String USER_NAME = "name";
    public static final String USER_EMAIL = "email";
    public static final String USER_PHONE = "phone";
    public static final String USER_PASSWORD = "password_hash";
    public static final String USER_CITY = "city";
    public static final String USER_KOS_TYPE = "kos_type";
    public static final String USER_FACILITIES = "facilities";
    public static final String USER_MAX_BUDGET = "max_budget";

    // ---------- kos table ----------
    public static final String TABLE_KOS = "kos";
    public static final String KOS_ID = "id";
    public static final String KOS_NAME = "name";
    public static final String KOS_AREA = "area";
    public static final String KOS_CITY = "city";
    public static final String KOS_ADDRESS = "address";
    public static final String KOS_TYPE = "type";
    public static final String KOS_PRICE = "price";
    public static final String KOS_WEEKLY_PRICE = "weekly_price";
    public static final String KOS_FACILITIES = "facilities";
    public static final String KOS_ROOM_FACILITIES = "room_facilities";
    public static final String KOS_SHARED_FACILITIES = "shared_facilities";
    public static final String KOS_PARKING = "parking";
    public static final String KOS_RULES = "rules";
    public static final String KOS_ROOM_SIZE = "room_size";
    public static final String KOS_ELECTRICITY = "electricity_included";
    public static final String KOS_DEPOSIT = "deposit";
    public static final String KOS_PROMO = "promo_discount";
    public static final String KOS_VERIFIED = "verified";
    public static final String KOS_DESCRIPTION = "description";
    public static final String KOS_OWNER_NAME = "owner_name";
    public static final String KOS_OWNER_PHONE = "owner_phone";
    public static final String KOS_OWNER_SINCE = "owner_since";
    public static final String KOS_RENTALS_DONE = "rentals_done";
    public static final String KOS_LAT = "latitude";
    public static final String KOS_LNG = "longitude";
    public static final String KOS_RATING = "rating";
    public static final String KOS_ROOMS = "rooms_available";
    public static final String KOS_COLOR = "color_index";

    // ---------- places table (landmarks near a kos) ----------
    public static final String TABLE_PLACES = "places";
    public static final String PLACE_ID = "id";
    public static final String PLACE_KOS_ID = "kos_id";
    public static final String PLACE_NAME = "name";
    public static final String PLACE_CATEGORY = "category";
    public static final String PLACE_DISTANCE = "distance_m";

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
    public static final String BOOK_DEPOSIT = "deposit";
    public static final String BOOK_STATUS = "status";
    public static final String BOOK_CREATED_AT = "created_at";
    public static final String BOOK_APPROVED_AT = "approved_at";
    public static final String BOOK_PAID_AT = "paid_at";
    public static final String BOOK_MOVED_IN_AT = "moved_in_at";

    // ---------- surveys table (visits before renting) ----------
    public static final String TABLE_SURVEYS = "surveys";
    public static final String SURVEY_ID = "id";
    public static final String SURVEY_USER_ID = "user_id";
    public static final String SURVEY_KOS_ID = "kos_id";
    public static final String SURVEY_DATE = "survey_date";
    public static final String SURVEY_TIME = "survey_time";
    public static final String SURVEY_NOTE = "note";
    public static final String SURVEY_STATUS = "status";
    public static final String SURVEY_CREATED_AT = "created_at";

    // ---------- messages table (chat with the owner) ----------
    public static final String TABLE_MESSAGES = "messages";
    public static final String MSG_ID = "id";
    public static final String MSG_USER_ID = "user_id";
    public static final String MSG_KOS_ID = "kos_id";
    public static final String MSG_SENDER = "sender";
    public static final String MSG_BODY = "body";
    public static final String MSG_SENT_AT = "sent_at";
    public static final String MSG_READ = "is_read";

    // ---------- reviews table ----------
    public static final String TABLE_REVIEWS = "reviews";
    public static final String REVIEW_ID = "id";
    public static final String REVIEW_KOS_ID = "kos_id";
    public static final String REVIEW_USER_ID = "user_id";
    public static final String REVIEW_AUTHOR = "author";
    public static final String REVIEW_RATING = "rating";
    public static final String REVIEW_CLEANLINESS = "cleanliness";
    public static final String REVIEW_SAFETY = "safety";
    public static final String REVIEW_COMFORT = "comfort";
    public static final String REVIEW_VALUE = "value_for_money";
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
                + USER_CITY + " TEXT NOT NULL, "
                + USER_KOS_TYPE + " TEXT NOT NULL, "
                + USER_FACILITIES + " TEXT, "
                + USER_MAX_BUDGET + " INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_KOS + " ("
                + KOS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + KOS_NAME + " TEXT NOT NULL, "
                + KOS_AREA + " TEXT NOT NULL, "
                + KOS_CITY + " TEXT NOT NULL, "
                + KOS_ADDRESS + " TEXT NOT NULL, "
                + KOS_TYPE + " TEXT NOT NULL, "
                + KOS_PRICE + " INTEGER NOT NULL, "
                + KOS_WEEKLY_PRICE + " INTEGER NOT NULL DEFAULT 0, "
                + KOS_FACILITIES + " TEXT, "
                + KOS_ROOM_FACILITIES + " TEXT, "
                + KOS_SHARED_FACILITIES + " TEXT, "
                + KOS_PARKING + " TEXT, "
                + KOS_RULES + " TEXT, "
                + KOS_ROOM_SIZE + " TEXT, "
                + KOS_ELECTRICITY + " INTEGER NOT NULL DEFAULT 0, "
                + KOS_DEPOSIT + " INTEGER NOT NULL DEFAULT 0, "
                + KOS_PROMO + " INTEGER NOT NULL DEFAULT 0, "
                + KOS_VERIFIED + " INTEGER NOT NULL DEFAULT 0, "
                + KOS_DESCRIPTION + " TEXT, "
                + KOS_OWNER_NAME + " TEXT, "
                + KOS_OWNER_PHONE + " TEXT, "
                + KOS_OWNER_SINCE + " INTEGER, "
                + KOS_RENTALS_DONE + " INTEGER NOT NULL DEFAULT 0, "
                + KOS_LAT + " REAL, "
                + KOS_LNG + " REAL, "
                + KOS_RATING + " REAL, "
                + KOS_ROOMS + " INTEGER NOT NULL DEFAULT 0, "
                + KOS_COLOR + " INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE " + TABLE_PLACES + " ("
                + PLACE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + PLACE_KOS_ID + " INTEGER NOT NULL, "
                + PLACE_NAME + " TEXT NOT NULL, "
                + PLACE_CATEGORY + " TEXT NOT NULL, "
                + PLACE_DISTANCE + " INTEGER NOT NULL, "
                + "FOREIGN KEY (" + PLACE_KOS_ID + ") REFERENCES " + TABLE_KOS + "(" + KOS_ID + ") ON DELETE CASCADE)");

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
                + BOOK_DEPOSIT + " INTEGER NOT NULL DEFAULT 0, "
                + BOOK_STATUS + " TEXT NOT NULL, "
                + BOOK_CREATED_AT + " TEXT NOT NULL, "
                + BOOK_APPROVED_AT + " TEXT, "
                + BOOK_PAID_AT + " TEXT, "
                + BOOK_MOVED_IN_AT + " TEXT, "
                + "FOREIGN KEY (" + BOOK_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + BOOK_KOS_ID + ") REFERENCES " + TABLE_KOS + "(" + KOS_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLE_SURVEYS + " ("
                + SURVEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + SURVEY_USER_ID + " INTEGER NOT NULL, "
                + SURVEY_KOS_ID + " INTEGER NOT NULL, "
                + SURVEY_DATE + " TEXT NOT NULL, "
                + SURVEY_TIME + " TEXT NOT NULL, "
                + SURVEY_NOTE + " TEXT, "
                + SURVEY_STATUS + " TEXT NOT NULL, "
                + SURVEY_CREATED_AT + " TEXT NOT NULL, "
                + "FOREIGN KEY (" + SURVEY_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + SURVEY_KOS_ID + ") REFERENCES " + TABLE_KOS + "(" + KOS_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLE_MESSAGES + " ("
                + MSG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + MSG_USER_ID + " INTEGER NOT NULL, "
                + MSG_KOS_ID + " INTEGER NOT NULL, "
                + MSG_SENDER + " TEXT NOT NULL, "
                + MSG_BODY + " TEXT NOT NULL, "
                + MSG_SENT_AT + " TEXT NOT NULL, "
                + MSG_READ + " INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY (" + MSG_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + MSG_KOS_ID + ") REFERENCES " + TABLE_KOS + "(" + KOS_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLE_REVIEWS + " ("
                + REVIEW_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + REVIEW_KOS_ID + " INTEGER NOT NULL, "
                + REVIEW_USER_ID + " INTEGER, "
                + REVIEW_AUTHOR + " TEXT NOT NULL, "
                + REVIEW_RATING + " INTEGER NOT NULL, "
                + REVIEW_CLEANLINESS + " INTEGER NOT NULL, "
                + REVIEW_SAFETY + " INTEGER NOT NULL, "
                + REVIEW_COMFORT + " INTEGER NOT NULL, "
                + REVIEW_VALUE + " INTEGER NOT NULL, "
                + REVIEW_COMMENT + " TEXT NOT NULL, "
                + REVIEW_DATE + " TEXT NOT NULL, "
                + "FOREIGN KEY (" + REVIEW_KOS_ID + ") REFERENCES " + TABLE_KOS + "(" + KOS_ID + ") ON DELETE CASCADE)");

        // Sample data, inserted once when the database is first created
        KosSeeder.seed(db);
        PlaceSeeder.seed(db);
        ReviewSeeder.seed(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // An older build installed over a newer database (for example after switching
        // branches): start again with fresh sample data instead of crashing
        onUpgrade(db, oldVersion, newVersion);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Sample app: the old tables are dropped and recreated with fresh sample data
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REVIEWS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SURVEYS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLACES);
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
        values.put(USER_CITY, user.getCity());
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
                c.getString(c.getColumnIndexOrThrow(USER_CITY)),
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

    /**
     * Every kos with its review count, its closest landmark and the names of all landmarks
     * (used by search), best rated first.
     */
    private static final String KOS_SELECT = "SELECT k.*, "
            + "(SELECT COUNT(*) FROM " + TABLE_REVIEWS + " r WHERE r." + REVIEW_KOS_ID + " = k." + KOS_ID + ") AS review_count, "
            + "(SELECT p." + PLACE_NAME + " FROM " + TABLE_PLACES + " p WHERE p." + PLACE_KOS_ID + " = k." + KOS_ID
            + " ORDER BY p." + PLACE_DISTANCE + " LIMIT 1) AS nearest_place, "
            + "(SELECT MIN(p." + PLACE_DISTANCE + ") FROM " + TABLE_PLACES + " p WHERE p." + PLACE_KOS_ID + " = k." + KOS_ID
            + ") AS nearest_distance, "
            + "(SELECT GROUP_CONCAT(p." + PLACE_NAME + ", '|') FROM " + TABLE_PLACES + " p WHERE p." + PLACE_KOS_ID
            + " = k." + KOS_ID + ") AS place_names "
            + "FROM " + TABLE_KOS + " k";

    public List<Kos> getAllKos() {
        return queryKos(KOS_SELECT + " ORDER BY k." + KOS_RATING + " DESC, k." + KOS_ID, null);
    }

    public Kos getKosById(long kosId) {
        List<Kos> list = queryKos(KOS_SELECT + " WHERE k." + KOS_ID + " = ?", new String[]{String.valueOf(kosId)});
        return list.isEmpty() ? null : list.get(0);
    }

    /** The cities that have at least one kos, with how many kos each has. */
    public List<String[]> getCityCounts() {
        List<String[]> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT " + KOS_CITY + ", COUNT(*), MIN(" + KOS_ID + ")"
                + " FROM " + TABLE_KOS + " GROUP BY " + KOS_CITY + " ORDER BY COUNT(*) DESC, " + KOS_CITY, null)) {
            while (c.moveToNext()) {
                list.add(new String[]{c.getString(0), String.valueOf(c.getInt(1)), String.valueOf(c.getLong(2))});
            }
        }
        return list;
    }

    private List<Kos> queryKos(String sql, String[] args) {
        List<Kos> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                list.add(cursorToKos(c));
            }
        }
        return list;
    }

    private Kos cursorToKos(Cursor c) {
        Kos kos = new Kos();
        kos.setId(c.getLong(c.getColumnIndexOrThrow(KOS_ID)));
        kos.setName(c.getString(c.getColumnIndexOrThrow(KOS_NAME)));
        kos.setArea(c.getString(c.getColumnIndexOrThrow(KOS_AREA)));
        kos.setCity(c.getString(c.getColumnIndexOrThrow(KOS_CITY)));
        kos.setAddress(c.getString(c.getColumnIndexOrThrow(KOS_ADDRESS)));
        kos.setType(c.getString(c.getColumnIndexOrThrow(KOS_TYPE)));
        kos.setPrice(c.getLong(c.getColumnIndexOrThrow(KOS_PRICE)));
        kos.setWeeklyPrice(c.getLong(c.getColumnIndexOrThrow(KOS_WEEKLY_PRICE)));
        kos.setFacilities(Facilities.split(c.getString(c.getColumnIndexOrThrow(KOS_FACILITIES))));
        kos.setRoomFacilities(Facilities.split(c.getString(c.getColumnIndexOrThrow(KOS_ROOM_FACILITIES))));
        kos.setSharedFacilities(Facilities.split(c.getString(c.getColumnIndexOrThrow(KOS_SHARED_FACILITIES))));
        kos.setParking(Facilities.split(c.getString(c.getColumnIndexOrThrow(KOS_PARKING))));
        kos.setRules(Facilities.split(c.getString(c.getColumnIndexOrThrow(KOS_RULES))));
        kos.setRoomSize(c.getString(c.getColumnIndexOrThrow(KOS_ROOM_SIZE)));
        kos.setElectricityIncluded(c.getInt(c.getColumnIndexOrThrow(KOS_ELECTRICITY)) == 1);
        kos.setDeposit(c.getLong(c.getColumnIndexOrThrow(KOS_DEPOSIT)));
        kos.setPromoDiscount(c.getLong(c.getColumnIndexOrThrow(KOS_PROMO)));
        kos.setVerified(c.getInt(c.getColumnIndexOrThrow(KOS_VERIFIED)) == 1);
        kos.setDescription(c.getString(c.getColumnIndexOrThrow(KOS_DESCRIPTION)));
        kos.setOwnerName(c.getString(c.getColumnIndexOrThrow(KOS_OWNER_NAME)));
        kos.setOwnerPhone(c.getString(c.getColumnIndexOrThrow(KOS_OWNER_PHONE)));
        kos.setOwnerSince(c.getInt(c.getColumnIndexOrThrow(KOS_OWNER_SINCE)));
        kos.setRentalsDone(c.getInt(c.getColumnIndexOrThrow(KOS_RENTALS_DONE)));
        kos.setLatitude(c.getDouble(c.getColumnIndexOrThrow(KOS_LAT)));
        kos.setLongitude(c.getDouble(c.getColumnIndexOrThrow(KOS_LNG)));
        kos.setRating(c.getDouble(c.getColumnIndexOrThrow(KOS_RATING)));
        kos.setRoomsAvailable(c.getInt(c.getColumnIndexOrThrow(KOS_ROOMS)));
        kos.setColorIndex(c.getInt(c.getColumnIndexOrThrow(KOS_COLOR)));
        kos.setReviewCount(c.getInt(c.getColumnIndexOrThrow("review_count")));
        kos.setNearestPlace(c.getString(c.getColumnIndexOrThrow("nearest_place")));
        kos.setNearestDistance(c.getInt(c.getColumnIndexOrThrow("nearest_distance")));
        kos.setPlaceNames(c.getString(c.getColumnIndexOrThrow("place_names")));
        return kos;
    }

    /** Landmarks around one kos, closest first. */
    public List<NearbyPlace> getNearbyPlaces(long kosId) {
        List<NearbyPlace> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE_PLACES, null, PLACE_KOS_ID + " = ?",
                new String[]{String.valueOf(kosId)}, null, null, PLACE_DISTANCE)) {
            while (c.moveToNext()) {
                list.add(new NearbyPlace(
                        c.getString(c.getColumnIndexOrThrow(PLACE_NAME)),
                        c.getString(c.getColumnIndexOrThrow(PLACE_CATEGORY)),
                        c.getInt(c.getColumnIndexOrThrow(PLACE_DISTANCE))));
            }
        }
        return list;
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
        return queryKos(KOS_SELECT
                + " JOIN " + TABLE_FAVORITES + " f ON f." + FAV_KOS_ID + " = k." + KOS_ID
                + " WHERE f." + FAV_USER_ID + " = ?"
                + " ORDER BY k." + KOS_NAME, new String[]{String.valueOf(userId)});
    }

    public int countFavorites(long userId) {
        return countRows(TABLE_FAVORITES, FAV_USER_ID, userId);
    }

    // =====================================================================
    //  BOOKING (rental requests)
    // =====================================================================

    /** True while the user has a request for this kos that is not cancelled or finished. */
    public boolean hasOpenBooking(long userId, long kosId) {
        return getOpenBookingId(userId, kosId) != -1;
    }

    /**
     * The user's request for this kos that is still going (waiting, approved, paid) or
     * whose rental period they are living in now, or -1. One person rents one room per kos
     * at a time.
     */
    public long getOpenBookingId(long userId, long kosId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT " + BOOK_ID + " FROM " + TABLE_BOOKINGS
                        + " WHERE " + BOOK_USER_ID + " = ? AND " + BOOK_KOS_ID + " = ? AND ("
                        + BOOK_STATUS + " IN (?, ?, ?)"
                        // A tenant who moved in counts until the rental period is over
                        + " OR (" + BOOK_STATUS + " = ? AND date(" + BOOK_START_DATE + ", '+' || "
                        + BOOK_DURATION + " || ' months') > date('now', 'localtime')))"
                        + " ORDER BY " + BOOK_ID + " DESC LIMIT 1",
                new String[]{String.valueOf(userId), String.valueOf(kosId),
                        Booking.STATUS_PENDING, Booking.STATUS_APPROVED, Booking.STATUS_PAID,
                        Booking.STATUS_ACTIVE})) {
            return cursor.moveToFirst() ? cursor.getLong(0) : -1;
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
            values.put(BOOK_DEPOSIT, booking.getDeposit());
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

    private static final String BOOKING_SELECT = "SELECT b.*, k." + KOS_NAME + " AS kos_name, k." + KOS_AREA
            + " AS kos_area, k." + KOS_COLOR + " AS kos_color"
            + " FROM " + TABLE_BOOKINGS + " b"
            + " JOIN " + TABLE_KOS + " k ON k." + KOS_ID + " = b." + BOOK_KOS_ID;

    public List<Booking> getBookings(long userId) {
        List<Booking> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(BOOKING_SELECT + " WHERE b." + BOOK_USER_ID + " = ?"
                + " ORDER BY b." + BOOK_ID + " DESC", new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                list.add(cursorToBooking(c));
            }
        }
        return list;
    }

    public Booking getBooking(long bookingId) {
        try (Cursor c = getReadableDatabase().rawQuery(BOOKING_SELECT + " WHERE b." + BOOK_ID + " = ?",
                new String[]{String.valueOf(bookingId)})) {
            return c.moveToFirst() ? cursorToBooking(c) : null;
        }
    }

    private Booking cursorToBooking(Cursor c) {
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
        b.setDeposit(c.getLong(c.getColumnIndexOrThrow(BOOK_DEPOSIT)));
        b.setStatus(c.getString(c.getColumnIndexOrThrow(BOOK_STATUS)));
        b.setCreatedAt(c.getString(c.getColumnIndexOrThrow(BOOK_CREATED_AT)));
        b.setApprovedAt(c.getString(c.getColumnIndexOrThrow(BOOK_APPROVED_AT)));
        b.setPaidAt(c.getString(c.getColumnIndexOrThrow(BOOK_PAID_AT)));
        b.setMovedInAt(c.getString(c.getColumnIndexOrThrow(BOOK_MOVED_IN_AT)));
        return b;
    }

    /** Cancel a request that is waiting for the owner or for payment, and give the room back. */
    public boolean cancelBooking(long bookingId, long kosId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(BOOK_STATUS, Booking.STATUS_CANCELLED);
            int rows = db.update(TABLE_BOOKINGS, values,
                    BOOK_ID + " = ? AND " + BOOK_STATUS + " IN (?, ?)",
                    new String[]{String.valueOf(bookingId), Booking.STATUS_PENDING, Booking.STATUS_APPROVED});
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

    /** APPROVED → PAID (the payment itself is simulated). */
    public boolean payBooking(long bookingId) {
        return moveBooking(bookingId, Booking.STATUS_APPROVED, Booking.STATUS_PAID, BOOK_PAID_AT);
    }

    /** PAID → ACTIVE: the tenant has moved in. */
    public boolean checkInBooking(long bookingId) {
        return moveBooking(bookingId, Booking.STATUS_PAID, Booking.STATUS_ACTIVE, BOOK_MOVED_IN_AT);
    }

    private boolean moveBooking(long bookingId, String from, String to, String timeColumn) {
        ContentValues values = new ContentValues();
        values.put(BOOK_STATUS, to);
        values.put(timeColumn, now());
        return getWritableDatabase().update(TABLE_BOOKINGS, values,
                BOOK_ID + " = ? AND " + BOOK_STATUS + " = ?",
                new String[]{String.valueOf(bookingId), from}) > 0;
    }

    /** Delete a booking from history (only cancelled ones). */
    public boolean deleteBooking(long bookingId) {
        int rows = getWritableDatabase().delete(TABLE_BOOKINGS,
                BOOK_ID + " = ? AND " + BOOK_STATUS + " = ?",
                new String[]{String.valueOf(bookingId), Booking.STATUS_CANCELLED});
        return rows > 0;
    }

    public int countBookings(long userId) {
        return countRows(TABLE_BOOKINGS, BOOK_USER_ID, userId);
    }

    // =====================================================================
    //  SURVEYS (visits before renting)
    // =====================================================================

    /** True while the user has a visit to this kos that is not cancelled. */
    public boolean hasOpenSurvey(long userId, long kosId) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT 1 FROM " + TABLE_SURVEYS
                        + " WHERE " + SURVEY_USER_ID + " = ? AND " + SURVEY_KOS_ID + " = ? AND " + SURVEY_STATUS + " != ?"
                        // A visit whose day has passed no longer blocks booking a new one
                        + " AND " + SURVEY_DATE + " >= date('now', 'localtime')",
                new String[]{String.valueOf(userId), String.valueOf(kosId), Survey.STATUS_CANCELLED})) {
            return c.moveToFirst();
        }
    }

    public long createSurvey(Survey survey) {
        ContentValues v = new ContentValues();
        v.put(SURVEY_USER_ID, survey.getUserId());
        v.put(SURVEY_KOS_ID, survey.getKosId());
        v.put(SURVEY_DATE, survey.getDate());
        v.put(SURVEY_TIME, survey.getTime());
        v.put(SURVEY_NOTE, survey.getNote());
        v.put(SURVEY_STATUS, Survey.STATUS_REQUESTED);
        v.put(SURVEY_CREATED_AT, now());
        return getWritableDatabase().insert(TABLE_SURVEYS, null, v);
    }

    public List<Survey> getSurveys(long userId) {
        List<Survey> list = new ArrayList<>();
        String sql = "SELECT s.*, k." + KOS_NAME + " AS kos_name, k." + KOS_AREA + " AS kos_area, k."
                + KOS_COLOR + " AS kos_color FROM " + TABLE_SURVEYS + " s"
                + " JOIN " + TABLE_KOS + " k ON k." + KOS_ID + " = s." + SURVEY_KOS_ID
                + " WHERE s." + SURVEY_USER_ID + " = ?"
                + " ORDER BY s." + SURVEY_DATE + " DESC, s." + SURVEY_TIME + " DESC";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                Survey s = new Survey();
                s.setId(c.getLong(c.getColumnIndexOrThrow(SURVEY_ID)));
                s.setUserId(c.getLong(c.getColumnIndexOrThrow(SURVEY_USER_ID)));
                s.setKosId(c.getLong(c.getColumnIndexOrThrow(SURVEY_KOS_ID)));
                s.setKosName(c.getString(c.getColumnIndexOrThrow("kos_name")));
                s.setKosArea(c.getString(c.getColumnIndexOrThrow("kos_area")));
                s.setKosColorIndex(c.getInt(c.getColumnIndexOrThrow("kos_color")));
                s.setDate(c.getString(c.getColumnIndexOrThrow(SURVEY_DATE)));
                s.setTime(c.getString(c.getColumnIndexOrThrow(SURVEY_TIME)));
                s.setNote(c.getString(c.getColumnIndexOrThrow(SURVEY_NOTE)));
                s.setStatus(c.getString(c.getColumnIndexOrThrow(SURVEY_STATUS)));
                list.add(s);
            }
        }
        return list;
    }

    public boolean cancelSurvey(long surveyId) {
        ContentValues v = new ContentValues();
        v.put(SURVEY_STATUS, Survey.STATUS_CANCELLED);
        return getWritableDatabase().update(TABLE_SURVEYS, v, SURVEY_ID + " = ? AND " + SURVEY_STATUS + " != ?",
                new String[]{String.valueOf(surveyId), Survey.STATUS_CANCELLED}) > 0;
    }

    // =====================================================================
    //  OWNER REPLIES (simulated)
    // =====================================================================

    /**
     * There is no real owner in this sample app, so the owner "answers" here:
     * rental requests and visits older than OWNER_REPLY_SECONDS are approved,
     * and the owner sends a chat message about it.
     * @return how many requests or visits were answered.
     */
    public int processOwnerReplies(long userId) {
        SQLiteDatabase db = getWritableDatabase();
        String due = "datetime('now', 'localtime', '-" + OWNER_REPLY_SECONDS + " seconds')";
        int answered = 0;
        db.beginTransaction();
        try {
            String bookingSql = BOOKING_SELECT + " WHERE b." + BOOK_USER_ID + " = ? AND b." + BOOK_STATUS + " = ?"
                    + " AND datetime(b." + BOOK_CREATED_AT + ") <= " + due;
            try (Cursor c = db.rawQuery(bookingSql, new String[]{String.valueOf(userId), Booking.STATUS_PENDING})) {
                while (c.moveToNext()) {
                    Booking b = cursorToBooking(c);
                    ContentValues v = new ContentValues();
                    v.put(BOOK_STATUS, Booking.STATUS_APPROVED);
                    v.put(BOOK_APPROVED_AT, now());
                    db.update(TABLE_BOOKINGS, v, BOOK_ID + " = ?", new String[]{String.valueOf(b.getId())});
                    insertMessage(db, new ChatMessage(userId, b.getKosId(), ChatMessage.FROM_OWNER,
                            OwnerBot.bookingApproved(b)));
                    answered++;
                }
            }
            String surveySql = "SELECT " + SURVEY_ID + ", " + SURVEY_KOS_ID + ", " + SURVEY_DATE + ", " + SURVEY_TIME
                    + " FROM " + TABLE_SURVEYS + " WHERE " + SURVEY_USER_ID + " = ? AND " + SURVEY_STATUS + " = ?"
                    + " AND datetime(" + SURVEY_CREATED_AT + ") <= " + due;
            try (Cursor c = db.rawQuery(surveySql, new String[]{String.valueOf(userId), Survey.STATUS_REQUESTED})) {
                while (c.moveToNext()) {
                    ContentValues v = new ContentValues();
                    v.put(SURVEY_STATUS, Survey.STATUS_CONFIRMED);
                    db.update(TABLE_SURVEYS, v, SURVEY_ID + " = ?", new String[]{String.valueOf(c.getLong(0))});
                    insertMessage(db, new ChatMessage(userId, c.getLong(1), ChatMessage.FROM_OWNER,
                            OwnerBot.surveyConfirmed(c.getString(2), c.getString(3))));
                    answered++;
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return answered;
    }

    // =====================================================================
    //  CHAT
    // =====================================================================

    public long sendMessage(ChatMessage message) {
        return insertMessage(getWritableDatabase(), message);
    }

    private long insertMessage(SQLiteDatabase db, ChatMessage message) {
        ContentValues v = new ContentValues();
        v.put(MSG_USER_ID, message.getUserId());
        v.put(MSG_KOS_ID, message.getKosId());
        v.put(MSG_SENDER, message.getSender());
        v.put(MSG_BODY, message.getBody());
        v.put(MSG_SENT_AT, now());
        // The tenant has obviously read their own messages
        v.put(MSG_READ, message.isFromUser() ? 1 : 0);
        return db.insert(TABLE_MESSAGES, null, v);
    }

    /** The chat with the owner of one kos, oldest first. */
    public List<ChatMessage> getMessages(long userId, long kosId) {
        List<ChatMessage> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE_MESSAGES, null,
                MSG_USER_ID + " = ? AND " + MSG_KOS_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(kosId)}, null, null, MSG_ID)) {
            while (c.moveToNext()) {
                ChatMessage m = new ChatMessage();
                m.setId(c.getLong(c.getColumnIndexOrThrow(MSG_ID)));
                m.setUserId(c.getLong(c.getColumnIndexOrThrow(MSG_USER_ID)));
                m.setKosId(c.getLong(c.getColumnIndexOrThrow(MSG_KOS_ID)));
                m.setSender(c.getString(c.getColumnIndexOrThrow(MSG_SENDER)));
                m.setBody(c.getString(c.getColumnIndexOrThrow(MSG_BODY)));
                m.setSentAt(c.getString(c.getColumnIndexOrThrow(MSG_SENT_AT)));
                list.add(m);
            }
        }
        return list;
    }

    public void markChatRead(long userId, long kosId) {
        ContentValues v = new ContentValues();
        v.put(MSG_READ, 1);
        getWritableDatabase().update(TABLE_MESSAGES, v, MSG_USER_ID + " = ? AND " + MSG_KOS_ID + " = ? AND "
                + MSG_READ + " = 0", new String[]{String.valueOf(userId), String.valueOf(kosId)});
    }

    public int countUnreadMessages(long userId) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + TABLE_MESSAGES
                + " WHERE " + MSG_USER_ID + " = ? AND " + MSG_READ + " = 0", new String[]{String.valueOf(userId)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    /** One row per kos the user has chatted with, latest conversation first. */
    public List<Conversation> getConversations(long userId) {
        List<Conversation> list = new ArrayList<>();
        String sql = "SELECT m." + MSG_KOS_ID + ", k." + KOS_NAME + ", k." + KOS_OWNER_NAME + ", k." + KOS_COLOR
                + ", m." + MSG_BODY + ", m." + MSG_SENDER + ", m." + MSG_SENT_AT
                + ", (SELECT COUNT(*) FROM " + TABLE_MESSAGES + " u WHERE u." + MSG_USER_ID + " = m." + MSG_USER_ID
                + " AND u." + MSG_KOS_ID + " = m." + MSG_KOS_ID + " AND u." + MSG_READ + " = 0)"
                + " FROM " + TABLE_MESSAGES + " m JOIN " + TABLE_KOS + " k ON k." + KOS_ID + " = m." + MSG_KOS_ID
                + " WHERE m." + MSG_ID + " IN (SELECT MAX(" + MSG_ID + ") FROM " + TABLE_MESSAGES
                + " WHERE " + MSG_USER_ID + " = ? GROUP BY " + MSG_KOS_ID + ")"
                + " ORDER BY m." + MSG_ID + " DESC";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                Conversation conv = new Conversation();
                conv.kosId = c.getLong(0);
                conv.kosName = c.getString(1);
                conv.ownerName = c.getString(2);
                conv.kosColorIndex = c.getInt(3);
                conv.lastMessage = c.getString(4);
                conv.lastFromUser = ChatMessage.FROM_USER.equals(c.getString(5));
                conv.lastSentAt = c.getString(6);
                conv.unread = c.getInt(7);
                list.add(conv);
            }
        }
        return list;
    }

    // =====================================================================
    //  REVIEWS
    // =====================================================================

    /** Reviews of one kos, newest first. */
    public List<Review> getReviews(long kosId) {
        List<Review> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE_REVIEWS, null, REVIEW_KOS_ID + " = ?",
                new String[]{String.valueOf(kosId)}, null, null, REVIEW_DATE + " DESC, " + REVIEW_ID + " DESC")) {
            while (c.moveToNext()) {
                Review r = new Review();
                r.setId(c.getLong(c.getColumnIndexOrThrow(REVIEW_ID)));
                r.setKosId(c.getLong(c.getColumnIndexOrThrow(REVIEW_KOS_ID)));
                r.setUserId(c.getLong(c.getColumnIndexOrThrow(REVIEW_USER_ID)));
                r.setAuthor(c.getString(c.getColumnIndexOrThrow(REVIEW_AUTHOR)));
                r.setRating(c.getInt(c.getColumnIndexOrThrow(REVIEW_RATING)));
                r.setCleanliness(c.getInt(c.getColumnIndexOrThrow(REVIEW_CLEANLINESS)));
                r.setSafety(c.getInt(c.getColumnIndexOrThrow(REVIEW_SAFETY)));
                r.setComfort(c.getInt(c.getColumnIndexOrThrow(REVIEW_COMFORT)));
                r.setValue(c.getInt(c.getColumnIndexOrThrow(REVIEW_VALUE)));
                r.setComment(c.getString(c.getColumnIndexOrThrow(REVIEW_COMMENT)));
                r.setDate(c.getString(c.getColumnIndexOrThrow(REVIEW_DATE)));
                list.add(r);
            }
        }
        return list;
    }

    /** Averages of every review of one kos (overall and the four aspects). */
    public ReviewSummary getReviewSummary(long kosId) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*), AVG(" + REVIEW_RATING + "), AVG("
                + REVIEW_CLEANLINESS + "), AVG(" + REVIEW_SAFETY + "), AVG(" + REVIEW_COMFORT + "), AVG("
                + REVIEW_VALUE + ") FROM " + TABLE_REVIEWS + " WHERE " + REVIEW_KOS_ID + " = ?",
                new String[]{String.valueOf(kosId)})) {
            c.moveToFirst();
            return new ReviewSummary(c.getInt(0), c.getDouble(1), c.getDouble(2), c.getDouble(3),
                    c.getDouble(4), c.getDouble(5));
        }
    }

    /** A tenant may review a kos once, after moving in. */
    public boolean canReview(long userId, long kosId) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT 1 FROM " + TABLE_BOOKINGS
                        + " WHERE " + BOOK_USER_ID + " = ? AND " + BOOK_KOS_ID + " = ? AND " + BOOK_STATUS + " = ?"
                        + " AND NOT EXISTS (SELECT 1 FROM " + TABLE_REVIEWS + " WHERE " + REVIEW_USER_ID + " = ? AND "
                        + REVIEW_KOS_ID + " = ?)",
                new String[]{String.valueOf(userId), String.valueOf(kosId), Booking.STATUS_ACTIVE,
                        String.valueOf(userId), String.valueOf(kosId)})) {
            return c.moveToFirst();
        }
    }

    public boolean hasReviewed(long userId, long kosId) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT 1 FROM " + TABLE_REVIEWS + " WHERE "
                + REVIEW_USER_ID + " = ? AND " + REVIEW_KOS_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(kosId)})) {
            return c.moveToFirst();
        }
    }

    /** Saves the review and updates the kos rating to the new average, in one transaction. */
    public long addReview(Review review) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            // One review per tenant and kos, also when Post is tapped twice
            if (!canReview(review.getUserId(), review.getKosId())) {
                return -1;
            }
            ContentValues v = new ContentValues();
            v.put(REVIEW_KOS_ID, review.getKosId());
            v.put(REVIEW_USER_ID, review.getUserId());
            v.put(REVIEW_AUTHOR, review.getAuthor());
            v.put(REVIEW_RATING, review.getRating());
            v.put(REVIEW_CLEANLINESS, review.getCleanliness());
            v.put(REVIEW_SAFETY, review.getSafety());
            v.put(REVIEW_COMFORT, review.getComfort());
            v.put(REVIEW_VALUE, review.getValue());
            v.put(REVIEW_COMMENT, review.getComment());
            v.put(REVIEW_DATE, new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
            long id = db.insert(TABLE_REVIEWS, null, v);
            if (id == -1) {
                return -1;
            }
            db.execSQL("UPDATE " + TABLE_KOS + " SET " + KOS_RATING + " = (SELECT ROUND(AVG(" + REVIEW_RATING
                    + "), 1) FROM " + TABLE_REVIEWS + " WHERE " + REVIEW_KOS_ID + " = ?) WHERE " + KOS_ID + " = ?",
                    new Object[]{review.getKosId(), review.getKosId()});
            db.setTransactionSuccessful();
            return id;
        } finally {
            db.endTransaction();
        }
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
