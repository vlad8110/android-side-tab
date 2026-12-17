package dev.vlad.socialmenu;
import android.app.*;import android.app.usage.*;import android.content.*;import android.content.pm.*;import android.os.*;import java.util.*;import java.util.concurrent.*;import java.util.function.Consumer;
final class RecentApps {
 private static final ExecutorService worker=Executors.newSingleThreadExecutor();private static final Handler main=new Handler(Looper.getMainLooper());private static volatile List<AppCatalog.Entry> snapshot=Collections.emptyList();private static boolean initialized;private static volatile boolean packagesDirty=true;private static long packageChecked,lastQuery;private static final Map<String,ResolveInfo> allowed=new HashMap<>();private static final Map<String,AppCatalog.Entry> labels=new HashMap<>();private static final Map<String,Long> lastOpened=new HashMap<>();
 static boolean permitted(Context context){return context.getSystemService(AppOpsManager.class).checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),context.getPackageName())==AppOpsManager.MODE_ALLOWED;}
 static List<AppCatalog.Entry> cached(Context context){return cached(context,Integer.MAX_VALUE);}
 static List<AppCatalog.Entry> cached(Context context,int limit){if(!permitted(context))return Collections.emptyList();List<AppCatalog.Entry> result=new ArrayList<>();for(AppCatalog.Entry app:snapshot)try{if(result.size()>=limit)break;if(RecentAppOrder.visible(app.pkg)&&context.getPackageManager().getApplicationInfo(app.pkg,0).enabled&&context.getPackageManager().getLaunchIntentForPackage(app.pkg)!=null)result.add(app);}catch(PackageManager.NameNotFoundException ignored){}return result;}
 private static synchronized void initialize(Context context){if(initialized)return;initialized=true;IntentFilter filter=new IntentFilter();filter.addAction(Intent.ACTION_PACKAGE_ADDED);filter.addAction(Intent.ACTION_PACKAGE_REMOVED);filter.addAction(Intent.ACTION_PACKAGE_CHANGED);filter.addAction(Intent.ACTION_PACKAGE_REPLACED);filter.addDataScheme("package");context.registerReceiver(new BroadcastReceiver(){public void onReceive(Context c,Intent i){packagesDirty=true;ThemedIcons.clear();NotificationTracker.membershipChanged();refresh(c,null);}},filter,Context.RECEIVER_NOT_EXPORTED);}
 // A new panel must query events even if a previous panel's request is still in flight.
 static void refresh(Context context,Consumer<List<AppCatalog.Entry>> callback){
  refresh(context,Integer.MAX_VALUE,callback);
 }
 static void refresh(Context context,int limit,Consumer<List<AppCatalog.Entry>> callback){
  Context app=context.getApplicationContext();
  initialize(app);
  worker.execute(()->{
   List<AppCatalog.Entry> result;
   try{
    result=load(app);
    int size=Math.round(44*app.getResources().getDisplayMetrics().density);
    for(int i=0;i<Math.min(4,result.size());i++)ThemedIcons.render(app,result.get(i).pkg,size);
   }catch(RuntimeException ignored){result=Collections.emptyList();}
   snapshot=Collections.unmodifiableList(result);
   // Recheck access and launchability at delivery, including after returning from Settings.
   if(callback!=null)main.post(()->callback.accept(cached(app,limit)));
  });
 }
 static List<AppCatalog.Entry> load(Context context){long started=SystemClock.elapsedRealtime();if(!permitted(context)){lastOpened.clear();lastQuery=0;return Collections.emptyList();}PackageManager pm=context.getPackageManager();if(packagesDirty||started-packageChecked>60000){packagesDirty=false;allowed.clear();labels.clear();ResolveInfo home=pm.resolveActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),PackageManager.MATCH_DEFAULT_ONLY);String homePackage=home!=null&&home.activityInfo!=null?home.activityInfo.packageName:"";for(ResolveInfo info:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){String pkg=info.activityInfo.packageName;if(!pkg.equals(context.getPackageName())&&!pkg.equals(homePackage)&&!pkg.equals("com.android.systemui")&&info.activityInfo.applicationInfo.enabled)allowed.put(pkg,info);}packageChecked=started;}
  long packageDone=SystemClock.elapsedRealtime(),now=System.currentTimeMillis(),cutoff=now-7L*24*60*60*1000;boolean incremental=lastQuery>0&&lastQuery<=now;if(!incremental)lastOpened.clear();long since=incremental?Math.max(cutoff,lastQuery-2000):cutoff;UsageEvents events=context.getSystemService(UsageStatsManager.class).queryEvents(since,now);if(events==null)return Collections.emptyList();{UsageEvents.Event event=new UsageEvents.Event();while(events.hasNextEvent()){events.getNextEvent(event);if(event.getEventType()==UsageEvents.Event.ACTIVITY_RESUMED&&allowed.containsKey(event.getPackageName()))lastOpened.merge(event.getPackageName(),event.getTimeStamp(),Math::max);}}lastQuery=now;lastOpened.entrySet().removeIf(entry->entry.getValue()<cutoff||!allowed.containsKey(entry.getKey()));
  List<AppCatalog.Entry> result=new ArrayList<>();for(String pkg:RecentAppOrder.all(lastOpened,allowed.keySet())){AppCatalog.Entry entry=labels.get(pkg);if(entry==null){entry=new AppCatalog.Entry(allowed.get(pkg).loadLabel(pm).toString(),pkg);labels.put(pkg,entry);}result.add(entry);}context.getSharedPreferences("recent-performance",0).edit().putLong("packageMs",packageDone-started).putLong("loadMs",SystemClock.elapsedRealtime()-started).putBoolean("incremental",incremental).apply();return result;
 }
}
