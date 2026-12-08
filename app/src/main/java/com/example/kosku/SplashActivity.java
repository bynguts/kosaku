package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.util.SystemBars;

/**
 * Opening screen. After 1.2 seconds it always goes to Home: guests can browse,
 * and a saved session (SharedPreferences) keeps a returning user signed in.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1200;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openNextScreen = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_splash);

        // Small animation: the logo settles in and the text fades in
        View logo = findViewById(R.id.logoContainer);
        logo.setScaleX(0.85f);
        logo.setScaleY(0.85f);
        logo.setAlpha(0f);
        logo.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(420)
                .setInterpolator(new DecelerateInterpolator(2f)).start();

        View name = findViewById(R.id.tvAppName);
        View tagline = findViewById(R.id.tvTagline);
        name.setAlpha(0f);
        tagline.setAlpha(0f);
        name.animate().alpha(1f).setStartDelay(250).setDuration(400).start();
        tagline.animate().alpha(1f).setStartDelay(400).setDuration(400).start();

        handler.postDelayed(openNextScreen, SPLASH_DELAY_MS);
    }

    private void openNextScreen() {
        // Drop a session whose user no longer exists (for example after clearing the database)
        SessionManager session = new SessionManager(this);
        if (session.isLoggedIn()
                && DatabaseHelper.getInstance(this).getUserById(session.getUserId()) == null) {
            session.logout();
        }
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openNextScreen);
        super.onDestroy();
    }
}
