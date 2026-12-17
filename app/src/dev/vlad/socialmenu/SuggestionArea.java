package dev.vlad.socialmenu;

import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.location.*;
import android.os.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

/** Optional approximate place signal. No location service, background permission or coordinate log. */
final class SuggestionArea {
    static final String PERMISSION=Manifest.permission.ACCESS_COARSE_LOCATION;
    private static final long FRESH=10*60*1000L;
    private final Context app;
    private final SharedPreferences prefs;
    private final CancellationSignal stop=new CancellationSignal();
    private final Handler main=new Handler(Looper.getMainLooper());
    private final Runnable timeout=this::cancel;
    private String area;
    private long fixTime;

    SuggestionArea(Context context){
        app=context.getApplicationContext();
        prefs=app.getSharedPreferences("suggestion-areas",0);
    }
    static boolean granted(Context c){
        return c.checkSelfPermission(PERMISSION)==PackageManager.PERMISSION_GRANTED;
    }
    static boolean enabled(Context c){
        return c.getSharedPreferences("suggestion-areas",0).getBoolean("enabled",false)&&granted(c);
    }
    static void enable(Context c,boolean enable){
        SharedPreferences.Editor edit=c.getSharedPreferences("suggestion-areas",0).edit();
        if(enable&&granted(c))edit.putBoolean("enabled",true);
        else edit.clear();
        edit.apply();
    }

    void request(Runnable changed){
        if(!enabled(app))return;
        LocationManager manager=app.getSystemService(LocationManager.class);
        try{
            if(manager==null||!manager.isLocationEnabled())return;
            String provider=manager.hasProvider(LocationManager.FUSED_PROVIDER)
                    ?LocationManager.FUSED_PROVIDER:LocationManager.NETWORK_PROVIDER;
            if(app.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED)return;
            Location last=manager.getLastKnownLocation(provider);
            if(accept(last)){changed.run();return;}
            manager.getCurrentLocation(provider,stop,app.getMainExecutor(),location->{
                main.removeCallbacks(timeout);
                if(!stop.isCanceled()&&accept(location))changed.run();
            });
            main.postDelayed(timeout,8000);
        }catch(SecurityException|IllegalArgumentException unavailable){cancel();}
    }

    void cancel(){
        main.removeCallbacks(timeout);
        stop.cancel();
    }

    boolean accept(Location fix){
        if(fix==null||!enabled(app)||fix.getElapsedRealtimeAgeMillis()>FRESH)return false;
        // About five km per latitude band. Store only a device-local salted cell identifier.
        String salt=prefs.getString("salt",null);
        if(salt==null){
            salt=UUID.randomUUID().toString();
            prefs.edit().putString("salt",salt).apply();
        }
        String cell=salt+"/"+Math.round(fix.getLatitude()*20)+"/"+Math.round(fix.getLongitude()*20);
        try{
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(cell.getBytes(StandardCharsets.UTF_8));
            area=android.util.Base64.encodeToString(digest,android.util.Base64.NO_WRAP)+"|";
            fixTime=fix.getElapsedRealtimeMillis();
            return true;
        }catch(NoSuchAlgorithmException impossible){return false;}
    }

    boolean available(){
        return area!=null&&enabled(app)&&SystemClock.elapsedRealtime()-fixTime<=FRESH;
    }

    Map<String,Integer> counts(){
        Map<String,Integer> result=new HashMap<>();
        if(!available())return result;
        long day=System.currentTimeMillis()/SuggestionRanker.DAY;
        SharedPreferences.Editor expire=prefs.edit();
        for(Map.Entry<String,?> entry:prefs.getAll().entrySet()){
            String key=entry.getKey();
            if(!(entry.getValue() instanceof Integer))continue;
            String[] parts=key.split("\\|",3);
            if(parts.length!=3)continue;
            long age=day-Long.parseLong(parts[1]);
            if(age>=30||age<0)expire.remove(key);
            else if(key.startsWith(area))result.merge(parts[2],(Integer)entry.getValue(),Integer::sum);
        }
        expire.apply();
        return result;
    }

    void record(String pkg){
        if(!available()||!RecentAppOrder.visible(pkg)||AppSuggestions.excluded(app,pkg))return;
        String key=area+(System.currentTimeMillis()/SuggestionRanker.DAY)+"|"+pkg;
        prefs.edit().putInt(key,Math.min(8,prefs.getInt(key,0)+1)).apply();
    }
}
