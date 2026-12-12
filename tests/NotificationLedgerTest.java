package dev.vlad.socialmenu;
import java.util.*;
public class NotificationLedgerTest {
 static NotificationCounter.Item item(String key,String pkg,String group,int number,boolean persistent,boolean summary){return new NotificationCounter.Item(key,pkg,group,number,persistent,summary);}
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static int count(NotificationLedger l,String pkg){return l.counts().getOrDefault(pkg,0);}
 public static void main(String[] args){
  NotificationLedger l=new NotificationLedger();l.setManaged(new HashSet<>(Arrays.asList("social","dev")));
  check(l.post(item("a","social",null,1,false,false),100),"Card notification was not selected for hiding");
  check(count(l,"social")==1,"Badge missing after notification dismissal");
  // Absence from the active list must not erase retained badges.
  check(count(l,"social")==1,"Retained badge lost");
  l.post(item("a","social",null,3,false,false),110);check(count(l,"social")==3,"Replacement inflated or lost count");
  check(!l.post(item("outside","outside",null,1,false,false),120),"Unmanaged notification hidden");
  check(!l.post(item("service","dev",null,1,true,false),120),"Permanent service hidden");
  l.post(item("b","social","chat",2,false,false),120);l.post(item("summary","social","chat",2,false,true),120);
  check(count(l,"social")==5,"Grouped alerts double counted");
  l.opened("social",115);check(count(l,"social")==2,"Opening cleared notifications received afterward");
  l.opened("social",130);check(count(l,"social")==0,"Opening did not clear badge");
  check(l.post(item("a","social",null,3,false,false),110)&&count(l,"social")==0,"Delayed active snapshot resurrected cleared badge");
  l.post(item("new","social",null,1,false,false),140);check(count(l,"social")==1,"New notification not counted after opening");
  NotificationLedger restored=new NotificationLedger();restored.restore(l.entries(),l.openedTimes());restored.setManaged(new HashSet<>(Arrays.asList("social","dev")));check(count(restored,"social")==1,"Restart lost badge");
  restored.opened("social",125);check(count(restored,"social")==1,"Old usage event cleared newer notification");
  restored.setManaged(Collections.singleton("dev"));check(count(restored,"social")==0,"Removing app retained badge");check(!restored.post(item("unfiltered","social",null,1,false,false),150),"Removed app still filtered");
  restored.setManaged(new HashSet<>(Arrays.asList("social","dev")));check(restored.post(item("reenrolled","social",null,2,false,false),160)&&count(restored,"social")==2,"Readding app did not enable policy");
  restored.post(item("reenrolled","social",null,1,false,false),155);check(count(restored,"social")==2,"Older snapshot replaced a newer badge");
  check(!restored.post(item("reenrolled","social",null,0,true,false),170)&&count(restored,"social")==0,"Persistent replacement retained an alert badge");
  NotificationLedger all=new NotificationLedger();all.manageAll();
  check(all.post(item("sms1","messages",null,1,false,false),200),"Non-card app notification was not captured");
  all.post(item("sms2","messages",null,1,false,false),201);
  check(count(all,"messages")==2,"Distinct notifications must show a two-count badge");
  all.post(item("sms2","messages",null,1,false,false),201);
  check(count(all,"messages")==2,"Replayed notification inflated the badge");
  check(!all.post(item("ongoing","vpn",null,1,true,false),202),"Ongoing notification must remain in Android");
  all.opened("messages",205);check(count(all,"messages")==0,"Opening a non-card app did not clear its badge");
  all.post(item("later","messages",null,1,false,false),210);
  NotificationLedger restart=new NotificationLedger();restart.restore(all.entries(),all.openedTimes());restart.manageAll();
  check(count(restart,"messages")==1,"All-app mode lost a notification after restart");
  restart.retainLaunchable(pkg->false);check(count(restart,"messages")==0,"Uninstalled app retained a stale notification badge");
  NotificationLedger content=new NotificationLedger();content.manageAll();
  content.post(item("preview1","chat",null,1,false,false),300,"Alex","See you at six");
  check(content.previews().containsKey("chat"),"Notification content was not retained for the row");
  check(content.previews().get("chat").body.equals("See you at six"),"Notification body changed");
  content.post(item("preview2","chat",null,1,false,false),310,"Jordan","Latest message");
  content.post(item("summary","chat","messages",2,false,true),311,"2 messages","Summary");
  check(content.previews().get("chat").title.equals("Jordan"),"Summary replaced the latest message preview");
  NotificationLedger contentRestart=new NotificationLedger();contentRestart.restore(content.entries(),content.openedTimes());contentRestart.manageAll();
  check(contentRestart.previews().get("chat").body.equals("Latest message"),"Restart lost notification content");
  contentRestart.opened("chat",320);check(contentRestart.previews().isEmpty(),"Opening app retained private notification content");
  NotificationLedger snoozed=new NotificationLedger();snoozed.manageAll();
  snoozed.post(item("sleep","chat",null,1,false,false),400,"Sender","Keep this message");
  snoozed.snooze("chat",1400,500);
  check(snoozed.counts(501).isEmpty()&&snoozed.previews(501).isEmpty(),"Snoozed alert still visible");
  check(snoozed.nextWake(501)==1400,"Snooze wake time missing");
  NotificationLedger asleepRestart=new NotificationLedger();asleepRestart.restore(snoozed.entries(),snoozed.openedTimes());asleepRestart.manageAll();
  check(asleepRestart.counts(1399).isEmpty(),"Restart woke snoozed alert early");
  check(asleepRestart.counts(1400).get("chat")==1&&asleepRestart.previews(1400).get("chat").body.equals("Keep this message"),"Snoozed content failed to return at deadline");
  snoozed.post(item("new-live","chat",null,1,false,false),600,"Sender","New alert");
  check(snoozed.counts(601).get("chat")==1,"New alert incorrectly hidden by older snooze");
  snoozed.opened("chat",700);check(snoozed.counts(1401).isEmpty(),"Opening app resurrected snoozed alert");
  System.out.println("PASS hiding eligibility, retained counts, replacement, groups, app-open clearing, restart, membership changes");
 }
}