package dev.vlad.socialmenu;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.util.function.BooleanSupplier;

/** Covers cancel, import, private scaled persistence, invalid input, style overrides and removal. */
public final class WallpaperCheck extends Instrumentation {
 // Dynamic wallpaper colors can recreate setup while the picker is returning.
 private volatile TabletSetupActivity setup;
 @Override public void callActivityOnResume(Activity activity){
  super.callActivityOnResume(activity);
  if(activity instanceof TabletSetupActivity)setup=(TabletSetupActivity)activity;
 }
 View find(View v,String text){if(v instanceof TextView&&text.equals(((TextView)v).getText().toString()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=find(((ViewGroup)v).getChildAt(i),text);if(f!=null)return f;}return null;}
 void check(boolean ok,String text){if(!ok)throw new AssertionError(text);}
 void await(BooleanSupplier test,String why){long end=SystemClock.elapsedRealtime()+8000;while(SystemClock.elapsedRealtime()<end){if(test.getAsBoolean())return;SystemClock.sleep(40);}throw new AssertionError(why);}
 void result(TabletSetupActivity setup,int code,Uri uri){final Intent[] sent={null};ActivityMonitor monitor=new ActivityMonitor(){public ActivityResult onStartActivity(Intent intent){sent[0]=intent;return new ActivityResult(code,uri==null?null:new Intent().setData(uri));}};addMonitor(monitor);try{runOnMainSync(()->find(setup.getWindow().getDecorView(),"Choose background").performClick());waitForIdleSync();}finally{removeMonitor(monitor);}check(sent[0]!=null&&MediaStore.ACTION_PICK_IMAGES.equals(sent[0].getAction())&&"image/*".equals(sent[0].getType()),"Image-only system picker requested");}
 int pixel(Context context){WallpaperCard card=new WallpaperCard(context);card.setBounds(0,0,200,200);Bitmap image=Bitmap.createBitmap(200,200,Bitmap.Config.ARGB_8888);card.draw(new Canvas(image));int color=image.getPixel(100,100);image.recycle();return color;}
 private void toggle(TabletSetupActivity setup,String label){
  runOnMainSync(()->find(setup.getWindow().getDecorView(),label).performClick());
  waitForIdleSync();
 }
 private void checkSwitches(TabletSetupActivity setup,boolean matching,boolean solid){
  View root=setup.getWindow().getDecorView();
  SharedPreferences prefs=setup.getSharedPreferences("appearance",0);
  check(((Switch)find(root,"Match phone wallpaper")).isChecked()==matching
      && ((Switch)find(root,"Solid dark cards")).isChecked()==solid,"Conflicting switches in setup");
  check(prefs.getBoolean("match-wallpaper",false)==matching
      && prefs.getBoolean("solid-dark",false)==solid,"Conflicting saved preferences");
 }
 private void checkDefault(Context context){
  ShortcutMenuActivity hub=(ShortcutMenuActivity)startActivitySync(
      new Intent(context,ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  waitForIdleSync();
  View root=hub.getWindow().getDecorView();
  View panel=root.findViewWithTag("side-tab-panel");
  Rect window=hub.getWindowManager().getCurrentWindowMetrics().getBounds();
  check(root.getWidth()==window.width()&&root.getHeight()==window.height(),
        "Background must cover the full display");
  check(panel.getWidth()==hub.panel().panelWidth()&&panel.getHeight()==hub.panel().panelHeight(),
        "Only the backdrop should expand");
  check((hub.getWindow().getAttributes().flags&WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)==0,
        "Default must not show the system wallpaper");
  await(()->{
   Bitmap screen=getUiAutomation().takeScreenshot();
   try {
    int w=screen.getWidth(),h=screen.getHeight();
    int[] origin=new int[2];panel.getLocationOnScreen(origin);
    int top=screen.getPixel(w/4,h/9),bottom=screen.getPixel(w/3,h*93/100);
    int dark=screen.getPixel(origin[0]+hub.panel().dp(8),origin[1]+panel.getHeight()/2);
    return Color.blue(top)>Color.red(top)+6 && Color.red(bottom)>Color.blue(bottom)+6
        && Color.red(dark)<10 && Color.green(dark)<10 && Color.blue(dark)<10;
   }finally{screen.recycle();}
  },"Default should have navy and burgundy edges around a near-black card");
  runOnMainSync(hub::finish);
  waitForIdleSync();
 }

 private void checkContinuity(ShortcutMenuActivity hub) throws java.io.IOException {
  // A strong horizon must cross the panel border at the same screen coordinates.
  Bitmap pattern=Bitmap.createBitmap(400,400,Bitmap.Config.ARGB_8888);
  pattern.eraseColor(Color.BLUE);
  Paint paint=new Paint();paint.setColor(Color.RED);
  new Canvas(pattern).drawRect(0,0,400,200,paint);
  getUiAutomation().adoptShellPermissionIdentity();
  try{WallpaperManager.getInstance(hub).setBitmap(pattern);}
  finally{getUiAutomation().dropShellPermissionIdentity();pattern.recycle();}
  await(()->{
   Bitmap screen=getUiAutomation().takeScreenshot();
   try{
    // Dynamic color changes can recreate the foreground activity.
    MenuActivity current=MenuActivity.activeMenu.get();
    if(!(current instanceof ShortcutMenuActivity))return false;
    View panel=current.getWindow().getDecorView().findViewWithTag("side-tab-panel");
    if(panel==null||!panel.isLaidOut())return false;
    int[] origin=new int[2];panel.getLocationOnScreen(origin);
    if(origin[0]<hub.panel().dp(5))return false;
    int outside=origin[0]-hub.panel().dp(5),inside=origin[0]+hub.panel().dp(7);
    int top=origin[1]+hub.panel().dp(26),bottom=origin[1]+panel.getHeight()-hub.panel().dp(26);
    if(Color.red(screen.getPixel(outside,top))<165||Color.blue(screen.getPixel(outside,bottom))<165)return false;
    int horizon=top;
    while(horizon<bottom&&Color.red(screen.getPixel(outside,horizon))>Color.blue(screen.getPixel(outside,horizon)))horizon++;
    int upper=screen.getPixel(inside,horizon-hub.panel().dp(6)),lower=screen.getPixel(inside,horizon+hub.panel().dp(6));
    return Color.red(upper)>50&&Color.blue(upper)<15&&Color.blue(lower)>50&&Color.red(lower)<15
        && Color.red(screen.getPixel(screen.getWidth()/2,2))>50
        && Color.blue(screen.getPixel(screen.getWidth()/3,screen.getHeight()-3))>50;
   }finally{screen.recycle();}
  },"One continuous wallpaper must reach the screen edges and remain legible under the card");
 }
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();Uri uri=null;try{
  Context context=getTargetContext();String[] permissions=context.getPackageManager().getPackageInfo(context.getPackageName(),android.content.pm.PackageManager.GET_PERMISSIONS).requestedPermissions;for(String permission:permissions)check(!permission.contains("STORAGE")&&!permission.startsWith("android.permission.READ_MEDIA"),"No broad storage/media permission in APK");
  WallpaperSource.request(context,true);await(()->WallpaperSource.current()==null,"No image on fresh install");check(Color.alpha(WallpaperSource.color())==255,"Opaque color/dark fallback without image");
  checkDefault(context);
  Bitmap system=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);system.eraseColor(Color.RED);getUiAutomation().adoptShellPermissionIdentity();try{WallpaperManager.getInstance(context).setBitmap(system);}finally{getUiAutomation().dropShellPermissionIdentity();}await(()->Color.red(WallpaperSource.color())>Color.blue(WallpaperSource.color())+10,"Permission-free fallback follows red wallpaper colors");
  startActivitySync(new Intent(context,TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();
  runOnMainSync(()->{check(find(setup.getWindow().getDecorView(),"Choose background")!=null,"Choose background available");check(find(setup.getWindow().getDecorView(),"Remove background")!=null,"Remove background available");});
  toggle(setup,"Match phone wallpaper");checkSwitches(setup,true,false);
  View ink=find(setup.getWindow().getDecorView(),"E Ink mode");
  check(ink instanceof Switch && !((Switch)ink).isChecked(),"Optional E Ink switch defaults off");
  toggle(setup,"E Ink mode");
  check(pixel(context)==Color.WHITE,"E Ink replaces wallpaper with opaque white paper");
  check(!new WallpaperCard(context,true).systemWallpaper,"Floating E Ink card uses paper");
  ShortcutMenuActivity inkHub=(ShortcutMenuActivity)startActivitySync(new Intent(context,ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  waitForIdleSync();
  View inkCard=inkHub.getWindow().getDecorView().findViewWithTag("side-tab-panel");
  View heading=find(inkCard,"Favorites");
  await(()->{
   int[] origin=new int[2];heading.getLocationOnScreen(origin);
   Bitmap frame=getUiAutomation().takeScreenshot();
   try{
    int paper=0,inkPixels=0;
    for(int y=origin[1];y<origin[1]+heading.getHeight();y++)for(int x=origin[0];x<origin[0]+heading.getWidth()/2;x++){
     int c=frame.getPixel(x,y);
     if(c==Color.WHITE)paper++;
     if(Color.red(c)<65 && Color.green(c)==Color.red(c) && Color.blue(c)==Color.red(c))inkPixels++;
    }
    return paper>200 && inkPixels>10;
   }finally{frame.recycle();}
  },"Dark heading on white paper in the rendered card");
  runOnMainSync(inkHub::finish);waitForIdleSync();
  check(((Switch)find(setup.getWindow().getDecorView(),"E Ink mode")).isChecked(),"E Ink survives reopening setup");
  toggle(setup,"E Ink mode");checkSwitches(setup,true,false);
  check(new WallpaperCard(context).systemWallpaper,"Leaving E Ink restores matching");

  toggle(setup,"Solid dark cards");checkSwitches(setup,false,true);
  toggle(setup,"Match phone wallpaper");checkSwitches(setup,true,false);
  toggle(setup,"Match phone wallpaper");checkSwitches(setup,false,false);
  // Upgrades preserve the old visible style when both flags were set.
  context.getSharedPreferences("appearance",0).edit().putBoolean("match-wallpaper",true).putBoolean("solid-dark",true).commit();
  runOnMainSync(setup::showSetup);checkSwitches(setup,false,true);
  result(setup,Activity.RESULT_CANCELED,null);check(!WallpaperSource.hasImage(context),"Cancel leaves fallback unchanged");
  checkSwitches(setup,false,true);
  uri=TestImages.create(context);result(setup,Activity.RESULT_OK,uri);await(()->WallpaperSource.current()!=null&&WallpaperSource.hasImage(context),"Chosen image copied privately");
  await(()->!((Switch)find(setup.getWindow().getDecorView(),"Solid dark cards")).isChecked(),"Saving a photo must show it");
  checkSwitches(setup,false,false);
  Bitmap chosen=WallpaperSource.current();check(chosen.getWidth()==1024&&chosen.getHeight()==768,"Image downscaled once with aspect ratio retained");check(chosen.getPixel(400,300)==0xff3264a0,"Chosen image content retained");
  runOnMainSync(()->{check(pixel(context)==0xff285080,"Chosen background rendered with neutral tint");context.getSharedPreferences("appearance",0).edit().putBoolean("solid-dark",true).commit();check(pixel(context)==0xff181818,"Solid dark overrides chosen image");context.getSharedPreferences("appearance",0).edit().putBoolean("solid-dark",false).putBoolean("monochrome",true).commit();check(pixel(context)==0xff181818,"Monochrome retains solid dark cards");context.getSharedPreferences("appearance",0).edit().clear().commit();});
  check(find(setup.getWindow().getDecorView(),"Match phone wallpaper") instanceof Switch,"Wallpaper matching switch available");
  runOnMainSync(()->find(setup.getWindow().getDecorView(),"Match phone wallpaper").performClick());
  result(setup,Activity.RESULT_CANCELED,null);
  ShortcutMenuActivity hub=(ShortcutMenuActivity)startActivitySync(new Intent(context,ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();
  check((hub.getWindow().getAttributes().flags&WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)!=0,"Ask Android to display the wallpaper");
  View panel=hub.getWindow().getDecorView().findViewWithTag("side-tab-panel");
  int[] point=new int[2];panel.getLocationOnScreen(point);
  point[0]+=hub.panel().dp(8);point[1]+=panel.getHeight()/2;
  if(Build.VERSION.SDK_INT>=34)check(!hub.getWindow().getAttributes().areWallpaperTouchEventsEnabled(),"Wallpaper must not receive panel touches");
  await(()->{Bitmap screen=getUiAutomation().takeScreenshot();int c=screen.getPixel(point[0],point[1]);screen.recycle();return Color.red(c)>70&&Color.blue(c)<12&&Color.green(c)<12;},"Red wallpaper visible through card");
  system.eraseColor(Color.BLUE);getUiAutomation().adoptShellPermissionIdentity();try{WallpaperManager.getInstance(context).setBitmap(system);}finally{getUiAutomation().dropShellPermissionIdentity();}system.recycle();await(()->Color.blue(WallpaperSource.color())>Color.red(WallpaperSource.color())+10,"Wallpaper-color listener refreshes fallback automatically");
  await(()->{Bitmap screen=getUiAutomation().takeScreenshot();int c=screen.getPixel(point[0],point[1]);screen.recycle();return Color.blue(c)>70&&Color.red(c)<12&&Color.green(c)<12;},"Actual blue system wallpaper visible through card above setup");
  context.getSharedPreferences("appearance",0).edit().putBoolean("monochrome",true).commit();
  check(pixel(context)==0xff181818,"Monochrome overrides matching");
  context.getSharedPreferences("appearance",0).edit().remove("monochrome").commit();
  checkContinuity(hub);
  check(WallpaperSource.hasImage(context),"Matching preserves the chosen photo");
  runOnMainSync(()->MenuActivity.activeMenu.get().finish());waitForIdleSync();
  TabletSetupActivity resumed=(TabletSetupActivity)startActivitySync(new Intent(context,TabletSetupActivity.class)
      .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));
  waitForIdleSync();
  checkSwitches(resumed,true,false);
  toggle(resumed,"Solid dark cards");checkSwitches(resumed,false,true);
  toggle(resumed,"Solid dark cards");checkSwitches(resumed,false,false);
  check(pixel(context)==0xff285080,"Turning both modes off restores the photo");
  context.getContentResolver().delete(uri,null,null);uri=null;
  Bitmap saved=BitmapFactory.decodeFile(new java.io.File(context.getNoBackupFilesDir(),"card-background.png").getPath());check(saved!=null&&saved.getWidth()==1024&&saved.getPixel(400,300)==0xff3264a0,"Private scaled copy survives deleting original media");saved.recycle();
  result(resumed,Activity.RESULT_CANCELED,null);check(WallpaperSource.current()==chosen,"Cancel preserves existing selection");
  result(resumed,Activity.RESULT_OK,Uri.parse("content://invalid.side.tab/image"));SystemClock.sleep(500);check(WallpaperSource.current()==chosen&&WallpaperSource.hasImage(context),"Unreadable selection preserves previous background");
  runOnMainSync(()->find(resumed.getWindow().getDecorView(),"Remove background").performClick());await(()->!WallpaperSource.hasImage(context)&&WallpaperSource.current()==null,"Remove deletes private copy and cached pixels");check(Color.alpha(WallpaperSource.color())==255,"Removal restores opaque color fallback");runOnMainSync(resumed::finish);
  out.putString("stream","PASS live system wallpaper, picker intent, cancellation, scaled private image, original deletion, invalid input, both style overrides, removal and permission-free fallback\n");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}finally{if(uri!=null)getTargetContext().getContentResolver().delete(uri,null,null);}}
}
