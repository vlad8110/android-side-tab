package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.service.notification.*;import java.util.function.BooleanSupplier;
/** A full ledger must leave overflow alerts in Android, include their badge, and recover after opening. */
public final class NotificationCapacityCheck extends Instrumentation {
 static final String TEST="dev.vlad.cardnotificationtest";
 void await(BooleanSupplier condition,String message){long end=SystemClock.elapsedRealtime()+8000;while(SystemClock.elapsedRealtime()<end){if(condition.getAsBoolean())return;SystemClock.sleep(50);}throw new AssertionError(message);}
 boolean active(int id){NotificationTracker s=NotificationTracker.running.get();if(s==null)return false;for(StatusBarNotification n:s.getActiveNotifications())if(TEST.equals(n.getPackageName())&&n.getId()==id)return true;return false;}
 void post(int id){getTargetContext().sendBroadcast(new Intent().setClassName(TEST,TEST+".CommandReceiver").putExtra("id",id));}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();try{
  await(()->NotificationTracker.running.get()!=null&&NotificationTracker.running.get().connected,"Listener connected");
  runOnMainSync(()->{NotificationTracker s=NotificationTracker.running.get();long now=System.currentTimeMillis()-1000;for(int i=0;i<256;i++)s.ledger.post(new NotificationCounter.Item("capacity"+i,TEST,null,1,false,false),now);if(!s.save())throw new AssertionError("Seed persistence failed");s.publish();});
  post(2000);await(()->NotificationTracker.count(TEST)==257,"Overflow contributes to combined badge");if(!active(2000))throw new AssertionError("Overflow alert was removed from Android");
  runOnMainSync(()->{if(!NotificationTracker.changeAlertState(TEST,System.currentTimeMillis()+700))throw new AssertionError("Overflow snooze persistence failed");});await(()->NotificationTracker.count(TEST)==0&&!active(2000),"Snooze hides retained and active overflow");await(()->NotificationTracker.count(TEST)==257&&active(2000),"Both retained and Android overflow return at snooze deadline");
  runOnMainSync(()->NotificationTracker.appOpened(TEST));await(()->NotificationTracker.count(TEST)==0&&!active(2000),"Opening clears retained/overflow alerts");
  post(2001);await(()->NotificationTracker.count(TEST)==1&&!active(2001),"Capture resumes after capacity freed");
  out.putString("stream","PASS full ledger keeps overflow in Android, combined counts, clearing and resumed durable capture\n");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}}
}
