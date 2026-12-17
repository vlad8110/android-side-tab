package dev.vlad.socialmenu;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BooleanSupplier;

public final class SettingsBackupCheck extends Instrumentation {
    TabletSetupActivity setup;
    ContentResolver files;
    Uri uri;
    static final String SAVE="Back up settings", RESTORE="Restore settings";

    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    SharedPreferences prefs(String name){return getTargetContext().getSharedPreferences(name,0);}
    void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    void await(BooleanSupplier test,String message){
        long end=SystemClock.elapsedRealtime()+8000;
        while(SystemClock.elapsedRealtime()<end){
            if(test.getAsBoolean())return;
            SystemClock.sleep(50);
        }
        throw new AssertionError(message);
    }
    Button action(String name){
        ArrayList<View> views=new ArrayList<>();
        setup.getWindow().getDecorView().findViewsWithText(views,name,View.FIND_VIEWS_WITH_TEXT);
        for(View view:views)if(view instanceof Button && name.contentEquals(((Button)view).getText()))
            return (Button)view;
        throw new AssertionError("Missing "+name);
    }
    void choose(String label,boolean cancel){
        Intent[] sent={null};
        ActivityMonitor monitor=new ActivityMonitor(){
            @Override public ActivityResult onStartActivity(Intent intent){
                sent[0]=intent;
                return new ActivityResult(cancel?Activity.RESULT_CANCELED:Activity.RESULT_OK,new Intent().setData(uri));
            }
        };
        addMonitor(monitor);
        try{runOnMainSync(()->action(label).performClick());waitForIdleSync();}
        finally{removeMonitor(monitor);}
        String expected=SAVE.equals(label)?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT;
        check(sent[0]!=null&&expected.equals(sent[0].getAction())&&sent[0].hasCategory(Intent.CATEGORY_OPENABLE),"Scoped document picker");
    }
    void dialog(String label){
        await(()->{
            AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();
            if(root!=null)for(AccessibilityNodeInfo node:root.findAccessibilityNodeInfosByText(label))
                if(label.equalsIgnoreCase(String.valueOf(node.getText()))&&node.isClickable())
                    return node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            return false;
        },"No dialog button "+label);
        waitForIdleSync();
    }
    String read(){
        try(InputStream stream=files.openInputStream(uri);Scanner scanner=new Scanner(stream,"UTF-8")){
            scanner.useDelimiter("\\A");
            return scanner.hasNext()?scanner.next():"";
        }catch(IOException error){throw new AssertionError(error);}
    }
    @Override public void onStart(){
        Bundle out=new Bundle();int result=0;
        try{
            Context app=getTargetContext();files=app.getContentResolver();
            setup=(TabletSetupActivity)startActivitySync(new Intent(app,TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            SetupPages.open(this,setup,"Backup & restore");
            waitForIdleSync();action(SAVE);action(RESTORE);
            ContentValues meta=new ContentValues();
            meta.put(MediaStore.MediaColumns.DISPLAY_NAME,"Test Side Tab settings.json");
            meta.put(MediaStore.MediaColumns.MIME_TYPE,"application/json");
            uri=files.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,meta);
            prefs("card-names").edit().putString("social","Friends").commit();
            prefs("card-apps").edit().putString("social","[{\"package\":\"com.android.settings\",\"label\":\"Settings\"}]").commit();
            prefs("folder-icons").edit().putString("social","symbol:star").commit();
            prefs("favorite-apps").edit().putString("slot-1","com.android.settings").putString("slot-11","com.android.chrome").putString("slot-9","dev.vlad.cardnotificationtest/dev.vlad.cardnotificationtest.QuickView").commit();
            String folder="folder-0123456789abcdef0123456789abcdef";
            prefs("group-order").edit().putString("ids","settings,"+folder+",social,development").putString("hidden","development").commit();
            prefs("card-names").edit().putString(folder,"Reading").commit();
            prefs("card-apps").edit().putString(folder,"[{\"package\":\"dev.vlad.cardnotificationtest\",\"label\":\"Test\",\"activity\":\"dev.vlad.cardnotificationtest.QuickView\"}]").commit();
            prefs("folder-icons").edit().putString(folder,"symbol:star").commit();
            prefs("appearance").edit().putBoolean("solid-dark",true).putBoolean("keep-app-visible",false).putBoolean("alerts-first",false).putBoolean("e-ink",true).putBoolean("large-icons",true).putBoolean("hide-icon-labels",true).commit();
            prefs("edge-tab").edit().putFloat("position",.75f).commit();
            prefs("retained-card-badges").edit().putString("private","personal-message").commit();
            prefs("suggestion-exclusions").edit().putBoolean("com.android.settings",true).commit();
            String[] names={"suggestion-exclusions","card-names","card-apps","folder-icons","favorite-apps","group-order","appearance","edge-tab"};
            Map<String,Map<String,?>> before=new HashMap<>();
            for(String section:names)before.put(section,prefs(section).getAll());
            choose(SAVE,false);
            await(()->read().trim().endsWith("}"),"Settings saved");
            String saved=read();
            check(saved.contains("Friends")&&!saved.contains("personal-message")&&!saved.contains("enabled"),"Only user settings exported");
            for(String section:names)prefs(section).edit().clear().commit();
            prefs("appearance").edit().putBoolean("monochrome",true).commit();
            choose(RESTORE,true);check(!prefs("card-names").contains("social"),"Picker cancellation");
            choose(RESTORE,false);dialog("Cancel");check(!prefs("card-names").contains("social"),"Cancel restore");
            choose(RESTORE,false);dialog("Restore");
            await(()->{for(String section:names)if(!before.get(section).equals(prefs(section).getAll()))return false;return true;},"Settings round trip including defaults");
            check(prefs("retained-card-badges").contains("private"),"Private data untouched");
            for(String invalid:Arrays.asList(saved.substring(0,saved.length()/2),saved.replace("symbol:star","invalid:command"),saved.replace("position","enabled"),saved.replace("QuickView","Bad/Component"))){
                try(OutputStream stream=files.openOutputStream(uri,"wt")){stream.write(invalid.replace("Friends","Other").getBytes(StandardCharsets.UTF_8));}
                choose(RESTORE,false);dialog("OK");
                for(String section:names)check(before.get(section).equals(prefs(section).getAll()),"Bad input modified "+section);
            }
            org.json.JSONObject old=new org.json.JSONObject(saved);
            old.remove("suggestion-exclusions");old.remove("app-icons");old.put("side-tab-settings",1);
            for(int i=4;i<12;i++)old.getJSONObject("favorite-apps").remove("slot-"+i);
            old.getJSONObject("group-order").remove("hidden");
            old.getJSONObject("group-order").put("ids","settings,social,development");
            for(String section:Arrays.asList("card-names","card-apps","folder-icons"))old.getJSONObject(section).remove(folder);
            old.getJSONObject("appearance").put("match-wallpaper",true).put("solid-dark",false);
            old.getJSONObject("appearance").remove("keep-app-visible");
            old.getJSONObject("appearance").remove("alerts-first");
            old.getJSONObject("appearance").remove("e-ink");
            old.getJSONObject("appearance").remove("large-icons");
            old.getJSONObject("appearance").remove("hide-icon-labels");
            try(OutputStream stream=files.openOutputStream(uri,"wt")){
                stream.write(old.toString().getBytes(StandardCharsets.UTF_8));
            }
            choose(RESTORE,false);dialog("Restore");
            await(()->prefs("appearance").getBoolean("keep-app-visible",true),"Older backups use floating mode");
            check(!TabletAppearance.largeIcons(getTargetContext())&&!TabletAppearance.hideLabels(getTargetContext()),"Old backups restore standard icons and labels");
            check(!prefs("group-order").contains("hidden"),"Old backup restores all built-in folders");
            check(!prefs("appearance").contains("match-wallpaper")&&prefs("appearance").getBoolean("solid-dark",false),"Older matching backups fall back to black");
            for(String section:Arrays.asList("card-names","card-apps","folder-icons"))check(!prefs(section).contains(folder),"Restoring older backup removes superseded custom folder data");
            for(org.json.JSONObject conflicting : Arrays.asList(old,new org.json.JSONObject(saved))){
                conflicting.getJSONObject("appearance").put("solid-dark",true);
                try(OutputStream stream=files.openOutputStream(uri,"wt")){
                    stream.write(conflicting.toString().getBytes(StandardCharsets.UTF_8));
                }
                SettingsBackup.read(app,uri).restore(app);
                check(prefs("appearance").getBoolean("solid-dark",false)
                    && !prefs("appearance").getBoolean("match-wallpaper",false),"Conflicting backup preserves only solid dark");
            }
            runOnMainSync(setup::finish);
            out.putString("stream","PASS scoped backup, confirmation, cancellation, restore and invalid input");
            result=-1;
        }catch(Throwable e){out.putString("stream","FAILED "+e);}
        finally{if(uri!=null)files.delete(uri,null,null);}
        finish(result,out);
    }
}
