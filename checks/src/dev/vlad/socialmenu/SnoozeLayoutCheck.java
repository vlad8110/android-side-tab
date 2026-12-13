package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.graphics.Rect;import android.os.*;import android.view.*;import android.widget.*;import java.util.*;
/** Regression: Back stays touchable on short screens; rotation keeps edits. */
public final class SnoozeLayoutCheck extends Instrumentation {
 View find(View v,String text){if(text.equals(v.getContentDescription()))return v;if(v instanceof TextView&&text.equals(((TextView)v).getText().toString()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=find(((ViewGroup)v).getChildAt(i),text);if(f!=null)return f;}return null;}
 void check(boolean ok,String text){if(!ok)throw new AssertionError(text);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();try{
 NotificationTracker.counts=Collections.singletonMap("com.android.settings",1);
 NotificationsMenuActivity card=(NotificationsMenuActivity)startActivitySync(new Intent(getTargetContext(),NotificationsMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();
 runOnMainSync(()->card.panel().snoozeOptions(new AppCatalog.Entry("Settings","com.android.settings")));waitForIdleSync();
 runOnMainSync(()->{View back=find(card.getWindow().getDecorView(),"Back");Rect rect=new Rect();check(back!=null&&back.getGlobalVisibleRect(rect)&&rect.height()==back.getHeight(),"Snooze Back must be fully visible on short screens");View custom=find(card.getWindow().getDecorView(),"Custom time");custom.requestRectangleOnScreen(new Rect(0,0,custom.getWidth(),custom.getHeight()),true);Rect option=new Rect();check(custom.getGlobalVisibleRect(option)&&option.height()==custom.getHeight(),"Custom time must be reachable by scrolling");card.panel().customTime=Calendar.getInstance();card.panel().customTime.set(2028,3,30,17,42,0);card.panel().showMenu();card.recreate();});
 long end=SystemClock.elapsedRealtime()+5000;while((MenuActivity.activeMenu.get()==card||MenuActivity.activeMenu.get()==null)&&SystemClock.elapsedRealtime()<end)SystemClock.sleep(50);waitForIdleSync();
 runOnMainSync(()->{NotificationsMenuActivity next=(NotificationsMenuActivity)MenuActivity.activeMenu.get();check(next!=null&&next!=card&&next.panel().customTime!=null&&next.panel().snoozeTarget!=null,"Recreation must preserve unfinished snooze");check(next.panel().customTime.get(Calendar.HOUR_OF_DAY)==17&&next.panel().customTime.get(Calendar.MINUTE)==42&&next.panel().customTime.get(Calendar.DAY_OF_MONTH)==30,"Selected date/time preserved");View back=find(next.getWindow().getDecorView(),"Back");Rect r=new Rect();check(back.getGlobalVisibleRect(r)&&r.height()==back.getHeight(),"Custom snooze Back stays visible");next.finish();});
 out.putString("stream","PASS reachable preset/custom Back and snooze recreation\n");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}}
}
