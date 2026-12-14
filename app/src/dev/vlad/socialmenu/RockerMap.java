package dev.vlad.socialmenu;

import android.content.Context;
import android.os.Build;
import android.view.Display;

/** Coordinates along the right edge in the panel's natural rotation, from top to bottom. */
final class RockerMap {
    private final Context context;
    final String profile;
    final float suggested;
    final boolean fold8;

    RockerMap(Context context) {
        this.context = context;
        Display.Mode mode = context.getDisplay().getMode();
        int width = mode.getPhysicalWidth(), height = mode.getPhysicalHeight();
        fold8 = Build.MODEL.startsWith("SM-F971");
        // Samsung Fold8 user manual pp. 6–7: center of rocker relative to illuminated panel.
        boolean cover = width < height;
        profile = fold8 ? (cover ? "fold8-cover" : "fold8-inner") : "panel-" + width + "x" + height;
        suggested = fold8 ? (cover ? .174f : .173f) : .30f;
    }

    float position() {
        return context.getSharedPreferences("rocker-alignment", 0).getFloat(profile, suggested);
    }

    void save(float position) {
        context.getSharedPreferences("rocker-alignment", 0).edit().putFloat(profile, position).apply();
    }
}
