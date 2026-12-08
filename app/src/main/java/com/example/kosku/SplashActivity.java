package com.example.kosku;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;

/** Layar pembuka. Setelah 1,2 detik pindah ke Beranda (kalau sudah login) atau ke Login. */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1200;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openNextScreen = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_splash);

        // Animasi kecil: logo membesar + teks muncul perlahan
        View logo = findViewById(R.id.logoContainer);
        logo.setScaleX(0.6f);
        logo.setScaleY(0.6f);
        logo.setAlpha(0f);
        logo.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(500).start();

        View name = findViewById(R.id.tvAppName);
        View tagline = findViewById(R.id.tvTagline);
        name.setAlpha(0f);
        tagline.setAlpha(0f);
        name.animate().alpha(1f).setStartDelay(250).setDuration(400).start();
        tagline.animate().alpha(0.8f).setStartDelay(400).setDuration(400).start();

        handler.postDelayed(openNextScreen, SPLASH_DELAY_MS);
    }

    private void openNextScreen() {
        SessionManager session = new SessionManager(this);
        boolean loggedIn = session.isLoggedIn()
                && DatabaseHelper.getInstance(this).getUserById(session.getUserId()) != null;

        Intent intent = new Intent(this, loggedIn ? MainActivity.class : LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openNextScreen);
        super.onDestroy();
    }
}
