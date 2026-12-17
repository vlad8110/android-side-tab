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
    private final WallpaperCard background;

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

    @Override protected void onDraw(Canvas canvas) {
        canvas.drawColor(background.eInk ? Color.WHITE : 0xbf000000);
    }
}
