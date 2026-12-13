package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import java.util.*;
public final class ScriptShortcutsCheck extends Instrumentation {
 void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 boolean contains(View view,String text){if(text.equals(String.valueOf(view.getContentDescription())))return true;if(view instanceof TextView&&text.equals(((TextView)view).getText().toString()))return true;if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)if(contains(((ViewGroup)view).getChildAt(i),text))return true;return false;}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
  Context ctx=getTargetContext();String social=ctx.getSharedPreferences("card-apps",0).getString("social",null),settings=ctx.getSharedPreferences("card-apps",0).getString("settings",null);
  String[] keys={"shortcut:photos-to-devlog","shortcut:screenshots-to-devlog"},labels={"Photos to Dev.log","Screenshots to Dev.log"};
  DevMenuActivity card=(DevMenuActivity)startActivitySync(new Intent(ctx,DevMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();
  runOnMainSync(()->{check(card.panel().launchable(keys[0])&&card.panel().launchable(keys[1]),"Script shortcuts must be available in Dev tools");check(!card.panel().launchable("shortcut:unregistered"),"Unregistered shortcut must be rejected");List<AppCatalog.Entry> items=card.panel().choices();for(int i=0;i<keys.length;i++){final String key=keys[i];if(items.stream().noneMatch(item->item.pkg.equals(key)))items.add(new AppCatalog.Entry(labels[i],key));}card.panel().saveChoices(items);card.panel().showMenu();check(contains(card.getWindow().getDecorView(),labels[0])&&contains(card.getWindow().getDecorView(),labels[1]),"Both script icons must render in Dev tools");});waitForIdleSync();
  for(int i=0;i<keys.length;i++){
   final String key=keys[i],label=labels[i];DevMenuActivity active=i==0?card:(DevMenuActivity)startActivitySync(new Intent(ctx,DevMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));final Intent[] sent={null};ActivityMonitor monitor=new ActivityMonitor(){@Override public ActivityResult onStartActivity(Intent intent){sent[0]=new Intent(intent);return new ActivityResult(0,null);}};addMonitor(monitor);runOnMainSync(()->active.panel().launch(new AppCatalog.Entry(label,key)));removeMonitor(monitor);check(sent[0]!=null,"Shortcut emitted no launch intent");check("com.arlosoft.macrodroid/com.arlosoft.macrodroid.ShortcutDispatchActivity".equals(sent[0].getComponent().flattenToString()),"Wrong shortcut handler");check(label.equals(sent[0].getStringExtra("com.arlosoft.macrodroid.MACRO_NAME")),"Wrong macro selected");
  }
  check(Objects.equals(social,ctx.getSharedPreferences("card-apps",0).getString("social",null))&&Objects.equals(settings,ctx.getSharedPreferences("card-apps",0).getString("settings",null)),"Unrelated card changed");
  result.putString("stream","PASS two script icons rendered, unknown shortcut rejected, each launches the correct existing macro, other cards preserved\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAILED "+e);finish(0,result);}}
}
