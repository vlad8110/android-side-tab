package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.graphics.*;import android.view.*;import android.widget.*;import java.util.*;
public final class TabletLayoutCheck extends Instrumentation {
 void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 View find(View v,String name){if(name.equals(v.getContentDescription()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=find(((ViewGroup)v).getChildAt(i),name);if(f!=null)return f;}return null;}
 ShortcutMenuActivity hub(){return (ShortcutMenuActivity)startActivitySync(new Intent(getTargetContext(),ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();try{
  getTargetContext().getSharedPreferences("card-names",0).edit().clear().commit();
  ShortcutMenuActivity h=hub();waitForIdleSync();runOnMainSync(()->{
   WallpaperCard bg=new WallpaperCard(h);bg.setBounds(0,0,200,200);try{java.lang.reflect.Field field=WallpaperSource.class.getDeclaredField("cached");field.setAccessible(true);Bitmap wallpaper=Bitmap.createBitmap(200,200,Bitmap.Config.ARGB_8888);wallpaper.eraseColor(Color.WHITE);new Canvas(wallpaper).drawRect(0,0,100,200,new Paint());field.set(null,wallpaper);}catch(Exception e){throw new RuntimeException(e);}
   Bitmap image=Bitmap.createBitmap(200,200,Bitmap.Config.ARGB_8888);bg.draw(new Canvas(image));check(image.getPixel(50,100)==0xff181818&&image.getPixel(150,100)==0xff181818,"Tablet card must be opaque charcoal independent of wallpaper");
   ViewGroup row=(ViewGroup)find(h.getWindow().getDecorView(),"Open Social & dating").getParent();check(row.getChildAt(2)==find(h.getWindow().getDecorView(),"Open Settings"),"Settings third");check(row.getChildAt(3)==find(h.getWindow().getDecorView(),"Open Notifications"),"Notifications at right end");
   NotificationTracker.counts=Collections.singletonMap("com.android.settings",6);h.updateBadges();ViewGroup notify=(ViewGroup)row.getChildAt(3),settings=(ViewGroup)row.getChildAt(2);check("6".equals(((TextView)((ViewGroup)notify.getChildAt(0)).getChildAt(1)).getText().toString()),"Notification count follows bell");check(((ViewGroup)settings.getChildAt(0)).getChildAt(1).getVisibility()==View.GONE,"Settings has no notification badge");
   find(h.getWindow().getDecorView(),"Open Settings").performClick();
  });waitForIdleSync();runOnMainSync(()->check(MenuActivity.activeMenu.get() instanceof SettingsMenuActivity,"Third icon opens Settings"));
  ShortcutMenuActivity n=hub();waitForIdleSync();runOnMainSync(()->find(n.getWindow().getDecorView(),"Open Notifications").performClick());waitForIdleSync();runOnMainSync(()->{check(MenuActivity.activeMenu.get() instanceof NotificationsMenuActivity,"Last icon opens Notifications");MenuActivity.activeMenu.get().finish();});NotificationTracker.counts=Collections.emptyMap();out.putString("stream","PASS solid background, swapped order, correct badge and both launch destinations\n");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}}
}
