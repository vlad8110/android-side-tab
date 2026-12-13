package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import java.util.*;import java.util.function.BooleanSupplier;
public final class CardFlowCheck extends Instrumentation {
 static final String TEST="dev.vlad.cardnotificationtest";List<String> results=new ArrayList<>();
 void check(boolean ok,String text){if(!ok)throw new AssertionError(text);results.add(text);}
 void await(BooleanSupplier predicate,String text){long until=SystemClock.elapsedRealtime()+8000;while(SystemClock.elapsedRealtime()<until){if(predicate.getAsBoolean()){results.add(text);return;}SystemClock.sleep(100);}throw new AssertionError(text);}
 boolean text(View v,String value){if(v instanceof TextView&&value.equals(((TextView)v).getText().toString()))return true;if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)if(text(g.getChildAt(i),value))return true;}return false;}
 String texts(View v){String s=v instanceof TextView?((TextView)v).getText().toString()+" | ":"";if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)s+=texts(((ViewGroup)v).getChildAt(i));return s;}
 void command(int id,int number,boolean ongoing,String mode){getTargetContext().sendBroadcast(new Intent().setClassName(TEST,TEST+".CommandReceiver").putExtra("id",id).putExtra("number",number).putExtra("ongoing",ongoing).putExtra("mode",mode));}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();try{
  android.service.notification.NotificationListenerService.requestRebind(new ComponentName(getTargetContext(),NotificationTracker.class));
  await(()->NotificationTracker.running.get()!=null&&NotificationTracker.running.get().connected,"Notification listener connected");
  check(RecentApps.permitted(getTargetContext()),"Usage access available for opening apps outside cards");
  ShortcutMenuActivity shortcuts=(ShortcutMenuActivity)startActivitySync(new Intent(getTargetContext(),ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  runOnMainSync(()->{View root=shortcuts.getWindow().getDecorView();check(text(root,"Notifications")&&text(root,"Settings"),"Replacement shortcuts visible");check(!text(root,"Dot")&&!text(root,"Screenshot"),"Old shortcuts absent");});
  runOnMainSync(()->NotificationTracker.appOpened(TEST));command(901,1,false,"post");command(902,2,false,"post");command(903,1,true,"post");
  await(()->NotificationTracker.count(TEST)==3,"Three captured notifications retained outside Social and Dev cards");
  runOnMainSync(()->{NotificationLedger.Entry preview=NotificationTracker.previews.get(TEST);check(preview!=null&&preview.title.startsWith("Card notification test")&&preview.body.equals("Temporary verification alert"),"Live notification title and content captured");NotificationTracker service=NotificationTracker.running.get();service.load();service.publish();check(NotificationTracker.previews.get(TEST).body.equals("Temporary verification alert"),"Saved preview content restored from private preferences");});
  final boolean[] drawer={false};await(()->{runOnMainSync(()->{NotificationTracker s=NotificationTracker.running.get();int regular=0,ongoing=0;for(android.service.notification.StatusBarNotification n:s.getActiveNotifications())if(TEST.equals(n.getPackageName())){if((n.getNotification().flags&Notification.FLAG_GROUP_SUMMARY)!=0)continue;if(n.isOngoing())ongoing++;else regular++;}drawer[0]=regular==0&&ongoing==1;});return drawer[0];},"Dismissible alerts removed from pull-down; ongoing alert preserved");
  NotificationsMenuActivity card=(NotificationsMenuActivity)startActivitySync(new Intent(getTargetContext(),NotificationsMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  waitForIdleSync();final boolean[] rendered={false};await(()->{runOnMainSync(()->{View root=card.getWindow().getDecorView();rendered[0]=text(root,"Card notification test")&&text(root,"3");});return rendered[0];},"Notification card displays app icon label and numeric badge");runOnMainSync(()->card.panel().launch(new AppCatalog.Entry("Card notification test",TEST)));
  await(()->NotificationTracker.count(TEST)==0,"Opening app from card clears badge");
  SettingsMenuActivity settings=(SettingsMenuActivity)startActivitySync(new Intent(getTargetContext(),SettingsMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  runOnMainSync(()->{View root=settings.getWindow().getDecorView();check(text(root,"Settings"),"Settings card contains installed Android Settings");});
  command(904,1,false,"post");await(()->NotificationTracker.count(TEST)==1,"New notification reappears after badge cleared");
  getTargetContext().startActivity(getTargetContext().getPackageManager().getLaunchIntentForPackage(TEST).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  await(()->NotificationTracker.count(TEST)==0,"Opening app outside card clears badge through usage events");
  command(901,0,false,"cancel");command(902,0,false,"cancel");command(903,0,false,"cancel");command(904,0,false,"cancel");
  out.putString("stream","PASS\n"+String.join("\n",results)+"\n");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+e+"\nCompleted: "+results+"\nCounts: "+NotificationTracker.counts+"\nRows: "+(MenuActivity.activeMenu.get()==null?"none":texts(MenuActivity.activeMenu.get().getWindow().getDecorView())));finish(0,out);}finally{
  Intent back=getTargetContext().getPackageManager().getLaunchIntentForPackage("com.openai.chatgpt");if(back!=null)getTargetContext().startActivity(back.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 }}
}
