package dev.vlad.socialmenu;
import java.util.*;
/** Longer recent history in the same-sized card, without editing history. */
public final class RecentMenuActivity extends MenuActivity {
 private int generation;
 private boolean loading;
 @Override protected void onResume(){
  loading=true;
  super.onResume();
  if(isFinishing())return;
  int request=++generation;
  RecentApps.refresh(this,apps->{
   if(!isDestroyed()&&!isFinishing()&&request==generation){
    loading=false;
    showMenu();
   }
  });
 }
 @Override String emptyMessage(){
  if(!RecentApps.permitted(this))return "Enable Recent apps access in setup.";
  return loading?"Loading recent apps…":"No recent apps in the last 7 days.";
 }
 @Override boolean editable(){return false;}
 @Override String cardTitle(){return "Recent Apps";}
 @Override List<AppCatalog.Entry> choices(){return new ArrayList<>(RecentApps.cached(this));}
}
