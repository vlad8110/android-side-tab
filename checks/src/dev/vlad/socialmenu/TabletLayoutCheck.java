package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.graphics.*;import android.view.*;import android.widget.*;import java.util.*;
public final class TabletLayoutCheck extends Instrumentation {
 void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 View find(View v,String name){if(name.equals(v.getContentDescription()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=find(((ViewGroup)v).getChildAt(i),name);if(f!=null)return f;}return null;}
 ShortcutMenuActivity hub(){return (ShortcutMenuActivity)startActivitySync(new Intent(getTargetContext(),ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));}
 void checkSurface(ShortcutMenuActivity hub,boolean ink){
  ViewGroup card=hub.getWindow().getDecorView().findViewWithTag("side-tab-panel");
  ViewGroup row=card.findViewWithTag("group-row");
  View divider=card.getChildAt(card.indexOfChild(row)+1);
  Bitmap image=Bitmap.createBitmap(card.getWidth(),card.getHeight(),Bitmap.Config.ARGB_8888);
  card.getBackground().draw(new Canvas(image));
  int x=image.getWidth()/2;
  int header=image.getPixel(x,row.getTop());
  int line=image.getPixel(x,divider.getBottom()-1);
  int body=image.getPixel(x,image.getHeight()/2);
  image.recycle();
  if(ink)check(header==Color.WHITE&&body==Color.WHITE,"E Ink paper stays white");
  else check(body==Color.BLACK,"AMOLED body");
  for(String tag:new String[]{"group-row","favorites-row"}){
   ViewGroup cells=card.findViewWithTag(tag);ViewGroup tile=(ViewGroup)((ViewGroup)cells.getChildAt(0)).getChildAt(0);
   check(tile.getElevation()==0&&tile.getBackground()==null,tag+" has no added plate or shadow");
   View icon=tile.getChildAt(0);
   check(icon instanceof ImageView&&icon.getPaddingLeft()==0&&icon.getPaddingRight()==0
       &&icon.getPaddingTop()==0&&icon.getPaddingBottom()==0,tag+" preserves full icon size");
  }
 }
 void returnToFavorites(){
  MenuActivity card=MenuActivity.activeMenu.get();
  ViewGroup row=card.getWindow().getDecorView().findViewWithTag("group-row");
  View toggle=row.getChildAt(row.getChildCount()-1);
  check("Open Favorites".equals(toggle.getContentDescription())&&toggle.isClickable(),"Rightmost button returns to Favorites from "+card.getClass().getSimpleName());
  check(toggle.getHeight()==card.panel().dp(48)&&Math.abs(toggle.getWidth()-row.getChildAt(0).getWidth())<=1,"Favorites keeps the same touch target");
  runOnMainSync(toggle::performClick);
  awaitCard(ShortcutMenuActivity.class);
  View root=MenuActivity.activeMenu.get().getWindow().getDecorView();
  check(root.findViewWithTag("favorites-row")!=null&&find(root,"Open Notifications")!=null,"Favorites restores the bell");
  check(NotificationTracker.count("com.android.settings")==6,"Returning to Favorites preserves pending alerts");
 }
 void awaitCard(Class<?> type){long end=SystemClock.elapsedRealtime()+5000;while(SystemClock.elapsedRealtime()<end){MenuActivity card=MenuActivity.activeMenu.get();if(card!=null&&card.getClass()==type){waitForIdleSync();return;}SystemClock.sleep(40);}throw new AssertionError("Missing card "+type.getSimpleName());}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();try{
  getTargetContext().getSharedPreferences("card-names",0).edit().clear().commit();
  getTargetContext().getSharedPreferences("card-apps",0).edit().putString("settings","[{\"label\":\"Settings\",\"package\":\"com.android.settings\"},{\"label\":\"Fixture\",\"package\":\"dev.vlad.cardnotificationtest\"}]").commit();
  ShortcutMenuActivity h=hub();waitForIdleSync();runOnMainSync(()->{
   checkSurface(h,false);
   WallpaperCard bg=new WallpaperCard(h);bg.setBounds(0,0,200,200);Bitmap image=Bitmap.createBitmap(200,200,Bitmap.Config.ARGB_8888);bg.draw(new Canvas(image));check(Color.alpha(image.getPixel(50,100))==255,"Background fallback is opaque without an image");
   ViewGroup row=(ViewGroup)find(h.getWindow().getDecorView(),"Open Socials").getParent();check(row.getChildAt(2)==find(h.getWindow().getDecorView(),"Open Settings"),"Settings third");check(row.getChildAt(4)==find(h.getWindow().getDecorView(),"Open Notifications"),"Notifications at right end");
   NotificationTracker.counts=Collections.singletonMap("com.android.settings",6);h.panel().updateBadges();ViewGroup notify=(ViewGroup)row.getChildAt(4),settings=(ViewGroup)row.getChildAt(2);check("6".equals(((TextView)((ViewGroup)notify.getChildAt(0)).getChildAt(1)).getText().toString()),"Notification count follows bell");check("6".equals(((TextView)((ViewGroup)settings.getChildAt(0)).getChildAt(1)).getText().toString()),"Group badge retains its own app count");
   find(h.getWindow().getDecorView(),"Open Settings").performClick();
  });awaitCard(SettingsMenuActivity.class);runOnMainSync(()->check(MenuActivity.activeMenu.get() instanceof SettingsMenuActivity,"Third icon opens Settings"));
  returnToFavorites();
  // Close the singleTop main card before starting a fresh E Ink activity.
  runOnMainSync(MenuActivity.activeMenu.get()::finish);waitForIdleSync();
  getTargetContext().getSharedPreferences("appearance",0).edit().putBoolean(TabletAppearance.E_INK,true).commit();
  ShortcutMenuActivity n=hub();waitForIdleSync();runOnMainSync(()->{
   checkSurface(n,true);
   find(n.getWindow().getDecorView(),"Open Notifications").performClick();
  });awaitCard(NotificationsMenuActivity.class);returnToFavorites();
  runOnMainSync(()->find(MenuActivity.activeMenu.get().getWindow().getDecorView(),"Open Notifications").performClick());
  awaitCard(NotificationsMenuActivity.class);runOnMainSync(()->{check(MenuActivity.activeMenu.get() instanceof NotificationsMenuActivity,"Last icon opens Notifications");MenuActivity.activeMenu.get().finish();});NotificationTracker.counts=Collections.emptyMap();out.putString("stream","PASS standard and E Ink surfaces, opaque fallback, four groups, badges and launch destinations\n");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}}
}
