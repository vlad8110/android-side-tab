package dev.vlad.socialmenu;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Insets;
import android.os.Bundle;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.window.OnBackInvokedDispatcher;

/** One right-edge drawer for all floating cards. Only the drawer moves during a slide. */
final class FloatingPanel extends Dialog implements MenuPanel.Host {
    private static final long SLIDE_MS = 240;
    private final TriggerPulse triggerPulse = new TriggerPulse();
    private final int handleTop;
    private FrameLayout drawer;
    private EdgeHandle handle;
    private LinearLayout content;
    private MenuPanel panel;
    private boolean closing;
    private final Runnable finishRetraction=()->{if(closing&&isShowing())dismiss();};
    private int travel;

    FloatingPanel(Context windowContext, int handleTop) {
        super(windowContext, android.R.style.Theme_Material_Dialog_NoActionBar);
        this.handleTop = handleTop;
        Window window = getWindow();
        window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
        window.setBackgroundDrawableResource(android.R.color.transparent);
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        setCanceledOnTouchOutside(true);
    }

    void open(Class<?> screen, Bundle state) {
        panel = MenuPanel.create(this, screen);
        panel.restore(state);
        panel.resume();
        show();
        if (state == null && ValueAnimator.areAnimatorsEnabled()) {
            drawer.setTranslationX(travel);
            slideTo(0, null);
        }
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, () -> panel.handleBack());
    }

    @Override public void navigate(Class<?> target,String folderId) {
        if (closing) return;
        panel.dispose();
        panel = MenuPanel.create(this, target);
        panel.folderId=folderId;
        panel.resume();
    }

    @Override public void displayPanel(LinearLayout card) {
        Window window = getWindow();
        WindowMetrics metrics = panel.getSystemService(WindowManager.class).getMaximumWindowMetrics();
        Insets safe = metrics.getWindowInsets().getInsetsIgnoringVisibility(PanelBackdrop.SAFE_AREA);
        if (drawer == null) {
            drawer = new FrameLayout(panel);
            drawer.setOnClickListener(v -> closePanel());
            drawer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            handle = new EdgeHandle(panel);
            handle.setContentDescription(panel.getString(R.string.close_drawer));
            handle.setOnClickListener(v -> closePanel());
            setContentView(drawer);
        } else {
            drawer.removeView(content);
            drawer.removeView(handle);
        }
        content = card;
        card.setTag("side-tab-panel");
        card.setBackground(new WallpaperCard(panel, true));
        card.setClickable(true);
        TabletAppearance.apply(panel, card);

        int handleWidth = panel.dp(48), handleHeight = panel.dp(64), height = panel.panelHeight();
        travel = panel.panelWidth() + safe.right;
        card.setPadding(card.getPaddingLeft(), card.getPaddingTop(),
                card.getPaddingRight() + safe.right, card.getPaddingBottom());
        FrameLayout.LayoutParams body = new FrameLayout.LayoutParams(travel, height, Gravity.TOP | EdgeHandle.DOCK_EDGE);
        drawer.addView(card, body);

        int top = EdgePosition.clamp(handleTop + (handleHeight - height) / 2, safe.top,
                metrics.getBounds().height() - safe.bottom - height);
        FrameLayout.LayoutParams grip = new FrameLayout.LayoutParams(handleWidth, handleHeight, Gravity.TOP | EdgeHandle.GRIP_EDGE);
        grip.topMargin = EdgePosition.clamp(handleTop - top, 0, height - handleHeight);
        drawer.addView(handle, grip);

        WindowManager.LayoutParams layout = window.getAttributes();
        layout.width = travel + handleWidth;
        layout.height = height;
        layout.gravity = EdgeHandle.DOCK_EDGE | Gravity.TOP;
        layout.x = 0;
        layout.y = top;
        layout.setFitInsetsTypes(0);
        layout.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        layout.windowAnimations = 0;
        window.setAttributes(layout);
    }

    private void slideTo(int target, Runnable finished) {
        drawer.animate().translationX(target).setDuration(SLIDE_MS)
                .setInterpolator(new DecelerateInterpolator()).withEndAction(finished).start();
    }

    void refreshBadges() {
        if (isShowing()) {
            handle.invalidate();
            panel.updateBadges();
        }
    }

    Class<?> saveScreen(Bundle state) {
        panel.save(state);
        return panel.screen;
    }

    void showTriggerPulse(RockerKey key) { triggerPulse.show(getWindow(), true, key); }

    boolean isRetracting() { return closing; }

    boolean showingSearch() {
        return !closing && isShowing() && panel instanceof SearchPanel;
    }

    @Override public void cancel() { closePanel(); }

    @Override public void closePanel() {
        if (closing) return;
        closing = true;
        if (isShowing() && ValueAnimator.areAnimatorsEnabled()) {
            // A canceled property animation skips its end action, hiding both grips.
            drawer.postDelayed(finishRetraction, (long)(SLIDE_MS*ValueAnimator.getDurationScale())+400);
            slideTo(travel, this::dismiss);
        }
        else dismiss();
    }

    @Override protected void onStop() {
        triggerPulse.clear();
        drawer.removeCallbacks(finishRetraction);
        drawer.animate().cancel();
        panel.dispose();
        super.onStop();
    }
}
