package dev.vlad.socialmenu;
import java.util.*;
/** Stable group IDs and positional Favorites, independent of visible names. */
final class ShortcutOrder {
 static List<String> groups(String saved){List<String> defaults=Arrays.asList("social","development","settings");List<String> result=new ArrayList<>();if(saved!=null)for(String key:saved.split(","))if(defaults.contains(key)&&!result.contains(key))result.add(key);for(String key:defaults)if(!result.contains(key))result.add(key);return result;}
 static <T> boolean move(List<T> items,int from,int to){if(from<0||to<0||from>=items.size()||to>=items.size()||from==to)return false;items.add(to,items.remove(from));return true;}
}
