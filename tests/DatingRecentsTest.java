package dev.vlad.socialmenu;
import java.util.*;
public class DatingRecentsTest {
 public static void main(String[] args){
  Map<String,Long> times=new HashMap<>();Set<String> allowed=new HashSet<>();
  String[] dating={"com.bumble.app","com.tinder","com.pof.android","com.affinityapps.blk"};
  for(int i=0;i<dating.length;i++){times.put(dating[i],100L+i);allowed.add(dating[i]);}
  for(int i=0;i<10;i++){times.put("ordinary"+i,(long)i);allowed.add("ordinary"+i);}
  List<String> result=RecentAppOrder.select(times,allowed,8);
  if(!result.equals(Arrays.asList("ordinary9","ordinary8","ordinary7","ordinary6","ordinary5","ordinary4","ordinary3","ordinary2")))throw new AssertionError("Dating apps must be omitted before filling eight slots: "+result);
  if(allowed.size()!=14||times.size()!=14)throw new AssertionError("Recents filtering changed source app membership");
  for(String pkg:dating)if(AppCatalog.CONFIGURED.stream().noneMatch(app->app.pkg.equals(pkg)))throw new AssertionError("Dating app removed from its existing card");
  System.out.println("PASS dating apps excluded, eight other apps retained in order, source and card membership preserved");
 }
}
