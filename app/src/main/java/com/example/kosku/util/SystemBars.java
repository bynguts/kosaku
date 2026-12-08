package com.example.kosku.util;

import android.graphics.Color;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;

/**
 * Pengganti EdgeToEdge.enable(this) dari template.
 * Aplikasi ini selalu bertema terang, jadi warna ikon status bar diatur manual
 * (kalau tidak, di HP yang memakai dark mode ikonnya jadi putih di atas latar putih).
 */
public final class SystemBars {

    private static final int NAV_LIGHT_SCRIM = 0xE6FFFFFF;
    private static final int NAV_DARK_SCRIM = 0x801B1B1B; // untuk Android 7 yang belum bisa ikon navigasi gelap

    private SystemBars() { }

    /** Layar berlatar terang: ikon status bar gelap. */
    public static void enableLight(ComponentActivity activity) {
        EdgeToEdge.enable(activity,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                navigationStyle());
    }

    /** Layar dengan header hijau / gambar di paling atas: ikon status bar putih. */
    public static void enableDarkTop(ComponentActivity activity) {
        EdgeToEdge.enable(activity,
                SystemBarStyle.dark(Color.TRANSPARENT),
                navigationStyle());
    }

    private static SystemBarStyle navigationStyle() {
        return SystemBarStyle.light(NAV_LIGHT_SCRIM, NAV_DARK_SCRIM);
    }
}
