package dev.vlad.socialmenu;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Insets;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.provider.Settings;
import android.view.*;

/** A transient visual echo of a mapped hardware shortcut. It never receives input. */
final class TriggerPulse {
    private WindowManager manager;
    private View pulse;
    private final Runnable hide = this::clear;

    void show(Window host, boolean floating, RockerKey key) {
        render(host, floating, key, new RockerMap(host.getContext()).position(), false);
    }

    void preview(Window host, float position) {
        render(host, false, RockerKey.UNKNOWN, position, true);
    }

    private void render(Window host, boolean floating, RockerKey key, float fraction, boolean preview) {
        if (!preview) clear();
        Context context = host.getContext();
        boolean global = floating || Settings.canDrawOverlays(context);
        if (preview && pulse != null) context = pulse.getContext();
        else if (global && !floating) context = context.createWindowContext(context.getDisplay(),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null);
        WindowManager wm = context.getSystemService(WindowManager.class);
        WindowMetrics metrics = global ? wm.getMaximumWindowMetrics() : wm.getCurrentWindowMetrics();
        Rect bounds = metrics.getBounds();
        Insets safe = metrics.getWindowInsets().getInsetsIgnoringVisibility(PanelBackdrop.SAFE_AREA);
        float density = context.getResources().getDisplayMetrics().density;
        int rotation = context.getDisplay().getRotation();
        boolean horizontal = rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270;
        int span = horizontal ? bounds.width() : bounds.height();
        int length = new RockerMap(context).fold8 ? Math.round(.158f * span) : Math.round(52 * density);
        int thickness = Math.round(9 * density);
        int width = horizontal ? length : thickness, height = horizontal ? thickness : length;
        int amount = Math.round(span * fraction);
        int gap = Math.round(density);
        int x, y;
        switch (rotation) {
            case Surface.ROTATION_0:
            default: x = bounds.width() - safe.right - gap - width; y = amount - height / 2; break;
            case Surface.ROTATION_90: x = amount - width / 2; y = safe.top + gap; break;
            case Surface.ROTATION_180: x = safe.left + gap; y = bounds.height() - amount - height / 2; break;
            case Surface.ROTATION_270: x = bounds.width() - amount - width / 2; y = bounds.height() - safe.bottom - gap - height; break;
        }

        WindowManager.LayoutParams layout = new WindowManager.LayoutParams(width, height,
                global ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_APPLICATION_PANEL,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT);
        if (!global) layout.token = host.getDecorView().getWindowToken();
        layout.setTitle(preview ? "Volume rocker alignment" : "Shortcut trigger feedback");
        layout.setFitInsetsTypes(0);
        layout.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        layout.gravity = Gravity.TOP | EdgeHandle.GRIP_EDGE;
        layout.x = EdgePosition.clamp(x, 0, bounds.width() - width);
        layout.y = EdgePosition.clamp(y, 0, bounds.height() - height);
        layout.alpha = Math.min(.78f, context.getSystemService(android.hardware.input.InputManager.class)
                .getMaximumObscuringOpacityForTouch());
        if (preview && pulse != null) {
            manager.updateViewLayout(pulse, layout);
            return;
        }
        RockerView badge = new RockerView(context, key, rotation);
        try {
            wm.addView(badge, layout);
        } catch (WindowManager.BadTokenException | WindowManager.InvalidDisplayException | SecurityException unavailable) {
            return;
        }
        manager = wm;
        pulse = badge;
        if (preview) return;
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

    void clear() {
        if (pulse == null) return;
        pulse.removeCallbacks(hide);
        pulse.animate().cancel();
        manager.removeViewImmediate(pulse);
        pulse = null;
        manager = null;
    }
}
