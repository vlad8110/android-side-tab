package dev.vlad.socialmenu;

import android.app.*;
import android.content.*;
import android.graphics.Rect;
import android.os.*;
import android.view.*;
import android.view.inspector.WindowInspector;
import android.widget.*;

/** Change the physical-screen calibration through setup, then open a real floating card. */
public final class RockerMapCheck extends Instrumentation {
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    private View find(View view, String label) {
        if(label.contentEquals(String.valueOf(view.getContentDescription())) ||
                view instanceof Button && label.contentEquals(((Button)view).getText()))return view;
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){View hit=find(group.getChildAt(i),label);if(hit!=null)return hit;}
        }
        return null;
    }
    private Activity calibrate(TabletSetupActivity setup) {
        ActivityMonitor monitor=addMonitor("dev.vlad.socialmenu.RockerCalibrationActivity",null,false);
        runOnMainSync(()->{View button=find(setup.getWindow().getDecorView(),"Align volume marker");
            if(button!=null)button.performClick();});
        Activity activity=monitor.waitForActivityWithTimeout(2000);
        removeMonitor(monitor);
        if(activity==null)throw new AssertionError("Setup has no volume rocker alignment screen");
        waitForIdleSync();return activity;
    }
    private SeekBar slider(Activity calibration){
        return (SeekBar)find(calibration.getWindow().getDecorView(),"Marker position");
    }
    @Override public void onStart(){
        Bundle out=new Bundle();int result=0;
        Context ctx=getTargetContext();Intent service=new Intent(ctx,EdgeTabService.class);
        try{
            TabletSetupActivity setup=(TabletSetupActivity)startActivitySync(new Intent(ctx,TabletSetupActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            SetupPages.open(this,setup,"Tab behavior");
            Activity calibration=calibrate(setup);
            runOnMainSync(()->{slider(calibration).setProgress(80);find(calibration.getWindow().getDecorView(),"Save position").performClick();});
            waitForIdleSync();
            Activity next=calibrate(setup);
            int[] saved={-1};
            runOnMainSync(()->{saved[0]=slider(next).getProgress();next.finish();});
            if(saved[0]!=80)throw new AssertionError("Physical-screen calibration did not persist");
            runOnMainSync(()->{ctx.getSharedPreferences("edge-tab",0).edit().putFloat("position",1f).apply();
                ctx.startForegroundService(service);setup.finish();});
            long limit=SystemClock.uptimeMillis()+5000;
            boolean[] opened={false};
            while(!opened[0] && SystemClock.uptimeMillis()<limit){
                runOnMainSync(()->opened[0]=EdgeTabService.openButton(DevMenuActivity.class,RockerKey.UP));
                if(!opened[0])SystemClock.sleep(50);
            }
            if(!opened[0])throw new AssertionError("Shortcut did not open");
            String missing="No visible marker and card";
            String[] problem={missing};
            long renderedBy=SystemClock.uptimeMillis()+1200;
            do {
                runOnMainSync(()->{
                Rect marker=null,card=null;
                for(View root:WindowInspector.getGlobalWindowViews()){
                    if(!root.isShown()||!root.isLaidOut())continue;
                    WindowManager.LayoutParams w=(WindowManager.LayoutParams)root.getLayoutParams();
                    if("Shortcut trigger feedback".contentEquals(w.getTitle()) && root.getScaleX()==1f)marker=rect(root);
                    View body=root.findViewWithTag("side-tab-panel");
                    if(body!=null){card=rect(body);card.offset(-Math.round(((View)body.getParent()).getTranslationX()),0);}
                }
                if(marker==null||card==null)return;
                WindowManager wm=setup.getSystemService(WindowManager.class);
                Rect screen=wm.getMaximumWindowMetrics().getBounds();
                int rotation=setup.getDisplay().getRotation();
                boolean sideways=rotation==Surface.ROTATION_90||rotation==Surface.ROTATION_270;
                int span=sideways?screen.width():screen.height();
                int at=sideways?marker.centerX():marker.centerY();
                if(rotation==Surface.ROTATION_270||rotation==Surface.ROTATION_180)at=span-at;
                if(Math.abs(at-Math.round(.08f*span))>2)problem[0]="Marker center "+at+" missed calibration on "+screen;
                else if(rotation==Surface.ROTATION_0 && Rect.intersects(card,marker))problem[0]="Marker did not render outside bottom-docked card: "+marker+" "+card;
                else problem[0]=null;
                });
                if(missing.equals(problem[0]))SystemClock.sleep(16);
            } while(missing.equals(problem[0]) && SystemClock.uptimeMillis()<renderedBy);
            if(problem[0]!=null)throw new AssertionError(problem[0]);
            result=-1;out.putString("stream","PASS saved calibration and screen-space trigger position");
        }catch(Throwable e){out.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));}
        finally{ctx.stopService(service);}
        finish(result,out);
    }
    private Rect rect(View v){int[] xy=new int[2];v.getLocationOnScreen(xy);return new Rect(xy[0],xy[1],xy[0]+v.getWidth(),xy[1]+v.getHeight());}
}
