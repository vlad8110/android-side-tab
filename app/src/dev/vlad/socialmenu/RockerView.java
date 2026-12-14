package dev.vlad.socialmenu;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.Surface;

/** Two ends of the physical rocker, rotating together with their hardware positions. */
@android.annotation.SuppressLint("ViewConstructor") // Constructed with the triggered key, never inflated from XML.
final class RockerView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RockerKey key;
    private final int rotation;

    RockerView(Context context, RockerKey key, int rotation) {
        super(context);
        this.key = key;
        this.rotation = rotation;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override protected void onDraw(Canvas canvas) {
        boolean sideways = rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270;
        float halfWidth = (sideways ? getHeight() : getWidth()) / 2f;
        float halfLength = (sideways ? getWidth() : getHeight()) / 2f;
        canvas.save();
        canvas.translate(getWidth()/2f, getHeight()/2f);
        canvas.rotate(-90f * rotation);
        paint.setColor(0xffb8b8b8);
        canvas.drawRoundRect(-halfWidth,-halfLength,halfWidth,halfLength,halfWidth,halfWidth,paint);
        float inset = Math.max(1f, halfWidth * .17f);
        float r = halfWidth - inset;
        paint.setColor(key == RockerKey.UP ? 0xffff3045 : 0xff47474b);
        canvas.drawRoundRect(-r,-halfLength+inset,r,-inset/2,r,r,paint);
        paint.setColor(key == RockerKey.DOWN ? 0xffff3045 : 0xff47474b);
        canvas.drawRoundRect(-r,inset/2,r,halfLength-inset,r,r,paint);
        paint.setColor(0xffeeeeee);
        paint.setStrokeWidth(Math.max(1f,r*.22f));
        float mark=r*.55f, middle=halfLength/2f;
        canvas.drawLine(-mark,-middle,mark,-middle,paint);
        canvas.drawLine(0,-middle-mark,0,-middle+mark,paint);
        canvas.drawLine(-mark,middle,mark,middle,paint);
        canvas.restore();
    }
}
