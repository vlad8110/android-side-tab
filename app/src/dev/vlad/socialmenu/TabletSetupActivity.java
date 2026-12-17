package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.graphics.Color;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
/** Fresh-install entry point for the standalone tablet package. */
public final class TabletSetupActivity extends Activity {
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private static final int BACKUP=403, RESTORE=404, WALLPAPER=405;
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
  if(request==WALLPAPER){
   WallpaperSource.choose(this,uri,saved->{
    if(saved)wallpaperChanged("Wallpaper applied to all cards");
    else notice("Could not load that image. Your card background is unchanged.");
   });
   return;
  }
  if(request==BACKUP||request==RESTORE){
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
      .setMessage("Replace folders, Favorites, appearance and tab position? Only restore a file you trust. Your alerts and Android permissions stay on this device.")
      .setNegativeButton(android.R.string.cancel,null)
      .setPositiveButton("Restore",(dialog,which)->files.execute(()->{
       try{
        backup.restore(getApplicationContext());
        runOnUiThread(()->{
         EdgeTabService service=EdgeTabService.running.get();
         if(service!=null)service.foldersChanged();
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
 private enum Page {
  HOME("Side Tab"), FOLDERS("Folders"), BACKGROUNDS("Appearance"),
  SUGGESTIONS("Suggestions"), BEHAVIOR("Tab behavior"), PERMISSIONS("Permissions"), BACKUP("Backup & restore"), HELP("Help");
  final String title;
  Page(String title){this.title=title;}
 }
 private Page page=Page.HOME;
 private int homeY,restoredY;
 private FolderStore folders;
 private AlertDialog folderDialog;
 private FolderPicker folderPicker;
 private static final int MUTED=0xffbac5cd, ACCENT=0xff99ddd1, SURFACE=0xff1b2228;
 @Override protected void onDestroy(){
  if(backupDialog!=null)backupDialog.dismiss();
  if(folderDialog!=null)folderDialog.dismiss();
  if(folderPicker!=null)folderPicker.dismiss();
  super.onDestroy();
 }
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  folders=new FolderStore(this);
  WallpaperSource.request(this);
  if(state!=null){
   String id=state.getString("picker-folder");
   if(id!=null&&folders.visible().contains(id))openPicker(id,state.getBoolean("icons"),state);
   page=Page.valueOf(state.getString("page",Page.HOME.name()));
   homeY=state.getInt("home-y");restoredY=state.getInt("page-y");
  }
  getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
   android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,this::back);
 }
 @Override protected void onSaveInstanceState(Bundle state){
  super.onSaveInstanceState(state);
  if(folderPicker!=null&&folderPicker.isShowing())folderPicker.save(state);
  state.putString("page",page.name());state.putInt("home-y",homeY);
  if(setupScroll!=null)state.putInt("page-y",setupScroll.getScrollY());
 }
 @Override public void onResume(){super.onResume();showSetup();}
 private void back(){
  if(page==Page.HOME)finish();else navigate(Page.HOME);
 }
 private void navigate(Page target){
  if(page==Page.HOME)homeY=setupScroll.getScrollY();
  page=target;
  setupScroll=null;
  restoredY=page==Page.HOME?homeY:0;
  showSetup();
 }
 TextView text(String value,int size,int color){
  TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);
  v.setPadding(0,dp(7),0,dp(7));return v;
 }
 private LinearLayout column(){
  LinearLayout column=new LinearLayout(this);
  column.setOrientation(LinearLayout.VERTICAL);return column;
 }
 private android.graphics.drawable.Drawable surface(int color,int radius){
  android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
  bg.setColor(color);bg.setCornerRadius(dp(radius));
  if(TabletAppearance.eInk(this))bg.setStroke(dp(1),0xffbcbcbc);
  return bg;
 }
 private Button button(String label,boolean primary,Runnable run){
  Button b=new Button(this);
  b.setAllCaps(false);b.setText(label);b.setTextSize(15);
  b.setTextColor(primary?0xff102124:Color.WHITE);
  b.setBackground(new android.graphics.drawable.RippleDrawable(
   android.content.res.ColorStateList.valueOf(0x55777777),surface(primary?ACCENT:0xff29343c,13),null));
  b.setPadding(dp(12),dp(10),dp(12),dp(10));b.setMinHeight(dp(50));
  b.setOnClickListener(v->run.run());
  return b;
 }
 void action(LinearLayout content,String label,String explanation,Runnable run){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);
  content.addView(button(label,false,run),lp);
  if(!explanation.isEmpty())content.addView(text(explanation,14,MUTED));
 }
 private Switch toggle(LinearLayout content,int label,boolean value,java.util.function.Consumer<Boolean> onChange){
  Switch control=new Switch(this);
  control.setText(label);control.setTextColor(Color.WHITE);control.setTextSize(16);
  control.setSwitchPadding(dp(12));control.setMinHeight(dp(56));control.setChecked(value);
  control.setOnCheckedChangeListener((v,checked)->onChange.accept(checked));
  content.addView(control,new LinearLayout.LayoutParams(-1,-2));
  return control;
 }
 private ImageView icon(int resource,int color){
  ImageView image=new ImageView(this);image.setImageResource(resource);image.setColorFilter(color);
  image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  return image;
 }
 private void divider(LinearLayout content){
  View rule=new View(this);rule.setBackgroundColor(0x398b9da9);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,Math.max(1,dp(1)));
  lp.leftMargin=dp(16);lp.rightMargin=dp(16);content.addView(rule,lp);
 }
 private LinearLayout labels(String name,String description){
  LinearLayout labels=column();
  TextView title=text(name,16,Color.WHITE);title.setPadding(0,0,0,0);
  title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));labels.addView(title);
  if(!description.isEmpty()){
   TextView detail=text(description,13,MUTED);detail.setPadding(0,dp(3),0,0);labels.addView(detail);
  }
  return labels;
 }
 private void section(LinearLayout group,Page target,int image,String description){
  if(group.getChildCount()>0)divider(group);
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
  row.setPadding(dp(16),dp(11),dp(14),dp(11));row.setMinimumHeight(dp(68));
  row.addView(icon(image,ACCENT),new LinearLayout.LayoutParams(dp(23),dp(23)));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.leftMargin=dp(14);lp.rightMargin=dp(6);
  row.addView(labels(target.title,description),lp);
  row.addView(icon(R.drawable.setup_next,MUTED),new LinearLayout.LayoutParams(dp(18),dp(18)));
  row.setFocusable(true);row.setOnClickListener(v->navigate(target));
  row.setBackgroundResource(android.R.drawable.list_selector_background);
  row.setTag(target.title);
  group.addView(row,new LinearLayout.LayoutParams(-1,-2));
 }
 private LinearLayout group(LinearLayout content){
  LinearLayout group=column();group.setBackground(surface(SURFACE,18));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(16);
  content.addView(group,lp);return group;
 }
 void settings(String action,boolean ownPackage){
  try{
   Intent intent=new Intent(action);if(ownPackage)intent.setData(Uri.parse("package:"+getPackageName()));startActivity(intent);
  }catch(ActivityNotFoundException e){notice("Open this app’s permissions in Android Settings.");}
 }
 void pickerDismissed(FolderPicker dismissed){
  if(folderPicker==dismissed)folderPicker=null;
 }
 private void openPicker(String id,boolean icons,Bundle state){
  folderPicker=new FolderPicker(this,id,icons,this::foldersChanged);
  folderPicker.open(state);
 }
 private void editFolderName(String id){
  EditText name=new EditText(this);name.setSingleLine(true);name.setHint(R.string.folder_name);
  name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(32)});
  if(id!=null){name.setText(CardNames.title(this,id));name.setSelectAllOnFocus(true);}
  LinearLayout field=column();field.setPadding(dp(20),dp(8),dp(20),0);
  field.addView(name,new LinearLayout.LayoutParams(-1,-2));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(id==null?R.string.add_app_folder:R.string.rename_folder).setView(field)
   .setNegativeButton(android.R.string.cancel,null).setPositiveButton(id==null?R.string.create_folder:R.string.save_folder,null).create();
  dialog.setOnShowListener(ignored->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button->{
   String title=name.getText().toString().trim();
   if(title.isEmpty()){name.setError(getString(R.string.enter_folder_name));return;}
   if(id==null)folders.add(title);
   else getSharedPreferences("card-names",0).edit().putString(id,title).apply();
   dialog.dismiss();foldersChanged();
   if(id==null){setupScroll.scrollTo(0,0);notice("Created "+title);}
  }));
  folderDialog=dialog;
  dialog.getWindow().setBackgroundDrawable(surface(SURFACE,18));
  dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
  dialog.show();styleDialog(dialog);name.requestFocus();
 }
 private void foldersChanged(){
  EdgeTabService service=EdgeTabService.running.get();
  if(service!=null)service.foldersChanged();
  showSetup();
 }
 private void confirmRemove(String id){
  String name=CardNames.title(this,id);
  String message=ShortcutOrder.custom(id)
   ?"This deletes the folder and its shortcuts. Installed apps and Favorites stay in place."
   :"This removes the folder from the tab. You can restore it here. Its shortcuts and hardware triggers will still work.";
  folderDialog=new AlertDialog.Builder(this).setTitle("Remove "+name+"?").setMessage(message)
   .setNegativeButton(android.R.string.cancel,null)
   .setPositiveButton(R.string.remove_folder,(dialog,which)->{folders.remove(id);foldersChanged();}).show();
  styleDialog(folderDialog);
 }
 private void folderAction(LinearLayout actions,String label,String description,Runnable run,float weight){
  Button b=button(label,false,run);
  b.setTextSize(14);b.setTextColor(ACCENT);b.setContentDescription(description);
  b.setBackgroundResource(android.R.drawable.list_selector_background);
  b.setPadding(dp(2),dp(4),dp(2),dp(4));b.setMinHeight(dp(48));
  actions.addView(b,new LinearLayout.LayoutParams(0,-2,weight));
 }
 private void moveFolder(String id,String target){
  if(folders.move(id,target))foldersChanged();
 }
 private void moveOptions(String id){
  java.util.List<String> order=folders.visible();
  int index=order.indexOf(id);
  if(index<0||order.size()<2)return;
  boolean first=index==0,last=index==order.size()-1;
  String[] options=first?new String[]{"Move down"}:last?new String[]{"Move up"}:new String[]{"Move up","Move down"};
  folderDialog=new AlertDialog.Builder(this).setTitle(CardNames.title(this,id))
   .setItems(options,(dialog,which)->moveFolder(id,order.get(index+(first||which==1?1:-1))))
   .setNegativeButton(android.R.string.cancel,null).show();
  styleDialog(folderDialog);
 }
 private void folderRow(LinearLayout group,String id,boolean hidden,boolean movable){
  String title=CardNames.title(this,id);
  LinearLayout item=column();item.setTag(id);
  if(group.getChildCount()>0)divider(item);
  group.addView(item);
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
  row.setPadding(dp(movable?0:8),dp(10),dp(10),dp(hidden?10:0));
  if(movable){
   FolderGrip grip=new FolderGrip(this,setupScroll,group,item,target->moveFolder(id,target));
   grip.setContentDescription("Reorder "+title);
   grip.setOnClickListener(v->moveOptions(id));
   row.addView(grip,new LinearLayout.LayoutParams(dp(48),dp(48)));
  }
  java.util.List<AppCatalog.Entry> apps=AppCatalog.available(CardApps.load(this,id),pkg->CardApps.launchable(this,pkg));
  ImageView preview=new ImageView(this);
  FolderIcons.render(this,preview,FolderIcons.selected(this,id),apps.isEmpty()?null:apps.get(0).pkg,dp(32));
  preview.setPadding(dp(8),dp(8),dp(8),dp(8));
  if(!hidden){
   preview.setContentDescription("Choose icon for "+title);
   preview.setBackgroundResource(android.R.drawable.list_selector_background);
   preview.setFocusable(true);
   preview.setOnClickListener(v->openPicker(id,true,null));
  }
  LinearLayout.LayoutParams iconLayout=new LinearLayout.LayoutParams(dp(48),dp(48));
  iconLayout.setMarginEnd(dp(4));row.addView(preview,iconLayout);
  String type=ShortcutOrder.custom(id)?"Custom":"Built-in";
  String count=apps.size()+(apps.size()==1?" app":" apps");
  boolean compact=getResources().getConfiguration().screenWidthDp<380||getResources().getConfiguration().fontScale>1.15f;
  LinearLayout info=labels(title,"");
  TextView detail=text(compact?count:count+" · "+type,14,ACCENT);
  detail.setTag("folder-count");detail.setPadding(0,dp(2),0,0);
  info.addView(detail);
  row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
  String label=getString(hidden?R.string.restore_folder:R.string.remove_folder);
  Button action=button(label,false,()->{
   if(hidden){folders.restore(id);foldersChanged();}else confirmRemove(id);
  });
  action.setTextColor(hidden?ACCENT:0xffffb8b0);action.setContentDescription(label+" "+title);
  if(compact){action.setMinWidth(0);action.setMinimumWidth(0);action.setPadding(dp(8),0,dp(8),0);action.setTextSize(14);}
  action.setMaxWidth(dp(124));row.addView(action,new LinearLayout.LayoutParams(-2,-2));
  item.addView(row);
  if(hidden)return;
  LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER_VERTICAL);
  actions.setPadding(dp(6),0,dp(6),dp(2));
  folderAction(actions,"Rename","Rename "+title,()->editFolderName(id),1);
  folderAction(actions,"Change icon","Change icon for "+title,()->openPicker(id,true,null),1.35f);
  folderAction(actions,"+ Add apps","Add apps to "+title,()->openPicker(id,false,null),1);
  item.addView(actions);
 }
 private void folderSettings(LinearLayout content){
  content.addView(button(getString(R.string.add_app_folder),true,()->editFolderName(null)),new LinearLayout.LayoutParams(-1,-2));
  java.util.List<String> visible=folders.visible(),hidden=folders.hidden();
  if(!visible.isEmpty()){
   LinearLayout group=group(content);
   for(String id:visible)folderRow(group,id,false,visible.size()>1);
  }else content.addView(text("No folders on the tab. Add a folder or restore one below.",14,MUTED));
  if(!hidden.isEmpty()){
   content.addView(text("Removed from tab",16,Color.WHITE));
   LinearLayout group=group(content);
   for(String id:hidden)folderRow(group,id,true,false);
  }
  if(visible.size()>1)content.addView(text("Drag the dots to reorder folders here, or hold and drag a folder on the main card.",14,MUTED));
 }
 private void startTab(){
  if(!Settings.canDrawOverlays(this)){settings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,true);return;}
  try{startForegroundService(new Intent(this,EdgeTabService.class));notice("Side tab started");finish();}
  catch(RuntimeException e){notice("Could not start. Check app permissions and try again.");}
 }
 private void stopTab(){
  NotificationTracker.setEnabled(this,false);
  stopService(new Intent(this,EdgeTabService.class));
  showSetup();notice("Side tab stopped. Notification capture paused.");
 }
 private void home(LinearLayout content){
  boolean overlay=Settings.canDrawOverlays(this);
  boolean running=EdgeTabService.running.get()!=null&&NotificationTracker.enabled(this);
  TextView status=text(running?"Running on the right edge":overlay?"Ready to start":"Allow display over other apps to start",14,ACCENT);
  status.setPadding(0,0,0,dp(15));content.addView(status);
  LinearLayout actions=new LinearLayout(this);
  if(getResources().getConfiguration().fontScale>1.25f)actions.setOrientation(LinearLayout.VERTICAL);
  boolean stacked=actions.getOrientation()==LinearLayout.VERTICAL;
  Button toggle=button(getString(running?R.string.stop_side_tab:R.string.start_side_tab),!running,running?this::stopTab:this::startTab);
  Button preview=button(getString(R.string.open_shortcuts),running,
   ()->startActivity(new Intent(this,ShortcutMenuActivity.class).setAction(MenuActivity.PREVIEW)));
  actions.addView(toggle,new LinearLayout.LayoutParams(stacked?-1:0,stacked?-2:-1,stacked?0:1));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(stacked?-1:0,stacked?-2:-1,stacked?0:1);
  if(stacked)lp.topMargin=dp(10);else lp.leftMargin=dp(10);
  actions.addView(preview,lp);content.addView(actions,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout main=group(content);
  section(main,Page.FOLDERS,R.drawable.setup_folders,"Manage folders, apps and icons");
  section(main,Page.BACKGROUNDS,R.drawable.setup_appearance,"Icon size, labels, wallpaper and E Ink");
  section(main,Page.SUGGESTIONS,R.drawable.tab_search,"Exclude apps from suggestions");
  section(main,Page.BEHAVIOR,R.drawable.setup_behavior,"Floating cards, alerts and volume buttons");
  LinearLayout more=group(content);
  section(more,Page.PERMISSIONS,R.drawable.setup_permissions,"Overlay, notifications and recent apps");
  section(more,Page.BACKUP,R.drawable.setup_backup,"Save or load your setup");
  section(more,Page.HELP,R.drawable.setup_help,"Gestures, shortcuts and MacroDroid");
 }
 private void behavior(LinearLayout content){
  SharedPreferences prefs=getSharedPreferences("appearance",0);
  toggle(content,R.string.keep_app_visible,EdgeTabService.keepAppVisible(this),
   enabled->prefs.edit().putBoolean("keep-app-visible",enabled).apply());
  content.addView(text("Float Side Tab over the current app. Turn off to use the full-screen view.",14,MUTED));
  divider(content);
  toggle(content,R.string.alerts_first,prefs.getBoolean(EdgeTabService.ALERTS_FIRST,true),
   enabled->prefs.edit().putBoolean(EdgeTabService.ALERTS_FIRST,enabled).apply());
  content.addView(text("Turn off to open Favorites every time you tap the edge.",14,MUTED));
  divider(content);
  Switch hold=toggle(content,R.string.hold_search,LockScreenTabService.holdEnabled(this),enabled->{
   LockScreenTabService.setHoldEnabled(this,enabled);
   showSetup();
  });
  hold.setTag("hold-search");
  content.addView(text("Show Search while you hold Volume Down for 350 ms. Requires a running floating tab and Lock-screen shortcut tab in Accessibility. The key filter ignores other keys and stores nothing. Volume keys still reach Android and MacroDroid.",14,MUTED));
  if(hold.isChecked()&&LockScreenTabService.connected.get()==null)
   action(content,"Open Accessibility","Enable Lock-screen shortcut tab.",()->settings(Settings.ACTION_ACCESSIBILITY_SETTINGS,false));
  action(content,getString(R.string.align_rocker),"Position the button animation for this screen.",()->startActivity(new Intent(this,RockerCalibrationActivity.class)));
 }
 private static final int AREA_PERMISSION=406;
 private void locationSuggestions(boolean enable){
  if(!enable||SuggestionArea.granted(this)){
   SuggestionArea.enable(this,enable);
   showSetup();
   return;
  }
  showSetup();
  if(shouldShowRequestPermissionRationale(SuggestionArea.PERMISSION)){
   folderDialog=new AlertDialog.Builder(this).setTitle(R.string.suggest_nearby)
    .setMessage(R.string.suggest_location_help).setNegativeButton(android.R.string.cancel,null)
    .setPositiveButton(android.R.string.ok,(d,i)->askArea()).show();
   styleDialog(folderDialog);
  }else if(getSharedPreferences("suggestion-areas",0).getBoolean("asked",false)){
   notice("Allow approximate location in App info, then turn on location suggestions.");
   settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true);
  }else askArea();
 }
 private void askArea(){
  requestPermissions(new String[]{SuggestionArea.PERMISSION},AREA_PERMISSION);
 }
 @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){
  super.onRequestPermissionsResult(request,permissions,results);
  if(request!=AREA_PERMISSION)return;
  if(SuggestionArea.granted(this))SuggestionArea.enable(this,true);
  else{
   getSharedPreferences("suggestion-areas",0).edit().putBoolean("asked",true).apply();
   notice("App search still works without location.");
  }
  showSetup();
 }
 private void permissions(LinearLayout content){
  boolean alerts=getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(this,NotificationTracker.class));
  action(content,"Display over other apps",Settings.canDrawOverlays(this)?"Allowed":"Required for the floating edge tab.",()->settings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,true));
  action(content,"Notification access",alerts?(NotificationTracker.enabled(this)?"Enabled":"Paused until you restart Side Tab."):"Optional. Side Tab reads, saves and clears eligible alerts from the notification shade.",()->settings(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,false));
  action(content,"Recent apps access",RecentApps.permitted(this)?"Enabled":"Optional. Usage Access shows recently opened apps.",()->settings(Settings.ACTION_USAGE_ACCESS_SETTINGS,true));
  toggle(content,R.string.suggest_nearby,SuggestionArea.enabled(this),this::locationSuggestions);
  content.addView(text(getString(R.string.suggest_location_help),14,MUTED));
  action(content,"Lock-screen tab","Optional. Enable Side Tab in Accessibility. Your usual unlock is still required.",()->settings(Settings.ACTION_ACCESSIBILITY_SETTINGS,false));
  action(content,"Running indicator","Optional. Allow Side Tab to show its running notification.",()->requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},101));
  action(content,"App settings","If Android blocks notification or accessibility access, open App info and choose Allow restricted settings from the top-right menu.",()->settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true));
 }
 private void setIconOption(String key,boolean enabled){
  getSharedPreferences("appearance",0).edit().putBoolean(key,enabled).apply();
  EdgeTabService service=EdgeTabService.running.get();
  if(service!=null)service.refreshAppearance();
 }
 private void backgrounds(LinearLayout content){
  toggle(content,R.string.large_icons,TabletAppearance.largeIcons(this),value->setIconOption(TabletAppearance.LARGE_ICONS,value));
  toggle(content,R.string.hide_icon_labels,TabletAppearance.hideLabels(this),value->setIconOption(TabletAppearance.HIDE_LABELS,value));
  divider(content);
  toggle(content,R.string.e_ink_mode,TabletAppearance.eInk(this),enabled->{
   getSharedPreferences("appearance",0).edit().putBoolean(TabletAppearance.E_INK,enabled).apply();
   EdgeTabService service=EdgeTabService.running.get();
   if(service!=null)service.refreshAppearance();
   showSetup();
  });
  content.addView(text(getString(R.string.e_ink_help),14,MUTED));
  if(!TabletAppearance.eInk(this))addBackgroundSettings(content);
 }
 private void backup(LinearLayout content){
  content.addView(text("Back up your folders, icons, Favorites, appearance and tab position. The file includes app names. Keep it private.",15,MUTED));
  action(content,"Back up settings","",()->settingsFile(BACKUP));
  action(content,"Restore settings","Select a Side Tab backup. Missing apps appear when installed.",()->settingsFile(RESTORE));
  content.addView(text("Wallpaper images, alerts, recent history and permissions stay on this device.",14,MUTED));
 }
 private void help(LinearLayout content){
  String[][] topics={
   {"Edge tab","Drag the handle up or down. Tap it to open the card. Swipe right to close or go back. Stopping the tab also pauses notification capture."},
   {"Folders","Tap a single-app folder to launch its app. Hold and release to open it. Tap + to add apps. Hold the active tab to rename it or choose an icon."},
   {"Favorites and icons","Tap the pencil to manage up to twelve Favorites. Hold a shortcut to change its icon or remove it. Drag to reorder. Search by app or icon pack name."},
   {"Recent apps","Tap Recent Apps for the last seven days. Hold an app to reach Force stop in Android’s App info."},
   {"Alerts","Swipe left on the main card to see alerts. Swipe a row left to dismiss or right to snooze. Hold for more options. Tap Favorites to return."},
   {"MacroDroid","For a Volume Down hold, choose Launch Activity → Side Tab – Search. For the main card, choose Side Tab – Main card. This opens Favorites even when alerts are waiting. Other targets include MenuActivity for Socials, DevMenuActivity for Dev, SettingsMenuActivity for Settings and NotificationsMenuActivity for Notifications."}
  };
  for(String[] topic:topics){
   LinearLayout block=labels(topic[0],topic[1]);block.setPadding(0,dp(8),0,dp(12));content.addView(block);
  }
 }
 void showSetup(){
  int position=setupScroll==null?restoredY:setupScroll.getScrollY();
  restoredY=0;
  FrameLayout root=new FrameLayout(this);
  root.setBackgroundColor(0xff0e1318);
  root.setOnApplyWindowInsetsListener((v,insets)->{
   android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
  });
  LinearLayout body=column();
  root.addView(body,new FrameLayout.LayoutParams(Math.min(dp(600),getResources().getDisplayMetrics().widthPixels),-1,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
  header.setPadding(dp(page==Page.HOME?20:6),dp(10),dp(16),dp(4));
  if(page!=Page.HOME){
   ImageView back=icon(R.drawable.setup_back,Color.WHITE);
   back.setPadding(dp(11),dp(11),dp(11),dp(11));
   back.setContentDescription(getString(R.string.back_label));back.setFocusable(true);
   back.setOnClickListener(v->back());back.setBackgroundResource(android.R.drawable.list_selector_background);
   header.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
  }
  TextView title=text(page.title,page==Page.HOME?29:22,Color.WHITE);
  title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);title.setAccessibilityHeading(true);
  header.addView(title,new LinearLayout.LayoutParams(0,-2,1));body.addView(header);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);setupScroll=scroll;
  scroll.setAccessibilityPaneTitle(page.title);
  body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout content=column();content.setPadding(dp(20),dp(2),dp(20),dp(24));
  scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
  if(page==Page.SUGGESTIONS){
   body.removeView(scroll);
   setupScroll=null;
   SuggestionSettings.add(this,body);
  }
  switch(page){
   case HOME:home(content);break;
   case FOLDERS:folderSettings(content);break;
   case BEHAVIOR:behavior(content);break;
   case BACKGROUNDS:backgrounds(content);break;
   case PERMISSIONS:permissions(content);break;
   case BACKUP:backup(content);break;
   case HELP:help(content);break;
  }
  boolean ink=TabletAppearance.eInk(this);
  TabletAppearance.apply(this,root);setContentView(root);root.requestApplyInsets();
  TabletAppearance.paperSystemBars(getWindow(),ink);
  if(position>0)scroll.post(()->scroll.scrollTo(0,position));
 }
 @SuppressWarnings("deprecation")
 private void pickWallpaper(){
  try{
   startActivityForResult(new Intent(android.provider.MediaStore.ACTION_PICK_IMAGES).setType("image/*"),WALLPAPER);
  }catch(ActivityNotFoundException unavailable){
   try{
    startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),WALLPAPER);
   }catch(ActivityNotFoundException missing){notice("No photo picker is available.");}
  }
 }
 private void wallpaperChanged(String message){
  EdgeTabService service=EdgeTabService.running.get();
  if(service!=null)service.refreshAppearance();
  if(!isFinishing()&&!isDestroyed())showSetup();
  notice(message);
 }
 private void addBackgroundSettings(LinearLayout content){
  boolean saved=WallpaperSource.hasImage(this);
  if(saved){
   RadioGroup modes=new RadioGroup(this);
   RadioButton black=new RadioButton(this),photo=new RadioButton(this);
   black.setText(R.string.solid_dark_cards);
   photo.setText(R.string.saved_wallpaper);
   for(RadioButton choice:new RadioButton[]{black,photo}){
    choice.setId(View.generateViewId());choice.setTextColor(Color.WHITE);
    modes.addView(choice,new RadioGroup.LayoutParams(-1,dp(52)));
   }
   modes.check(WallpaperSource.usePhoto(this)?photo.getId():black.getId());
   modes.setOnCheckedChangeListener((group,id)->WallpaperSource.setPhoto(this,id==photo.getId()));
   content.addView(modes);
  }else{
   content.addView(text(getString(R.string.solid_dark_cards),15,Color.WHITE));
  }
  content.addView(text(getString(R.string.wallpaper_help),13,0xffb9c6cc));
  action(content,getString(R.string.choose_wallpaper),"",this::pickWallpaper);
  if(saved)action(content,getString(R.string.remove_wallpaper),"",()->
   WallpaperSource.remove(this,()->wallpaperChanged("Card wallpaper removed")));
  toggle(content,R.string.monochrome,TabletAppearance.monochrome(this),enabled->{
   getSharedPreferences("appearance",0).edit().putBoolean("monochrome",enabled).apply();
   showSetup();
  });
 }
}
