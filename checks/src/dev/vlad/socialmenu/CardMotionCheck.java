package dev.vlad.socialmenu;

import android.app.*;
import android.content.*;
import android.animation.ValueAnimator;
import java.io.*;
import java.util.function.BooleanSupplier;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.view.inspector.WindowInspector;

/** Visible creation flow and the actual floating window, including reduced motion. */
public final class CardMotionCheck extends Instrumentation {
    void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    View find(View root,String name){
        if(name.equals(root.getContentDescription())||(root instanceof TextView&&name.contentEquals(((TextView)root).getText())))return root;
        if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++){View found=find(((ViewGroup)root).getChildAt(i),name);if(found!=null)return found;}
        return null;
    }
    EditText input(View root){if(root instanceof EditText)return (EditText)root;if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++){EditText found=input(((ViewGroup)root).getChildAt(i));if(found!=null)return found;}return null;}
    View named(String name){for(View root:WindowInspector.getGlobalWindowViews()){View found=find(root,name);if(found!=null&&found.isShown())return found;}return null;}
    void main(Runnable work){final Throwable[] error={null};runOnMainSync(()->{try{work.run();}catch(Throwable e){error[0]=e;}});waitForIdleSync();if(error[0]!=null)throw new AssertionError(error[0]);}
    void settle(){SystemClock.sleep(600);waitForIdleSync();}
    private void collectLists(View v,java.util.List<ListView> lists){
        if(v instanceof ListView)lists.add((ListView)v);
        else if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)collectLists(g.getChildAt(i),lists);}
    }
    private void await(BooleanSupplier ready,String message){
        long end=SystemClock.elapsedRealtime()+8000;
        while(SystemClock.elapsedRealtime()<end){
            boolean[] result={false};
            main(()->result[0]=ready.getAsBoolean());
            if(result[0])return;
            SystemClock.sleep(32);
        }
        throw new AssertionError(message);
    }
    private String shell(String command)throws IOException{
        try(InputStream in=new ParcelFileDescriptor.AutoCloseInputStream(getUiAutomation().executeShellCommand(command));
            BufferedReader reader=new BufferedReader(new InputStreamReader(in))){
            StringBuilder text=new StringBuilder();
            for(String line;(line=reader.readLine())!=null;)text.append(line).append('\n');
            return text.toString().trim();
        }
    }
    private android.graphics.Rect bounds(String label){
        for(android.view.accessibility.AccessibilityWindowInfo window:getUiAutomation().getWindows()){
            android.view.accessibility.AccessibilityNodeInfo root=window.getRoot();
            if(root==null||!"dev.vlad.socialmenu".contentEquals(String.valueOf(root.getPackageName())))continue;
            for(android.view.accessibility.AccessibilityNodeInfo node:root.findAccessibilityNodeInfosByText(label)){
                if(!node.isVisibleToUser()||!(label.contentEquals(String.valueOf(node.getContentDescription()))
                        ||label.contentEquals(String.valueOf(node.getText()))))continue;
                android.graphics.Rect rect=new android.graphics.Rect();
                node.getBoundsInScreen(rect);
                if(!rect.isEmpty())return rect;
            }
        }
        return null;
    }
    private android.graphics.Rect tap(String label){
        return press(label,65);
    }
    private android.graphics.Rect press(String label,long duration){
        long end=SystemClock.uptimeMillis()+8000;
        android.graphics.Rect before=null;
        while(SystemClock.uptimeMillis()<end){
            android.graphics.Rect rect=bounds(label);
            if(rect!=null && rect.equals(before)){
                long down=SystemClock.uptimeMillis();
                sendTouch(down,MotionEvent.ACTION_DOWN,rect);
                SystemClock.sleep(duration);
                sendTouch(down,MotionEvent.ACTION_UP,rect);
                return rect;
            }
            before=rect;
            SystemClock.sleep(120);
        }
        throw new AssertionError("No stable, visible touch target for "+label);
    }
    private void sendTouch(long down,int action,android.graphics.Rect rect){
        MotionEvent event=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,rect.centerX(),rect.centerY(),0);
        event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        try{check(getUiAutomation().injectInputEvent(event,true),"Touch injection failed");}
        finally{event.recycle();}
    }
    private View floatingCard(){
        for(View root:WindowInspector.getGlobalWindowViews()){
            if(!(root.getLayoutParams() instanceof WindowManager.LayoutParams))continue;
            if(((WindowManager.LayoutParams)root.getLayoutParams()).type!=WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY)continue;
            View card=root.findViewWithTag("side-tab-panel");
            if(card!=null && card.isShown() && card.isLaidOut())return card;
        }
        return null;
    }
    private void checkOverlay(boolean motion)throws IOException{
        shell("settings put global animator_duration_scale "+(motion?"2":"0"));
        await(()->ValueAnimator.areAnimatorsEnabled()==motion,"Android animation setting did not apply");
        await(()->MenuActivity.visibleCards.isEmpty(),"Preview should close before the edge tab opens");
        final boolean[] movedIn={false},movedOut={false};
        Choreographer.FrameCallback frames=new Choreographer.FrameCallback(){
            private float previous=Float.NaN;
            public void doFrame(long time){
                View card=floatingCard();
                if(card==null)previous=Float.NaN;
                else {
                    float x=((View)card.getParent()).getTranslationX();
                    if(x<previous)movedIn[0]=true;
                    if(x>previous)movedOut[0]=true;
                    previous=x;
                }
                Choreographer.getInstance().postFrameCallback(this);
            }
        };
        main(()->Choreographer.getInstance().postFrameCallback(frames));
        try{
            android.graphics.Rect resting=tap("Shortcut edge tab");
            await(()->floatingCard()!=null && named("Open Reading")!=null &&
                    ((View)floatingCard().getParent()).getTranslationX()==0,"Shortcut drawer must open and settle");
            main(()->{
                View card=floatingCard(),handle=named("Close shortcut drawer");
                check(handle!=null,"Main drawer needs attached tab");
                int[] c=new int[2],h=new int[2];
                card.getLocationOnScreen(c); handle.getLocationOnScreen(h);
                check(c[0]+card.getWidth()==resting.right,"Drawer must reach the physical right edge");
                check(h[0]+handle.getWidth()==c[0],"Tab must touch the card");
                check(Math.abs(h[1]-resting.top)<=1,"Tab must keep its chosen height: closed="+resting+" open="+h[1]+" cardTop="+c[1]+" requested="+EdgeTabService.running.get().layout.y);
            });
            press("Open Reading",ViewConfiguration.getLongPressTimeout()+250L);
            await(()->floatingCard()!=null && floatingCard()!=null&&"Reading".contentEquals(floatingCard().getAccessibilityPaneTitle()),"Custom folder must open in overlay");
            main(()->{
                check(named("Settings")!=null,"Added app must reopen inside its custom folder");
                check(!getTargetContext().getSharedPreferences("card-apps",0).contains("settings"),"Built-in Settings folder was overwritten");
            });
            shell("input keyevent KEYCODE_BACK");
            await(()->named("Open Reading")!=null,"Back must return to the main drawer");
            main(()->check("symbol:star".equals(named("Open Reading").getTag()),"Custom icon was lost"));
            tap("Close shortcut drawer");
            await(()->floatingCard()==null && named("Shortcut edge tab")!=null,"Tapping the grip must retract the drawer");
            check(movedIn[0]==motion && movedOut[0]==motion,"Both slide directions must follow Android's animation setting");
            tap("Shortcut edge tab");
            await(()->floatingCard()!=null && floatingCard().hasWindowFocus() && named("Open Reading")!=null,
                    "Reopened drawer must receive keyboard focus before system Back");
            shell("input keyevent KEYCODE_BACK");
            await(()->floatingCard()==null && named("Shortcut edge tab")!=null,"System Back must retract the drawer");
        }finally{main(()->Choreographer.getInstance().removeFrameCallback(frames));}
    }

    public void onCreate(Bundle state){super.onCreate(state);start();}
    public void onStart(){Bundle out=new Bundle();int result=0;String previousScale=null;
        Intent service=new Intent(getTargetContext(),EdgeTabService.class);
        try{
        android.accessibilityservice.AccessibilityServiceInfo info=getUiAutomation().getServiceInfo();
        info.flags|=android.accessibilityservice.AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
        getUiAutomation().setServiceInfo(info);
        TabletSetupActivity setup=(TabletSetupActivity)startActivitySync(new Intent(getTargetContext(),TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));settle();
        SetupPages.open(this,setup,"Folders");
        main(()->{View create=find(setup.getWindow().getDecorView(),"Add app folder");check(create!=null,"Setup must offer creation of additional app folders");create.performClick();});settle();
        main(()->{EditText name=null;for(View root:WindowInspector.getGlobalWindowViews()){EditText candidate=input(root);if(candidate!=null&&candidate.isShown())name=candidate;}check(name!=null,"New folder has a name field");name.setText("Reading");View create=named("Create");check(create!=null,"Folder dialog has Create");create.performClick();});settle();
        main(()->{setup.getSharedPreferences("edge-tab",0).edit().putFloat("position",.2f).apply();setup.startForegroundService(service);});
        SetupPages.back(this,setup);
        main(()->{View preview=find(setup.getWindow().getDecorView(),"Open shortcuts");preview.performClick();});settle();
        main(()->{View folder=named("Open Reading");check(folder!=null,"Created folder appears in main card");folder.performClick();});settle();
        main(()->{
            check(MenuActivity.activeMenu.get().panel().choices().isEmpty(),"New folder must start empty");
            named("Add apps").performClick();
        });
        main(()->{
            View root=MenuActivity.activeMenu.get().getWindow().getDecorView();
            java.util.ArrayList<ListView> lists=new java.util.ArrayList<>();
            collectLists(root,lists);
            ListView list=lists.get(0);
            for(int i=0;i<list.getCount();i++){
                if(((AppCatalog.Entry)list.getItemAtPosition(i)).pkg.equals("com.android.settings")){
                    list.performItemClick(list.getAdapter().getView(i,null,list),i,list.getItemIdAtPosition(i));
                    return;
                }
            }
            throw new AssertionError("Settings missing from app picker");
        });
        main(()->MenuActivity.activeMenu.get().panel().renameDialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick());settle();
        press("Open Reading",ViewConfiguration.getLongPressTimeout()+250L);
        tap("Choose folder icon");
        tap("Use Star");
        await(()->MenuActivity.activeMenu.get()!=null&&!MenuActivity.activeMenu.get().panel().pickerOpen&&"Reading".equals(MenuActivity.activeMenu.get().panel().cardTitle()),"Choosing an icon must return to Reading");
        main(()->{check(named("Reading")!=null,"Custom folder opens");View handle=named("Back to main card");check(handle!=null,"Attached handle remains available on folder view");MenuActivity activity=MenuActivity.activeMenu.get();View card=activity.getWindow().getDecorView().findViewWithTag("side-tab-panel");int[] c=new int[2],h=new int[2];card.getLocationOnScreen(c);handle.getLocationOnScreen(h);check(h[0]<c[0]&&h[0]+handle.getWidth()>=c[0],"Handle touches card's left edge");check(card.getScaleX()==1&&card.getTranslationX()==0,"Card settles without residual transform");handle.performClick();});settle();
        main(()->{View folder=named("Open Reading");check(folder!=null,"Custom folder survives navigation");MenuActivity.activeMenu.get().finish();setup.finish();});
        previousScale=shell("settings get global animator_duration_scale");
        shell("am start -W -n dev.vlad.cardnotificationtest/.MainActivity");
        checkOverlay(true);
        checkOverlay(false);
        out.putString("stream","PASS custom folder creation, preview, overlay, real Back handle taps and reduced motion\n");result=-1;
    }catch(Throwable error){out.putString("stream","FAILED "+android.util.Log.getStackTraceString(error));}
    finally{getTargetContext().stopService(service);if(previousScale!=null)try{shell(previousScale.equals("null")?"settings delete global animator_duration_scale":"settings put global animator_duration_scale "+Float.parseFloat(previousScale));}catch(Exception e){result=0;out.putString("stream","FAILED restoring animation setting: "+e);}}
    finish(result,out);}

}
