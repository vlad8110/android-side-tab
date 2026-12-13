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
 View find(View v,String text){if(v instanceof TextView&&text.equals(((TextView)v).getText().toString()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=find(((ViewGroup)v).getChildAt(i),text);if(f!=null)return f;}return null;}
 void check(boolean ok,String text){if(!ok)throw new AssertionError(text);}
 void await(BooleanSupplier test,String why){long end=SystemClock.elapsedRealtime()+8000;while(SystemClock.elapsedRealtime()<end){if(test.getAsBoolean())return;SystemClock.sleep(40);}throw new AssertionError(why);}
 void result(TabletSetupActivity setup,int code,Uri uri){final Intent[] sent={null};ActivityMonitor monitor=new ActivityMonitor(){public ActivityResult onStartActivity(Intent intent){sent[0]=intent;return new ActivityResult(code,uri==null?null:new Intent().setData(uri));}};addMonitor(monitor);try{runOnMainSync(()->find(setup.getWindow().getDecorView(),"Choose background").performClick());waitForIdleSync();}finally{removeMonitor(monitor);}check(sent[0]!=null&&MediaStore.ACTION_PICK_IMAGES.equals(sent[0].getAction())&&"image/*".equals(sent[0].getType()),"Image-only system picker requested");}
 int pixel(Context context){WallpaperCard card=new WallpaperCard(context);card.setBounds(0,0,200,200);Bitmap image=Bitmap.createBitmap(200,200,Bitmap.Config.ARGB_8888);card.draw(new Canvas(image));int color=image.getPixel(100,100);image.recycle();return color;}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();Uri uri=null;try{
  Context context=getTargetContext();String[] permissions=context.getPackageManager().getPackageInfo(context.getPackageName(),android.content.pm.PackageManager.GET_PERMISSIONS).requestedPermissions;for(String permission:permissions)check(!permission.contains("STORAGE")&&!permission.startsWith("android.permission.READ_MEDIA"),"No broad storage/media permission in APK");
  WallpaperSource.request(context,true);await(()->WallpaperSource.current()==null,"No image on fresh install");check(Color.alpha(WallpaperSource.color())==255,"Opaque color/dark fallback without image");
  Bitmap system=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);system.eraseColor(Color.RED);getUiAutomation().adoptShellPermissionIdentity();try{WallpaperManager.getInstance(context).setBitmap(system);}finally{getUiAutomation().dropShellPermissionIdentity();}await(()->Color.red(WallpaperSource.color())>Color.blue(WallpaperSource.color())+10,"Permission-free fallback follows red wallpaper colors");
  TabletSetupActivity setup=(TabletSetupActivity)startActivitySync(new Intent(context,TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();
  runOnMainSync(()->{check(find(setup.getWindow().getDecorView(),"Choose background")!=null,"Choose background available");check(find(setup.getWindow().getDecorView(),"Remove background")!=null,"Remove background available");});
  result(setup,Activity.RESULT_CANCELED,null);check(!WallpaperSource.hasImage(context),"Cancel leaves fallback unchanged");
  uri=TestImages.create(context);result(setup,Activity.RESULT_OK,uri);await(()->WallpaperSource.current()!=null&&WallpaperSource.hasImage(context),"Chosen image copied privately");
  Bitmap chosen=WallpaperSource.current();check(chosen.getWidth()==1024&&chosen.getHeight()==768,"Image downscaled once with aspect ratio retained");check(chosen.getPixel(400,300)==0xff3264a0,"Chosen image content retained");
  runOnMainSync(()->{check(pixel(context)==0xff285080,"Chosen background rendered with neutral tint");context.getSharedPreferences("appearance",0).edit().putBoolean("solid-dark",true).commit();check(pixel(context)==0xff181818,"Solid dark overrides chosen image");context.getSharedPreferences("appearance",0).edit().putBoolean("solid-dark",false).putBoolean("monochrome",true).commit();check(pixel(context)==0xff181818,"Monochrome retains solid dark cards");context.getSharedPreferences("appearance",0).edit().clear().commit();});
  check(find(setup.getWindow().getDecorView(),"Match phone wallpaper") instanceof Switch,"Wallpaper matching switch available");
  runOnMainSync(()->find(setup.getWindow().getDecorView(),"Match phone wallpaper").performClick());
  result(setup,Activity.RESULT_CANCELED,null);
  ShortcutMenuActivity hub=(ShortcutMenuActivity)startActivitySync(new Intent(context,ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();
  check((hub.getWindow().getAttributes().flags&WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)!=0,"Ask Android to display the wallpaper");
  View panel=hub.getWindow().getDecorView().findViewWithTag("side-tab-panel");
  int[] point=new int[2];panel.getLocationOnScreen(point);
  point[0]+=hub.dp(8);point[1]+=panel.getHeight()/2;
  if(Build.VERSION.SDK_INT>=34)check(!hub.getWindow().getAttributes().areWallpaperTouchEventsEnabled(),"Wallpaper must not receive panel touches");
  await(()->{Bitmap screen=getUiAutomation().takeScreenshot();int c=screen.getPixel(point[0],point[1]);screen.recycle();return Color.red(c)>70&&Color.blue(c)<12&&Color.green(c)<12;},"Red wallpaper visible through card");
  system.eraseColor(Color.BLUE);getUiAutomation().adoptShellPermissionIdentity();try{WallpaperManager.getInstance(context).setBitmap(system);}finally{getUiAutomation().dropShellPermissionIdentity();}system.recycle();await(()->Color.blue(WallpaperSource.color())>Color.red(WallpaperSource.color())+10,"Wallpaper-color listener refreshes fallback automatically");
  await(()->{Bitmap screen=getUiAutomation().takeScreenshot();int c=screen.getPixel(point[0],point[1]);screen.recycle();return Color.blue(c)>70&&Color.red(c)<12&&Color.green(c)<12;},"Actual blue system wallpaper visible through card above setup");
  runOnMainSync(()->{
   for(String override:new String[]{"monochrome","solid-dark"}){
    context.getSharedPreferences("appearance",0).edit().putBoolean(override,true).commit();
    check(pixel(context)==0xff181818,"Style overrides phone wallpaper");
    context.getSharedPreferences("appearance",0).edit().remove(override).commit();
   }
  });
  check(WallpaperSource.hasImage(context),"Matching preserves the chosen photo");
  runOnMainSync(hub::finish);waitForIdleSync();
  runOnMainSync(()->find(setup.getWindow().getDecorView(),"Match phone wallpaper").performClick());
  check(pixel(context)==0xff285080,"Turning matching off restores the photo");
  context.getContentResolver().delete(uri,null,null);uri=null;
  Bitmap saved=BitmapFactory.decodeFile(new java.io.File(context.getNoBackupFilesDir(),"card-background.png").getPath());check(saved!=null&&saved.getWidth()==1024&&saved.getPixel(400,300)==0xff3264a0,"Private scaled copy survives deleting original media");saved.recycle();
  result(setup,Activity.RESULT_CANCELED,null);check(WallpaperSource.current()==chosen,"Cancel preserves existing selection");
  result(setup,Activity.RESULT_OK,Uri.parse("content://invalid.side.tab/image"));SystemClock.sleep(500);check(WallpaperSource.current()==chosen&&WallpaperSource.hasImage(context),"Unreadable selection preserves previous background");
  runOnMainSync(()->find(setup.getWindow().getDecorView(),"Remove background").performClick());await(()->!WallpaperSource.hasImage(context)&&WallpaperSource.current()==null,"Remove deletes private copy and cached pixels");check(Color.alpha(WallpaperSource.color())==255,"Removal restores opaque color fallback");runOnMainSync(setup::finish);
  out.putString("stream","PASS live system wallpaper, picker intent, cancellation, scaled private image, original deletion, invalid input, both style overrides, removal and permission-free fallback\n");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}finally{if(uri!=null)getTargetContext().getContentResolver().delete(uri,null,null);}}
}
