package com.example.kosku.util;

import android.graphics.Color;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;

/**
 * Replaces EdgeToEdge.enable(this) from the template.
 * The app always uses a light theme, so the status bar icon color is set explicitly
 * (otherwise, on phones in dark mode the icons turn white on a white background).
 */
public final class SystemBars {

    private static final int NAV_LIGHT_SCRIM = 0xE6FFFFFF;
    private static final int NAV_DARK_SCRIM = 0x801B1B1B; // for Android 7, which cannot draw dark navigation icons

    private SystemBars() { }

    /** Light screens: dark status bar icons. */
    public static void enableLight(ComponentActivity activity) {
        EdgeToEdge.enable(activity,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                navigationStyle());
    }

    /** Screens with a green header or image at the top: white status bar icons. */
    public static void enableDarkTop(ComponentActivity activity) {
        EdgeToEdge.enable(activity,
                SystemBarStyle.dark(Color.TRANSPARENT),
                navigationStyle());
    }

    private static SystemBarStyle navigationStyle() {
        return SystemBarStyle.light(NAV_LIGHT_SCRIM, NAV_DARK_SCRIM);
    }
}
