package dev.vlad.socialmenu;
import java.util.*;
final class RecentAppOrder {
 private static final Set<String> HIDDEN=new HashSet<>(Arrays.asList("com.bumble.app","com.tinder","com.pof.android","com.affinityapps.blk"));
 static boolean visible(String pkg){return !HIDDEN.contains(pkg);}
 static List<String> all(Map<String,Long> times,Set<String> allowed){return select(times,allowed,times.size());}
 static List<String> select(Map<String,Long> lastOpened,Set<String> allowed,int limit){List<String> apps=new ArrayList<>();for(String pkg:lastOpened.keySet())if(allowed.contains(pkg)&&visible(pkg))apps.add(pkg);apps.sort((a,b)->{int time=Long.compare(lastOpened.get(b),lastOpened.get(a));return time!=0?time:a.compareTo(b);});return new ArrayList<>(apps.subList(0,Math.min(Math.max(0,limit),apps.size())));}}
