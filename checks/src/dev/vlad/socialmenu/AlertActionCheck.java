package dev.vlad.socialmenu;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ListView;
import java.util.function.BooleanSupplier;

public final class AlertActionCheck extends Instrumentation {
 static final String TEST="dev.vlad.cardnotificationtest";
 void await(BooleanSupplier condition,String why){
  long end=SystemClock.elapsedRealtime()+8500;
  while(SystemClock.elapsedRealtime()<end){if(condition.getAsBoolean())return;SystemClock.sleep(60);}
  throw new AssertionError(why);
 }
 void post(int id){
  getTargetContext().sendBroadcast(new Intent().setClassName(TEST,TEST+".CommandReceiver").putExtra("id",id));
 }
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){
  Bundle out=new Bundle();
  try{
   Context app=getTargetContext();
   await(()->NotificationTracker.running.get()!=null,"Listener did not bind");
   post(701);
   await(()->NotificationTracker.count(TEST)==1,"First alert missing");
   if(EdgeTabService.edgeDestination(app)!=NotificationsMenuActivity.class)throw new AssertionError("Alerts first");
   app.getSharedPreferences("appearance",0).edit().putBoolean(EdgeTabService.ALERTS_FIRST,false).commit();
   if(EdgeTabService.edgeDestination(app)!=ShortcutMenuActivity.class)throw new AssertionError("Favorites first");
   runOnMainSync(()->NotificationTracker.setEnabled(app,false));
   post(702);SystemClock.sleep(650);
   if(!NotificationTracker.previews.isEmpty()||!NotificationTracker.receivedTimes.isEmpty()||NotificationTracker.allTotal()!=0)throw new AssertionError("Stopped listener shows previews");
   boolean present=false;
   for(android.service.notification.StatusBarNotification n:NotificationTracker.running.get().getActiveNotifications())
    if(n.getId()==702&&TEST.equals(n.getPackageName()))present=true;
   if(!present)throw new AssertionError("Stopped listener dismissed an alert");
   runOnMainSync(()->NotificationTracker.setEnabled(app,true));
   await(()->NotificationTracker.count(TEST)==2,"Restart did not recover alerts");
   NotificationsMenuActivity card=(NotificationsMenuActivity)startActivitySync(new Intent(app,NotificationsMenuActivity.class).setAction(MenuActivity.PREVIEW).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
   waitForIdleSync();
   runOnMainSync(()->{
    ListView list=card.findViewById(android.R.id.list);
    for(int i=0;i<list.getChildCount();i++)if(String.valueOf(list.getChildAt(i).getContentDescription()).contains("test 702")){list.getChildAt(i).performClick();break;}
   });
   await(()->{
    AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();
    return root!=null&&!root.findAccessibilityNodeInfosByText("Message 702").isEmpty();
   },"Tap did not open the exact fixture message");
   post(703);
   await(()->NotificationTracker.count(TEST)>0,"No alert before revoke");
   try(ParcelFileDescriptor pipe=getUiAutomation().executeShellCommand("cmd notification disallow_listener dev.vlad.socialmenu/.NotificationTracker")){
    new ParcelFileDescriptor.AutoCloseInputStream(pipe).read();
   }
   await(()->NotificationTracker.allTotal()==0&&NotificationTracker.receivedTimes.isEmpty()&&NotificationTracker.previews.isEmpty(),"Stale state after revocation");
   out.putString("stream","PASS stop, restart, open exact message, revoke, alert routing");finish(-1,out);
  }catch(Throwable e){out.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));finish(0,out);}
 }
}
