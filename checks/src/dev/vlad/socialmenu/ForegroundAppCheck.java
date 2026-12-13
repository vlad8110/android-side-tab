package dev.vlad.socialmenu;

import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.*;
import android.view.*;
import android.view.inspector.WindowInspector;
import java.io.*;
import java.util.function.BooleanSupplier;

/** Verify the same foreground activity is still visible and resumed, not just restarted. */
public final class ForegroundAppCheck extends Instrumentation {
    private static final String APP="dev.vlad.cardnotificationtest";
    @Override public void onCreate(Bundle state){super.onCreate(state);start();}

    String shell(String command) throws IOException {
        try(InputStream stream=new ParcelFileDescriptor.AutoCloseInputStream(getUiAutomation().executeShellCommand(command));
            BufferedReader reader=new BufferedReader(new InputStreamReader(stream))){
            StringBuilder result=new StringBuilder();
            for(String line; (line=reader.readLine())!=null;)result.append(line).append('\n');
            return result.toString();
        }
    }
    String resumed() throws IOException {
        for(String line:shell("dumpsys activity activities").split("\n"))
            if(line.contains("topResumedActivity=ActivityRecord{"))return line.trim();
        throw new AssertionError("No resumed app");
    }
    void await(BooleanSupplier condition,String why){
        long end=SystemClock.elapsedRealtime()+5000;
        while(SystemClock.elapsedRealtime()<end){
            boolean[] ok={false};
            runOnMainSync(()->ok[0]=condition.getAsBoolean());
            if(ok[0])return;
            SystemClock.sleep(50);
        }
        throw new AssertionError(why);
    }
    View panel(){
        for(View root:WindowInspector.getGlobalWindowViews()){
            View v=root.findViewWithTag("side-tab-panel");
            if(v!=null&&v.isShown()&&v.isLaidOut())return v;
        }
        return null;
    }
    View find(View root,String description){
        if(root==null)return null;
        if(description.equals(root.getContentDescription()))return root;
        if(root instanceof ViewGroup){
            ViewGroup g=(ViewGroup)root;
            for(int i=0;i<g.getChildCount();i++){
                View v=find(g.getChildAt(i),description);
                if(v!=null)return v;
            }
        }
        return null;
    }
    void click(String description){
        await(()->find(panel(),description)!=null,"Missing "+description);
        runOnMainSync(()->find(panel(),description).performClick());
        waitForIdleSync();
    }
    private View editor(int id){
        for(View root:WindowInspector.getGlobalWindowViews()){
            View button=root.findViewById(id);
            if(button!=null&&button.isShown())return button;
        }
        return null;
    }
    int appPixel(){
        Bitmap screen=getUiAutomation().takeScreenshot();
        int color=screen.getPixel(8,screen.getHeight()/2);
        screen.recycle();
        return color;
    }
    void verify(String before,int color)throws IOException{
        String now=resumed();
        if(!before.equals(now))throw new AssertionError("Foreground app paused or replaced: "+now);
        // Allow the rename dialog's native dim animation to finish.
        long deadline=SystemClock.elapsedRealtime()+1500;
        while(appPixel()!=color && SystemClock.elapsedRealtime()<deadline)SystemClock.sleep(50);
        int actual=appPixel();
        if(actual!=color)throw new AssertionError("Side Tab obscured the app outside the card: "+Integer.toHexString(color)+" became "+Integer.toHexString(actual));
    }
    @Override public void onStart(){
        Bundle out=new Bundle();int status=0;
        Context c=getTargetContext();
        Intent service=new Intent(c,EdgeTabService.class);
        try{
            TabletSetupActivity setup=(TabletSetupActivity)startActivitySync(
                new Intent(c,TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            runOnMainSync(()->c.startForegroundService(service));
            await(()->EdgeTabService.running.get()!=null&&EdgeTabService.running.get().handle!=null,"Handle missing");
            runOnMainSync(setup::finish);
            shell("am start -W -f "+(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    +" -n "+APP+"/.MainActivity");
            // Wait for Android's task transition to show the fixture's first onResume frame.
            int color=0xff184451;
            long visibleBy=SystemClock.elapsedRealtime()+5000;
            while(appPixel()!=color && SystemClock.elapsedRealtime()<visibleBy)SystemClock.sleep(50);
            if(appPixel()!=color)throw new AssertionError("Fixture's first resumed frame missing");
            String original=resumed();
            if(!original.contains(APP))throw new AssertionError(original);
            for(boolean match:new boolean[]{false,true}){
                WallpaperSource.setMatch(c,match);
                runOnMainSync(()->EdgeTabService.running.get().handle.performClick());
                await(()->panel()!=null&&panel().hasWindowFocus(),"Edge must open panel");verify(original,color);
                click("Open Social & dating");verify(original,color);
                shell("input keyevent KEYCODE_BACK");
                await(()->find(panel(),"Open Notifications")!=null,"System Back returns to main card");
                click("Open Social & dating");
                click("Rename group");
                await(()->editor(android.R.id.button2)!=null,"Rename editor opens over current app");
                if(!original.equals(resumed()))throw new AssertionError("Editor paused foreground app");
                runOnMainSync(()->editor(android.R.id.button2).performClick());
                await(()->editor(android.R.id.button2)==null,"Rename cancelled");
                await(()->panel()!=null && panel().hasWindowFocus()
                    && !panel().getRootWindowInsets().isVisible(WindowInsets.Type.ime()),"Keyboard closed");
                click("Choose folder icon");click("Back");click("Back");
                click("Open Notifications");verify(original,color);click("Back");
                if(match)shell("input tap 12 300");
                else shell("input keyevent KEYCODE_BACK");
                await(()->panel()==null,"Back or outside tap must close the card");
                verify(original,color);
                await(()->EdgeTabService.running.get().handle.isShown(),"Handle returns after dismissal");
            }
            c.getSharedPreferences("favorite-apps",0).edit().putString("slot-0","com.android.settings").commit();
            runOnMainSync(()->EdgeTabService.running.get().handle.performClick());
            click("Favorite 1: Settings");
            await(()->panel()==null,"Intentional app launch closes only the card");
            long deadline=SystemClock.elapsedRealtime()+5000;
            while(!resumed().contains("com.android.settings") && SystemClock.elapsedRealtime()<deadline)SystemClock.sleep(80);
            if(!resumed().contains("com.android.settings"))throw new AssertionError("Favorite did not launch");
            out.putString("stream","PASS foreground activity identity, visibility, folders, notifications, Back and outside tap");status=-1;
        }catch(Throwable e){out.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));}
        finally{c.stopService(service);}
        finish(status,out);
    }
}
