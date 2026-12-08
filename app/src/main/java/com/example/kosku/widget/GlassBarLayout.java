package com.example.kosku.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;

/**
 * A LinearLayout with a frosted-glass look: the content behind it shows through, blurred.
 *
 * Android has no built-in "blur what is behind this view", so this view does it itself:
 * when the screen scrolls or changes, it draws the screen content into a small bitmap
 * (1/6 of the size), blurs that bitmap, and paints it as its own background. The
 * translucent white background drawable is drawn on top, which gives the frosted tint.
 * Small bitmap + a cheap box blur keeps it fast, and it works on every Android version.
 */
public class GlassBarLayout extends LinearLayout {

    private static final float SCALE = 1f / 6f; // backdrop is captured at 1/6 size
    private static final int BLUR_RADIUS = 4;   // in captured pixels (about 24 px on screen)

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Matrix shaderMatrix = new Matrix();
    private final RectF bounds = new RectF();
    private final int[] location = new int[2];
    private final int[] backdropLocation = new int[2];
    private final float cornerRadius;

    private View backdrop;
    private Bitmap bitmap;
    private Canvas bitmapCanvas;
    private int[] pixels;
    private boolean capturing;
    private boolean dirty = true;

    private final ViewTreeObserver.OnScrollChangedListener onScroll = () -> dirty = true;
    private final ViewTreeObserver.OnGlobalLayoutListener onLayout = () -> dirty = true;
    private final ViewTreeObserver.OnPreDrawListener onPreDraw = () -> {
        if (dirty) {
            dirty = false;
            captureBackdrop();
            invalidate(); // redraw once with the new backdrop
        }
        return true;
    };

    public GlassBarLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        setWillNotDraw(false);
        cornerRadius = 36 * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        backdrop = getRootView().findViewById(android.R.id.content);
        ViewTreeObserver observer = getViewTreeObserver();
        observer.addOnScrollChangedListener(onScroll);
        observer.addOnGlobalLayoutListener(onLayout);
        observer.addOnPreDrawListener(onPreDraw);
        dirty = true;
    }

    @Override
    protected void onDetachedFromWindow() {
        ViewTreeObserver observer = getViewTreeObserver();
        observer.removeOnScrollChangedListener(onScroll);
        observer.removeOnGlobalLayoutListener(onLayout);
        observer.removeOnPreDrawListener(onPreDraw);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        bounds.set(0, 0, w, h);
        if (w == 0 || h == 0) {
            return;
        }
        int bw = Math.max(1, Math.round(w * SCALE));
        int bh = Math.max(1, Math.round(h * SCALE));
        bitmap = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
        bitmapCanvas = new Canvas(bitmap);
        pixels = new int[bw * bh];
        BitmapShader shader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        shaderMatrix.setScale((float) w / bw, (float) h / bh);
        shader.setLocalMatrix(shaderMatrix);
        paint.setShader(shader);
        dirty = true;
    }

    /** Draws the screen content behind this view into the small bitmap and blurs it. */
    private void captureBackdrop() {
        if (bitmap == null || backdrop == null || capturing) {
            return;
        }
        capturing = true;
        getLocationInWindow(location);
        backdrop.getLocationInWindow(backdropLocation);
        bitmap.eraseColor(Color.WHITE);
        bitmapCanvas.save();
        bitmapCanvas.scale(SCALE, SCALE);
        bitmapCanvas.translate(-(location[0] - backdropLocation[0]), -(location[1] - backdropLocation[1]));
        try {
            backdrop.draw(bitmapCanvas);
        } catch (RuntimeException ignored) {
            // A view that cannot be drawn into a bitmap: keep the plain frosted tint
        }
        bitmapCanvas.restore();
        boxBlur(bitmap, pixels, BLUR_RADIUS);
        capturing = false;
    }

    @Override
    public void draw(Canvas canvas) {
        if (capturing) {
            return; // don't draw ourselves into our own backdrop
        }
        if (bitmap != null) {
            canvas.drawRoundRect(bounds, cornerRadius, cornerRadius, paint);
        }
        super.draw(canvas); // translucent background + the nav items
    }

    /** Two passes of a horizontal + vertical box blur, which looks close to a Gaussian blur. */
    private static void boxBlur(Bitmap bitmap, int[] px, int radius) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        bitmap.getPixels(px, 0, w, 0, 0, w, h);
        int[] tmp = new int[px.length];
        for (int pass = 0; pass < 2; pass++) {
            blurLine(px, tmp, w, h, radius, true);
            blurLine(tmp, px, w, h, radius, false);
        }
        bitmap.setPixels(px, 0, w, 0, 0, w, h);
    }

    private static void blurLine(int[] in, int[] out, int w, int h, int r, boolean horizontal) {
        int lines = horizontal ? h : w;
        int len = horizontal ? w : h;
        for (int line = 0; line < lines; line++) {
            for (int i = 0; i < len; i++) {
                int a = 0, red = 0, g = 0, b = 0, n = 0;
                for (int k = Math.max(0, i - r); k <= Math.min(len - 1, i + r); k++) {
                    int c = in[horizontal ? line * w + k : k * w + line];
                    a += c >>> 24;
                    red += (c >> 16) & 0xFF;
                    g += (c >> 8) & 0xFF;
                    b += c & 0xFF;
                    n++;
                }
                out[horizontal ? line * w + i : i * w + line] =
                        ((a / n) << 24) | ((red / n) << 16) | ((g / n) << 8) | (b / n);
            }
        }
    }
}
