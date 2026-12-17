package dev.vlad.socialmenu;

import android.app.Instrumentation;
import android.content.Intent;
import android.os.*;
import android.view.*;
import java.io.*;
import java.util.function.BooleanSupplier;

/** Real UsageStats events in both views, including a cold history and access revocation. */
public final class RecentFlowCheck extends Instrumentation {
    static final String APP="dev.vlad.cardnotificationtest";
    static final String NAME="Card notification test";
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    void shell(String command) throws IOException {
        try(InputStream in=new ParcelFileDescriptor.AutoCloseInputStream(getUiAutomation().executeShellCommand(command))){
            byte[] buffer=new byte[1024];
            while(in.read(buffer)!=-1) { /* wait for command */ }
        }
    }
    void await(BooleanSupplier test,String why){
        long end=SystemClock.elapsedRealtime()+6000;
        while(SystemClock.elapsedRealtime()<end){
            boolean[] ok={false};
            runOnMainSync(()->ok[0]=test.getAsBoolean());
            if(ok[0])return;
            SystemClock.sleep(60);
        }
        throw new AssertionError(why);
    }
    void awaitForeground(String pkg){
        long deadline=SystemClock.elapsedRealtime()+6000;
        while(SystemClock.elapsedRealtime()<deadline){
            android.view.accessibility.AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();
            if(root!=null&&pkg.equals(String.valueOf(root.getPackageName())))return;
            SystemClock.sleep(50);
        }
        throw new AssertionError("App did not reach foreground: "+pkg);
    }
    MenuActivity open(Class<?> type){
        MenuActivity card=(MenuActivity)startActivitySync(new Intent(getTargetContext(),type)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));
        waitForIdleSync();
        return card;
    }
    View item(MenuActivity card, String row,int index){
        ViewGroup grid=card.getWindow().getDecorView().findViewWithTag(row);
        return grid.getChildAt(index);
    }
    boolean showsRecent(MenuActivity card,int index,String name){
        View cell=item(card,"group-grid",index);
        return cell!=null&&name.contentEquals(String.valueOf(cell.getContentDescription()));
    }
    void checkClose(MenuActivity card,String row,int index){
        runOnMainSync(()->{
            if(!item(card,row,index).performLongClick())throw new AssertionError("Missing close action");
            android.app.AlertDialog dialog=card.panel().renameDialog;
            if(dialog==null||!dialog.isShowing()||!"Open App info".contentEquals(dialog.getButton(-1).getText()))
                throw new AssertionError("App info confirmation unavailable");
            dialog.cancel();
        });
        waitForIdleSync();
    }
    @Override public void onStart(){
        Bundle out=new Bundle();
        try{
            shell("am start -W -a android.settings.SETTINGS");
            awaitForeground("com.android.settings");
            shell("am start -W -n "+APP+"/.MainActivity");
            awaitForeground(APP);
            MenuActivity history=open(RecentMenuActivity.class);
            await(()->showsRecent(history,0,NAME)
                    &&showsRecent(history,1,"Settings"),
                    "Cold Recent Apps must load real launches, newest first");
            shell("am start -W -a android.settings.SETTINGS");
            awaitForeground("com.android.settings");
            MenuActivity hub=open(ShortcutMenuActivity.class);
            await(()->"Recent app: Settings".equals(item(hub,"recents-row",0).getContentDescription())
                    &&("Recent app: "+NAME).equals(item(hub,"recents-row",1).getContentDescription()),
                    "Repeated app must move to the front");
            checkClose(hub,"recents-row",1);
            runOnMainSync(()->item(hub,"recents-row",1).performClick());
            await(()->hub.isFinishing(),"Opening a recent app closes the panel");
            awaitForeground(APP);
            MenuActivity reopened=open(RecentMenuActivity.class);
            await(()->showsRecent(reopened,0,NAME),
                    "Tapped app must become the latest activity");
            checkClose(reopened,"group-grid",0);
            shell("appops set dev.vlad.socialmenu GET_USAGE_STATS ignore");
            MenuActivity denied=open(ShortcutMenuActivity.class);
            for(int i=0;i<4;i++)if(item(denied,"recents-row",i).getContentDescription()!=null)
                throw new AssertionError("Cached apps visible without Usage Access");
            MenuActivity privateCard=open(RecentMenuActivity.class);
            if(!privateCard.panel().choices().isEmpty())throw new AssertionError("History visible without access");
            shell("appops set dev.vlad.socialmenu GET_USAGE_STATS allow");
            MenuActivity allowed=open(RecentMenuActivity.class);
            await(()->showsRecent(allowed,0,NAME),"Re-grant restores history");
            runOnMainSync(allowed::finish);
            out.putString("stream","PASS actual launches, ordering, shortcut tap, access off/on");
            finish(-1,out);
        }catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}
    }
}
