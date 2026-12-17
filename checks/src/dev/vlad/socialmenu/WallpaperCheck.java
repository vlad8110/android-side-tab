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
 private volatile TabletSetupActivity setup;
 @Override public void callActivityOnResume(Activity activity){
  super.callActivityOnResume(activity);
  if(activity instanceof TabletSetupActivity)setup=(TabletSetupActivity)activity;
 }
 View find(View v,String text){if(v instanceof TextView&&text.equals(((TextView)v).getText().toString()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=find(((ViewGroup)v).getChildAt(i),text);if(f!=null)return f;}return null;}
 void check(boolean ok,String text){if(!ok)throw new AssertionError(text);}
 void await(BooleanSupplier test,String why){long end=SystemClock.elapsedRealtime()+8000;while(SystemClock.elapsedRealtime()<end){if(test.getAsBoolean())return;SystemClock.sleep(40);}throw new AssertionError(why);}
 int pixel(Context context){WallpaperCard card=new WallpaperCard(context);card.setBounds(0,0,200,200);Bitmap image=Bitmap.createBitmap(200,200,Bitmap.Config.ARGB_8888);card.draw(new Canvas(image));int color=image.getPixel(100,100);image.recycle();return color;}
 private void toggle(TabletSetupActivity setup,String label){
  runOnMainSync(()->find(setup.getWindow().getDecorView(),label).performClick());
  waitForIdleSync();
 }
 void send(TabletSetupActivity activity,int code,Uri uri){
  Intent[] launched={null};
  ActivityMonitor monitor=new ActivityMonitor(){
   public ActivityResult onStartActivity(Intent intent){
    launched[0]=intent;
    return new ActivityResult(code,uri==null?null:new Intent().setData(uri));
   }
  };
  addMonitor(monitor);
  try{toggle(activity,"Choose wallpaper");}finally{removeMonitor(monitor);}
  check(launched[0]!=null&&MediaStore.ACTION_PICK_IMAGES.equals(launched[0].getAction())
    &&"image/*".equals(launched[0].getType()),"Use Android image picker");
 }
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();Uri uri=null;try{
  Context context=getTargetContext();String[] permissions=context.getPackageManager().getPackageInfo(context.getPackageName(),android.content.pm.PackageManager.GET_PERMISSIONS).requestedPermissions;for(String permission:permissions)check(!permission.contains("STORAGE")&&!permission.startsWith("android.permission.READ_MEDIA"),"No broad storage/media permission in APK");
  check(pixel(context)==Color.BLACK,"Default must be pure black");
  startActivitySync(new Intent(context,TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();
  SetupPages.open(this,setup,"Appearance");
  check(!TabletAppearance.largeIcons(setup)&&!TabletAppearance.hideLabels(setup),"Unchanged icon defaults");
  toggle(setup,"Larger icons");
  check(TabletAppearance.largeIcons(setup)&&!TabletAppearance.hideLabels(setup),"Size independent of labels");
  toggle(setup,"Hide icon labels");toggle(setup,"Larger icons");
  check(!TabletAppearance.largeIcons(setup)&&TabletAppearance.hideLabels(setup),"Labels independent of size");
  toggle(setup,"Hide icon labels");
  check(find(setup.getWindow().getDecorView(),"Match phone wallpaper")==null,"Retired matching control");
  uri=TestImages.create(context);
  send(setup,Activity.RESULT_OK,uri);
  await(()->WallpaperSource.current()!=null,"Import");
  waitForIdleSync();
  Bitmap original=WallpaperSource.current();
  check(original.getWidth()==1536&&original.getHeight()==1152,"Bounded proportional image");
  check(Color.blue(pixel(context))>60,"Chosen image reaches card");
  send(setup,Activity.RESULT_CANCELED,null);
  check(WallpaperSource.current()==original,"Cancel preserves previous photo");
  send(setup,Activity.RESULT_OK,Uri.parse("content://bad.side.tab/missing"));
  SystemClock.sleep(500);
  check(WallpaperSource.current()==original,"Failed import preserves previous photo");
  toggle(setup,"AMOLED Black");
  check(pixel(context)==Color.BLACK&&WallpaperSource.hasImage(context),"Black keeps the saved image");
  toggle(setup,"Saved wallpaper");
  check(Color.blue(pixel(context))>60,"Saved image can be re-enabled");
  View ink=find(setup.getWindow().getDecorView(),"E Ink mode");
  check(ink instanceof Switch && !((Switch)ink).isChecked(),"Optional E Ink switch defaults off");
  toggle(setup,"E Ink mode");
  check(pixel(context)==Color.WHITE,"E Ink replaces wallpaper with opaque white paper");
  check(new WallpaperCard(context,true).eInk,"Floating E Ink card uses paper");
  ShortcutMenuActivity inkHub=(ShortcutMenuActivity)startActivitySync(new Intent(context,ShortcutMenuActivity.class).setAction(MenuActivity.PREVIEW).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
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
  toggle(setup,"E Ink mode");
  check(Color.blue(pixel(context))>60,"Leaving E Ink restores the selected wallpaper");
  toggle(setup,"Remove wallpaper");
  await(()->WallpaperSource.current()==null&&!WallpaperSource.hasImage(context),"Remove private copy");
  check(pixel(context)==Color.BLACK,"Removing restores black");
  try(java.io.InputStream in=context.getContentResolver().openInputStream(uri)){check(in!=null,"Original is untouched");}
  out.putString("stream","PASS import, cancellation, errors, modes, E Ink, removal and privacy");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));finish(0,out);}
 finally{if(uri!=null)getTargetContext().getContentResolver().delete(uri,null,null);}}
}
