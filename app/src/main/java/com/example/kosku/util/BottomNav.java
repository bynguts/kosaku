package com.example.kosku.util;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kosku.BookingListActivity;
import com.example.kosku.FavoriteActivity;
import com.example.kosku.MainActivity;
import com.example.kosku.ProfileActivity;
import com.example.kosku.R;
import com.example.kosku.SearchActivity;

/**
 * Floating bottom navigation shared by the five main screens.
 * Each tab is its own Activity, opened with an explicit Intent.
 * Home stays at the bottom of the back stack, so Back from any other tab returns to Home.
 */
public final class BottomNav {

    public static final int HOME = 0;
    public static final int SEARCH = 1;
    public static final int SAVED = 2;
    public static final int BOOKINGS = 3;
    public static final int PROFILE = 4;

    private static final int[] ITEM_IDS = {
            R.id.navHome, R.id.navSearch, R.id.navSaved, R.id.navBookings, R.id.navProfile};
    private static final Class<?>[] SCREENS = {
            MainActivity.class, SearchActivity.class, FavoriteActivity.class,
            BookingListActivity.class, ProfileActivity.class};

    private BottomNav() { }

    /**
     * Marks the current tab, wires the tab clicks, and lifts the bar above the system navigation bar.
     * scrollingContent gets enough bottom padding to scroll clear of the floating bar.
     */
    public static void setup(Activity activity, int current, View scrollingContent) {
        View bar = activity.findViewById(R.id.bottomNav);
        for (int i = 0; i < ITEM_IDS.length; i++) {
            View item = activity.findViewById(ITEM_IDS[i]);
            item.setSelected(i == current);
            final int target = i;
            item.setOnClickListener(v -> open(activity, current, target));
        }

        int barBottom = bar.getPaddingBottom();
        int contentBottom = scrollingContent == null ? 0 : scrollingContent.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(bar, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), barBottom + bars.bottom);
            if (scrollingContent != null) {
                int barHeight = dp(activity, 84);
                scrollingContent.setPadding(scrollingContent.getPaddingLeft(), scrollingContent.getPaddingTop(),
                        scrollingContent.getPaddingRight(), contentBottom + barHeight + bars.bottom);
                if (scrollingContent instanceof ViewGroup) {
                    ((ViewGroup) scrollingContent).setClipToPadding(false);
                }
            }
            return insets;
        });
    }

    private static void open(Activity activity, int current, int target) {
        if (target == current) {
            return;
        }
        Intent intent = new Intent(activity, SCREENS[target]);
        if (target == HOME) {
            // Go back to the existing Home instead of stacking a new one
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        activity.startActivity(intent);
        if (current != HOME) {
            activity.finish();
        }
        activity.overridePendingTransition(R.anim.nav_fade_in, R.anim.nav_hold);
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
