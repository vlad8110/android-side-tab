package dev.vlad.socialmenu;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;

/** Hosts the card picker inside Settings, without starting a card or requesting overlay access. */
final class FolderPicker extends Dialog implements MenuPanel.Host {
    private final MenuPanel panel;
    private final LinkedHashSet<String> pending=new LinkedHashSet<>();
    private final boolean icons;

    FolderPicker(TabletSetupActivity setup,String id,boolean icons,Runnable changed){
        super(setup,android.R.style.Theme_Material_Dialog_NoActionBar);
        this.icons=icons;
        panel=new MenuPanel(this,CardTabs.target(id)){
            @Override void handleBack(){dismiss();}
            @Override void showMenu(){dismiss();changed.run();}
        };
        panel.folderId=id;
        setCanceledOnTouchOutside(true);
        setOnDismissListener(d->{
            panel.dispose();
            setup.pickerDismissed(this);
        });
    }

    void open(Bundle state){
        if(state!=null)pending.addAll(state.getStringArrayList("pending"));
        if(icons&&state!=null){
            panel.pickerOpen=true;
            panel.iconSource=state.getString("icon-source","");
        }
        panel.showPicker(icons,icons?null:pending);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        if(state!=null){
            EditText search=getWindow().getDecorView().findViewWithTag("picker-search");
            search.setText(state.getString("query",""));
            search.setSelection(search.length());
        }
    }

    void save(Bundle state){
        EditText search=getWindow().getDecorView().findViewWithTag("picker-search");
        state.putString("query",search.getText().toString());
        state.putString("picker-folder",panel.folderId);
        state.putBoolean("icons",icons);
        state.putString("icon-source",panel.iconSource);
        state.putStringArrayList("pending",new ArrayList<>(pending));
    }

    @Override public void displayPanel(LinearLayout card){
        Window window=getWindow();
        WindowMetrics metrics=window.getWindowManager().getCurrentWindowMetrics();
        android.graphics.Insets bars=metrics.getWindowInsets().getInsetsIgnoringVisibility(
            WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
        int width=metrics.getBounds().width()-bars.left-bars.right;
        int height=metrics.getBounds().height()-bars.top-bars.bottom;
        GradientDrawable background=new GradientDrawable();
        background.setColor(TabletAppearance.eInk(panel)?Color.WHITE:0xff1b2228);
        background.setCornerRadius(panel.dp(20));
        window.setBackgroundDrawable(background);
        card.setPadding(panel.dp(8),panel.dp(4),panel.dp(8),panel.dp(8));
        TabletAppearance.apply(panel,card);
        setContentView(card);
        window.setLayout(Math.min(panel.dp(520),width-panel.dp(24)),Math.min(panel.dp(620),height-panel.dp(24)));
        show();
    }

    @Override public void closePanel(){dismiss();}
    @Override public void navigate(Class<?> target,String folderId){dismiss();}
}
