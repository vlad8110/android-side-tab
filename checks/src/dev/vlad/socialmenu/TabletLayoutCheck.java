package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.graphics.*;import android.view.*;import android.widget.*;import java.util.*;
public final class TabletLayoutCheck extends Instrumentation {
 void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 View find(View v,String name){if(name.equals(v.getContentDescription()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=find(((ViewGroup)v).getChildAt(i),name);if(f!=null)return f;}return null;}
 ShortcutMenuActivity hub(){return (ShortcutMenuActivity)startActivitySync(new Intent(getTargetContext(),ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));}
 void awaitCard(Class<?> type){long end=SystemClock.elapsedRealtime()+5000;while(SystemClock.elapsedRealtime()<end){MenuActivity card=MenuActivity.activeMenu.get();if(card!=null&&card.getClass()==type){waitForIdleSync();return;}SystemClock.sleep(40);}throw new AssertionError("Missing card "+type.getSimpleName());}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();try{
  getTargetContext().getSharedPreferences("card-names",0).edit().clear().commit();
  ShortcutMenuActivity h=hub();waitForIdleSync();runOnMainSync(()->{
   WallpaperCard bg=new WallpaperCard(h);bg.setBounds(0,0,200,200);Bitmap image=Bitmap.createBitmap(200,200,Bitmap.Config.ARGB_8888);bg.draw(new Canvas(image));check(Color.alpha(image.getPixel(50,100))==255,"Background fallback is opaque without an image");
   ViewGroup row=(ViewGroup)find(h.getWindow().getDecorView(),"Open Social & dating").getParent();check(row.getChildAt(2)==find(h.getWindow().getDecorView(),"Open Settings"),"Settings third");check(row.getChildAt(3)==find(h.getWindow().getDecorView(),"Open Notifications"),"Notifications at right end");
   NotificationTracker.counts=Collections.singletonMap("com.android.settings",6);h.panel().updateBadges();ViewGroup notify=(ViewGroup)row.getChildAt(3),settings=(ViewGroup)row.getChildAt(2);check("6".equals(((TextView)((ViewGroup)notify.getChildAt(0)).getChildAt(1)).getText().toString()),"Notification count follows bell");check("6".equals(((TextView)((ViewGroup)settings.getChildAt(0)).getChildAt(1)).getText().toString()),"Group badge retains its own app count");
   find(h.getWindow().getDecorView(),"Open Settings").performClick();
  });awaitCard(SettingsMenuActivity.class);runOnMainSync(()->check(MenuActivity.activeMenu.get() instanceof SettingsMenuActivity,"Third icon opens Settings"));
  ShortcutMenuActivity n=hub();waitForIdleSync();runOnMainSync(()->find(n.getWindow().getDecorView(),"Open Notifications").performClick());awaitCard(NotificationsMenuActivity.class);runOnMainSync(()->{check(MenuActivity.activeMenu.get() instanceof NotificationsMenuActivity,"Last icon opens Notifications");MenuActivity.activeMenu.get().finish();});NotificationTracker.counts=Collections.emptyMap();out.putString("stream","PASS opaque fallback, four groups, group/notification badges and launch destinations\n");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}}
}
