package dev.vlad.socialmenu;

import android.app.Instrumentation;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

/** Exercise the visible picker, not the underlying preferences. */
public final class ShortcutOptionsCheck extends Instrumentation {
    @Override public void onCreate(Bundle args) { super.onCreate(args); start(); }

    private MenuActivity open(Class<?> type) {
        MenuActivity card = (MenuActivity) startActivitySync(new Intent(getTargetContext(), type)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK));
        waitForIdleSync();
        return card;
    }

    private View find(View root, String description) {
        if (description.equals(root.getContentDescription())) return root;
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = find(group.getChildAt(i), description);
                if (found != null) return found;
            }
        }
        return null;
    }

    private View require(MenuActivity card, String description) {
        View view = find(card.getWindow().getDecorView(), description);
        if (view == null) throw new AssertionError("Missing " + description);
        return view;
    }

    @Override public void onStart() {
        Bundle result=new Bundle();
        try {
            String folder="folder-0123456789abcdef0123456789abcdef";
            String pkg="com.android.settings";
            String pack="pack:dev.vlad.socialmenu.tests:tall";
            getTargetContext().getSharedPreferences("group-order",0).edit().putString("ids","social,development,settings,"+folder).commit();
            getTargetContext().getSharedPreferences("favorite-apps",0).edit().putString("slot-0",pkg).commit();
            MenuActivity main=open(ShortcutMenuActivity.class);
            runOnMainSync(()->{
                TextView heading=(TextView)require(main,"Edit Favorites");
                if(heading.getCompoundDrawablesRelative()[2]==null)throw new AssertionError("Missing pencil");
                require(main,"Favorite 1: Settings").performLongClick();
                main.panel().renameDialog.getListView().performItemClick(null,2,2);
            });
            long deadline=android.os.SystemClock.elapsedRealtime()+6000;
            boolean[] chosen={false};
            while(!chosen[0]&&android.os.SystemClock.elapsedRealtime()<deadline){
                waitForIdleSync();
                runOnMainSync(()->{
                    ListView list=(ListView)require(main,"Folder icons");
                    for(int i=0;i<list.getCount();i++){
                        if(pack.equals(((AppCatalog.Entry)list.getItemAtPosition(i)).pkg)){
                            list.performItemClick(null,i,i);chosen[0]=true;return;
                        }
                    }
                });
                android.os.SystemClock.sleep(60);
            }
            if(!chosen[0]||!pack.equals(FolderIcons.appIcon(main.panel(),pkg))||IconPacks.drawable(main,pack)==null)
                throw new AssertionError("Could not select installed pack");
            runOnMainSync(main::finish);
            MenuActivity custom=(MenuActivity)startActivitySync(new Intent(getTargetContext(),CustomFolderActivity.class)
                .setAction(MenuActivity.PREVIEW).putExtra(MenuPanel.FOLDER_ID,folder).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitForIdleSync();
            android.os.SystemClock.sleep(320);
            for(int pass=0;pass<2;pass++){
                waitForIdleSync();
                runOnMainSync(()->{
                    ViewGroup tabs=custom.getWindow().getDecorView().findViewWithTag("group-row");
                    HorizontalScrollView strip=(HorizontalScrollView)tabs.getChildAt(0);
                    View last=((ViewGroup)strip.getChildAt(0)).getChildAt(3);
                    if(!last.isSelected()||strip.getScrollX()+strip.getWidth()<last.getRight())throw new AssertionError("Active folder clipped");
                    custom.panel().showMenu();
                });
                android.os.SystemClock.sleep(120);
            }
            runOnMainSync(custom::finish);
            result.putString("stream","PASS pencil, installed icon pack and active fourth folder");finish(-1,result);
        }catch(Throwable e){result.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));finish(0,result);}
    }
}
