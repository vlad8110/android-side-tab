package dev.vlad.socialmenu;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import org.xmlpull.v1.XmlPullParser;

/** Read the public XML catalogs of installed launcher icon packs off the UI thread. */
@android.annotation.SuppressLint("DiscouragedApi") // Pack resources have runtime names.
final class IconPacks {
    private static final ExecutorService worker=Executors.newSingleThreadExecutor();
    private static final String[] ACTIONS={"org.adw.launcher.THEMES","com.novalauncher.THEME",
            "com.gau.go.launcherex.theme","com.anddoes.launcher.THEME"};

    static boolean valid(String id){
        return id.length()<=512 && id.matches("pack:[a-zA-Z0-9_.]+:[a-zA-Z0-9_]+");
    }

    static Drawable drawable(Context context,String id){
        if(!valid(id))return null;
        String[] parts=id.split(":");
        try{
            Resources res=context.getPackageManager().getResourcesForApplication(parts[1]);
            int resource=res.getIdentifier(parts[2],"drawable",parts[1]);
            return resource==0?null:res.getDrawable(resource,null);
        }catch(PackageManager.NameNotFoundException|RuntimeException unavailable){return null;}
    }

    static final class Catalog {
        final List<AppCatalog.Entry> entries=new ArrayList<>();
        final Map<String,String> names=new LinkedHashMap<>();
        final Map<String,Integer> counts=new LinkedHashMap<>();
    }

    private static final java.util.regex.Pattern NAME=java.util.regex.Pattern.compile("[a-zA-Z0-9_]{1,255}");

    private static void read(XmlPullParser xml,Resources res,String pkg,String label,
                             Set<String> seen,List<AppCatalog.Entry> entries) throws Exception {
        while(seen.size()<20000&&xml.next()!=XmlPullParser.END_DOCUMENT){
            if(xml.getEventType()!=XmlPullParser.START_TAG||!"item".equals(xml.getName()))continue;
            String name=xml.getAttributeValue(null,"drawable");
            if(name==null||!NAME.matcher(name).matches()||!seen.add(name))continue;
            if(res.getIdentifier(name,"drawable",pkg)!=0)
                entries.add(new AppCatalog.Entry(label+" · "+name.replace('_',' '),"pack:"+pkg+":"+name));
        }
    }

    private static void readPack(PackageManager pm,String pkg,String label,Catalog catalog){
        int start=catalog.entries.size();
        Set<String> seen=new HashSet<>();
        Resources res;
        try{res=pm.getResourcesForApplication(pkg);}
        catch(PackageManager.NameNotFoundException|RuntimeException unavailable){return;}
        for(String file:new String[]{"drawable","appfilter"}){
            try{
                int id=res.getIdentifier(file,"xml",pkg);
                if(id!=0)try(XmlResourceParser xml=res.getXml(id)){
                    read(xml,res,pkg,label,seen,catalog.entries);
                }
            }catch(Exception ignored){/* Try the other catalog formats independently. */}
            try(java.io.InputStream stream=res.getAssets().open(file+".xml")){
                XmlPullParser xml=android.util.Xml.newPullParser();
                xml.setInput(stream,null);
                read(xml,res,pkg,label,seen,catalog.entries);
            }catch(Exception ignored){/* Raw assets are optional. */}
        }
        if(catalog.entries.size()>start){
            catalog.names.put(pkg,label);
            catalog.counts.put(pkg,catalog.entries.size()-start);
        }
    }

    static void load(Context owner,List<AppCatalog.Entry> installed,Consumer<Catalog> done){
        PackageManager pm=owner.getApplicationContext().getPackageManager();
        Handler main=new Handler(Looper.getMainLooper());
        worker.execute(()->{
            Map<String,String> packs=new LinkedHashMap<>();
            for(String action:ACTIONS){
                try{
                    for(ResolveInfo info:pm.queryIntentActivities(new Intent(action),0))
                        packs.put(info.activityInfo.packageName,info.loadLabel(pm).toString());
                }catch(RuntimeException ignored){/* Package may have been removed during discovery. */}
            }
            for(AppCatalog.Entry app:installed)if(app.pkg.contains("lawnicons"))packs.put(app.pkg,app.label);
            Catalog catalog=new Catalog();
            for(Map.Entry<String,String> pack:packs.entrySet())
                readPack(pm,pack.getKey(),pack.getValue(),catalog);
            main.post(()->done.accept(catalog));
        });
    }
}
