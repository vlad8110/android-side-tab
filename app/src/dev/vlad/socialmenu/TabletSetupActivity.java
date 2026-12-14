package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.graphics.Color;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
/** Fresh-install entry point for the standalone tablet package. */
public final class TabletSetupActivity extends Activity {
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 static final int BACKGROUND_REQUEST=402;
 // Native Activity result callbacks keep this SDK-only app dependency-free. ACTION_PICK_IMAGES grants only the chosen URI.
 @SuppressWarnings("deprecation") void chooseBackground(){try{startActivityForResult(new Intent(android.provider.MediaStore.ACTION_PICK_IMAGES).setType("image/*"),BACKGROUND_REQUEST);}catch(ActivityNotFoundException e){Toast.makeText(this,"Photo picker is unavailable on this device.",Toast.LENGTH_LONG).show();}}
 private static final int BACKUP=403, RESTORE=404;
 private static final java.util.concurrent.ExecutorService files=java.util.concurrent.Executors.newSingleThreadExecutor();
 private AlertDialog backupDialog;
 private ScrollView setupScroll;

 @SuppressWarnings("deprecation") private void settingsFile(int operation){
  Intent picker=new Intent(operation==BACKUP?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT)
      .addCategory(Intent.CATEGORY_OPENABLE).setType("application/json");
  if(operation==BACKUP)picker.putExtra(Intent.EXTRA_TITLE,"Side Tab settings.json");
  try{startActivityForResult(picker,operation);}
  catch(ActivityNotFoundException e){notice("No file picker available.");}
 }

 @SuppressWarnings("deprecation") @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(result!=RESULT_OK||data==null||data.getData()==null)return;
  Uri uri=data.getData();
  if(request==BACKGROUND_REQUEST){
   WallpaperSource.choose(this,uri,saved->{
    notice(saved?"Background saved":"Could not read that image. Previous background kept.");
    if(!isDestroyed()&&!isFinishing())showSetup();
   });
  }else if(request==BACKUP||request==RESTORE){
   if(!ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())){fileError("Choose a file in Android’s file picker.");return;}
   files.execute(()->{
    try{
     if(request==BACKUP){
      SettingsBackup.export(getApplicationContext(),uri);
      runOnUiThread(()->notice("Settings backed up"));
     }else{
      SettingsBackup backup=SettingsBackup.read(getApplicationContext(),uri);
      runOnUiThread(()->confirmRestore(backup));
     }
    }catch(java.io.IOException|RuntimeException error){
     runOnUiThread(()->fileError(request==BACKUP?"Could not save the backup. Try a different location.":"Could not read a supported Side Tab backup. Your settings are unchanged."));
    }
   });
  }
 }

 private void notice(String message){Toast.makeText(getApplicationContext(),message,Toast.LENGTH_LONG).show();}
 private void styleDialog(AlertDialog dialog){if(TabletAppearance.eInk(this))TabletAppearance.apply(this,dialog.getWindow().getDecorView());}
 private void fileError(String message){
  if(isDestroyed()||isFinishing()){notice(message);return;}
  backupDialog=new AlertDialog.Builder(this).setMessage(message).setPositiveButton(android.R.string.ok,null).show();
  styleDialog(backupDialog);
 }
 private void confirmRestore(SettingsBackup backup){
  if(isDestroyed()||isFinishing()){notice("Restore cancelled. Choose the file again.");return;}
  backupDialog=new AlertDialog.Builder(this).setTitle("Restore settings?")
      .setMessage("Replace folders, Favorites, appearance and tab position? Only restore a file you trust. Your saved photo, alerts and Android permissions stay on this device.")
      .setNegativeButton(android.R.string.cancel,null)
      .setPositiveButton("Restore",(dialog,which)->files.execute(()->{
       try{
        backup.restore(getApplicationContext());
        runOnUiThread(()->{
         EdgeTabService service=EdgeTabService.running.get();
         if(service!=null)service.refreshAppearance();
         NotificationTracker.membershipChanged();
         NotificationTracker.changed();
         if(!isDestroyed()&&!isFinishing())showSetup();
         notice("Settings restored");
        });
       }catch(java.io.IOException|RuntimeException error){
        runOnUiThread(()->fileError("Could not finish restoring settings. Check available space and try again."));
       }
      })).show();
  styleDialog(backupDialog);
 }
 @Override protected void onDestroy(){if(backupDialog!=null)backupDialog.dismiss();super.onDestroy();}
 @Override public void onCreate(Bundle state){super.onCreate(state);WallpaperSource.request(this,false);}
 @Override public void onResume(){super.onResume();showSetup();}
 TextView text(String value,int size,int color){TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setPadding(0,dp(8),0,dp(8));return v;}
 void action(LinearLayout content,String label,String explanation,Runnable run){Button button=new Button(this);button.setText(label);button.setAllCaps(false);button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));button.setTextColor(Color.BLACK);button.setOnClickListener(v->run.run());content.addView(button,new LinearLayout.LayoutParams(-1,dp(52)));if(!explanation.isEmpty())content.addView(text(explanation,13,0xffb9c6cc));}
 void settings(String action,boolean ownPackage){try{Intent intent=new Intent(action);if(ownPackage)intent.setData(Uri.parse("package:"+getPackageName()));startActivity(intent);}catch(ActivityNotFoundException e){Toast.makeText(this,"Open this app’s permissions in Android Settings.",Toast.LENGTH_LONG).show();}}
 private void createFolder(){
  EditText name=new EditText(this);
  name.setSingleLine(true);
  name.setHint(R.string.folder_name);
  name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(32)});
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(R.string.add_app_folder).setView(name)
      .setNegativeButton(android.R.string.cancel,null).setPositiveButton(R.string.create_folder,null).create();
  dialog.setOnShowListener(ignored->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button->{
   String title=name.getText().toString().trim();
   if(title.isEmpty()){name.setError(getString(R.string.enter_folder_name));return;}
   String id="folder-"+java.util.UUID.randomUUID().toString().replace("-","");
   SharedPreferences prefs=getSharedPreferences("group-order",0);
   java.util.List<String> order=ShortcutOrder.groups(prefs.getString("ids",null));
   order.add(0,id);
   getSharedPreferences("card-names",0).edit().putString(id,title).apply();
   prefs.edit().putString("ids",String.join(",",order)).apply();
   dialog.dismiss();
   notice("Created "+title);
  }));
  dialog.show();
  styleDialog(dialog);
 }
 void showSetup(){
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xff101820);scroll.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});
  FrameLayout frame=new FrameLayout(this);scroll.addView(frame,new ScrollView.LayoutParams(-1,-2));LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(24),dp(20),dp(24),dp(28));frame.addView(content,new FrameLayout.LayoutParams(Math.min(dp(640),getResources().getDisplayMetrics().widthPixels),-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
  content.addView(text("Side Tab",30,Color.WHITE));content.addView(text("Your shortcuts and notifications, within reach.",16,0xffb9d6df));
  boolean overlay=Settings.canDrawOverlays(this);boolean running=EdgeTabService.running.get()!=null;
  content.addView(text(running?"Tab is running. Drag it up or down the right edge.":overlay?"Ready to start the side tab.":"Allow display over other apps to show the side tab.",14,0xffa9dce7));
  action(content,"Start side tab","",()->{if(!Settings.canDrawOverlays(this)){settings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,true);return;}try{startForegroundService(new Intent(this,EdgeTabService.class));Toast.makeText(this,"Side tab started",Toast.LENGTH_SHORT).show();finish();}catch(RuntimeException e){Toast.makeText(this,"Could not start. Check app permissions and try again.",Toast.LENGTH_LONG).show();}});
  action(content,"Open shortcuts","Full-screen preview. Tap Start side tab to open a floating card over your apps.",()->startActivity(new Intent(this,ShortcutMenuActivity.class)));
  action(content,getString(R.string.add_app_folder),"New folders appear first in the shortcuts card. Swipe the folder row to see more.",this::createFolder);
  action(content,getString(R.string.align_rocker),"",()->startActivity(new Intent(this,RockerCalibrationActivity.class)));
  action(content,"Display over other apps",overlay?"Allowed. This lets the tab float above other apps.":"Required for the floating edge tab.",()->settings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,true));
  boolean alerts=getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(this,NotificationTracker.class));
  action(content,"Notification access",alerts?"Enabled. App alerts are collected in the Notifications card.":"Optional. Read and dismiss app alerts, keep icon counts, and snooze them inside the card.",()->settings(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,false));
  Switch alertsFirst=new Switch(this);alertsFirst.setText(R.string.alerts_first);alertsFirst.setTextColor(Color.WHITE);
  alertsFirst.setChecked(getSharedPreferences("appearance",0).getBoolean(EdgeTabService.ALERTS_FIRST,true));
  alertsFirst.setOnCheckedChangeListener((button,checked)->getSharedPreferences("appearance",0).edit().putBoolean(EdgeTabService.ALERTS_FIRST,checked).apply());
  content.addView(alertsFirst,new LinearLayout.LayoutParams(-1,-2));alertsFirst.setMinHeight(dp(52));
  action(content,"Recent apps access",RecentApps.permitted(this)?"Enabled. The edge panel can show your four recent apps.":"Optional. Usage Access supplies the recent-app icons.",()->settings(Settings.ACTION_USAGE_ACCESS_SETTINGS,true));
  content.addView(text("Card backgrounds",18,Color.WHITE));
  Switch floating=new Switch(this);floating.setText(R.string.keep_app_visible);floating.setTextColor(Color.WHITE);
  floating.setChecked(EdgeTabService.keepAppVisible(this));
  floating.setOnCheckedChangeListener((button,checked)->getSharedPreferences("appearance",0).edit().putBoolean("keep-app-visible",checked).apply());
  content.addView(floating,new LinearLayout.LayoutParams(-1,dp(52)));
  content.addView(text("While the tab is running, the edge and button shortcuts float over your app. Turn off for the full-screen backdrop. Button shortcuts that launch an activity can briefly pause your app.",13,0xffb9c6cc));
  boolean eInk=TabletAppearance.eInk(this);
  Switch ink=new Switch(this);
  ink.setText(R.string.e_ink_mode);
  ink.setTextColor(Color.WHITE);
  ink.setChecked(eInk);
  ink.setOnCheckedChangeListener((button,checked)->{
   getSharedPreferences("appearance",0).edit().putBoolean(TabletAppearance.E_INK,checked).apply();
   EdgeTabService service=EdgeTabService.running.get();
   if(service!=null)service.refreshAppearance();
   showSetup();
  });
  content.addView(ink,new LinearLayout.LayoutParams(-1,dp(52)));
  content.addView(text(getString(R.string.e_ink_help),13,0xffb9c6cc));
  if(!eInk)addBackgroundSettings(content);
  content.addView(text("Settings backup",18,Color.WHITE));
  content.addView(text("Save folders, icons, app choices, Favorites, appearance and tab position. The file is readable and contains app names. Photos, alerts, recent history and permissions stay on this device.",13,0xffb9c6cc));
  action(content,"Back up settings","",()->settingsFile(BACKUP));
  action(content,"Restore settings","Choose a Side Tab backup. Missing apps will appear when installed.",()->settingsFile(RESTORE));
  action(content,"Lock-screen tab","Optional. Enable Side Tab on lock screen in Accessibility. Your normal unlock is still required before opening cards.",()->settings(Settings.ACTION_ACCESSIBILITY_SETTINGS,false));
  action(content,"Running indicator","Optional. Allow this app’s notification so Android can display the running-tab indicator.",()->requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},101));
  action(content,"App settings","Use Android App info for battery restrictions or Allow restricted settings if notification or accessibility access is blocked after installation.",()->settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true));
  action(content,"Stop side tab","",()->{getSharedPreferences("edge-tab",0).edit().putBoolean("enabled",false).apply();stopService(new Intent(this,EdgeTabService.class));showSetup();});
  content.addView(text("Hold and drag group icons or Favorites to rearrange them. Inside a folder, tap its icon to choose a symbol or an app icon. Tap its name to rename it. Use the Favorites edit control to change or remove an app. Automatic uses the first available app icon or a plain folder when empty. Add four Favorites with +. Cards keep the same size, with four columns and Back navigation. Button mappings use MacroDroid Launch Activity: Social = MenuActivity, Dev tools = DevMenuActivity, Settings = SettingsMenuActivity, Notifications = NotificationsMenuActivity. Renaming a card does not change its button mapping.",13,0xffb9c6cc));
  int position=setupScroll==null?0:setupScroll.getScrollY();
  setupScroll=scroll;
  TabletAppearance.apply(this,scroll);setContentView(scroll);scroll.requestApplyInsets();
  TabletAppearance.paperSystemBars(getWindow(),eInk);
  if(position>0)scroll.post(()->scroll.scrollTo(0,position));

 }
 private void addBackgroundSettings(LinearLayout content){
  Switch match=new Switch(this);match.setText(R.string.match_phone_wallpaper);match.setTextColor(Color.WHITE);
  Switch solid=new Switch(this);solid.setText(R.string.solid_dark_cards);solid.setTextColor(Color.WHITE);
  WallpaperSource.Mode mode=WallpaperSource.mode(this);
  match.setChecked(mode==WallpaperSource.Mode.MATCH);
  solid.setChecked(mode==WallpaperSource.Mode.SOLID);
  CompoundButton.OnCheckedChangeListener select=(button,checked)->{
   if(checked){
    WallpaperSource.setMode(this,button==match?WallpaperSource.Mode.MATCH:WallpaperSource.Mode.SOLID);
    (button==match?solid:match).setChecked(false);
   }else if(!match.isChecked()&&!solid.isChecked()){
    WallpaperSource.setMode(this,WallpaperSource.Mode.PHOTO_OR_DEFAULT);
   }
  };
  match.setOnCheckedChangeListener(select);
  solid.setOnCheckedChangeListener(select);
  content.addView(match,new LinearLayout.LayoutParams(-1,dp(52)));
  content.addView(solid,new LinearLayout.LayoutParams(-1,dp(52)));
  TextView backgroundStatus=text(getString(R.string.background_checking),14,0xffa9dce7);
  content.addView(backgroundStatus);
  WallpaperSource.showStatus(backgroundStatus);
  content.addView(text(getString(R.string.background_help),13,0xffb9c6cc));
  if(Build.VERSION.SDK_INT<34)content.addView(text("On Android 13, live wallpapers can receive touches on the panel while matching is on.",13,0xffb9c6cc));
  action(content,"Choose background",getString(R.string.background_pick_help),this::chooseBackground);
  action(content,"Remove background",WallpaperSource.hasImage(this)?"Delete the saved photo. With both switches off, the dark default returns.":"No photo saved.",()->WallpaperSource.remove(this,()->{if(!isDestroyed())showSetup();}));
  Switch mono=new Switch(this);mono.setText(R.string.monochrome);mono.setTextColor(Color.WHITE);mono.setChecked(TabletAppearance.monochrome(this));mono.setOnCheckedChangeListener((button,checked)->{getSharedPreferences("appearance",0).edit().putBoolean("monochrome",checked).apply();showSetup();});content.addView(mono,new LinearLayout.LayoutParams(-1,dp(52)));
  if(mono.isChecked())content.addView(text("Monochrome hides the card background. Turn it off to see your selection.",13,0xffb9c6cc));
 }
}
