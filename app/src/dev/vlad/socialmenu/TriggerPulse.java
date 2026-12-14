package dev.vlad.socialmenu;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Insets;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.FrameLayout;

/** A transient visual echo of a mapped hardware shortcut. It never receives input. */
final class TriggerPulse {
    private static final float ROCKER_FRACTION = .30f;
    private WindowManager manager;
    private View pulse;
    private final Runnable hide = this::clear;

    void show(Window host, boolean floating) {
        clear();
        Context context = host.getContext();
        WindowManager wm = context.getSystemService(WindowManager.class);
        WindowMetrics metrics = wm.getCurrentWindowMetrics();
        Rect bounds = metrics.getBounds();
        Insets safe = metrics.getWindowInsets().getInsetsIgnoringVisibility(PanelBackdrop.SAFE_AREA);
        float density = context.getResources().getDisplayMetrics().density;
        int rotation = context.getDisplay().getRotation();
        boolean horizontal = rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270;
        int length = Math.round(38 * density), thickness = Math.round(10 * density);
        int width = horizontal ? length : thickness, height = horizontal ? thickness : length;
        int amount = Math.round((horizontal ? bounds.width() : bounds.height()) * ROCKER_FRACTION);
        int gap = Math.round(3 * density);
        int x, y;
        switch (rotation) {
            case Surface.ROTATION_0:
            default: x = bounds.width() - safe.right - gap - width; y = amount - height / 2; break;
            case Surface.ROTATION_90: x = amount - width / 2; y = safe.top + gap; break;
            case Surface.ROTATION_180: x = safe.left + gap; y = bounds.height() - amount - height / 2; break;
            case Surface.ROTATION_270: x = bounds.width() - amount - width / 2; y = bounds.height() - safe.bottom - gap - height; break;
        }

        FrameLayout badge = new FrameLayout(context);
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        badge.setBackground(pill(0xff292929, thickness));
        View shine = new View(context);
        shine.setBackground(pill(0xffeeeeee, thickness));
        int line = Math.max(1, Math.round(3 * density)), span = Math.round(25 * density);
        badge.addView(shine, new FrameLayout.LayoutParams(horizontal ? span : line,
                horizontal ? line : span, Gravity.CENTER));

        WindowManager.LayoutParams layout = new WindowManager.LayoutParams(width, height,
                floating ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_APPLICATION_PANEL,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT);
        if (!floating) layout.token = host.getDecorView().getWindowToken();
        layout.setTitle("Shortcut trigger feedback");
        layout.setFitInsetsTypes(0);
        layout.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        layout.gravity = Gravity.TOP | EdgeHandle.GRIP_EDGE;
        layout.x = EdgePosition.clamp(x, safe.left, bounds.width() - safe.right - width);
        layout.y = EdgePosition.clamp(y, safe.top, bounds.height() - safe.bottom - height);
        layout.alpha = Math.min(.78f, context.getSystemService(android.hardware.input.InputManager.class)
                .getMaximumObscuringOpacityForTouch());
        try {
            wm.addView(badge, layout);
        } catch (WindowManager.BadTokenException | WindowManager.InvalidDisplayException | SecurityException unavailable) {
            return;
        }
        manager = wm;
        pulse = badge;
        if (ValueAnimator.areAnimatorsEnabled()) {
            badge.setScaleX(.65f);
            badge.setScaleY(.65f);
            badge.animate().scaleX(1).scaleY(1).setDuration(125).start();
            badge.postDelayed(() -> {
                if (pulse == badge) badge.animate().alpha(0).setDuration(180).start();
            }, 480);
        }
        badge.postDelayed(hide, 700);
    }

    private static GradientDrawable pill(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    void clear() {
        if (pulse == null) return;
        pulse.removeCallbacks(hide);
        pulse.animate().cancel();
        manager.removeViewImmediate(pulse);
        pulse = null;
        manager = null;
    }
}
