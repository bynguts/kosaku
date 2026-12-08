package com.example.kosku.util;

import android.animation.ValueAnimator;
import android.content.Context;
import android.provider.Settings;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import com.example.kosku.R;

/**
 * Small, reusable animations. Every effect here explains something
 * (an action was received, a number changed, new content arrived) and all of them
 * are skipped when the phone's "Remove animations" setting is on.
 */
public final class Motion {

    public interface Formatter {
        String format(long value);
    }

    private Motion() { }

    /** False when the user turned animations off in the system settings. */
    public static boolean enabled(Context context) {
        float scale = Settings.Global.getFloat(context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        return scale > 0f;
    }

    public static Interpolator emphasized(Context context) {
        return AnimationUtils.loadInterpolator(context, R.interpolator.emphasized_decelerate);
    }

    /** A quick "got it" pulse for a toggle such as Save. */
    public static void pop(View view) {
        if (!enabled(view.getContext())) {
            return;
        }
        view.animate().cancel();
        view.setScaleX(0.72f);
        view.setScaleY(0.72f);
        view.animate().scaleX(1f).scaleY(1f).setDuration(380)
                .setInterpolator(new OvershootInterpolator(3f)).start();
    }

    /** Counts a money value from the shown number to the new one. */
    public static void countTo(TextView view, long from, long to, Formatter formatter) {
        Object running = view.getTag(R.id.tag_count_animator);
        if (running instanceof ValueAnimator) {
            ((ValueAnimator) running).cancel();
        }
        if (from == to || !enabled(view.getContext())) {
            view.setText(formatter.format(to));
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(420);
        animator.setInterpolator(emphasized(view.getContext()));
        animator.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            view.setText(formatter.format(Math.round(from + (to - from) * (double) t)));
        });
        view.setTag(R.id.tag_count_animator, animator);
        animator.start();
    }

    /** Content that was swapped (for example a filtered list) settles in from slightly below. */
    public static void refresh(View view) {
        if (!enabled(view.getContext())) {
            return;
        }
        view.animate().cancel();
        view.setAlpha(0.35f);
        view.setTranslationY(dp(view, 10));
        view.animate().alpha(1f).translationY(0f).setDuration(280)
                .setInterpolator(emphasized(view.getContext())).start();
    }

    /** Fades and lifts views in one after another (used once, when a screen opens). */
    public static void enter(View... views) {
        if (views.length == 0 || !enabled(views[0].getContext())) {
            return;
        }
        Interpolator interpolator = emphasized(views[0].getContext());
        for (int i = 0; i < views.length; i++) {
            View view = views[i];
            view.setAlpha(0f);
            view.setTranslationY(dp(view, 18));
            view.animate().alpha(1f).translationY(0f).setStartDelay(60L * i)
                    .setDuration(460).setInterpolator(interpolator).start();
        }
    }

    private static float dp(View view, int value) {
        return value * view.getResources().getDisplayMetrics().density;
    }
}
