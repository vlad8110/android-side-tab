package dev.vlad.socialmenu;

import android.app.usage.*;
import android.content.*;
import android.content.pm.*;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Read launcher labels and usage events off the UI thread when Search opens. */
final class AppSuggestions {
    private static final ExecutorService worker=Executors.newSingleThreadExecutor();
    final Map<String,AppCatalog.Entry> apps=new LinkedHashMap<>();
    final List<String> favorites=new ArrayList<>();
    final SuggestionRanker history;

    static final String EXCLUDED="suggestion-exclusions";
    static boolean excluded(Context context,String pkg){
        return context.getSharedPreferences(EXCLUDED,0).getBoolean(pkg,false);
    }

    private AppSuggestions(Context app,boolean usage){
        long now=System.currentTimeMillis();
        history=new SuggestionRanker(now,ZoneId.systemDefault());
        PackageManager pm=app.getPackageManager();
        ResolveInfo home=pm.resolveActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                PackageManager.MATCH_DEFAULT_ONLY);
        String launcher=home!=null&&home.activityInfo!=null?home.activityInfo.packageName:null;
        Intent query=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> installed=pm.queryIntentActivities(query,0);
        installed.sort(new ResolveInfo.DisplayNameComparator(pm));
        for(ResolveInfo info:installed){
            String pkg=info.activityInfo.packageName;
            if(pkg.equals(app.getPackageName())||pkg.equals("com.android.systemui")||pkg.equals(launcher)
                    ||!info.activityInfo.applicationInfo.enabled||apps.containsKey(pkg))continue;
            apps.put(pkg,new AppCatalog.Entry(info.loadLabel(pm).toString(),pkg));
        }
        if(!usage)return;
        SharedPreferences pinned=app.getSharedPreferences("favorite-apps",0);
        for(int slot=0;slot<ShortcutPanel.FAVORITE_COUNT;slot++){
            String pkg=pinned.getString("slot-"+slot,null);
            if(pkg!=null)favorites.add(AppCatalog.Entry.packageOf(pkg));
        }
        if(!RecentApps.permitted(app))return;
        try{
            UsageEvents events=app.getSystemService(UsageStatsManager.class)
                    .queryEvents(now-7*SuggestionRanker.DAY,now);
            UsageEvents.Event event=new UsageEvents.Event();
            while(events!=null&&events.hasNextEvent()&&events.getNextEvent(event)){
                if(event.getEventType()==UsageEvents.Event.ACTIVITY_RESUMED&&apps.containsKey(event.getPackageName()))
                    history.opened(event.getPackageName(),event.getTimeStamp());
            }
        }catch(SecurityException ignored){/* Access can change between the check and query. */}
    }

    static void load(Context context,Consumer<AppSuggestions> done){
        load(context,true,done);
    }
    static void load(Context context,boolean usage,Consumer<AppSuggestions> done){
        Context app=context.getApplicationContext();
        worker.execute(()->{
            AppSuggestions loaded;
            try{loaded=new AppSuggestions(app,usage);}
            catch(RuntimeException unavailable){loaded=null;}
            AppSuggestions result=loaded;
            app.getMainExecutor().execute(()->done.accept(result));
        });
    }

    List<AppCatalog.Entry> search(String text){
        String query=text.trim().toLowerCase(Locale.ROOT);
        List<AppCatalog.Entry> matches=new ArrayList<>();
        for(AppCatalog.Entry entry:apps.values()){
            if(entry.label.toLowerCase(Locale.ROOT).contains(query))matches.add(entry);
        }
        return matches;
    }
}
