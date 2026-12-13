package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.graphics.Color;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
/** Fresh-install entry point for the standalone tablet package. */
public final class TabletSetupActivity extends Activity {
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(0xff101820);getWindow().setNavigationBarColor(0xff101820);}
 @Override public void onResume(){super.onResume();showSetup();}
 TextView text(String value,int size,int color){TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setPadding(0,dp(8),0,dp(8));return v;}
 void action(LinearLayout content,String label,String explanation,Runnable run){Button button=new Button(this);button.setText(label);button.setAllCaps(false);button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));button.setTextColor(Color.BLACK);button.setOnClickListener(v->run.run());content.addView(button,new LinearLayout.LayoutParams(-1,dp(52)));if(!explanation.isEmpty())content.addView(text(explanation,13,0xffb9c6cc));}
 void settings(String action,boolean ownPackage){try{Intent intent=new Intent(action);if(ownPackage)intent.setData(Uri.parse("package:"+getPackageName()));startActivity(intent);}catch(ActivityNotFoundException e){Toast.makeText(this,"Open this app’s permissions in Android Settings.",Toast.LENGTH_LONG).show();}}
 void showSetup(){
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xff101820);scroll.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});
  FrameLayout frame=new FrameLayout(this);scroll.addView(frame,new ScrollView.LayoutParams(-1,-2));LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(24),dp(20),dp(24),dp(28));frame.addView(content,new FrameLayout.LayoutParams(Math.min(dp(640),getResources().getDisplayMetrics().widthPixels),-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
  content.addView(text("Side Tab",30,Color.WHITE));content.addView(text("Your shortcuts and notifications, within reach.",16,0xffb9d6df));
  boolean overlay=Settings.canDrawOverlays(this);boolean running=EdgeTabService.running.get()!=null;
  content.addView(text(running?"Tab is running. Drag it up or down the right edge.":overlay?"Ready to start the side tab.":"Allow display over other apps to show the side tab.",14,0xffa9dce7));
  action(content,"Start side tab","",()->{if(!Settings.canDrawOverlays(this)){settings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,true);return;}try{startForegroundService(new Intent(this,EdgeTabService.class));Toast.makeText(this,"Side tab started",Toast.LENGTH_SHORT).show();finish();}catch(RuntimeException e){Toast.makeText(this,"Could not start. Check app permissions and try again.",Toast.LENGTH_LONG).show();}});
  action(content,"Open shortcuts","Preview Social, Dev tools, Settings and Notifications without enabling the floating tab.",()->startActivity(new Intent(this,ShortcutMenuActivity.class)));
  action(content,"Display over other apps",overlay?"Allowed. This lets the tab float above other apps.":"Required for the floating edge tab.",()->settings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,true));
  boolean alerts=getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(this,NotificationTracker.class));
  action(content,"Notification access",alerts?"Enabled. App alerts are collected in the Notifications card.":"Optional. Read and dismiss app alerts, keep icon counts, and snooze them inside the card.",()->settings(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,false));
  action(content,"Recent apps access",RecentApps.permitted(this)?"Enabled. The edge panel can show your four recent apps.":"Optional. Usage Access supplies the recent-app icons.",()->settings(Settings.ACTION_USAGE_ACCESS_SETTINGS,true));
  action(content,"Wallpaper access",Environment.isExternalStorageManager()?"Enabled. Cards follow your phone wallpaper.":"Optional. Android requires All files access to read the system wallpaper. Without it, cards use a neutral dark background.",()->settings(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,true));
  action(content,"Lock-screen tab","Optional. Enable Side Tab on lock screen in Accessibility. Your normal unlock is still required before opening cards.",()->settings(Settings.ACTION_ACCESSIBILITY_SETTINGS,false));
  action(content,"Running indicator","Optional. Allow this app’s notification so Android can display the running-tab indicator.",()->requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},101));
  action(content,"App settings","Use Android App info for battery restrictions or Allow restricted settings if notification or accessibility access is blocked after installation.",()->settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true));
  action(content,"Stop side tab","",()->{getSharedPreferences("edge-tab",0).edit().putBoolean("enabled",false).apply();stopService(new Intent(this,EdgeTabService.class));showSetup();});
  content.addView(text("Hold and drag group icons or Favorites to rearrange them. Rename a group inside its card. Use the Favorites edit control to change or remove an app. Empty groups use a folder icon; other groups use their first app’s icon. Add four Favorites with +. Cards keep the same size, with four columns and Back navigation. Button mappings use MacroDroid Launch Activity: Social = MenuActivity, Dev tools = DevMenuActivity, Settings = SettingsMenuActivity, Notifications = NotificationsMenuActivity. Renaming a card does not change its button mapping.",13,0xffb9c6cc));
  TabletAppearance.apply(this,scroll);setContentView(scroll);scroll.requestApplyInsets();
 }
}
