package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import java.util.*;
public final class DatingRecentsCheck extends Instrumentation {
 void check(boolean b,String message){if(!b)throw new AssertionError(message);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
  Context context=getTargetContext();check(RecentApps.permitted(context),"Usage Access must remain enabled");String before=context.getSharedPreferences("card-apps",0).getAll().toString();
  java.lang.reflect.Field snapshot=RecentApps.class.getDeclaredField("snapshot");snapshot.setAccessible(true);Object original=snapshot.get(null);
  try{snapshot.set(null,Arrays.asList(new AppCatalog.Entry("Bumble","com.bumble.app"),new AppCatalog.Entry("Tinder","com.tinder"),new AppCatalog.Entry("Plenty of Fish","com.pof.android"),new AppCatalog.Entry("Settings","com.android.settings")));
   List<AppCatalog.Entry> cached=RecentApps.cached(context);check(cached.size()==1&&cached.get(0).pkg.equals("com.android.settings"),"Cached dating apps must never flash in recents");
  }finally{snapshot.set(null,original);}
  List<AppCatalog.Entry> fresh=RecentApps.load(context);for(AppCatalog.Entry entry:fresh)check(!Arrays.asList("com.bumble.app","com.tinder","com.pof.android","com.affinityapps.blk").contains(entry.pkg),"Fresh recents contain dating app");
  check(fresh.stream().map(e->e.pkg).distinct().count()==fresh.size(),"History has unique apps");check(before.equals(context.getSharedPreferences("card-apps",0).getAll().toString()),"Saved card membership/order changed");
  result.putString("stream","PASS stale-cache exclusion, fresh-recents exclusion, unique history, Usage Access and saved card choices preserved\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAILED "+e);finish(0,result);}}
}
