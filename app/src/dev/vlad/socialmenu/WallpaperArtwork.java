package dev.vlad.socialmenu;

import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.view.WindowManager;

/** Reads only drawable resources the current home wallpaper service explicitly shares. */
final class WallpaperArtwork {
    private static final String ARRAY = "dev.vlad.socialmenu.artwork";
    final Bitmap bitmap;
    private final String key;

    private WallpaperArtwork(String key, Bitmap bitmap) {
        this.key = key;
        this.bitmap = bitmap;
    }

    static WallpaperArtwork refresh(Context app, WallpaperArtwork previous) {
        try {
            WallpaperInfo active = WallpaperManager.getInstance(app).getWallpaperInfo();
            if (active == null) return null;
            PackageManager pm = app.getPackageManager();
            ServiceInfo service = pm.getServiceInfo(active.getComponent(), PackageManager.GET_META_DATA);
            int id = service.metaData == null ? 0 : service.metaData.getInt(ARRAY);
            if (id == 0) return null;
            Rect display = app.getSystemService(WindowManager.class).getMaximumWindowMetrics().getBounds();
            if (display.isEmpty()) return null;
            String key = active.getComponent().flattenToString() + "/" + service.applicationInfo.sourceDir
                    + "/" + display.width() + "x" + display.height();
            if (previous != null && key.equals(previous.key)) return previous;
            Resources res = pm.getResourcesForApplication(service.applicationInfo);
            Bitmap image = bestFit(res, id, display.width() / (double) display.height());
            return image == null ? null : new WallpaperArtwork(key, image);
        } catch (PackageManager.NameNotFoundException | RuntimeException unavailable) {
            return null;
        }
    }

    private static Bitmap bestFit(Resources res, int arrayId, double aspect) {
        int best = 0, size = 0;
        double error = Double.POSITIVE_INFINITY;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        options.inScaled = false;
        TypedArray images = res.obtainTypedArray(arrayId);
        try {
            for (int i = 0; i < Math.min(8, images.length()); i++) {
                int id = images.getResourceId(i, 0);
                if (id == 0) continue;
                BitmapFactory.decodeResource(res, id, options);
                int w = options.outWidth, h = options.outHeight;
                if (w <= 0 || h <= 0 || Math.max(w, h) > 8192) continue;
                double distance = Math.abs(Math.log(w / (h * aspect)));
                if (distance < error) {
                    best = id;
                    size = Math.max(w, h);
                    error = distance;
                }
            }
        } finally { images.recycle(); }
        if (best == 0) return null;
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (size > 1440 * options.inSampleSize) options.inSampleSize *= 2;
        return BitmapFactory.decodeResource(res, best, options);
    }
}
