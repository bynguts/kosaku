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
            {0xFF3D63FF, 0xFF1F4BFF}, // blue
            {0xFF2A2C33, 0xFF0E0F12}, // ink
            {0xFF5B7CFA, 0xFF3047C9}, // indigo
            {0xFF3E8E63, 0xFF17703A}, // green
            {0xFF6B7280, 0xFF3F4451}, // slate
            {0xFF2F9AA8, 0xFF1D6E7A}, // teal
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
