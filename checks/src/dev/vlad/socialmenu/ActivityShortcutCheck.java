package dev.vlad.socialmenu;

import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;

/** Use a real launcher app with one public, one private and two unavailable targets. */
public final class ActivityShortcutCheck extends Instrumentation {
    private static final String PKG="dev.vlad.cardnotificationtest";
    private void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    private void main(Runnable action){
        Throwable[] failure={null};
        runOnMainSync(()->{try{action.run();}catch(Throwable e){failure[0]=e;}});
        waitForIdleSync();
        if(failure[0]!=null)throw new AssertionError(failure[0]);
    }
    @Override public void onCreate(Bundle b){super.onCreate(b);start();}
    @Override public void onStart(){
        Bundle result=new Bundle();
        try{
            Context app=getTargetContext();
            MenuActivity menu=(MenuActivity)startActivitySync(new Intent(app,ShortcutMenuActivity.class)
                .setAction(MenuActivity.PREVIEW).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitForIdleSync();
            ShortcutPanel hub=(ShortcutPanel)menu.panel();
            View root=menu.getWindow().getDecorView();
            for(String name:new String[]{"Disabled","Restricted","MessageActivity","Missing"}){
                AppCatalog.Entry blocked=new AppCatalog.Entry("Blocked",PKG,PKG+"."+name);
                check(ActivityTargets.intent(app,blocked)==null,"Refuse unavailable target "+name+" on launch");
            }
            for(boolean cancel:new boolean[]{true,false}){
                main(()->((ViewGroup)root.findViewWithTag("favorites-row")).getChildAt(0).performClick());
                main(()->{
                    ListView apps=root.findViewWithTag("app-choices");
                    for(int i=0;i<apps.getCount();i++){
                        if(PKG.equals(((AppCatalog.Entry)apps.getItemAtPosition(i)).pkg)){
                            apps.performItemClick(null,i,i);return;
                        }
                    }
                    throw new AssertionError("Missing fixture");
                });
                main(()->{
                    AlertDialog dialog=hub.renameDialog;
                    check(dialog!=null&&dialog.isShowing(),"Choose what to open after selecting an app");
                    ListView list=dialog.getWindow().getDecorView().findViewWithTag("activity-choices");
                    check(list.getCount()==1,"Only public, enabled, permitted targets besides the launcher");
                    EditText search=dialog.getWindow().getDecorView().findViewWithTag("activity-search");
                    search.setText("missing");
                    check(list.getCount()==0,"No results");
                    search.setText("quick");
                    check(list.getCount()==1,"Find public target");
                    if(cancel){dialog.cancel();hub.handleBack();}
                    else list.performItemClick(null,0,0);
                });
                check(cancel==(hub.saved(0)==null),"Cancel leaves favorite empty, selecting saves it");
            }
            main(()->{
                check(PKG.equals(hub.favorite(0).pkg),"Activity retains package identity");
                hub.showMenu();
            });
            main(()->hub.manageFavorite(0));
            main(()->hub.renameDialog.getListView().performItemClick(null,3,3));
            main(()->hub.renameDialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick());
            check(PKG.equals(hub.saved(0)),"Reset to normal launch");
            main(()->hub.manageFavorite(0));
            main(()->hub.renameDialog.getListView().performItemClick(null,3,3));
            main(()->{
                ListView list=hub.renameDialog.getWindow().getDecorView().findViewWithTag("activity-choices");
                list.performItemClick(null,0,0);
            });
            main(()->((ViewGroup)root.findViewWithTag("favorites-row")).getChildAt(0).performClick());
            long end=SystemClock.uptimeMillis()+5000;
            while(SystemClock.uptimeMillis()<end){
                android.view.accessibility.AccessibilityNodeInfo window=getUiAutomation().getRootInActiveWindow();
                if(window!=null&&!window.findAccessibilityNodeInfosByText("Quick view opened").isEmpty()){
                    result.putString("stream","PASS public activity opened from favorite");finish(-1,result);return;
                }
                SystemClock.sleep(100);
            }
            throw new AssertionError("Wrong destination");
        }catch(Throwable e){result.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));finish(0,result);}
    }
}
