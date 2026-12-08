package com.example.kosku;

import android.content.Intent;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Interpolator;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.util.Motion;
import com.example.kosku.util.SystemBars;

/**
 * Opening screen. After 1.2 seconds it always goes to Home: guests can browse,
 * and a saved session (SharedPreferences) keeps a returning user signed in.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openNextScreen = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_splash);

        // Opening moment: the blue tile grows in and the house rises into it (animated vector),
        // then the name and tagline lift in underneath
        Drawable logo = ((ImageView) findViewById(R.id.logoContainer)).getDrawable();
        if (logo instanceof Animatable) {
            ((Animatable) logo).start();
        }
        View name = findViewById(R.id.tvAppName);
        View tagline = findViewById(R.id.tvTagline);
        Interpolator settle = Motion.emphasized(this);
        float rise = 14 * getResources().getDisplayMetrics().density;
        for (View view : new View[] {name, tagline}) {
            view.setAlpha(0f);
            view.setTranslationY(rise);
        }
        name.animate().alpha(1f).translationY(0f).setStartDelay(320).setDuration(520)
                .setInterpolator(settle).start();
        tagline.animate().alpha(1f).translationY(0f).setStartDelay(440).setDuration(520)
                .setInterpolator(settle).start();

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
        // Cross-fade into Home instead of the sliding screen transition
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openNextScreen);
        super.onDestroy();
    }
}
