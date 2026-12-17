package dev.vlad.socialmenu;

import android.app.*;
import android.content.Intent;
import android.os.*;
import android.view.*;
import android.view.inspector.WindowInspector;
import android.widget.*;
import java.util.Collections;
import java.util.function.BooleanSupplier;

public final class CardSwipeCheck extends Instrumentation {
    @Override public void onCreate(Bundle state){super.onCreate(state);start();}

    private View find(View root,String label){
        if(root==null)return null;
        if(label.equals(root.getContentDescription()) ||
                root instanceof TextView && label.contentEquals(((TextView)root).getText()))return root;
        if(root instanceof ViewGroup){
            ViewGroup group=(ViewGroup)root;
            for(int i=0;i<group.getChildCount();i++){
                View match=find(group.getChildAt(i),label);
                if(match!=null)return match;
            }
        }
        return null;
    }

    private View card(){
        for(View root:WindowInspector.getGlobalWindowViews()){
            View card=root.findViewWithTag("side-tab-panel");
            if(card!=null && card.isShown() && card.hasWindowFocus())return card;
        }
        return null;
    }

    private void await(BooleanSupplier condition,String message){
        long end=SystemClock.uptimeMillis()+5000;
        do{
            boolean[] yes={false};runOnMainSync(()->yes[0]=condition.getAsBoolean());
            if(yes[0])return;
            SystemClock.sleep(25);
        }while(SystemClock.uptimeMillis()<end);
        throw new AssertionError(message);
    }
    private void swipe(boolean right){swipe(right,this::card,.96f);}
    private void swipe(boolean right,java.util.function.Supplier<View> target,float heightFraction){
        SystemClock.sleep(350);
        int[] xy=new int[2],size=new int[2];
        runOnMainSync(()->{View v=target.get();v.getLocationOnScreen(xy);size[0]=v.getWidth();size[1]=v.getHeight();});
        float y=xy[1]+size[1]*heightFraction;
        long start=SystemClock.uptimeMillis();
        for(int i=0;i<=8;i++){
            float progress=i/8f;
            float x=xy[0]+size[0]*(right?.22f+.55f*progress:.77f-.55f*progress);
            MotionEvent e=MotionEvent.obtain(start,SystemClock.uptimeMillis(),i==0?MotionEvent.ACTION_DOWN:
                    i==8?MotionEvent.ACTION_UP:MotionEvent.ACTION_MOVE,x,y,0);
            e.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            try{if(!getUiAutomation().injectInputEvent(e,true))throw new AssertionError("Swipe injection failed");}finally{e.recycle();}
            SystemClock.sleep(12);
        }
    }

    private View folderStrip(){return ((LinearLayout)card().findViewWithTag("group-row")).getChildAt(0);}

    private boolean notificationsShowing(){
        View shown=card();
        return shown!=null && shown.findViewById(android.R.id.list)!=null && "Notifications".contentEquals(shown.getAccessibilityPaneTitle());
    }

    private void tapEdge(){
        await(()->EdgeTabService.running.get()!=null && EdgeTabService.running.get().handle!=null
                && EdgeTabService.running.get().handle.isShown(),"Edge handle missing");
        runOnMainSync(()->EdgeTabService.running.get().handle.performClick());
    }

    @Override public void onStart(){
        Bundle report=new Bundle();int result=0;
        Intent service=new Intent(getTargetContext(),EdgeTabService.class);
        try{
            TabletSetupActivity setup=(TabletSetupActivity)startActivitySync(new Intent(getTargetContext(),TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            SetupPages.open(this,setup,"Tab behavior");
            String option="Open Notifications when alerts are waiting";
            View toggle=find(setup.getWindow().getDecorView(),option);
            if(!(toggle instanceof CompoundButton)||!((CompoundButton)toggle).isChecked())throw new AssertionError("Notifications-first switch must exist and default on");
            runOnMainSync(()->{setup.startForegroundService(service);setup.finish();});
            tapEdge();await(()->find(card(),"Open Socials")!=null,"No alerts should open shortcuts");
            runOnMainSync(()->find(card(),"Open Socials").performClick());
            await(()->card().findViewWithTag("group-grid")!=null,"Folder missing");
            swipe(true);await(()->card()!=null&&"Main card".contentEquals(card().getAccessibilityPaneTitle()),"Right swipe inside a folder must return to shortcuts");
            swipe(false);await(this::notificationsShowing,"Left swipe from shortcuts must open Notifications");
            swipe(true);await(()->card()==null,"Right swipe on Notifications background must close");
            runOnMainSync(()->NotificationTracker.counts=Collections.singletonMap("com.android.settings",1));
            tapEdge();await(this::notificationsShowing,"Alert should open Notifications directly");
            swipe(true,()->((ListView)card().findViewById(android.R.id.list)).getChildAt(0),.5f);
            await(this::notificationsShowing,"Swiping an alert row must leave the notification card open");
            swipe(true);await(()->card()==null,"Direct alert card did not close");
            TabletSetupActivity again=(TabletSetupActivity)startActivitySync(new Intent(getTargetContext(),TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            SetupPages.open(this,again,"Tab behavior");
            runOnMainSync(()->{find(again.getWindow().getDecorView(),option).performClick();
                getTargetContext().getSharedPreferences("group-order",0).edit().putString("ids","social,development,settings,folder-0123456789abcdef0123456789abcdef").apply();
                again.finish();});
            tapEdge();await(()->card()!=null&&"Main card".contentEquals(card().getAccessibilityPaneTitle()),"Opt-out should open shortcuts despite alerts");
            swipe(false,this::folderStrip,.5f);
            await(()->card()!=null&&"Main card".contentEquals(card().getAccessibilityPaneTitle()) && folderStrip().getScrollX()>0,"Folder strip should scroll independently");
            swipe(true,this::folderStrip,.5f);
            await(()->card()!=null&&folderStrip().getScrollX()==0,"Scroll back to the first folder before closing");
            SystemClock.sleep(280);
            swipe(true,this::folderStrip,.5f);await(()->card()==null,"Right swipe on shortcuts must close");
            runOnMainSync(()->getTargetContext().getSharedPreferences("appearance",0).edit()
                    .putBoolean("alerts-first",true).putBoolean("keep-app-visible",false).apply());
            tapEdge();await(this::notificationsShowing,"Full-screen edge tap with alerts must open Notifications");
            if(MenuActivity.activeMenu.get()==null)throw new AssertionError("Expected full-screen fallback");
            runOnMainSync(()->{
                for(View root:WindowInspector.getGlobalWindowViews()){
                    WindowManager.LayoutParams window=(WindowManager.LayoutParams)root.getLayoutParams();
                    if("Shortcut trigger feedback".contentEquals(window.getTitle()))throw new AssertionError("Edge tap fired rocker feedback");
                }
            });
            swipe(true);await(()->card()==null,"Swipe must also close the full-screen Notifications card");
            result=-1;report.putString("stream","PASS card swipes, alert routing and setup opt-out");
        }catch(Throwable e){report.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));}
        finally{getTargetContext().stopService(service);}
        finish(result,report);
    }
}
