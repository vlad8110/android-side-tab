package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import java.util.*;import org.json.*;
public final class ShowcasePrivacy extends Instrumentation {
 String mode;public void onCreate(Bundle b){super.onCreate(b);mode=b.getString("mode","isolate");start();}
 public void onStart(){Bundle out=new Bundle();try{
  android.service.notification.NotificationListenerService.requestRebind(new ComponentName(getTargetContext(),NotificationTracker.class));long end=SystemClock.elapsedRealtime()+15000;while((NotificationTracker.running.get()==null||!NotificationTracker.running.get().connected)&&SystemClock.elapsedRealtime()<end)SystemClock.sleep(50);
  NotificationTracker service=NotificationTracker.running.get();if(service==null||!service.connected)throw new IllegalStateException("Notification service not connected");
  final Exception[] failure={null};runOnMainSync(()->{try{
   android.content.SharedPreferences prefs=getTargetContext().getSharedPreferences("showcase-privacy",0);
   if(mode.equals("isolate")){
    if(prefs.contains("original"))throw new IllegalStateException("Existing recovery snapshot must be restored first");
    JSONArray original=new JSONArray();long now=System.currentTimeMillis();Set<String> packages=new HashSet<>();
    for(NotificationLedger.Entry entry:service.ledger.entries())if(!entry.item.pkg.startsWith("dev.vlad.notificationdemo.")){
     original.put(new JSONObject().put("key",entry.item.key).put("posted",entry.posted).put("until",entry.snoozedUntil));if(entry.snoozedUntil<=now)packages.add(entry.item.pkg);
    }
    if(!prefs.edit().putString("original",original.toString()).commit())throw new IllegalStateException("Could not save recovery snapshot");
    for(String pkg:packages)service.ledger.snooze(pkg,now+7200000,now);
    if(!service.save())throw new IllegalStateException("Could not save temporary snooze");service.publish();
   }else{
    String saved=prefs.getString("original",null);if(saved==null)throw new IllegalStateException("No recovery snapshot");JSONArray original=new JSONArray(saved);Map<String,JSONObject> lookup=new HashMap<>();for(int i=0;i<original.length();i++){JSONObject item=original.getJSONObject(i);lookup.put(item.getString("key"),item);}
    List<NotificationLedger.Entry> current=new ArrayList<>();for(NotificationLedger.Entry entry:service.ledger.entries()){
     JSONObject old=lookup.get(entry.item.key);long until=old!=null&&old.getLong("posted")==entry.posted?old.getLong("until"):entry.snoozedUntil;
     current.add(new NotificationLedger.Entry(entry.item,entry.posted,entry.title,entry.body,until));
    }
    service.ledger.restore(current,service.ledger.openedTimes());if(!service.save())throw new IllegalStateException("Restore failed; recovery snapshot retained");service.publish();prefs.edit().remove("original").commit();
   }
  }catch(Exception e){failure[0]=e;}});
  if(failure[0]!=null)throw failure[0];out.putString("stream","PASS "+mode+"; original notification deadlines preserved\n");finish(-1,out);
 }catch(Exception e){out.putString("stream","FAILED "+e);finish(0,out);}}
}
