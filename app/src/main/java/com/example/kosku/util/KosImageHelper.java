package com.example.kosku.util;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageView;

import com.example.kosku.R;

/**
 * Shows the kos image.
 * If res/drawable has a photo named "kos_<id>" (e.g. kos_1.jpg), that photo is used.
 * Otherwise a building illustration on a colored gradient is shown.
 */
public final class KosImageHelper {

    private static final int[][] PALETTE = {
            {0xFF2F7D66, 0xFF1E5B4F}, // green
            {0xFFF0B45A, 0xFFD9822B}, // amber
            {0xFF4A7FB5, 0xFF2C5A8A}, // blue
            {0xFFD9785C, 0xFFB5523A}, // terracotta
            {0xFF8C6BB1, 0xFF634A8A}, // purple
            {0xFF3AA6A0, 0xFF23787A}, // teal
    };

    private KosImageHelper() { }

    public static void bind(ImageView view, long kosId, int colorIndex, int illustrationPaddingDp) {
        Context context = view.getContext();
        int photoRes = context.getResources().getIdentifier(
                "kos_" + kosId, "drawable", context.getPackageName());

        if (photoRes != 0) {
            view.setBackground(null);
            view.setPadding(0, 0, 0, 0);
            view.setScaleType(ImageView.ScaleType.CENTER_CROP);
            view.setImageResource(photoRes);
        } else {
            int[] colors = PALETTE[Math.abs(colorIndex) % PALETTE.length];
            GradientDrawable gradient = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, colors);
            int padding = Math.round(illustrationPaddingDp * context.getResources().getDisplayMetrics().density);
            view.setBackground(gradient);
            view.setPadding(padding, padding, padding, 0);
            view.setScaleType(ImageView.ScaleType.FIT_END);
            view.setImageResource(R.drawable.illus_kos);
        }
    }
}
