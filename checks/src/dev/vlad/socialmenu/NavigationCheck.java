package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import java.util.*;
public final class NavigationCheck extends Instrumentation {
 void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 View find(View v,String value){if(value.equals(v.getContentDescription())||(v instanceof TextView&&value.equals(((TextView)v).getText().toString())))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View found=find(((ViewGroup)v).getChildAt(i),value);if(found!=null)return found;}return null;}
 EditText input(View v){if(v instanceof EditText)return (EditText)v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){EditText e=input(((ViewGroup)v).getChildAt(i));if(e!=null)return e;}return null;}
 void singleLine(View v){if(v instanceof TextView){TextView t=(TextView)v;if(t.getTag()!=null&&"app-label".equals(t.getTag()))check(t.getMaxLines()<=2&&t.getEllipsize()==android.text.TextUtils.TruncateAt.END,"App names use at most two bounded lines");}if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)singleLine(((ViewGroup)v).getChildAt(i));}
 View panel(MenuActivity card){return card.getWindow().getDecorView().findViewWithTag("side-tab-panel");}
 String backStyle(MenuActivity activity){
  View view=find(activity.getWindow().getDecorView(),"Back to main card");
  check(view instanceof TextView && view.isClickable(),"Missing labeled Back button");
  TextView back=(TextView)view;
  check("‹".contentEquals(back.getText()),"Back should show the folder chevron");
  int[] position=new int[2];back.getLocationInWindow(position);
  return Arrays.toString(position)+":"+back.getWidth()+":"+back.getHeight()+":"+back.getTextSize()+":"+back.getCurrentTextColor();
 }
 MenuActivity current(){return MenuActivity.activeMenu.get();}
 void awaitCard(Class<?> type){
  long end=SystemClock.elapsedRealtime()+8000;
  while(SystemClock.elapsedRealtime()<end){
   boolean[] ready={false};
   runOnMainSync(()->{
    MenuActivity a=current();
    View card=a!=null&&a.getClass()==type?panel(a):null;
    ready[0]=card!=null&&card.isLaidOut()&&card.getTranslationX()==0f;
   });
   if(ready[0])return;
   SystemClock.sleep(32);
  }
  throw new AssertionError("Missing or moving card "+type);
 }
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();try{
  getTargetContext().getSharedPreferences("favorite-apps",0).edit().clear().commit();getTargetContext().getSharedPreferences("card-names",0).edit().clear().commit();getTargetContext().getSharedPreferences("card-apps",0).edit().putString("social","[]").commit();
  ShortcutMenuActivity hub=(ShortcutMenuActivity)startActivitySync(new Intent(getTargetContext(),ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();final int[] size=new int[2];final String[] groupBack=new String[1];
  runOnMainSync(()->{View root=hub.getWindow().getDecorView();check(find(root,"Side Tab")==null,"Main heading removed for tighter layout");check(find(root,"Open Folder")==null,"Extra folder removed");check(find(root,"Favorites")!=null,"Main panel has Favorites row");check(find(root,"Recent Apps")!=null,"Main panel has recent row");View favorites=root.findViewWithTag("favorites-row"),recent=root.findViewWithTag("recents-row");check(favorites instanceof ViewGroup&&((ViewGroup)favorites).getChildCount()==12,"Twelve favorite slots");check(recent instanceof ViewGroup&&((ViewGroup)recent).getChildCount()==4,"Four recent slots even when unavailable");check(favorites.getTop()<recent.getTop(),"Favorites above recent apps");size[0]=panel(hub).getWidth();size[1]=panel(hub).getHeight();singleLine(root);find(root,"Open Socials").performClick();});awaitCard(MenuActivity.class);
  runOnMainSync(()->{MenuActivity group=current();check(panel(group).getWidth()==size[0]&&panel(group).getHeight()<size[1],"Folder keeps its width and shorter height");size[1]=panel(group).getHeight();groupBack[0]=backStyle(group);ViewGroup grid=group.getWindow().getDecorView().findViewWithTag("group-grid");check(grid!=null&&grid.getChildCount()==1&&((GridLayout)grid).getColumnCount()==4,"Empty group has exactly one add button");find(group.getWindow().getDecorView(),"Add apps").performClick();});waitForIdleSync();
  runOnMainSync(()->{MenuActivity group=current();check(panel(group).getHeight()==size[1],"App picker stays in fixed panel");group.panel().handleBack();check(group.getWindow().getDecorView().findViewWithTag("group-grid")!=null,"Back cancels app picker");find(group.getWindow().getDecorView(),"Back to main card").performClick();});awaitCard(ShortcutMenuActivity.class);
  runOnMainSync(()->{find(current().getWindow().getDecorView(),"Choose favorite 3").performClick();});waitForIdleSync();runOnMainSync(()->{input(current().getWindow().getDecorView()).setText("Settings");});waitForIdleSync();runOnMainSync(()->{View choose=find(current().getWindow().getDecorView(),"Add Settings");check(choose!=null,"Installed apps available to Favorites");ListView picker=(ListView)choose.getParent();picker.performItemClick(choose,picker.getPositionForView(choose),0);});waitForIdleSync();runOnMainSync(()->{current().panel().renameDialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();});waitForIdleSync();runOnMainSync(()->{check(find(current().getWindow().getDecorView(),"Favorite 3: Settings")!=null,"Favorite choice appears in correct slot");find(current().getWindow().getDecorView(),"Recent Apps").performClick();});awaitCard(RecentMenuActivity.class);runOnMainSync(()->{check(panel(current()).getHeight()==size[1],"Recent history retains panel height");current().panel().handleBack();});awaitCard(ShortcutMenuActivity.class);
  runOnMainSync(()->{find(current().getWindow().getDecorView(),"Open Notifications").performClick();});awaitCard(NotificationsMenuActivity.class);runOnMainSync(()->{MenuActivity alerts=current();check(panel(alerts).getHeight()==size[1],"Notifications retain same panel size");check(groupBack[0].equals(backStyle(alerts)),"Notifications must match folder Back position, size and color");find(alerts.getWindow().getDecorView(),"Back to main card").performClick();});awaitCard(ShortcutMenuActivity.class);
  runOnMainSync(()->{check(find(current().getWindow().getDecorView(),"Favorite 3: Settings")!=null,"Favorite persists after navigation");});long now=SystemClock.uptimeMillis();getUiAutomation().injectInputEvent(MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,20,600,0),true);getUiAutomation().injectInputEvent(MotionEvent.obtain(now,now+80,MotionEvent.ACTION_UP,20,600,0),true);SystemClock.sleep(300);waitForIdleSync();check(current()==null||current().isFinishing(),"Outside tap closes whole panel");getTargetContext().getSharedPreferences("favorite-apps",0).edit().clear().commit();getTargetContext().getSharedPreferences("card-apps",0).edit().remove("social").commit();out.putString("stream","PASS fixed cards, twelve favorites and four recents, one add button, same-size picker, Back and notification navigation\n");finish(-1,out);
 }catch(Throwable t){out.putString("stream","FAILED "+t);finish(0,out);}}
}
