package dev.vlad.socialmenu;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.*;
import android.widget.LinearLayout;
import android.window.OnBackInvokedDispatcher;

/** One compact overlay window for all cards. No Activity is launched during navigation. */
final class FloatingPanel extends Dialog implements MenuPanel.Host {
    private MenuPanel panel;

    FloatingPanel(Context windowContext) {
        super(windowContext, android.R.style.Theme_Material_Dialog_NoActionBar);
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
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, () -> panel.handleBack());
    }

    @Override public void navigate(Class<?> target,String folderId) {
        panel.dispose();
        panel = MenuPanel.create(this, target);
        panel.folderId=folderId;
        panel.resume();
    }

    @Override public void displayPanel(LinearLayout card) {
        card.setTag("side-tab-panel");
        card.setBackground(new WallpaperCard(panel, true));
        TabletAppearance.apply(panel, card);
        int handleWidth=panel.hasReturnHandle()?panel.dp(48):0;
        if(handleWidth>0){
            LinearLayout row=new LinearLayout(panel);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            row.setOnClickListener(v->dismiss());
            card.setClickable(true);
            row.addView(panel.returnHandle(),new LinearLayout.LayoutParams(handleWidth,handleWidth));
            row.addView(card,new LinearLayout.LayoutParams(panel.panelWidth(),panel.panelHeight()));
            setContentView(row);
        }else setContentView(card);
        panel.animateEntry(card);
        Window window = getWindow();
        WindowManager.LayoutParams layout = window.getAttributes();
        layout.width = panel.panelWidth()+handleWidth;
        layout.height = panel.panelHeight();
        layout.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        layout.x = panel.dp(8);
        layout.windowAnimations = 0;
        layout.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(layout);
    }

    void refreshBadges() {
        if (isShowing()) panel.updateBadges();
    }

    Class<?> saveScreen(Bundle state) {
        panel.save(state);
        return panel.screen;
    }

    @Override public void closePanel() { dismiss(); }

    @Override protected void onStop() {
        panel.dispose();
        super.onStop();
    }
}
