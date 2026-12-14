package dev.vlad.socialmenu;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;

final class WallpaperCard extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final boolean usePhoto, floatingMatch, docked;
    final boolean systemWallpaper, solidDark, eInk;
    private final float radius, stroke;

    WallpaperCard(Context context) { this(context, false); }

    WallpaperCard(Context context, boolean floating) {
        docked = floating;
        WallpaperSource.Mode mode = WallpaperSource.mode(context);
        eInk = TabletAppearance.eInk(context);
        solidDark = TabletAppearance.monochrome(context) || mode == WallpaperSource.Mode.SOLID;
        boolean match = mode == WallpaperSource.Mode.MATCH;
        usePhoto = !eInk && !solidDark && !match;
        floatingMatch = !eInk && floating && match;
        systemWallpaper = !eInk && !floating && !solidDark && match && WallpaperSource.supported(context);
        if (!eInk && !solidDark && !systemWallpaper) WallpaperSource.register(context, this);
        stroke = context.getResources().getDisplayMetrics().density;
        radius = 22 * stroke;
    }

    @Override public void draw(Canvas canvas) {
        RectF bounds = new RectF(getBounds());
        Path clip = new Path();
        RectF outline = new RectF(bounds);
        if (docked) outline.right += radius + stroke;
        clip.addRoundRect(outline, radius, radius, Path.Direction.CW);
        int checkpoint = canvas.save();
        canvas.clipPath(clip);
        Bitmap photo = usePhoto ? WallpaperSource.current() : null;
        if (eInk) canvas.drawColor(Color.WHITE);
        else if (solidDark) canvas.drawColor(0xff181818);
        else if (systemWallpaper) canvas.drawColor(0xaa000000);
        else if (floatingMatch) WallpaperSource.drawMatch(canvas, bounds, paint);
        else {
            int tint = WallpaperSource.color();
            // Keep only a trace of Android's wallpaper colors on the black default card.
            canvas.drawColor(photo == null
                    ? Color.rgb(Color.red(tint)/12, Color.green(tint)/12, Color.blue(tint)/12)
                    : tint);
        }

        if (photo != null) {
            float scale = Math.max(bounds.width()/photo.getWidth(), bounds.height()/photo.getHeight());
            float w = photo.getWidth()*scale, h = photo.getHeight()*scale;
            RectF destination = new RectF(bounds.centerX()-w/2, bounds.centerY()-h/2,
                    bounds.centerX()+w/2, bounds.centerY()+h/2);
            canvas.drawBitmap(photo, null, destination, paint);
            canvas.drawColor(0x33000000);
        }
        canvas.restoreToCount(checkpoint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(eInk ? 2 * stroke : stroke);
        paint.setColor(eInk ? Color.BLACK : systemWallpaper ? 0xff858585 : 0xff666666);
        outline.inset(paint.getStrokeWidth()/2,paint.getStrokeWidth()/2);
        canvas.drawRoundRect(outline, radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter filter) {}
    @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
