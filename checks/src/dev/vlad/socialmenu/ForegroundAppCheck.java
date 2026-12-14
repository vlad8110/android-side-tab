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
        return ""; // No top activity during some task transitions.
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
    boolean floatingTitle(String title){
        View view=panel();
        if(view==null||!view.hasWindowFocus())return false;
        WindowManager.LayoutParams window=(WindowManager.LayoutParams)view.getRootView().getLayoutParams();
        if(window.type!=WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY)return false;
        java.util.ArrayList<View> matches=new java.util.ArrayList<>();
        view.findViewsWithText(matches,title,View.FIND_VIEWS_WITH_TEXT);
        return !matches.isEmpty() && find(view,"Back")!=null;
    }
    private boolean hasTriggerPulse(){return hasTriggerPulse(null);}
    private boolean hasTriggerPulse(RockerKey expected){
        for(View root:WindowInspector.getGlobalWindowViews()){
            if(root.isShown() && root.getLayoutParams() instanceof WindowManager.LayoutParams){
                WindowManager.LayoutParams w=(WindowManager.LayoutParams)root.getLayoutParams();
                if("Shortcut trigger feedback".contentEquals(w.getTitle())){
                    if((w.flags & WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)==0 ||
                            (w.flags & WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)==0)
                        throw new AssertionError("Feedback must pass through taps and focus");
                    android.graphics.Rect bounds=root.getContext().getSystemService(WindowManager.class).getCurrentWindowMetrics().getBounds();
                    int rotation=root.getDisplay().getRotation();
                    int[] location=new int[2];
                    root.getLocationOnScreen(location);
                    boolean beside;
                    switch(rotation){
                        case Surface.ROTATION_90: beside=w.width>w.height && location[1]<bounds.height()/4;break;
                        case Surface.ROTATION_180: beside=w.height>w.width && location[0]<bounds.width()/4;break;
                        case Surface.ROTATION_270: beside=w.width>w.height && location[1]>bounds.height()/2;break;
                        default: beside=w.height>w.width && location[0]>bounds.width()/2;break;
                    }
                    if(!beside)throw new AssertionError("Pulse should track the rocker side after rotation");
                    if(expected!=null){
                        if(!root.isLaidOut()||root.getWidth()==0)return false;
                        Bitmap raster=Bitmap.createBitmap(root.getWidth(),root.getHeight(),Bitmap.Config.ARGB_8888);
                        root.draw(new android.graphics.Canvas(raster));
                        boolean horizontal=rotation==Surface.ROTATION_90||rotation==Surface.ROTATION_270;
                        int a=horizontal?raster.getPixel(raster.getWidth()/3,raster.getHeight()/2):raster.getPixel(raster.getWidth()/2,raster.getHeight()/3);
                        int b=horizontal?raster.getPixel(2*raster.getWidth()/3,raster.getHeight()/2):raster.getPixel(raster.getWidth()/2,2*raster.getHeight()/3);
                        raster.recycle();
                        boolean reverse=rotation==Surface.ROTATION_180||rotation==Surface.ROTATION_270;
                        if(isRed(reverse?b:a)!=(expected==RockerKey.UP)||isRed(reverse?a:b)!=(expected==RockerKey.DOWN))
                            throw new AssertionError("Wrong rocker end is red for "+expected+" at rotation "+rotation);
                    }
                    return true;
                }
            }
        }
        return false;
    }
    private static boolean isRed(int color){
        return android.graphics.Color.red(color)>200 && android.graphics.Color.green(color)<100;
    }
    void broadcastButtons(String original,int color)throws IOException{
        // A caller without MacroDroid's signature permission cannot force an overlay.
        shell("am broadcast -a dev.vlad.socialmenu.OPEN_SOCIAL -p dev.vlad.socialmenu");
        waitForIdleSync();
        runOnMainSync(()->{if(panel()!=null||hasTriggerPulse())throw new AssertionError("Untrusted broadcast activated feedback or panel");});
        String relay="am broadcast -f 0x20 -n com.arlosoft.macrodroid/.ButtonSender -a dev.vlad.socialmenu.OPEN_";
        String[] actions={"SOCIAL","DEV","SETTINGS","NOTIFICATIONS"};
        String[] titles={"Social & dating","Dev tools","Settings","Notifications"};
        for(int i=0;i<actions.length;i++){
            String title=titles[i];
            shell(relay+actions[i]);
            await(()->floatingTitle(title),"Direct button must open "+title);
            RockerKey expected=new RockerKey[]{RockerKey.UP,RockerKey.UP,RockerKey.UNKNOWN,RockerKey.DOWN}[i];
            await(()->hasTriggerPulse(expected),"Accepted macro should pulse beside the rocker");
            verify(original,color);
            await(()->!hasTriggerPulse(),"Feedback must expire");
        }
        shell(relay+"SHORTCUTS");
        await(()->find(panel(),"Open Notifications")!=null,"Direct button opens main card");
        verify(original,color);
        shell("input keyevent KEYCODE_BACK");
        await(()->panel()==null,"Direct button panel closes");
        verify(original,color);
    }
    void activityButtons(String original)throws IOException{
        String[] names={"MenuActivity","DevMenuActivity","SettingsMenuActivity","NotificationsMenuActivity"};
        String[] titles={"Social & dating","Dev tools","Settings","Notifications"};
        for(int i=0;i<names.length;i++){
            String title=titles[i];
            shell("am start -a android.intent.action.MAIN -f 0x10000000 -n dev.vlad.socialmenu/."+names[i]);
            await(()->floatingTitle(title),"Button must open floating "+title);
            RockerKey expected=new RockerKey[]{RockerKey.UP,RockerKey.UP,RockerKey.UNKNOWN,RockerKey.DOWN}[i];
            await(()->hasTriggerPulse(expected),"Launch Activity trigger should pulse");
            // Launch Activity can briefly pause the app. It must resume behind the card.
            long end=SystemClock.elapsedRealtime()+3000;
            while(!original.equals(resumed()) && SystemClock.elapsedRealtime()<end)SystemClock.sleep(50);
            if(!original.equals(resumed()))throw new AssertionError("Button took over the screen");
        }
        click("Back");
        await(()->find(panel(),"Open Notifications")!=null,"Button Back returns to floating hub");
        shell("input keyevent KEYCODE_BACK");
        await(()->panel()==null,"Button panel closes");
        Context c=getTargetContext();
        c.getSharedPreferences("appearance",0).edit().putBoolean("keep-app-visible",false).commit();
        shell("am start -W -a android.intent.action.MAIN -n dev.vlad.socialmenu/.MenuActivity --es volume_key down");
        await(()->MenuActivity.activeMenu.get()!=null && MenuActivity.activeMenu.get().hasWindowFocus(),
            "Full-screen button must honor the floating mode opt-out");
        await(()->hasTriggerPulse(RockerKey.DOWN),"Explicit key must override the full-screen default");
        if(!resumed().contains("dev.vlad.socialmenu/.MenuActivity"))throw new AssertionError("Full-screen fallback");
        runOnMainSync(()->MenuActivity.activeMenu.get().finish());
        await(()->MenuActivity.visibleCards.isEmpty(),"Full-screen button dismissed");
        c.getSharedPreferences("appearance",0).edit().putBoolean("keep-app-visible",true).commit();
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
            shell("input keyevent KEYCODE_VOLUME_UP");
            runOnMainSync(()->{if(hasTriggerPulse()||panel()!=null)throw new AssertionError("Unmapped volume key activated Side Tab");});
            shell("input keyevent KEYCODE_VOLUME_DOWN");

            for(boolean match:new boolean[]{false,true}){
                WallpaperSource.setMode(c,match?WallpaperSource.Mode.MATCH:WallpaperSource.Mode.PHOTO_OR_DEFAULT);
                runOnMainSync(()->EdgeTabService.running.get().handle.performClick());
                await(()->panel()!=null&&panel().hasWindowFocus(),"Edge must open panel");verify(original,color);
                runOnMainSync(()->{if(hasTriggerPulse())throw new AssertionError("Edge tap triggered volume feedback");});
                click("Open Social & dating");verify(original,color);
                runOnMainSync(()->{if(hasTriggerPulse())throw new AssertionError("Folder tap triggered volume feedback");});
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
                await(()->find(panel(),"Open Notifications")!=null && panel().hasWindowFocus(),
                        "Main card must regain focus before dismissal");
                if(match)shell("input tap 12 300");
                else shell("input keyevent KEYCODE_BACK");
                await(()->panel()==null,(match?"Outside tap":"Back")+" must close the card");
                verify(original,color);
                await(()->EdgeTabService.running.get().handle.isShown(),"Handle returns after dismissal");
            }
            broadcastButtons(original,color);
            activityButtons(original);
            c.getSharedPreferences("favorite-apps",0).edit().putString("slot-0","com.android.settings").commit();
            runOnMainSync(()->EdgeTabService.running.get().handle.performClick());
            click("Favorite 1: Settings");
            await(()->panel()==null,"Intentional app launch closes only the card");
            long deadline=SystemClock.elapsedRealtime()+5000;
            while(!resumed().contains("com.android.settings") && SystemClock.elapsedRealtime()<deadline)SystemClock.sleep(80);
            if(!resumed().contains("com.android.settings"))throw new AssertionError("Favorite did not launch");
            out.putString("stream","PASS foreground identity, visibility, Back, outside tap, activity buttons, direct buttons and full-screen opt-out");status=-1;
        }catch(Throwable e){out.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));}
        finally{c.stopService(service);}
        finish(status,out);
    }
}
