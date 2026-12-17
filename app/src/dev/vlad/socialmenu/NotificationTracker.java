package dev.vlad.socialmenu;
import android.app.Notification;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.usage.*;
import android.content.*;
import android.os.*;
import android.service.notification.*;
import java.util.*;
import org.json.*;

public final class NotificationTracker extends NotificationListenerService {
 static volatile Map<String,Integer> counts=Collections.emptyMap();
 static volatile Map<String,NotificationLedger.Entry> previews=Collections.emptyMap();
 static volatile Map<String,Long> receivedTimes=Collections.emptyMap();
 Map<String,Long> activeReceived=Collections.emptyMap();
 Map<String,String> previewVersions=Collections.emptyMap();
 static java.lang.ref.WeakReference<NotificationTracker> running=new java.lang.ref.WeakReference<>(null);
 // Android's tap actions are transient capabilities. Never serialize them in the ledger.
 final Map<String,PendingIntent> actions=new HashMap<>();
 private static String actionKey(NotificationCounter.Item item,long posted){return item.key+":"+posted;}
 boolean capture(StatusBarNotification status,NotificationCounter.Item item){
  Notification n=status.getNotification();
  long posted=status.getPostTime();
  if(!ledger.post(item,posted,previewTitle(n),previewBody(n)))return false;
  String key=actionKey(item,posted);
  if(n.contentIntent!=null&&n.contentIntent.isActivity()&&item.pkg.equals(n.contentIntent.getCreatorPackage()))
   actions.put(key,n.contentIntent);
  else actions.remove(key);
  return true;
 }
 @SuppressWarnings("deprecation")
 static boolean openItem(Context context,NotificationLedger.Entry entry){
  NotificationTracker service=running.get();
  if(entry==null||service==null||!service.capturing)return false;
  PendingIntent action=service.actions.get(actionKey(entry.item,entry.posted));
  if(action==null)return false;
  try{
   android.app.ActivityOptions options=android.app.ActivityOptions.makeBasic();
   if(Build.VERSION.SDK_INT>=36)options.setPendingIntentBackgroundActivityStartMode(android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOW_IF_VISIBLE);
   else if(Build.VERSION.SDK_INT>=34)options.setPendingIntentBackgroundActivityStartMode(android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
   action.send(context,0,null,null,null,null,options.toBundle());
   return true;
  }catch(PendingIntent.CanceledException|SecurityException expired){return false;}
 }
 static boolean enabled(Context context){return context.getSharedPreferences("edge-tab",0).getBoolean("enabled",true);}
 static void setEnabled(Context context,boolean enabled){
  context.getSharedPreferences("edge-tab",0).edit().putBoolean("enabled",enabled).apply();
  NotificationTracker service=running.get();
  if(service!=null&&service.connected){
   if(enabled)service.startCapture();else service.pauseCapture();
  }else if(!enabled)clearDisplay();
 }
 static void clearDisplay(){
  counts=Collections.emptyMap();previews=Collections.emptyMap();receivedTimes=Collections.emptyMap();changed();
 }
 volatile boolean capturing;
 final Handler handler=new Handler(Looper.getMainLooper());
 final NotificationLedger ledger=new NotificationLedger();
 final Runnable refresh=()->refreshActive();
 long scheduledWake=-1;
 final Runnable snoozeWake=()->{if(this.capturing){save();publish();}};
 final SharedPreferences.OnSharedPreferenceChangeListener membership=(prefs,key)->refreshActive();
 List<NotificationCounter.Item> activeItems=Collections.emptyList();
 HandlerThread usageThread;Handler usageHandler;boolean connected;volatile long usageSince;
 final Runnable usagePoll=new Runnable(){public void run(){
  Handler worker=usageHandler;if(worker==null)return;if(!((PowerManager)getSystemService(POWER_SERVICE)).isInteractive()){worker.postDelayed(this,4000);return;}
  long now=System.currentTimeMillis();Map<String,Long> opens=new HashMap<>();
  if(RecentApps.permitted(NotificationTracker.this))try{
   UsageEvents events=getSystemService(UsageStatsManager.class).queryEvents(Math.max(now-7L*86400000,Math.min(usageSince,now)),now);
   if(events!=null){UsageEvents.Event event=new UsageEvents.Event();while(events.hasNextEvent()){events.getNextEvent(event);if(event.getEventType()==UsageEvents.Event.ACTIVITY_RESUMED&&event.getPackageName()!=null)opens.merge(event.getPackageName(),event.getTimeStamp(),Math::max);}}
  }catch(SecurityException ignored){}
  usageSince=now;handler.post(()->{if(!capturing||worker!=usageHandler||opens.isEmpty())return;for(Map.Entry<String,Long> e:opens.entrySet())ledger.opened(e.getKey(),e.getValue());save();publish();});
  worker.postDelayed(this,1200);
 }};
 public void onListenerConnected(){
  connected=true;running=new java.lang.ref.WeakReference<>(this);
  if(enabled(this))startCapture();else clearDisplay();
 }
 void startCapture(){
  if(capturing)return;
  capturing=true;
  load();
  getSharedPreferences("card-apps",0).registerOnSharedPreferenceChangeListener(membership);
  refreshActive();
  usageThread=new HandlerThread("card-app-opens");usageThread.start();usageHandler=new Handler(usageThread.getLooper());usageHandler.post(usagePoll);
 }
 public void onNotificationPosted(StatusBarNotification status){
  if(!capturing)return;syncMembership();NotificationCounter.Item item=item(status);
  if(capture(status,item)){if(save())dismiss(status);publish();}
  schedule();
 }
 public void onNotificationRemoved(StatusBarNotification notification){schedule();}
 void schedule(){if(!capturing)return;handler.removeCallbacks(refresh);handler.postDelayed(refresh,60);}
 void syncMembership(){ledger.manageAll();Map<String,Boolean> installed=new HashMap<>();ledger.retainLaunchable(pkg->installed.computeIfAbsent(pkg,name->getPackageManager().getLaunchIntentForPackage(name)!=null));}
 NotificationCounter.Item item(StatusBarNotification status){Notification n=status.getNotification();boolean persistent=status.isOngoing()||!status.isClearable()||(n.flags&(Notification.FLAG_FOREGROUND_SERVICE|Notification.FLAG_ONGOING_EVENT))!=0||Notification.CATEGORY_SERVICE.equals(n.category)||Notification.CATEGORY_CALL.equals(n.category)||Notification.CATEGORY_ALARM.equals(n.category)||getPackageName().equals(status.getPackageName())||!android.os.Process.myUserHandle().equals(status.getUser())||getPackageManager().getLaunchIntentForPackage(status.getPackageName())==null;
  return new NotificationCounter.Item(hash(status.getKey()),status.getPackageName(),status.isGroup()?hash(status.getGroupKey()):null,n.number,persistent,(n.flags&Notification.FLAG_GROUP_SUMMARY)!=0);
 }
 static String previewTitle(Notification n){return plain(n.extras.getCharSequence(Notification.EXTRA_TITLE));}
 static String plain(CharSequence value){return value==null?"":value.toString().trim();}
 static String previewBody(Notification n){
  Parcelable[] messages=n.extras.getParcelableArray(Notification.EXTRA_MESSAGES,Bundle.class);if(messages!=null)for(int i=messages.length-1;i>=0;i--)if(messages[i] instanceof Bundle){String value=plain(((Bundle)messages[i]).getCharSequence("text"));if(!value.isEmpty())return value;}
  String body=plain(n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT));if(body.isEmpty())body=plain(n.extras.getCharSequence(Notification.EXTRA_TEXT));
  if(body.isEmpty()){CharSequence[] lines=n.extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);if(lines!=null){StringBuilder all=new StringBuilder();for(CharSequence line:lines){if(all.length()>0)all.append("\n");all.append(plain(line));}body=all.toString();}}return body;
 }
 void dismiss(StatusBarNotification status){try{cancelNotification(status.getKey());}catch(SecurityException e){android.util.Log.w("CardNotifications","Notification dismissal unavailable");}}
 void refreshActive(){if(!capturing)return;syncMembership();List<NotificationCounter.Item> pass=new ArrayList<>();Map<String,Long> received=new HashMap<>();List<StatusBarNotification> dismiss=new ArrayList<>();
  try{StatusBarNotification[] active=getActiveNotifications();if(active!=null)for(StatusBarNotification status:active){NotificationCounter.Item item=item(status);if(capture(status,item))dismiss.add(status);else {pass.add(item);if(!item.persistent)received.merge(item.pkg,status.getPostTime(),Math::max);}}}
  catch(SecurityException e){pauseCapture();return;}
  activeItems=pass;activeReceived=received;boolean saved=save();publish();if(saved)for(StatusBarNotification status:dismiss)dismiss(status);
 }
 void publish(){
  if(!capturing)return;
  syncMembership();
  Set<String> retained=new HashSet<>();
  for(NotificationLedger.Entry entry:ledger.entries())retained.add(actionKey(entry.item,entry.posted));
  actions.keySet().retainAll(retained);
  List<NotificationCounter.Item> all=new ArrayList<>(activeItems);long now=System.currentTimeMillis();for(NotificationLedger.Entry entry:ledger.entries())if(entry.snoozedUntil<=now)all.add(entry.item);Map<String,Integer> merged=NotificationCounter.count(all);Map<String,NotificationLedger.Entry> latest=ledger.previews();Map<String,String> versions=new HashMap<>();for(Map.Entry<String,NotificationLedger.Entry> e:latest.entrySet()){NotificationLedger.Entry value=e.getValue();versions.put(e.getKey(),value.posted+"\n"+value.title+"\n"+value.body);}Map<String,Long> received=new HashMap<>(activeReceived);received.keySet().retainAll(merged.keySet());for(Map.Entry<String,NotificationLedger.Entry> e:latest.entrySet())received.put(e.getKey(),e.getValue().posted);boolean changed=!counts.equals(merged)||!previewVersions.equals(versions)||!receivedTimes.equals(received);receivedTimes=Collections.unmodifiableMap(received);counts=Collections.unmodifiableMap(merged);previews=Collections.unmodifiableMap(latest);previewVersions=versions;scheduleSnoozeWake();if(changed)changed();}
 void load(){SharedPreferences prefs=getSharedPreferences("retained-card-badges",0);List<NotificationLedger.Entry> entries=new ArrayList<>();Map<String,Long> opened=new HashMap<>();try{
  JSONObject root=new JSONObject(prefs.getString("state","{}"));JSONArray rows=root.optJSONArray("alerts");if(rows!=null)for(int i=0;i<rows.length();i++){JSONObject r=rows.getJSONObject(i);entries.add(new NotificationLedger.Entry(new NotificationCounter.Item(r.getString("key"),r.getString("package"),r.isNull("group")?null:r.getString("group"),r.getInt("number"),false,r.getBoolean("summary")),r.getLong("posted"),r.optString("title",""),r.optString("body",""),r.optLong("snoozedUntil",0)));}
  JSONObject times=root.optJSONObject("opened");if(times!=null){Iterator<String> keys=times.keys();while(keys.hasNext()){String key=keys.next();opened.put(key,times.getLong(key));}}
 }catch(JSONException ignored){}ledger.restore(entries,opened);usageSince=prefs.getLong("usageSince",System.currentTimeMillis());}
 boolean save(){try{JSONObject root=new JSONObject(),opened=new JSONObject();JSONArray alerts=new JSONArray();List<NotificationLedger.Entry> entries=ledger.entries();entries.sort((a,b)->a.item.key.compareTo(b.item.key));for(NotificationLedger.Entry e:entries){NotificationCounter.Item i=e.item;JSONObject r=new JSONObject();r.put("key",i.key);r.put("package",i.pkg);r.put("group",i.group==null?JSONObject.NULL:i.group);r.put("number",i.number);r.put("summary",i.summary);r.put("posted",e.posted);r.put("title",e.title);r.put("body",e.body);r.put("snoozedUntil",e.snoozedUntil);alerts.put(r);}for(Map.Entry<String,Long> e:new TreeMap<>(ledger.openedTimes()).entrySet())opened.put(e.getKey(),e.getValue());root.put("alerts",alerts);root.put("opened",opened);String value=root.toString();SharedPreferences prefs=getSharedPreferences("retained-card-badges",0);long now=System.currentTimeMillis();if(!value.equals(prefs.getString("state",""))||now-prefs.getLong("usageSince",0)>30000)return prefs.edit().putString("state",value).putLong("usageSince",Math.max(0,usageSince-2000)).commit();return true;}catch(JSONException ignored){return false;}
 }
 void scheduleSnoozeWake(){long now=System.currentTimeMillis(),next=ledger.nextWake(now);if(next==scheduledWake)return;scheduledWake=next;handler.removeCallbacks(snoozeWake);AlarmManager alarms=getSystemService(AlarmManager.class);PendingIntent alarm=PendingIntent.getBroadcast(this,82,new Intent(this,NotificationWakeReceiver.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);alarms.cancel(alarm);if(next>0){handler.postDelayed(snoozeWake,Math.max(1,next-now));alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,alarm);}}
 static boolean changeAlertState(String pkg,long until){NotificationTracker service=running.get();if(service==null||!service.capturing)return false;List<NotificationLedger.Entry> before=service.ledger.entries();Map<String,Long> times=service.ledger.openedTimes();long now=System.currentTimeMillis();if(until>now)service.ledger.snooze(pkg,until,now);else service.ledger.opened(pkg,now);boolean saved=service.save();if(!saved)service.ledger.restore(before,times);else{
   // Overflow remains owned by Android. Apply the same explicit user action through the listener API.
   try{StatusBarNotification[] active=service.getActiveNotifications();if(active!=null)for(StatusBarNotification status:active)if(pkg.equals(status.getPackageName())&&!service.item(status).persistent){if(until>now)service.snoozeNotification(status.getKey(),until-now);else service.cancelNotification(status.getKey());}
    service.activeItems=new ArrayList<>(service.activeItems);service.activeItems.removeIf(item->pkg.equals(item.pkg));
   }catch(SecurityException e){android.util.Log.w("CardNotifications","Notification action unavailable");saved=false;service.ledger.restore(before,times);service.save();}
   service.schedule();
  }service.publish();return saved;}
 static String hash(String input){try{byte[] bytes=java.security.MessageDigest.getInstance("SHA-256").digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));StringBuilder out=new StringBuilder();for(byte b:bytes)out.append(String.format(java.util.Locale.ROOT,"%02x",b&255));return out.toString();}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
 static void membershipChanged(){NotificationTracker service=running.get();if(service!=null)service.schedule();}
 static void appOpened(String pkg){NotificationTracker service=running.get();if(service!=null&&service.capturing){service.ledger.opened(pkg,System.currentTimeMillis());service.save();service.publish();service.schedule();}}
 void disconnect(){
  connected=false;
  pauseCapture();
  if(running.get()==this)running.clear();
 }
 void pauseCapture(){
  capturing=false;scheduledWake=-1;
  actions.clear();activeItems=Collections.emptyList();activeReceived=Collections.emptyMap();
  previewVersions=Collections.emptyMap();
  if(running.get()==this)clearDisplay();
  handler.removeCallbacksAndMessages(null);getSharedPreferences("card-apps",0).unregisterOnSharedPreferenceChangeListener(membership);if(usageHandler!=null)usageHandler.removeCallbacksAndMessages(null);if(usageThread!=null)usageThread.quitSafely();usageHandler=null;usageThread=null;}
 public void onListenerDisconnected(){disconnect();requestRebind(new ComponentName(this,NotificationTracker.class));}
 public void onDestroy(){disconnect();super.onDestroy();}
 protected void dump(java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){out.println("connected="+connected+" retainedAlerts="+ledger.entries().size()+" usageAccess="+RecentApps.permitted(this));out.println("cardBadges="+ledger.counts());}
 static int count(String pkg){return counts.getOrDefault(pkg,0);}
 static int total(Context context,String card){Set<String> packages=new HashSet<>();for(AppCatalog.Entry app:CardApps.load(context,card))packages.add(app.pkg);long total=0;for(String pkg:packages)total+=count(pkg);return (int)Math.min(Integer.MAX_VALUE,total);}
 static int allTotal(){long total=0;for(int count:counts.values())total+=count;return (int)Math.min(Integer.MAX_VALUE,total);}
 static boolean hasCardAlerts(Context context){return allTotal()>0;}
 static void changed(){new Handler(Looper.getMainLooper()).post(()->{EdgeTabService.notificationCountsChanged();for(MenuActivity card:new ArrayList<>(MenuActivity.visibleCards))card.panel().updateBadges();});}
}
