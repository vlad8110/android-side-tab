package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import java.util.*;
public final class DragOrderCheck extends Instrumentation {
 void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 View find(View v,String desc){if(desc.equals(v.getContentDescription()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View found=find(((ViewGroup)v).getChildAt(i),desc);if(found!=null)return found;}return null;}
 void touch(int action,long down,float x,float y){android.view.MotionEvent event=android.view.MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,x,y,0);event.setSource(InputDevice.SOURCE_TOUCHSCREEN);check(getUiAutomation().injectInputEvent(event,true),"Touch injected");event.recycle();}
 // The initial panel layout may still report a screen origin of (0,0).
 // Start accessibility first, then wait for the focused, positioned window.
 int[] centers(MenuActivity hub,String source,String target){
  getUiAutomation();
  long deadline=SystemClock.uptimeMillis()+5000;
  int[] previous=null;
  while(SystemClock.uptimeMillis()<deadline){
   int[] points=new int[4];
   runOnMainSync(()->{
    View root=hub.getWindow().getDecorView();
    if(!root.hasWindowFocus()||!root.isLaidOut())return;
    int[] position=new int[2];
    View panel=root.findViewWithTag("side-tab-panel");
    if(panel==null||!panel.isLaidOut())return;
    panel.getLocationOnScreen(position);
    if(position[1]==0)return;
    for(int i=0;i<2;i++){
     View cell=find(root,i==0?source:target);
     if(cell==null||!cell.isShown()||cell.getWidth()==0||cell.getHeight()==0)return;
     cell.getLocationOnScreen(position);
     points[i*2]=position[0]+cell.getWidth()/2;
     points[i*2+1]=position[1]+cell.getHeight()/2;
    }
   });
   if(points[3]!=0&&Arrays.equals(points,previous))return points;
   previous=points;SystemClock.sleep(80);
  }
  throw new AssertionError("Drag targets never settled: "+source+" to "+target);
 }
 void drag(MenuActivity hub,String source,String target){
  int[] p=centers(hub,source,target);
  long down=SystemClock.uptimeMillis();
  touch(MotionEvent.ACTION_DOWN,down,p[0],p[1]);
  SystemClock.sleep(ViewConfiguration.getLongPressTimeout()+200);
  for(int i=1;i<=16;i++){
   touch(MotionEvent.ACTION_MOVE,down,p[0]+(p[2]-p[0])*i/16f,p[1]+(p[3]-p[1])*i/16f);
   SystemClock.sleep(25);
  }
  touch(MotionEvent.ACTION_UP,down,p[2],p[3]);
  SystemClock.sleep(350);waitForIdleSync();
 }
 void clickText(String text){android.view.accessibility.AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();for(android.view.accessibility.AccessibilityNodeInfo node:root.findAccessibilityNodeInfosByText(text)){android.view.accessibility.AccessibilityNodeInfo target=node;while(target!=null&&!target.isClickable())target=target.getParent();if(target!=null&&target.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK)){waitForIdleSync();return;}}throw new AssertionError("Missing edit control: "+text);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();try{Context c=getTargetContext();c.getSharedPreferences("group-order",0).edit().clear().commit();c.getSharedPreferences("card-names",0).edit().clear().commit();c.getSharedPreferences("favorite-apps",0).edit().clear().putString("slot-0","com.android.settings").putString("slot-1","com.android.chrome").putString("slot-4","preserve.hidden.panel().favorite").commit();ShortcutMenuActivity initial=(ShortcutMenuActivity)startActivitySync(new Intent(c,ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();SystemClock.sleep(250);
  c.getSharedPreferences("card-apps",0).edit().putString("social","[{\"label\":\"Settings\",\"package\":\"com.android.settings\"}]").commit();
  runOnMainSync(()->initial.panel().showMenu());
  drag(initial,"Open Socials","Open Socials");
  MenuActivity folder=MenuActivity.activeMenu.get();
  check(folder!=null&&folder.getClass()==MenuActivity.class,"A stationary hold opens the one-app folder");
  drag(folder,"Settings","Open Socials");
  runOnMainSync(()->{check(folder.panel().renameDialog!=null&&folder.panel().renameDialog.isShowing(),"Dropping an app on the active folder tab offers removal");folder.panel().renameDialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();});
  runOnMainSync(()->{
   ViewGroup grid=folder.getWindow().getDecorView().findViewWithTag("group-grid");
   check(grid.getChildCount()==2&&find(grid,"Settings")!=null,"One app plus one add button");
   find(grid,"Add apps").performClick();
   check(folder.panel().pickerOpen,"Folder add opens the app picker");
   folder.finish();
  });
  waitForIdleSync();
  ShortcutMenuActivity h=(ShortcutMenuActivity)startActivitySync(new Intent(c,ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  drag(h,"Open Socials","Open Settings");check(h.panel().groupOrder().equals(Arrays.asList("development","settings","social")),"Native folder drag saves new order");runOnMainSync(()->{ViewGroup row=h.getWindow().getDecorView().findViewWithTag("group-row");check("Open Notifications".equals(row.getChildAt(4).getContentDescription()),"Notifications remain at far right");check(h.panel().renameDialog==null||!h.panel().renameDialog.isShowing(),"Holding group starts drag instead of rename");});
  drag(h,"Favorite 1: Settings","Choose favorite 3");check("com.android.settings".equals(c.getSharedPreferences("favorite-apps",0).getString("slot-2",null)),"Favorite drag into empty slot persists");check("com.android.chrome".equals(c.getSharedPreferences("favorite-apps",0).getString("slot-0",null)),"Other Favorites shift in order");check("preserve.hidden.panel().favorite".equals(c.getSharedPreferences("favorite-apps",0).getString("slot-4",null)),"Hidden fifth favorite preserved");
  drag(h,"Open Settings","Favorite 3: Settings");check(h.panel().groupOrder().equals(Arrays.asList("development","settings","social"))&&"com.android.settings".equals(c.getSharedPreferences("favorite-apps",0).getString("slot-2",null)),"Cross-row drop leaves both orders intact");
  runOnMainSync(()->h.finish());ShortcutMenuActivity reopened=(ShortcutMenuActivity)startActivitySync(new Intent(c,ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();runOnMainSync(()->{check(reopened.panel().groupOrder().equals(Arrays.asList("development","settings","social")),"Group order survives reopening");check(find(reopened.getWindow().getDecorView(),"Favorite 3: Settings")!=null,"Favorite order survives reopening");check(find(reopened.getWindow().getDecorView(),"Edit Favorites").performClick(),"Favorites edit remains available");});waitForIdleSync();clickText("1. Chrome");clickText("Remove app");check(c.getSharedPreferences("favorite-apps",0).getString("slot-0",null)==null&&"com.android.settings".equals(c.getSharedPreferences("favorite-apps",0).getString("slot-2",null)),"Favorites edit removes only selected shortcut");runOnMainSync(()->reopened.finish());c.getSharedPreferences("group-order",0).edit().clear().commit();c.getSharedPreferences("favorite-apps",0).edit().clear().commit();out.putString("stream","PASS native group/favorite drag, empty-slot move, order persistence, fixed Notifications, hidden-slot preservation cross-row rejection and edit/removal access\n");finish(-1,out);}catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}}
}
