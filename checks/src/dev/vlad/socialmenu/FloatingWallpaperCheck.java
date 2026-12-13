package dev.vlad.socialmenu;

import android.app.Instrumentation;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.SystemClock;

/** On a disposable emulator, replace a live home wallpaper while the drawable is still open. */
public final class FloatingWallpaperCheck extends Instrumentation {
    @Override public void onCreate(Bundle args) { super.onCreate(args); start(); }

    private void expect(WallpaperCard card, int upper, int lower) {
        Bitmap image = Bitmap.createBitmap(300, 300, Bitmap.Config.ARGB_8888);
        long deadline = SystemClock.elapsedRealtime() + 8000;
        try {
            do {
                runOnMainSync(() -> {
                    card.setBounds(0, 0, 300, 300);
                    card.draw(new Canvas(image));
                });
                if (matches(image.getPixel(150, 35), upper) && matches(image.getPixel(150, 265), lower))
                    return;
                SystemClock.sleep(80);
            } while (SystemClock.elapsedRealtime() < deadline);
            throw new AssertionError("Card did not follow the active wallpaper: "
                    + Integer.toHexString(image.getPixel(150, 35)) + "/"
                    + Integer.toHexString(image.getPixel(150, 265)));
        } finally { image.recycle(); }
    }

    private boolean matches(int c, int wanted) {
        if (wanted == Color.RED) return Color.red(c) > 75 && Color.blue(c) < 15;
        if (wanted == Color.BLUE) return Color.blue(c) > 75 && Color.red(c) < 15;
        return Color.green(c) > Math.max(Color.red(c), Color.blue(c)) + 12;
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        int status = 0;
        Context app = getTargetContext();
        WallpaperManager manager = WallpaperManager.getInstance(app);
        try {
            TabletSetupActivity setup = (TabletSetupActivity) startActivitySync(
                    new Intent(app, TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            Rect display = setup.getWindowManager().getMaximumWindowMetrics().getBounds();
            boolean wide = display.width() > display.height();
            WallpaperSource.setMode(app, WallpaperSource.Mode.MATCH);
            WallpaperCard card = new WallpaperCard(setup, true);
            ComponentName service = new ComponentName(getContext(), PatternWallpaper.class);
            getUiAutomation().adoptShellPermissionIdentity();
            try {
                // Emulator setup only. Drop shell privileges before checking Side Tab's rendering.
                Object ok = WallpaperManager.class.getMethod("setWallpaperComponentWithFlags",
                        ComponentName.class, int.class).invoke(manager, service, WallpaperManager.FLAG_SYSTEM);
                if (!Boolean.TRUE.equals(ok)) throw new AssertionError("Fixture was not selected");
            } finally { getUiAutomation().dropShellPermissionIdentity(); }
            expect(card, wide ? Color.RED : Color.BLUE, wide ? Color.BLUE : Color.RED);
            Bitmap other = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
            other.eraseColor(Color.GREEN);
            getUiAutomation().adoptShellPermissionIdentity();
            try { manager.setBitmap(other, null, false, WallpaperManager.FLAG_SYSTEM); }
            finally { getUiAutomation().dropShellPermissionIdentity(); other.recycle(); }
            expect(card, Color.GREEN, Color.GREEN);
            if (WallpaperSource.hasImage(app)) throw new AssertionError("Matching saved a fixed photo");
            runOnMainSync(setup::finish);
            result.putString("stream", "PASS floating artwork follows selection, orientation and replacement");
            status = -1;
        } catch (Throwable e) { result.putString("stream", "FAILED " + android.util.Log.getStackTraceString(e)); }
        finish(status, result);
    }
}
