package dev.vlad.socialmenu;
import java.util.*;
/** Longer recent history in the same-sized card, without editing history. */
final class RecentPanel extends MenuPanel {
 RecentPanel(Host host){super(host,RecentMenuActivity.class);}
 private int generation;
 private boolean loading;
 @Override void resume(){
  loading=true;
  super.resume();
  int request=++generation;
  RecentApps.refresh(this,apps->{
   if(!disposed&&request==generation){
    loading=false;
    showMenu();
   }
  });
 }
 @Override String emptyMessage(){
  if(!RecentApps.permitted(this))return "Enable Recent apps access in setup.";
  return loading?"Loading recent apps…":"No recent apps in the last 7 days.";
 }
 @Override void swipeRight(){finish();}
 @Override boolean editable(){return false;}
 @Override String cardTitle(){return "Recent Apps";}
 @Override List<AppCatalog.Entry> choices(){return new ArrayList<>(RecentApps.cached(this));}
}
