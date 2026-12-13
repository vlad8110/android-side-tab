package dev.vlad.socialmenu;
import java.util.*;
/** Retains local alert metadata and previews until the app is opened. */
final class NotificationLedger {
 // Overflow is left in Android, never discarded. Existing saved alerts and updates remain intact.
 static final int MAX_CAPTURED_ALERTS=256;
 static final class Entry {
  final NotificationCounter.Item item;final long posted,snoozedUntil;final String title,body;
  Entry(NotificationCounter.Item item,long posted){this(item,posted,"","");}
  Entry(NotificationCounter.Item item,long posted,String title,String body){this(item,posted,title,body,0);}
  Entry(NotificationCounter.Item item,long posted,String title,String body,long snoozedUntil){this.item=item;this.posted=posted;this.title=title;this.body=body;this.snoozedUntil=snoozedUntil;}
 }
 private final Map<String,Entry> retained=new HashMap<>();
 private final Map<String,Long> opened=new HashMap<>();
 private Set<String> managed=Collections.emptySet();
 private boolean allApps;
 void retainLaunchable(java.util.function.Predicate<String> available) {retained.values().removeIf(e->!available.test(e.item.pkg));opened.keySet().removeIf(pkg->!available.test(pkg));}
 void manageAll() {allApps=true;}
 void setManaged(Set<String> packages){allApps=false;managed=new HashSet<>(packages);retained.values().removeIf(e->!managed.contains(e.item.pkg));opened.keySet().retainAll(managed);}
 void snooze(String pkg,long until,long now){if(until<=now)return;for(Map.Entry<String,Entry> row:retained.entrySet()){Entry e=row.getValue();if(e.item.pkg.equals(pkg)&&e.snoozedUntil<=now)row.setValue(new Entry(e.item,e.posted,e.title,e.body,until));}}
 long nextWake(long now){long next=0;for(Entry e:retained.values())if(e.snoozedUntil>now&&(next==0||e.snoozedUntil<next))next=e.snoozedUntil;return next;}
 Map<String,Entry> previews(){return previews(System.currentTimeMillis());}
 Map<String,Entry> previews(long now){Map<String,Entry> result=new HashMap<>();for(Entry e:retained.values()){if(e.snoozedUntil>now)continue;Entry old=result.get(e.item.pkg);if(old==null||(old.item.summary&&!e.item.summary)||(old.item.summary==e.item.summary&&(e.posted>old.posted||(e.posted==old.posted&&e.item.key.compareTo(old.item.key)>0))))result.put(e.item.pkg,e);}return result;}
 boolean post(NotificationCounter.Item item,long posted){return post(item,posted,"","");}
 boolean post(NotificationCounter.Item item,long posted,String title,String body){if(!allApps&&!managed.contains(item.pkg))return false;if(item.persistent){retained.remove(item.key);return false;}if(!retained.containsKey(item.key)&&retained.size()>=MAX_CAPTURED_ALERTS&&posted>opened.getOrDefault(item.pkg,0L))return false;if(posted>opened.getOrDefault(item.pkg,0L)&&(retained.get(item.key)==null||retained.get(item.key).posted<=posted))retained.put(item.key,new Entry(item,posted,bounded(title,256),bounded(body,2000),retained.containsKey(item.key)&&retained.get(item.key).posted==posted?retained.get(item.key).snoozedUntil:0));return true;}
 static String bounded(String value,int limit){return value==null?"":value.substring(0,Math.min(limit,value.length()));}
 void opened(String pkg,long time){if((!allApps&&!managed.contains(pkg))||time<=opened.getOrDefault(pkg,0L))return;opened.put(pkg,time);retained.values().removeIf(e->e.item.pkg.equals(pkg)&&e.posted<=time);}
 Map<String,Integer> counts(){return counts(System.currentTimeMillis());}
 Map<String,Integer> counts(long now){List<NotificationCounter.Item> items=new ArrayList<>();for(Entry e:retained.values())if(e.snoozedUntil<=now)items.add(e.item);return NotificationCounter.count(items);}
 List<Entry> entries(){return new ArrayList<>(retained.values());}
 Map<String,Long> openedTimes(){return new HashMap<>(opened);}
 void restore(List<Entry> entries,Map<String,Long> times){retained.clear();opened.clear();opened.putAll(times);for(Entry e:entries)if(!e.item.persistent&&e.posted>opened.getOrDefault(e.item.pkg,0L))retained.put(e.item.key,e);}
}
