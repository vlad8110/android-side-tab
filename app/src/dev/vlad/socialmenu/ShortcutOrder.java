package dev.vlad.socialmenu;
import java.util.*;
/** Stable group IDs and positional Favorites, independent of visible names. */
final class ShortcutOrder {
 private static final List<String> DEFAULTS=Arrays.asList("social","development","settings");
 private static final java.util.regex.Pattern CUSTOM=java.util.regex.Pattern.compile("folder-[a-f0-9]{32}");
 static boolean custom(String key){return key!=null && CUSTOM.matcher(key).matches();}
 static List<String> hidden(String saved){
  List<String> hidden=new ArrayList<>();
  if(saved!=null)for(String key:saved.split(","))if(DEFAULTS.contains(key)&&!hidden.contains(key))hidden.add(key);
  return hidden;
 }
 static List<String> visible(String saved,String hidden){
  List<String> order=groups(saved);
  order.removeAll(hidden(hidden));
  return order;
 }
 static List<String> groups(String saved){
  Set<String> order=new LinkedHashSet<>();
  if(saved!=null) for(String key:saved.split(",")){
   if(DEFAULTS.contains(key)||custom(key))order.add(key);
  }
  order.addAll(DEFAULTS);
  return new ArrayList<>(order);
 }
 static <T> boolean move(List<T> items,int from,int to){if(from<0||to<0||from>=items.size()||to>=items.size()||from==to)return false;items.add(to,items.remove(from));return true;}
}
