package dev.vlad.socialmenu;
import java.util.*;
final class NotificationCounter {
 static final class Item {final String key,pkg,group;final int number;final boolean persistent,summary;Item(String key,String pkg,String group,int number,boolean persistent,boolean summary){this.key=key;this.pkg=pkg;this.group=group;this.number=number;this.persistent=persistent;this.summary=summary;}}
 static Map<String,Integer> count(List<Item> notifications){Map<String,Item> unique=new HashMap<>();for(Item item:notifications)if(!item.persistent)unique.put(item.key,item);Set<String> childGroups=new HashSet<>();for(Item item:unique.values())if(!item.summary&&item.group!=null)childGroups.add(item.pkg+"\n"+item.group);Map<String,Integer> counts=new HashMap<>();for(Item item:unique.values()){if(item.summary&&item.group!=null&&childGroups.contains(item.pkg+"\n"+item.group))continue;long sum=(long)counts.getOrDefault(item.pkg,0)+Math.max(1,item.number);counts.put(item.pkg,(int)Math.min(Integer.MAX_VALUE,sum));}return counts;}
}
