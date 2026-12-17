package dev.vlad.socialmenu;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;

final class WallpaperCard extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final boolean docked;
    final boolean eInk;
    private final Context app;
    private boolean showPhoto;
    private final float radius, stroke;

    WallpaperCard(Context context) { this(context, false); }

    WallpaperCard(Context context, boolean floating) {
        docked = floating;
        app=context.getApplicationContext();
        eInk = TabletAppearance.eInk(context);
        showPhoto=WallpaperSource.usePhoto(app);
        if (!eInk) WallpaperSource.register(context, this);
        stroke = context.getResources().getDisplayMetrics().density;
        radius = 22 * stroke;
    }

    void refreshPhoto(){
        showPhoto=WallpaperSource.usePhoto(app);
        invalidateSelf();
    }

    @Override public void draw(Canvas canvas) {
        RectF bounds = new RectF(getBounds());
        Path clip = new Path();
        RectF outline = new RectF(bounds);
        if (docked) outline.right += radius + stroke;
        clip.addRoundRect(outline, radius, radius, Path.Direction.CW);
        int checkpoint = canvas.save();
        canvas.clipPath(clip);
        if (eInk) canvas.drawColor(Color.WHITE);
        else {
            canvas.drawColor(Color.BLACK);
            if (showPhoto) WallpaperSource.draw(canvas, bounds, paint);
        }
        canvas.restoreToCount(checkpoint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(eInk ? 2 * stroke : stroke);
        paint.setColor(eInk ? Color.BLACK : 0xff666666);
        outline.inset(paint.getStrokeWidth()/2,paint.getStrokeWidth()/2);
        canvas.drawRoundRect(outline, radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter filter) {}
    @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
