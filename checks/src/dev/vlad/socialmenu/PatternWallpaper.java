package dev.vlad.socialmenu;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

public final class PatternWallpaper extends WallpaperService {
    @Override public Engine onCreateEngine() {
        return new Engine() {
            @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int w, int h) {
                Canvas canvas = holder.lockCanvas();
                if (canvas == null) return;
                try {
                    Paint paint = new Paint();
                    canvas.drawColor(w > h ? Color.BLUE : Color.RED);
                    paint.setColor(w > h ? Color.RED : Color.BLUE);
                    canvas.drawRect(0, 0, w, h / 2f, paint);
                } finally { holder.unlockCanvasAndPost(canvas); }
            }
        };
    }
}
