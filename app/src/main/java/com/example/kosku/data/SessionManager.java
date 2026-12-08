package com.example.kosku.data;

import android.content.Context;
import android.content.SharedPreferences;

/** Menyimpan user yang sedang login di SharedPreferences. */
public class SessionManager {

    private static final String PREF_NAME = "kosku_session";
    private static final String KEY_USER_ID = "user_id";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void login(long userId) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply();
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    public boolean isLoggedIn() {
        return getUserId() != -1;
    }

    public void logout() {
        prefs.edit().remove(KEY_USER_ID).apply();
    }
}
