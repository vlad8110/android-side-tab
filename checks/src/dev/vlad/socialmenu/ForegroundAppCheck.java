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
        return title.contentEquals(view.getAccessibilityPaneTitle());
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
        String[] actions={"SOCIAL","DEV","SETTINGS","NOTIFICATIONS","SEARCH"};
        String[] titles={"Socials","Dev","Settings","Notifications","Search apps"};
        for(int i=0;i<actions.length;i++){
            String title=titles[i];
            shell(relay+actions[i]);
            await(()->floatingTitle(title),"Direct button must open "+title);
            RockerKey expected=new RockerKey[]{RockerKey.UP,RockerKey.UP,RockerKey.UNKNOWN,RockerKey.DOWN,RockerKey.DOWN}[i];
            await(()->hasTriggerPulse(expected),"Accepted macro should pulse beside the rocker");
            verify(original,color);
            await(()->!hasTriggerPulse(),"Feedback must expire");
        }
        shell(relay+"SHORTCUTS");
        await(()->panel()!=null&&"Main card".contentEquals(panel().getAccessibilityPaneTitle()),"Direct button opens main card");
        await(()->hasTriggerPulse(RockerKey.DOWN),"Main card broadcast must highlight Volume Down");
        verify(original,color);
        shell("input keyevent KEYCODE_BACK");
        await(()->panel()==null,"Direct button panel closes");
        verify(original,color);
    }
    void verifyActivityReturn(String original)throws IOException{
        // Launch Activity may pause the fixture. Each resume increments its blue channel.
        long end=SystemClock.elapsedRealtime()+3000;
        while(SystemClock.elapsedRealtime()<end){
            if(original.equals(resumed())){
                int pixel=appPixel();
                if(pixel>=0xff184451 && pixel<=0xff184453)return;
            }
            SystemClock.sleep(50);
        }
        throw new AssertionError("Original app must resume and remain visible behind the main card");
    }
    void mainButton(String original)throws IOException{
        Context context=getTargetContext();
        NotificationTracker.counts=java.util.Collections.singletonMap(APP,1);
        try{
            if(EdgeTabService.edgeDestination(context)!=NotificationsMenuActivity.class)
                throw new AssertionError("Waiting alert must still redirect edge taps");
            String main="am start -n dev.vlad.socialmenu/.ShortcutMenuActivity";
            shell(main+" -a android.intent.action.MAIN");
            await(()->panel()!=null&&"Main card".contentEquals(panel().getAccessibilityPaneTitle()) && panel().hasWindowFocus(),
                    "Main button must show shortcuts despite waiting alerts");
            await(()->hasTriggerPulse(RockerKey.DOWN),"Main button must highlight Volume Down");
            verifyActivityReturn(original);
            click("Open Notifications");
            await(()->floatingTitle("Notifications"),"Bell must still open Notifications");
            click("Open Favorites");
            await(()->floatingTitle("Main card"),"Favorites must bypass the waiting alert redirect");
            if(NotificationTracker.count(APP)!=1)throw new AssertionError("Favorites changed the pending alert");
            click("Open Notifications");
            await(()->floatingTitle("Notifications"),"The toggle must reopen alerts");
            shell(main+" --es volume_key up");
            await(()->panel()!=null&&"Main card".contentEquals(panel().getAccessibilityPaneTitle()) && panel().hasWindowFocus(),
                    "Repeating the shortcut must return to the main card");
            await(()->hasTriggerPulse(RockerKey.UP),"Explicit rocker override must work on the main card");
            verifyActivityReturn(original);
            shell("input keyevent KEYCODE_BACK");
            await(()->panel()==null,"One Back must close the main card");
        }finally{
            NotificationTracker.counts=java.util.Collections.emptyMap();
        }
    }
    void activityButtons(String original)throws IOException{
        String[] names={"MenuActivity","DevMenuActivity","SettingsMenuActivity","NotificationsMenuActivity","SearchMenuActivity"};
        String[] titles={"Socials","Dev","Settings","Notifications","Search apps"};
        for(int i=0;i<names.length;i++){
            String title=titles[i];
            shell("am start -a android.intent.action.MAIN -f 0x10000000 -n dev.vlad.socialmenu/."+names[i]);
            await(()->floatingTitle(title),"Button must open floating "+title);
            RockerKey expected=new RockerKey[]{RockerKey.UP,RockerKey.UP,RockerKey.UNKNOWN,RockerKey.DOWN,RockerKey.DOWN}[i];
            await(()->hasTriggerPulse(expected),"Launch Activity trigger should pulse");
            // Launch Activity can briefly pause the app. It must resume behind the card.
            long end=SystemClock.elapsedRealtime()+3000;
            while(!original.equals(resumed()) && SystemClock.elapsedRealtime()<end)SystemClock.sleep(50);
            if(!original.equals(resumed()))throw new AssertionError("Button took over the screen");
        }
        shell("input keyevent KEYCODE_BACK");
        await(()->panel()!=null&&"Main card".contentEquals(panel().getAccessibilityPaneTitle()),"Button Back returns to floating hub");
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
    private void verifyHold(EdgeTabService tab){
        VolumeDownHold press=new VolumeDownHold(()->EdgeTabService.openButton(SearchMenuActivity.class,RockerKey.DOWN));
        long tap=SystemClock.uptimeMillis();
        runOnMainSync(()->{
            press.event(new KeyEvent(tap,tap,KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_VOLUME_DOWN,0));
            press.event(new KeyEvent(tap,tap+60,KeyEvent.ACTION_UP,KeyEvent.KEYCODE_VOLUME_DOWN,0));
        });
        SystemClock.sleep(450);
        runOnMainSync(()->{if(panel()!=null)throw new AssertionError("Short tap opened Search");});
        long held=SystemClock.uptimeMillis();
        runOnMainSync(()->press.event(new KeyEvent(held,held,KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_VOLUME_DOWN,0)));
        await(()->floatingTitle("Search apps"),"Search must open before key release");
        runOnMainSync(()->{
            if(!press.alreadyOpened())throw new AssertionError("Duplicate launch during hold");
            press.event(new KeyEvent(held,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,KeyEvent.KEYCODE_VOLUME_DOWN,0));
            if(!press.alreadyOpened())throw new AssertionError("Duplicate launch at release");
        });
        // The Fold can deliver a second Search request well after key-up.
        // Check both the hold guard and the overlay path independently.
        SystemClock.sleep(950);
        await(()->!hasTriggerPulse(),"Hold marker did not finish");
        boolean[] kept=new boolean[3];
        runOnMainSync(()->{
            kept[0]=press.alreadyOpened();
            View first=panel();
            android.widget.EditText query=first.findViewWithTag("app-search");
            query.setText("calendar");
            EdgeTabService.openButton(SearchMenuActivity.class,RockerKey.DOWN);
            kept[1]=first==panel()&&query==panel().findViewWithTag("app-search")
                    &&"calendar".contentEquals(query.getText());
        });
        waitForIdleSync();
        runOnMainSync(()->kept[2]=!hasTriggerPulse());
        if(!kept[0]||!kept[1]||!kept[2])throw new AssertionError("Release replay suppressed="+kept[0]
                +", same search and query="+kept[1]+", no repeated rocker="+kept[2]);
        runOnMainSync(()->{
            View drawer=(View)panel().getParent();
            drawer.performClick();
            drawer.animate().cancel();
        });
        await(()->panel()==null&&tab.handle.isShown(),"Canceled drawer close must restore the edge tab");
        long again=SystemClock.uptimeMillis();
        runOnMainSync(()->press.event(new KeyEvent(again,again,KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_VOLUME_DOWN,0)));
        await(()->floatingTitle("Search apps"),"Next deliberate hold must still open Search");
        runOnMainSync(()->{
            press.event(new KeyEvent(again,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,KeyEvent.KEYCODE_VOLUME_DOWN,0));
            ((View)panel().getParent()).performClick();
        });
        await(()->panel()==null&&tab.handle.isShown(),"Second hold closes");
        await(()->!press.alreadyOpened(),"Independent later Search action was blocked");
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
            EdgeTabService tab=EdgeTabService.running.get();
            await(()->tab.handle.isAttachedToWindow(),"First handle was not attached");
            runOnMainSync(()->{
                // Simulate loss of the window while moving between Fold displays.
                tab.manager.removeViewImmediate(tab.handle);
                tab.refreshVisibility();
            });
            await(()->tab.handle!=null&&tab.handle.isAttachedToWindow()&&tab.handle.isShown(),"Lost edge window never recovered");
            SetupPages.open(this,setup,"Tab behavior");
            View option=setup.getWindow().getDecorView().findViewWithTag("hold-search");
            if(option==null)throw new AssertionError("Missing opt-in Volume Down hold control");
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
            runOnMainSync(()->{if(hasTriggerPulse()||panel()!=null)throw new AssertionError("Unmapped Volume Down activated Side Tab");});

            verifyHold(tab);
            for(boolean photo:new boolean[]{false,true}){
                if(photo){
                    android.net.Uri uri=TestImages.create(c);
                    try{
                        WallpaperSource.choose(c,uri,saved->{});
                        await(()->WallpaperSource.current()!=null&&WallpaperSource.usePhoto(c),"Photo was not applied");
                    }finally{c.getContentResolver().delete(uri,null,null);}
                }
                runOnMainSync(()->EdgeTabService.running.get().handle.performClick());
                await(()->panel()!=null&&panel().hasWindowFocus(),"Edge must open panel");verify(original,color);
                runOnMainSync(()->{if(hasTriggerPulse())throw new AssertionError("Edge tap triggered volume feedback");});
                click("Open Socials");verify(original,color);
                runOnMainSync(()->{if(hasTriggerPulse())throw new AssertionError("Folder tap triggered volume feedback");});
                shell("input keyevent KEYCODE_BACK");
                await(()->panel()!=null&&"Main card".contentEquals(panel().getAccessibilityPaneTitle()),"System Back returns to main card");
                click("Open Socials");
                runOnMainSync(()->{View active=find(panel(),"Open Socials");active.performLongClick();((MenuPanel)find(panel(),"Open Socials").getContext()).renameDialog.getListView().performItemClick(null,0,0);});
                await(()->editor(android.R.id.button2)!=null,"Rename editor opens over current app");
                if(!original.equals(resumed()))throw new AssertionError("Editor paused foreground app");
                runOnMainSync(()->editor(android.R.id.button2).performClick());
                await(()->editor(android.R.id.button2)==null,"Rename cancelled");
                await(()->panel()!=null && panel().hasWindowFocus()
                    && !panel().getRootWindowInsets().isVisible(WindowInsets.Type.ime()),"Keyboard closed");
                runOnMainSync(()->{find(panel(),"Open Socials").performLongClick();((MenuPanel)find(panel(),"Open Socials").getContext()).renameDialog.getListView().performItemClick(null,1,1);});shell("input keyevent KEYCODE_BACK");shell("input keyevent KEYCODE_BACK");
                click("Open Notifications");verify(original,color);shell("input keyevent KEYCODE_BACK");
                await(()->panel()!=null&&"Main card".contentEquals(panel().getAccessibilityPaneTitle()) && panel().hasWindowFocus(),
                        "Main card must regain focus before dismissal");
                if(photo)shell("input tap 12 300");
                else shell("input keyevent KEYCODE_BACK");
                await(()->panel()==null,(photo?"Outside tap":"Back")+" must close the card");
                verify(original,color);
                await(()->EdgeTabService.running.get().handle.isShown(),"Handle returns after dismissal");
            }
            broadcastButtons(original,color);
            mainButton(original);
            activityButtons(original);
            c.getSharedPreferences("favorite-apps",0).edit().putString("slot-0","com.android.settings").commit();
            runOnMainSync(()->EdgeTabService.running.get().handle.performClick());
            click("Favorite 1: Settings");
            await(()->panel()==null,"Intentional app launch closes only the card");
            long deadline=SystemClock.elapsedRealtime()+5000;
            while(!resumed().contains("com.android.settings") && SystemClock.elapsedRealtime()<deadline)SystemClock.sleep(80);
            if(!resumed().contains("com.android.settings"))throw new AssertionError("Favorite did not launch");
            c.getSharedPreferences("card-apps",0).edit().putString("social","[{\"label\":\"Fixture\",\"package\":\""+APP+"\"},{\"label\":\"Unavailable\",\"package\":\"not.installed\"}]").commit();
            runOnMainSync(()->EdgeTabService.running.get().handle.performClick());
            click("Open Socials");
            await(()->panel()==null,"Tapping the sole visible app must close the folder overlay");
            long launchBy=SystemClock.elapsedRealtime()+5000;
            while(!resumed().contains(APP)&&SystemClock.elapsedRealtime()<launchBy)SystemClock.sleep(50);
            if(!resumed().contains(APP))throw new AssertionError("Single-app folder did not launch its app");
            out.putString("stream","PASS foreground identity, visibility, Back, outside tap, activity buttons, direct buttons and full-screen opt-out");status=-1;
        }catch(Throwable e){out.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));}
        finally{c.stopService(service);}
        finish(status,out);
    }
}
