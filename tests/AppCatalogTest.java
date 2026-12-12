package dev.vlad.socialmenu;
import java.util.*;
public class AppCatalogTest {
 public static void main(String[] args){
  List<AppCatalog.Entry> configured=Arrays.asList(new AppCatalog.Entry("One","app.one"),new AppCatalog.Entry("Two","app.two"));
  Set<String> installed=new HashSet<>(Arrays.asList("app.one","app.two"));
  if(AppCatalog.available(configured,installed::contains).size()!=2)throw new AssertionError();
  installed.remove("app.one");List<AppCatalog.Entry> after=AppCatalog.available(configured,installed::contains);
  if(after.size()!=1||!after.get(0).pkg.equals("app.two"))throw new AssertionError("Uninstalled app remained");
  installed.clear();if(!AppCatalog.available(configured,installed::contains).isEmpty())throw new AssertionError("Stale apps cached");
  installed.add("app.one");if(!AppCatalog.available(configured,installed::contains).get(0).label.equals("One"))throw new AssertionError("Reinstalled app not restored");
  if(configured.size()!=2)throw new AssertionError("Stored app choices modified");
  List<AppCatalog.Entry> ordered=new ArrayList<>(Arrays.asList(new AppCatalog.Entry("A","a"),new AppCatalog.Entry("B","b"),new AppCatalog.Entry("C","c")));
  if(!AppCatalog.move(ordered,"a","c")||!ordered.get(2).pkg.equals("a")||!ordered.get(0).pkg.equals("b"))throw new AssertionError("Forward move failed");
  if(!AppCatalog.move(ordered,"a","b")||!ordered.get(0).pkg.equals("a"))throw new AssertionError("Backward move failed");
  if(AppCatalog.move(ordered,"a","a")||AppCatalog.move(ordered,"missing","b")||ordered.size()!=3)throw new AssertionError("Invalid move changed list");
  System.out.println("PASS: reorder forward/backward and invalid drop preserves all choices");
  System.out.println("PASS: install/uninstall/reinstall updates the list without stale icons or changing app choices");
 }
}
