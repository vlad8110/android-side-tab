package dev.vlad.socialmenu;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import java.util.Collections;

/** The same visible grip on the resting edge tab and on the moving drawer. */
final class EdgeHandle extends View {
    // The drawer is anchored to a physical edge, including in right-to-left locales.
    @SuppressLint("RtlHardcoded") static final int DOCK_EDGE = Gravity.RIGHT;
    @SuppressLint("RtlHardcoded") static final int GRIP_EDGE = Gravity.LEFT;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;

    EdgeHandle(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
    }

    @Override protected void onDraw(Canvas canvas) {
        float right = getWidth(), height = getHeight(), radius = 10 * density;
        boolean mono = TabletAppearance.eInk(getContext()) || TabletAppearance.monochrome(getContext());
        boolean alerts = NotificationTracker.hasCardAlerts(getContext());
        float left = right - 16 * density;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(mono ? Color.WHITE : 0x5579888d);
        canvas.drawRoundRect(left, 0, right + radius, height, radius, radius, paint);
        if (mono) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(density);
            paint.setColor(Color.BLACK);
            canvas.drawRoundRect(left, 0, right + radius, height, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        paint.setColor(mono ? (alerts ? Color.BLACK : 0xff888888) : (alerts ? 0xffef4d56 : 0xaac4d0d4));
        canvas.drawRoundRect(right - (mono && alerts ? 11 : 10) * density, 16 * density,
                right - (mono && alerts ? 7 : 8) * density, height - 16 * density, density, density, paint);
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, w, h)));
    }
}
