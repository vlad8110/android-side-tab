package dev.vlad.socialmenu;

import android.app.*;
import android.content.*;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import org.json.*;

/** The new layout must retain saved shortcuts and usable, evenly sized controls. */
public final class CompactLayoutCheck extends Instrumentation {
 String mode;
 void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 void main(Runnable task){Throwable[] error={null};runOnMainSync(()->{try{task.run();}catch(Throwable t){error[0]=t;}});waitForIdleSync();if(error[0]!=null)throw new AssertionError(error[0]);}
 void textFits(View root){if(root instanceof TextView&&"app-label".equals(root.getTag())){TextView label=(TextView)root;if(label.getLayout()!=null&&label.getLineCount()>0)check(label.getLayout().getLineBottom(label.getLineCount()-1)<=label.getHeight()-label.getCompoundPaddingTop()-label.getCompoundPaddingBottom(),"App label fits without cutting a line: "+label.getText()+" line="+label.getLayout().getLineBottom(label.getLineCount()-1)+" height="+label.getHeight()+" padding="+label.getCompoundPaddingTop()+","+label.getCompoundPaddingBottom()+" lineHeight="+label.getLineHeight()+" box="+label.getPaint().getFontMetricsInt());}if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++)textFits(((ViewGroup)root).getChildAt(i));}
 int labels(View root,String text){int n=root instanceof TextView&&text.contentEquals(((TextView)root).getText())?1:0;if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++)n+=labels(((ViewGroup)root).getChildAt(i),text);return n;}
 View find(View root,String description){if(description.equals(root.getContentDescription()))return root;if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++){View v=find(((ViewGroup)root).getChildAt(i),description);if(v!=null)return v;}return null;}
 @Override public void onCreate(Bundle args){super.onCreate(args);mode=args.getString("mode","layout");start();}
 void backup() throws Exception {
  Context app=getTargetContext();android.content.SharedPreferences prefs=app.getSharedPreferences("favorite-apps",0);
  prefs.edit().clear().putString("slot-0","com.android.settings").putString("slot-11","com.android.chrome").commit();
  ContentValues values=new ContentValues();values.put(MediaStore.MediaColumns.DISPLAY_NAME,"Compact layout check.json");values.put(MediaStore.MediaColumns.MIME_TYPE,"application/json");
  ContentResolver resolver=app.getContentResolver();Uri file=resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
  try{
   SharedPreferences icons=app.getSharedPreferences("app-icons",0);
   icons.edit().putString("com.android.settings","pack:dev.vlad.socialmenu.tests:tall").commit();
   SettingsBackup.export(app,file);icons.edit().clear().commit();String text;try(InputStream stream=resolver.openInputStream(file);Scanner scanner=new Scanner(stream,"UTF-8")){scanner.useDelimiter("\\A");text=scanner.next();}
   JSONObject saved=new JSONObject(text);check(saved.getJSONObject("favorite-apps").optString("slot-11").equals("com.android.chrome"),"Backup includes the twelfth favorite");
   prefs.edit().clear().commit();SettingsBackup.read(app,file).restore(app);check(prefs.getString("slot-11","").equals("com.android.chrome"),"Twelfth favorite survives a settings round trip");
   check("pack:dev.vlad.socialmenu.tests:tall".equals(icons.getString("com.android.settings",null)),"Pack icon survived restore");
   saved.remove("suggestion-exclusions");saved.remove("app-icons");saved.getJSONObject("group-order").remove("hidden");saved.put("side-tab-settings",5);saved.getJSONObject("appearance").remove("large-icons");saved.getJSONObject("appearance").remove("hide-icon-labels");for(int i=4;i<12;i++)saved.getJSONObject("favorite-apps").remove("slot-"+i);
   try(OutputStream stream=resolver.openOutputStream(file,"wt")){stream.write(saved.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));}
   SettingsBackup.read(app,file).restore(app);check(prefs.getString("slot-0","").equals("com.android.settings")&&!prefs.contains("slot-11"),"Version-five backups restore original favorites with empty new slots");
  }finally{resolver.delete(file,null,null);}
 }
 void capture(MenuActivity activity,String name){
  View root=activity.getWindow().getDecorView();android.graphics.Bitmap image=android.graphics.Bitmap.createBitmap(root.getWidth(),root.getHeight(),android.graphics.Bitmap.Config.ARGB_8888);root.draw(new android.graphics.Canvas(image));
  try(FileOutputStream stream=getTargetContext().openFileOutput("compact-"+name+"-"+mode+".png",0)){image.compress(android.graphics.Bitmap.CompressFormat.PNG,100,stream);}catch(IOException e){throw new AssertionError(e);}finally{image.recycle();}
  if("eink".equals(mode)){
   View card=root.findViewWithTag("side-tab-panel");android.graphics.Bitmap ink=android.graphics.Bitmap.createBitmap(card.getWidth(),card.getHeight(),android.graphics.Bitmap.Config.ARGB_8888);card.draw(new android.graphics.Canvas(ink));
   for(int y=0;y<ink.getHeight();y+=3)for(int x=0;x<ink.getWidth();x+=3){int color=ink.getPixel(x,y);check(Math.abs(android.graphics.Color.red(color)-android.graphics.Color.green(color))<=1&&Math.abs(android.graphics.Color.green(color)-android.graphics.Color.blue(color))<=1,"E Ink card contains only black, white and gray");}
   check(ink.getPixel(ink.getWidth()/2,ink.getHeight()-activity.panel().dp(8))==android.graphics.Color.WHITE,"E Ink card surface stays white");ink.recycle();
  }
 }
 @Override public void onStart(){Bundle result=new Bundle();MenuActivity activity=null;try{
  if("backup".equals(mode)){backup();result.putString("stream","PASS twelve-slot backup and legacy restore\n");finish(-1,result);return;}
  Context app=getTargetContext();app.getSharedPreferences("appearance",0).edit().putBoolean("e-ink","eink".equals(mode)).commit();
  app.getSharedPreferences("favorite-apps",0).edit().clear().putString("slot-0","com.android.settings").putString("slot-11","com.android.chrome").putString("slot-10","dev.vlad.cardnotificationtest").commit();
  app.getSharedPreferences("folder-icons",0).edit().putString("social","symbol:star").putString("development","symbol:code").commit();
  app.getSharedPreferences("card-apps",0).edit().putString("social","[{\"label\":\"Settings\",\"package\":\"com.android.settings\"}]").putString("development","[{\"label\":\"Settings\",\"package\":\"com.android.settings\"},{\"label\":\"Chrome\",\"package\":\"com.android.chrome\"}]").commit();
  activity=(MenuActivity)startActivitySync(new Intent(app,ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));MenuActivity hub=activity;waitForIdleSync();
  main(()->{
   ViewGroup card=hub.getWindow().getDecorView().findViewWithTag("side-tab-panel");ViewGroup favorites=card.findViewWithTag("favorites-row");
   check(favorites!=null&&favorites.getChildCount()==12,"Three rows of four Favorites remain reachable");
   textFits(card);
   check(find(card,"Favorite 1: Settings")!=null&&find(card,"Favorite 12: Chrome")!=null,"Old and new saved favorites both render");
   ViewGroup nav=card.findViewWithTag("group-row");check(nav!=null&&nav.getChildCount()==5&&"Search apps".equals(nav.getChildAt(3).getContentDescription()),"Search sits beside Alerts");
   View alerts=nav.getChildAt(4);for(int i=0;i<3;i++)check(Math.abs(nav.getChildAt(i).getWidth()-alerts.getWidth())<=1&&nav.getChildAt(i).getHeight()==alerts.getHeight(),"Every folder target matches Alerts dimensions");
   check(alerts.getHeight()>=hub.panel().dp(48)&&alerts.getHeight()<=hub.panel().dp(64),"Compact tabs retain a usable touch target");
   int safeHeight=hub.panel().getSystemService(WindowManager.class).getCurrentWindowMetrics().getBounds().height();
   if(safeHeight>=hub.panel().dp(600))check(card.getHeight()>hub.panel().dp(456),"Favorites uses the extra height on tall screens");
   ScrollView viewport=(ScrollView)favorites.getParent().getParent();
   check(!viewport.canScrollVertically(1)&&!viewport.canScrollVertically(-1),"Favorites and recents fit on one page");
   check(app.getSharedPreferences("folder-icons",0).getString("social","").equals("symbol:star"),"Socials custom icon survives layout changes");
   check(find(card,"Favorite 12: Chrome").performLongClick(),"Hold can edit the twelfth favorite");check(hub.panel().renameDialog!=null&&hub.panel().renameDialog.isShowing(),"Favorite actions remain available after expanding the grid");hub.panel().renameDialog.dismiss();
   ((ShortcutPanel)hub.panel()).favoriteSlot=11;((ShortcutPanel)hub.panel()).saveChoices(Collections.singletonList(new AppCatalog.Entry("Chrome","com.android.chrome")));
   capture(hub,"main");
   hub.finish();
  });
  activity=(MenuActivity)startActivitySync(new Intent(app,DevMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));MenuActivity folder=activity;waitForIdleSync();
  main(()->{
   ViewGroup card=folder.getWindow().getDecorView().findViewWithTag("side-tab-panel");ViewGroup nav=card.findViewWithTag("group-row");
   textFits(card);
   check(nav!=null,"Folder retains compact navigation");check(labels(card,CardNames.title(app,"development"))==1,"Folder name appears once, in its tab");
   check(find(card,"Rename group")==null,"No duplicate heading or visible pencil editor");
   ViewGroup grid=card.findViewWithTag("group-grid");check(grid.getChildCount()==3,"Saved folder apps and single Add app control retained");
   Rect bounds=new Rect();grid.getDrawingRect(bounds);ViewGroup viewport=(ViewGroup)grid.getParent();
   check(Math.abs(grid.getLeft()-(viewport.getWidth()-grid.getRight()))<=2,"Grid has even horizontal margins");
   check(Math.abs(grid.getTop()-(viewport.getHeight()-grid.getBottom()))<=2,"Short grid is vertically centered");
   check(app.getSharedPreferences("folder-icons",0).getString("development","").equals("symbol:code"),"Dev custom icon survives navigation");
   View active=find(nav,"Open "+CardNames.title(app,"development"));check(active!=null&&active.performLongClick(),"Holding the active folder opens editing");
   check(folder.panel().renameDialog!=null&&folder.panel().renameDialog.isShowing(),"Folder actions are reachable without a pencil button");
   folder.panel().renameDialog.dismiss();
   capture(folder,"folder");
  });
  result.putString("stream","PASS compact tabs, twelve favorites, taller cards, centered grid, saved icons and hold editing\n");finish(-1,result);
 }catch(Throwable error){result.putString("stream","FAILED "+error);finish(0,result);}finally{if(activity!=null){MenuActivity last=activity;runOnMainSync(last::finish);}}}
}
