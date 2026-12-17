package dev.vlad.socialmenu;

import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.view.inspector.WindowInspector;
import android.widget.*;
import java.util.*;

public final class FolderSettingsCheck extends Instrumentation {
 private TabletSetupActivity setup;
 private void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 private void main(Runnable task){
  Throwable[] failure={null};
  runOnMainSync(()->{try{task.run();}catch(Throwable e){failure[0]=e;}});
  waitForIdleSync();
  if(failure[0]!=null)throw new AssertionError(failure[0]);
 }
 private void click(String description){
  main(()->{
   ArrayList<View> views=new ArrayList<>();
   for(View window:WindowInspector.getGlobalWindowViews()){
    if(description.equals("Back")&&window==setup.getWindow().getDecorView())continue;
    window.findViewsWithText(views,description,View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
   }
   for(View v:views)if(description.equals(v.getContentDescription())&&v.performClick())return;
   throw new AssertionError("Missing "+description);
  });
 }
 private void selectPack(String name){
  click("Icon packs");
  long deadline=SystemClock.uptimeMillis()+5000;
  boolean[] found={false};
  while(!found[0]&&SystemClock.uptimeMillis()<deadline){
   main(()->{
    ArrayList<View> views=new ArrayList<>();
    for(View window:WindowInspector.getGlobalWindowViews())
     window.findViewsWithText(views,name,View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
    for(View row:views)if(row.isShown()&&name.contentEquals(row.getContentDescription()))found[0]=row.performClick();
   });
   if(!found[0])SystemClock.sleep(50);
  }
  check(found[0],"Missing named icon pack");
  main(()->check(dialog(ListView.class).getCount()==2,"Pack must include both catalogs, without duplicates"));
 }
 private void answer(int id){
  main(()->{
   for(View window:WindowInspector.getGlobalWindowViews()){
    Button b=window.findViewById(id);
    if(b!=null&&b.isShown()&&b.performClick())return;
   }
   throw new AssertionError("Missing confirmation button");
  });
 }
 private <T extends View> T find(View view,Class<T> type){
  if(type.isInstance(view)&&view.isShown())return type.cast(view);
  if(view instanceof ViewGroup){
   ViewGroup group=(ViewGroup)view;
   for(int i=0;i<group.getChildCount();i++){
    T match=find(group.getChildAt(i),type);
    if(match!=null)return match;
   }
  }
  return null;
 }
 private <T extends View> T dialog(Class<T> type){
  for(View window:WindowInspector.getGlobalWindowViews()){
   if(window==setup.getWindow().getDecorView())continue;
   T match=find(window,type);if(match!=null)return match;
  }
  throw new AssertionError("No dialog "+type);
 }
 private void choose(String pkg){
  main(()->{
   ListView list=dialog(ListView.class);
   for(int i=0;i<list.getCount();i++){
    if(pkg.equals(((AppCatalog.Entry)list.getItemAtPosition(i)).pkg)){
     View row=list.getAdapter().getView(i,null,list);
     if(!row.performClick())list.performItemClick(row,i,i);
     return;
    }
   }
   throw new AssertionError("Missing "+pkg);
  });
 }
 private void verifyRow(String id,String name,String count){
  main(()->{
   View row=setup.getWindow().getDecorView().findViewWithTag(id);
   TextView detail=row.findViewWithTag("folder-count");
   check(detail.isShown()&&detail.getText().toString().startsWith(count),"Missing "+count+" for "+name);
   for(String action:new String[]{"Reorder ","Choose icon for ","Change icon for ","Add apps to "}){
    ArrayList<View> matches=new ArrayList<>();
    row.findViewsWithText(matches,action+name,View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
    check(matches.size()==1&&matches.get(0).isShown()&&matches.get(0).isClickable(),"Missing "+action+name);
   }
  });
 }
 private void drag(String id,int direction,boolean cancel){
  waitForIdleSync();SystemClock.sleep(180);
  int[] point=new int[3];
  main(()->{
   View row=setup.getWindow().getDecorView().findViewWithTag(id);
   FolderGrip handle=find(row,FolderGrip.class);
   int[] xy=new int[2];handle.getLocationOnScreen(xy);
   point[0]=xy[0]+handle.getWidth()/2;point[1]=xy[1]+handle.getHeight()/2;
   point[2]=direction*row.getHeight();
  });
  long down=SystemClock.uptimeMillis();
  for(int i=0;i<=10;i++){
   int action=i==0?MotionEvent.ACTION_DOWN:i<10?MotionEvent.ACTION_MOVE:cancel?MotionEvent.ACTION_CANCEL:MotionEvent.ACTION_UP;
   MotionEvent event=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,point[0],point[1]+point[2]*i/10f,0);
   event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
   sendPointerSync(event);event.recycle();SystemClock.sleep(15);
  }
  waitForIdleSync();
 }
 private void reorder(FolderStore folders,String id){
  List<String> original=folders.visible();
  verifyRow(id,"Books","1 app");
  drag(id,1,true);check(original.equals(folders.visible()),"Cancel persisted a move");
  drag(id,1,false);
  check(folders.visible().equals(Arrays.asList("social",id,"development","settings")),"Did not move down");
  verifyRow(id,"Books","1 app");
  drag(id,-1,false);check(original.equals(folders.visible()),"Did not move back up");
  click("Reorder Books");main(()->dialog(ListView.class).performItemClick(null,0,0));
  check(folders.visible().indexOf(id)==1,"Tap to move down failed");
  click("Reorder Books");main(()->dialog(ListView.class).performItemClick(null,0,0));
  check(original.equals(folders.visible()),"Tap to move up failed");
 }
 private void editFolder(Context app,String id){
  click("Rename Books");
  main(()->dialog(EditText.class).setText("   "));answer(android.R.id.button1);
  check("Books".equals(CardNames.title(app,id)),"Accepted empty name");
  main(()->dialog(EditText.class).setText("  Reading  "));answer(android.R.id.button1);
  check("Reading".equals(CardNames.title(app,id)),"Wrong folder after rename");
  click("Change icon for Reading");choose("symbol:music");
  check("symbol:music".equals(FolderIcons.selected(app,id)),"Icon not saved");
  click("Add apps to Reading");
  main(()->{
   ListView list=dialog(ListView.class);
   for(int i=0;i<list.getCount();i++)
    check(!"com.android.settings".equals(((AppCatalog.Entry)list.getItemAtPosition(i)).pkg),"Already added app offered");
  });
  choose("dev.vlad.cardnotificationtest");answer(android.R.id.button1);click("Back");
  check(CardApps.load(app,id).size()==1,"Back committed app");
  click("Add apps to Reading");
  choose("dev.vlad.cardnotificationtest");
  main(()->{
   for(View window:WindowInspector.getGlobalWindowViews()){
    ListView targets=window.findViewWithTag("activity-choices");
    if(targets!=null&&targets.isShown()){targets.performItemClick(null,0,0);return;}
   }
   throw new AssertionError("Missing activity choices in Settings");
  });
  main(()->dialog(EditText.class).setText("Macro"));
  choose("com.arlosoft.macrodroid");choose("com.arlosoft.macrodroid");choose("com.arlosoft.macrodroid");
  click("Add (2)");
  List<AppCatalog.Entry> apps=CardApps.load(app,id);
  check(apps.size()==3&&"com.android.settings".equals(apps.get(0).pkg)
    &&"dev.vlad.cardnotificationtest".equals(apps.get(1).pkg)&&"com.arlosoft.macrodroid".equals(apps.get(2).pkg),"Incorrect selection or order");
  check("dev.vlad.cardnotificationtest.QuickView".equals(apps.get(1).activity),"Preserve activity through multi-select");
  check("symbol:music".equals(FolderIcons.selected(app,id)),"Adding apps reset icon");
  verifyRow(id,"Reading","3 apps");
  click("Choose icon for Reading");choose(FolderIcons.AUTO);
  check(FolderIcons.AUTO.equals(FolderIcons.selected(app,id)),"Automatic icon not restored");
 }
 @Override public void onCreate(Bundle b){super.onCreate(b);start();}
 @Override public void onStart(){
  Bundle result=new Bundle();
  try{
   Context app=getTargetContext();
   FolderStore folders=new FolderStore(app);
   folders.add("Books");
   String id=folders.visible().get(0);
   SharedPreferences favorites=app.getSharedPreferences("favorite-apps",0);
   favorites.edit().putString("slot-1","com.android.settings").commit();
   app.getSharedPreferences("folder-icons",0).edit().putString(id,"symbol:star").putString("social","symbol:work").commit();
   app.getSharedPreferences("card-apps",0).edit().putString(id,"[{\"label\":\"Settings\",\"package\":\"com.android.settings\"}]").commit();
   setup=(TabletSetupActivity)startActivitySync(new Intent(app,TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
   SetupPages.open(this,setup,"Folders");
   reorder(folders,id);
   SharedPreferences appearance=app.getSharedPreferences("appearance",0);
   main(()->{appearance.edit().putBoolean("e-ink",true).apply();setup.showSetup();});
   verifyRow(id,"Books","1 app");
   drag(id,1,false);check(folders.visible().indexOf(id)==1,"E Ink drag failed");
   click("Choose icon for Books");
   selectPack("Temporary card checks");
   String packIcon="pack:dev.vlad.socialmenu.tests:asset_star";
   main(()->dialog(EditText.class).setText("asset star"));
   choose(packIcon);
   check(packIcon.equals(FolderIcons.selected(app,id))&&IconPacks.drawable(app,packIcon)!=null,"E Ink pack icon was not saved");
   click("Choose icon for Books");selectPack("Temporary card checks");
   click("All icons");choose("symbol:chat");
   check("symbol:chat".equals(FolderIcons.selected(app,id)),"E Ink picker failed");
   click("Add apps to Books");choose("dev.vlad.cardnotificationtest");answer(android.R.id.button1);click("Back");
   main(()->{appearance.edit().putBoolean("e-ink",false).apply();setup.showSetup();});
   check(folders.visible().indexOf(id)==1,"Mode switch changed order");
   verifyRow(id,"Books","1 app");
   click("Remove Books");answer(android.R.id.button2);
   check(folders.visible().contains(id)&&CardApps.load(app,id).size()==1,"Cancel changed folder");
   editFolder(app,id);
   click("Remove Reading");answer(android.R.id.button1);
   check(!folders.visible().contains(id),"Removed folder returned");
   for(String section:new String[]{"card-apps","card-names","folder-icons"})
    check(!app.getSharedPreferences(section,0).contains(id),"Orphan "+section);
   check("com.android.settings".equals(favorites.getString("slot-1",null)),"Favorite lost");
   for(String name:new String[]{"Socials","Dev","Settings"}){
    click("Remove "+name);answer(android.R.id.button1);
   }
   check(folders.visible().isEmpty(),"Could not remove all defaults");
   check(folders.hidden().size()==3,"Missing restore options");
   check("symbol:work".equals(app.getSharedPreferences("folder-icons",0).getString("social",null)),"Hidden folder lost its icon");
   click("Restore Socials");
   check(folders.visible().equals(Collections.singletonList("social")),"Restore returned other folders");
   click("Rename Socials");main(()->dialog(EditText.class).setText("Friends"));answer(android.R.id.button1);
   click("Change icon for Friends");choose("symbol:heart");
   SetupPages.back(this,setup);
   for(String page:new String[]{"Appearance","Tab behavior","Permissions","Backup & restore","Help"}){
    SetupPages.open(this,setup,page);
    SetupPages.back(this,setup);
   }
   SetupPages.open(this,setup,"Folders");
   sendKeyDownUpSync(KeyEvent.KEYCODE_BACK);SystemClock.sleep(320);waitForIdleSync();
   check(!setup.isFinishing()&&setup.getWindow().getDecorView().findViewWithTag("Folders")!=null,"Back did not return to setup");
   main(setup::finish);
   ShortcutMenuActivity hub=(ShortcutMenuActivity)startActivitySync(new Intent(app,ShortcutMenuActivity.class).setAction(MenuActivity.PREVIEW).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
   waitForIdleSync();
   main(()->{
    ViewGroup row=hub.getWindow().getDecorView().findViewWithTag("group-row");
    check(row.getChildCount()==3&&"Search apps".equals(row.getChildAt(1).getContentDescription())&&"Open Friends".equals(row.getChildAt(0).getContentDescription())&&"symbol:heart".equals(row.getChildAt(0).getTag()),"Visible folders differ from setup");
    hub.finish();
   });
   result.putString("stream","PASS drag, cancel, move menu, E Ink icon packs, assets, counts, rename, icons, multi-select, search, custom remove, cancel, Favorites, built-in removal and restore, setup navigation");finish(-1,result);
  }catch(Throwable failure){result.putString("stream","FAILED "+android.util.Log.getStackTraceString(failure));finish(0,result);}
 }
}
