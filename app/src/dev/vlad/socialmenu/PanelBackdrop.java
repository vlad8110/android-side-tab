package dev.vlad.socialmenu;

import android.content.Context;
import android.graphics.*;
import android.view.Gravity;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

/** The backdrop extends under system bars. Only the interactive card is inset. */
final class PanelBackdrop extends FrameLayout {
    static final int SAFE_AREA = WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout();
    private final Paint paint = new Paint(Paint.DITHER_FLAG);
    private final WallpaperCard background;
    private Shader upper, lower;

    public PanelBackdrop(Context context) {
        super(context);
        background = new WallpaperCard(context);
        setWillNotDraw(false);
        setOnApplyWindowInsetsListener((view, insets) -> {
            Insets safe = insets.getInsetsIgnoringVisibility(SAFE_AREA);
            setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
    }

    boolean showsWallpaper() { return background.systemWallpaper; }

    void addPanel(MenuPanel owner, LinearLayout card) {
        card.setBackground(background);
        // Dismiss only a tap outside the card, including when the grid has empty slots.
        setOnClickListener(v -> owner.finish());
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.setClickable(true);
        card.setFocusable(false);
        card.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.setTag("side-tab-panel");
        LayoutParams layout = new LayoutParams(owner.panelWidth(), owner.panelHeight(),
                Gravity.END | Gravity.CENTER_VERTICAL);
        layout.setMarginEnd(owner.dp(8));
        addView(card, layout);
        if(owner.hasReturnHandle()){
            LayoutParams handle=new LayoutParams(owner.dp(48),owner.dp(48),Gravity.END|Gravity.CENTER_VERTICAL);
            handle.setMarginEnd(owner.dp(8)+owner.panelWidth());
            addView(owner.returnHandle(),handle);
        }
    }

    private static Shader glow(int color, float x, float y, float width, float height, float angle) {
        RadialGradient shader = new RadialGradient(0, 0, 1, color, color & 0x00ffffff,
                Shader.TileMode.CLAMP);
        Matrix matrix = new Matrix();
        matrix.setScale(width, height);
        matrix.postRotate(angle);
        matrix.postTranslate(x, y);
        shader.setLocalMatrix(matrix);
        return shader;
    }

    @Override protected void onSizeChanged(int w, int h, int oldWidth, int oldHeight) {
        if (w <= 0 || h <= 0 || background.solidDark || background.eInk) return;
        if (background.systemWallpaper) {
            // Help white system icons remain visible even over a very bright sky.
            upper = new LinearGradient(0, 0, 0, h,
                    new int[]{0x86000000, 0x24000000, 0x24000000, 0x86000000},
                    new float[]{0, .12f, .88f, 1}, Shader.TileMode.CLAMP);
        } else {
            upper = glow(0xff0e1526, .28f*w, .15f*h, .57f*w, .19f*h, -7);
            lower = glow(0xff35091e, .52f*w, h, .83f*w, .27f*h, 0);
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (background.eInk) {
            canvas.drawColor(Color.WHITE);
            return;
        }
        if (background.solidDark) {
            canvas.drawColor(0xbf000000);
            return;
        }
        if (!background.systemWallpaper) canvas.drawColor(0xff040102);
        paint.setShader(upper);
        canvas.drawPaint(paint);
        if (lower != null) {
            paint.setShader(lower);
            canvas.drawPaint(paint);
        }
    }
}
