package dev.vlad.socialmenu;
import java.util.*;
public final class ShortcutOrderTest {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  check(ShortcutOrder.groups(null).equals(Arrays.asList("social","development","settings")),"Default folder order");
  check(ShortcutOrder.groups("settings,settings,unknown,social").equals(Arrays.asList("settings","social","development")),"Invalid and repeated IDs cannot hide a group");
  List<String> groups=ShortcutOrder.groups(null);check(ShortcutOrder.move(groups,0,2)&&groups.equals(Arrays.asList("development","settings","social")),"Drag forward inserts at target");check(ShortcutOrder.move(groups,2,0)&&groups.equals(Arrays.asList("social","development","settings")),"Drag backward restores order");
  List<String> slots=new ArrayList<>(Arrays.asList("app.a",null,"app.b","app.a"));check(ShortcutOrder.move(slots,3,1)&&slots.equals(Arrays.asList("app.a","app.a",null,"app.b")),"Favorite drag preserves duplicate apps and empty slots");List<String> before=new ArrayList<>(slots);check(!ShortcutOrder.move(slots,-1,2)&&!ShortcutOrder.move(slots,0,8)&&!ShortcutOrder.move(slots,1,1)&&slots.equals(before),"Invalid and same-slot drops preserve choices");
  check(ShortcutOrder.groups("settings,social,development").equals(Arrays.asList("settings","social","development")),"Saved order reloads without changing stable group IDs");
  String extra="folder-0123456789abcdef0123456789abcdef";
  check(ShortcutOrder.groups("social,"+extra+",settings").equals(Arrays.asList("social",extra,"settings","development")),"Custom folders survive normalization without changing hardware folder IDs");
  check(ShortcutOrder.groups(extra+","+extra+",folder-invalid").equals(Arrays.asList(extra,"social","development","settings")),"Custom IDs are unique and validated");
  check(ShortcutOrder.visible("settings,"+extra+",social,development","settings,social").equals(Arrays.asList(extra,"development")),"Hide only selected defaults");
  check(ShortcutOrder.visible(null,"social,development,settings").isEmpty(),"All defaults can leave the tab");
  check(ShortcutOrder.hidden("settings,settings,"+extra+",bad").equals(Arrays.asList("settings")),"Only unique built-in folders can be hidden");
  System.out.println("PASS folder normalization, both drag directions, saved order, favorite gaps/duplicates and invalid drops");
 }
}
