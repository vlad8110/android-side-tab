package dev.vlad.socialmenu;
import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;
/** Card content shared by the setup preview, automation activities and the floating overlay. */
class MenuPanel extends ContextThemeWrapper {
 interface Host {
  Window getWindow();
  default void navigate(Class<?> target){navigate(target,null);}
  void navigate(Class<?> target,String folderId);
  void closePanel();
  void displayPanel(LinearLayout card);
 }

 static final String FOLDER_ID="folder-id";
 String folderId,iconTarget;
 String iconSource="";
 final Host host;
 final Class<?> screen;
 boolean pickerOpen,iconPickerOpen,disposed;
 AlertDialog renameDialog;

 static MenuPanel create(Host host,Class<?> screen){
  if(screen==ShortcutMenuActivity.class)return new ShortcutPanel(host);
  if(screen==NotificationsMenuActivity.class)return new NotificationsPanel(host);
  if(screen==RecentMenuActivity.class)return new RecentPanel(host);
  if(screen==SearchMenuActivity.class)return new SearchPanel(host);
  return new MenuPanel(host,screen);
 }

 MenuPanel(Host host,Class<?> screen){
  super(host.getWindow().getContext(),host.getWindow().getContext().getTheme());
  this.host=host;
  this.screen=screen;
  measurePanel();
 }
 void restore(Bundle state){
  if(state==null)return;
  if(screen==CustomFolderActivity.class)folderId=state.getString(FOLDER_ID,folderId);
  pickerOpen=state.getBoolean("picker-open",false);
  iconTarget=state.getString("icon-target");
  iconSource=state.getString("icon-source","");
  iconPickerOpen=state.getBoolean("icon-picker-open",false);
 }
 void save(Bundle state){
  if(folderId!=null)state.putString(FOLDER_ID,folderId);
  state.putString("icon-target",iconTarget);
  if(iconPickerOpen)state.putString("icon-source",iconSource);
  state.putBoolean("picker-open",pickerOpen);
  state.putBoolean("icon-picker-open",iconPickerOpen);
 }
 void resume(){
  if(screen==CustomFolderActivity.class&&!new FolderStore(this).visible().contains(folderId)){mainPanel();return;}
  if(pickerOpen)showPicker(iconPickerOpen);else showMenu();
 }
 void dispose(){
  disposed=true;
  if(renameDialog!=null)renameDialog.dismiss();
 }
 void showEditor(AlertDialog dialog){
  renameDialog=dialog;
  if(host instanceof FloatingPanel){
   dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
  }
  try{dialog.show();if(TabletAppearance.eInk(this))TabletAppearance.apply(this,dialog.getWindow().getDecorView());}
  catch(WindowManager.BadTokenException|SecurityException denied){host.closePanel();}
 }
 void displayPanel(LinearLayout card){host.displayPanel(card);}
 void finish(){host.closePanel();}
 void openSearch(){
  // An overlay alone cannot use Android's while-in-use location grant. Enter via
  // the foreground Search action, which hands the card back to this same overlay.
  if(host instanceof FloatingPanel && SuggestionArea.enabled(this)){
   try{
    startActivity(new Intent(this,SearchMenuActivity.class).setAction(SearchMenuActivity.FROM_TAB)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_NO_ANIMATION));
    return;
   }catch(ActivityNotFoundException|SecurityException ignored){/* Search still works without location. */}
  }
  open(SearchMenuActivity.class);
 }
 void open(Class<?> target){host.navigate(target);}
 int dp(float value){return Math.round(getResources().getDisplayMetrics().density*value);}
 boolean launchable(String pkg){return CardApps.launchable(this,pkg);}
 void launched(AppCatalog.Entry app){}
 void launch(AppCatalog.Entry app){try{String macro=ScriptShortcuts.macro(app.pkg);Intent target=macro==null?ActivityTargets.intent(this,app):new Intent("com.arlosoft.macrodroid.ShortcutDispatch").setClassName("com.arlosoft.macrodroid","com.arlosoft.macrodroid.ShortcutDispatchActivity").putExtra("com.arlosoft.macrodroid.MACRO_NAME",macro);if(target==null){Toast.makeText(this,app.activity==null?"App unavailable":"Activity unavailable. Hold the shortcut to change it.",Toast.LENGTH_LONG).show();return;}target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(target);launched(app);NotificationTracker.appOpened(app.pkg);finish();}catch(Exception e){Toast.makeText(this,"This app is no longer available",Toast.LENGTH_SHORT).show();showMenu();}}
 String cardTitle(){return CardNames.title(this,choicesKey());}
 void renameCard(String key){
  if(renameDialog!=null)renameDialog.dismiss();
  EditText input=new EditText(this);input.setSingleLine(true);input.setText(CardNames.title(this,key));input.setSelectAllOnFocus(true);input.setTextColor(0xfff2f2f2);input.setHintTextColor(0xff9ea8ae);input.setHint("Card name");input.setContentDescription("Card name");input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(32)});
  LinearLayout content=new LinearLayout(this);content.setPadding(dp(20),dp(8),dp(20),dp(8));content.addView(input,new LinearLayout.LayoutParams(-1,dp(44)));
  renameDialog=new AlertDialog.Builder(this).setTitle("Rename card").setView(content).setNegativeButton("Cancel",null).setNeutralButton("Reset",(d,w)->{getSharedPreferences("card-names",0).edit().remove(key).apply();showMenu();}).setPositiveButton("Save",null).create();
  renameDialog.setOnShowListener(d->{renameDialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xff171b1c));renameDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);renameDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String name=input.getText().toString().trim();if(name.isEmpty()){input.setError("Enter a card name");return;}getSharedPreferences("card-names",0).edit().putString(key,name).apply();renameDialog.dismiss();showMenu();});input.requestFocus();});showEditor(renameDialog);
 }
 boolean editable(){return true;}
 String emptyMessage(){return "Tap + to add apps";}
 String choicesKey(){if(screen==CustomFolderActivity.class)return folderId;if(screen==SettingsMenuActivity.class)return "settings";return screen==DevMenuActivity.class?"development":"social";}
 List<AppCatalog.Entry> choices(){return CardApps.load(this,choicesKey());}
 void saveChoices(List<AppCatalog.Entry> apps){org.json.JSONArray items=new org.json.JSONArray();try{for(AppCatalog.Entry app:apps){org.json.JSONObject item=new org.json.JSONObject();item.put("label",app.label);item.put("package",app.pkg);if(app.activity!=null)item.put("activity",app.activity);items.put(item);}getSharedPreferences("card-apps",0).edit().putString(choicesKey(),items.toString()).apply();NotificationTracker.changed();}catch(org.json.JSONException e){Toast.makeText(this,"Could not save app choices",Toast.LENGTH_SHORT).show();}}
 String pickerTitle(){return "Add apps";}
 void changeIcon(String pkg){iconTarget=pkg;showPicker(true);}
 void changeTarget(AppCatalog.Entry app){
  ActivityTargets.choose(this,app,true,picked->{
   List<AppCatalog.Entry> apps=choices();
   for(int i=0;i<apps.size();i++)if(apps.get(i).pkg.equals(app.pkg)){
    apps.set(i,picked);saveChoices(apps);showMenu();return;
   }
  });
 }
 void appOptions(AppCatalog.Entry app){
  showEditor(new AlertDialog.Builder(this).setTitle(app.label).setItems(ScriptShortcuts.macro(app.pkg)==null?new String[]{"Change icon","Remove app","Change launch target"}:new String[]{"Change icon","Remove app"},(d,i)->{
   if(i==0)changeIcon(app.pkg);else if(i==1)removeGroupApp(app);else changeTarget(app);
  }).setNegativeButton("Cancel",null).create());
 }
 void openSettings(Intent intent){
  try{startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));finish();}
  catch(ActivityNotFoundException|SecurityException failure){Toast.makeText(this,"Settings unavailable",Toast.LENGTH_SHORT).show();}
 }
 void recentOptions(AppCatalog.Entry app){
  showEditor(new AlertDialog.Builder(this).setTitle("Close "+app.label+"?")
   .setMessage("In App info, choose Force stop to close this app. Unsaved work may be lost.")
   .setPositiveButton("Open App info",(d,i)->openSettings(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.fromParts("package",app.pkg,null))))
   .setNegativeButton("Cancel",null).create());
 }
 void showAppPicker(){showPicker(false);}
 void showPicker(boolean icons){showPicker(icons,null);}
 // The settings editor stages selections until Add. Floating cards still add on tap.
 void showPicker(boolean icons,Set<String> pending){
  if(!pickerOpen||!icons)iconSource="";
  iconPickerOpen=icons;
  String iconId=icons?(iconTarget==null?FolderIcons.selected(this,choicesKey()):FolderIcons.appIcon(this,iconTarget)):null;
  List<AppCatalog.Entry> members=icons?AppCatalog.available(choices(),this::launchable):Collections.emptyList();
  String first=iconTarget!=null?iconTarget:members.isEmpty()?null:members.get(0).pkg;

  Set<String> selected=new HashSet<>();if(!icons)for(AppCatalog.Entry app:choices())selected.add(app.pkg);
  Map<String,AppCatalog.Entry> byPackage=new HashMap<>();Intent launcher=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
  for(android.content.pm.ResolveInfo info:getPackageManager().queryIntentActivities(launcher,0)){String pkg=info.activityInfo.packageName;if(!selected.contains(pkg)&&launchable(pkg))byPackage.put(pkg,new AppCatalog.Entry(info.loadLabel(getPackageManager()).toString(),pkg));}
  if(!icons&&screen==DevMenuActivity.class)for(AppCatalog.Entry shortcut:ScriptShortcuts.ITEMS)if(!selected.contains(shortcut.pkg)&&launchable(shortcut.pkg))byPackage.put(shortcut.pkg,shortcut);
  List<AppCatalog.Entry> installed=new ArrayList<>(byPackage.values());installed.sort((a,b)->a.label.compareToIgnoreCase(b.label));
  List<AppCatalog.Entry> options=icons?FolderIcons.options(installed,iconId):installed;
  if(icons&&iconTarget!=null)options.set(0,new AppCatalog.Entry("Automatic (original icon)",FolderIcons.AUTO));
  LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(12),0,dp(12),0);EditText search=new EditText(this);search.setTag("picker-search");search.setSingleLine(true);search.setHint(icons?"Search icons and apps":"Search apps");search.setTextColor(0xfff2f2f2);search.setHintTextColor(0xff9ea8ae);LinearLayout results=new LinearLayout(this);
  results.setOrientation(LinearLayout.VERTICAL);
  results.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));
  ListView list=new ListView(this);list.setDividerHeight(0);list.setTag("app-choices");
  if(icons)list.setContentDescription(getString(R.string.folder_icons));
  IconPackSelector packs=icons?new IconPackSelector(this,content,results,search,list):null;
  List<AppCatalog.Entry> filtered=new ArrayList<>(options);
  BaseAdapter adapter=new BaseAdapter(){
   public int getCount(){return filtered.size();}
   public Object getItem(int position){return filtered.get(position);}
   public long getItemId(int position){return position;}
   public View getView(int position,View recycled,ViewGroup parent){
    AppCatalog.Entry app=filtered.get(position);
    LinearLayout row=new LinearLayout(MenuPanel.this);
    row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(4),dp(8),dp(4));
    ImageView icon=new ImageView(MenuPanel.this);
    if(icons){
     icon.setBackground(iconPlate(false));
     FolderIcons.render(MenuPanel.this,icon,app.pkg,first,dp(36));
    }else icon.setImageBitmap(ThemedIcons.render(MenuPanel.this,app.pkg,dp(36)));
    row.addView(icon,new LinearLayout.LayoutParams(dp(36),dp(36)));
    TextView label=appLabel(icons?packs.label(app):app.label);
    label.setTextSize(15);label.setPadding(dp(12),0,0,0);label.setGravity(Gravity.CENTER_VERTICAL);
    row.addView(label,new LinearLayout.LayoutParams(0,dp(48),1));
    if(pending!=null||app.pkg.equals(iconId)){
     TextView mark=appLabel("✓");mark.setTextSize(20);mark.setTag("selected-mark");
     row.addView(mark,new LinearLayout.LayoutParams(dp(24),dp(48)));
     if(icons)row.setStateDescription(getString(R.string.icon_selected));
    }
    if(pending!=null){
     markSelection(row,app,pendingTarget(pending,app.pkg)!=null);
     // ListView delays item clicks and cancels a pending click on the next touch.
     // Give each selectable row its own click, keeping keyboard selection on the list.
     row.setOnClickListener(v->list.performItemClick(v,position,position));
     row.setFocusable(false);
    }else row.setContentDescription((icons?"Use ":"Add ")+app.label);
    return row;
   }
  };
  list.setAdapter(adapter);pickerOpen=true;LinearLayout card=cardShell();
  TextView add=pending==null?null:control("",()->{
   List<AppCatalog.Entry> apps=choices();
   Set<String> existing=new HashSet<>();
   for(AppCatalog.Entry app:apps)existing.add(app.pkg);
   for(String target:pending){
    String pkg=AppCatalog.Entry.packageOf(target);
    if(byPackage.containsKey(pkg)&&existing.add(pkg))apps.add(AppCatalog.Entry.fromTarget(byPackage.get(pkg).label,target));
   }
   saveChoices(apps);showMenu();
  });
  if(add==null)addBack(card,icons?(iconTarget==null?getString(R.string.choose_folder_icon):"Change icon"):pickerTitle());
  else{
   pending.removeIf(target->!byPackage.containsKey(AppCatalog.Entry.packageOf(target)));
   LinearLayout header=cardHeader();
   TextView title=appLabel(cardTitle());title.setTextSize(16);
   header.addView(title,new LinearLayout.LayoutParams(0,dp(HEADER_HEIGHT),1));
   add.setTextColor(0xff99ddd1);add.setPadding(dp(12),0,dp(12),0);
   updateAddButton(add,pending.size());
   header.addView(add,new LinearLayout.LayoutParams(-2,dp(HEADER_HEIGHT)));
   card.addView(header);
  }
  if(pending!=null){
   TextView empty=appLabel(installed.isEmpty()?"All available apps are in this folder":"No matching apps");
   empty.setSingleLine(false);empty.setTextSize(15);results.addView(empty,new LinearLayout.LayoutParams(-1,0,1));
   list.setEmptyView(empty);
  }
  results.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  content.addView(results,new LinearLayout.LayoutParams(-1,0,1));
  card.addView(content,new LinearLayout.LayoutParams(-1,0,1));displayPanel(card);
  list.setOnItemClickListener((parent,view,position,id)->{
   AppCatalog.Entry app=filtered.get(position);
   if(pending!=null){
    String previous=pendingTarget(pending,app.pkg);
    Runnable update=()->{updateAddButton(add,pending.size());adapter.notifyDataSetChanged();};
    if(previous!=null){pending.remove(previous);update.run();}
    else ActivityTargets.choose(this,app,picked->{pending.add(picked.target());update.run();});
    return;
   }
   if(icons&&iconTarget!=null)FolderIcons.selectApp(this,iconTarget,app.pkg);
   else if(icons)FolderIcons.select(this,choicesKey(),app.pkg);
   else{
    ActivityTargets.choose(this,app,picked->{
     List<AppCatalog.Entry> apps=choices();apps.add(picked);saveChoices(apps);showMenu();
    });
    return;
   }
   showMenu();
  });
  Runnable filter=()->{
   String query=search.getText().toString().trim().toLowerCase(Locale.ROOT);
   filtered.clear();
   for(AppCatalog.Entry entry:options){
    if(icons&&!packs.includes(entry.pkg))continue;
    if(query.isEmpty()||entry.label.toLowerCase(Locale.ROOT).contains(query))filtered.add(entry);
   }
   adapter.notifyDataSetChanged();
  };
  if(icons)packs.bind(filter);
  search.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence s,int start,int count,int after){}
   public void onTextChanged(CharSequence s,int start,int before,int count){filter.run();}
   public void afterTextChanged(android.text.Editable e){}
  });
  if(icons)IconPacks.load(this,installed,catalog->{
   if(disposed||card.getParent()==null||!pickerOpen||!iconPickerOpen)return;
   options.addAll(catalog.entries);
   packs.loaded(catalog);
  });
  host.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
 }
 private String pendingTarget(Set<String> pending,String pkg){
  for(String target:pending)if(AppCatalog.Entry.packageOf(target).equals(pkg))return target;
  return null;
 }
 private void markSelection(View row,AppCatalog.Entry app,boolean selected){
  row.findViewWithTag("selected-mark").setVisibility(selected?View.VISIBLE:View.INVISIBLE);
  row.setStateDescription(selected?getString(R.string.icon_selected):null);
  row.setContentDescription((selected?"Deselect ":"Add ")+app.label);
 }
 private void updateAddButton(TextView add,int count){
  String label=getString(R.string.add_selected_count,count);
  add.setText(label);add.setContentDescription(label);
  add.setEnabled(count>0);add.setAlpha(count==0?.55f:1);
 }
 private int cardWidth,cardHeight;
 int safeHeight;
 // Read the window bounds once on entry, not for every app icon during layout.
 private void measurePanel(){
  WindowMetrics metrics=getSystemService(WindowManager.class).getCurrentWindowMetrics();
  android.graphics.Insets safe=metrics.getWindowInsets().getInsetsIgnoringVisibility(PanelBackdrop.SAFE_AREA);
  safeHeight=metrics.getBounds().height()-safe.top-safe.bottom;
  cardWidth=Math.min(dp(360),metrics.getBounds().width()-safe.left-safe.right-dp(56));
  cardHeight=Math.min(dp(456),metrics.getBounds().height()-Math.max(dp(100),safe.top+safe.bottom+dp(16)));
 }
 boolean hasReturnHandle(){return screen!=ShortcutMenuActivity.class;}
 private boolean entered;
 void animateEntry(LinearLayout card){
  if(entered)return;
  entered=true;
  if(!android.animation.ValueAnimator.areAnimatorsEnabled())return;
  card.setTranslationX(dp(18));
  card.animate().translationX(0f).setDuration(180)
      .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
 }
 View returnHandle(){
  TextView handle=control(getString(R.string.return_to_main),this::mainPanel);
  handle.setText("‹");
  handle.setTextSize(26);
  handle.setBackground(iconPlate(true));
  handle.setTooltipText(getString(R.string.return_to_main));
  if(TabletAppearance.eInk(this))TabletAppearance.apply(this,handle);
  return handle;
 }
 boolean hideLabels(){return TabletAppearance.hideLabels(this);}
 int appIconSize(int normal,int large){
  int max=(panelWidth()-dp(36))/4-dp(4);
  return Math.min(max,dp(TabletAppearance.largeIcons(this)?large:normal));
 }
 int panelWidth(){return cardWidth;}
 int panelHeight(){return cardHeight;}
 LinearLayout cardShell(){LinearLayout card=new SwipeCard(this);card.setAccessibilityPaneTitle(cardTitle());card.setPadding(dp(18),dp(14),dp(18),dp(14));return card;}
 android.graphics.drawable.Drawable iconPlate(boolean outline){GradientDrawable plate=new GradientDrawable();plate.setColor(outline?0x66181818:0xff202020);plate.setCornerRadius(dp(12));if(outline)plate.setStroke(dp(1),0x77525252);return plate;}
 List<String> groupOrder(){
  List<String> order=new FolderStore(this).visible();
  if(editable()&&screen!=ShortcutMenuActivity.class&&!order.contains(choicesKey()))order.add(choicesKey());
  return order;
 }
 void moveGroup(String source,String target){if(new FolderStore(this).move(source,target))showMenu();}
 void editFolder(){showEditor(new AlertDialog.Builder(this).setTitle(cardTitle()).setItems(new String[]{"Rename folder",getString(R.string.choose_folder_icon),"Add app"},(d,which)->{if(which==0)renameCard(choicesKey());else showPicker(which==1);}).setNegativeButton("Cancel",null).create());}
 void addNavigation(LinearLayout card){card.addView(CardTabs.build(this),new LinearLayout.LayoutParams(-1,dp(48)));View line=new View(this);line.setTag("navigation-divider");line.setBackgroundColor(0x40888888);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,Math.max(1,dp(.5f)));lp.topMargin=lp.bottomMargin=dp(6);card.addView(line,lp);}
 TextView appLabel(String text){TextView label=new TextView(this);label.setTag("app-label");label.setText(text);label.setTextColor(0xfff2f2f2);label.setTextSize(12);label.setSingleLine(true);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setGravity(Gravity.CENTER);return label;}
 int appLabelHeight(int textSize,int padding){return appLabelHeight(textSize,padding,2);}
 int appLabelHeight(int textSize,int padding,int lines){TextView label=appLabel("");label.setTextSize(textSize);android.graphics.Paint.FontMetricsInt metrics=label.getPaint().getFontMetricsInt();return lines*label.getLineHeight()+Math.max(0,metrics.bottom-metrics.top-label.getLineHeight())+dp(padding);}
 TextView control(String text,Runnable action){TextView v=appLabel(text);v.setTextSize(14);v.setMinHeight(dp(44));v.setContentDescription(text);v.setOnClickListener(w->action.run());return v;}
 static final int HEADER_HEIGHT=48;
 LinearLayout cardHeader(){
  LinearLayout header=new LinearLayout(this);
  header.setGravity(Gravity.CENTER_VERTICAL);
  TextView back=control(getString(R.string.back_label),this::handleBack);
  back.setText("‹");back.setTextSize(28);
  header.addView(back,new LinearLayout.LayoutParams(dp(HEADER_HEIGHT),dp(HEADER_HEIGHT)));
  return header;
 }
 void addBack(LinearLayout card,String title){
  LinearLayout header=cardHeader();
  TextView name=appLabel(title);name.setTextSize(16);
  header.addView(name,new LinearLayout.LayoutParams(0,dp(HEADER_HEIGHT),1));
  card.addView(header);
 }
 boolean canSwipeToNotifications(){return !pickerOpen && (screen==ShortcutMenuActivity.class || screen==RecentMenuActivity.class);}
 void swipeRight(){handleBack();}
 void mainPanel(){open(ShortcutMenuActivity.class);}
 void handleBack(){if(pickerOpen){pickerOpen=false;showMenu();}else if(screen==ShortcutMenuActivity.class)finish();else mainPanel();}

 final List<Runnable> badgeUpdates=new ArrayList<>();
 void updateBadges(){for(Runnable update:badgeUpdates)update.run();}
 View badgeIcon(ImageView icon,int size,java.util.function.IntSupplier counter){
  FrameLayout frame=new FrameLayout(this);frame.addView(icon,new FrameLayout.LayoutParams(size,size));TextView badge=new TextView(this);badge.setTextColor(0xffffffff);boolean compact=size<=dp(24);badge.setTextSize(compact?7:9);badge.setGravity(Gravity.CENTER);badge.setMinWidth(dp(compact?12:18));badge.setPadding(dp(compact?1:3),0,dp(compact?1:3),0);GradientDrawable background=new GradientDrawable();background.setColor(TabletAppearance.monochrome(this)?0xff000000:0xffc9424b);if(TabletAppearance.monochrome(this))background.setStroke(dp(1),0xffffffff);background.setCornerRadius(dp(10));badge.setBackground(background);frame.addView(badge,new FrameLayout.LayoutParams(-2,dp(compact?12:18),Gravity.TOP|Gravity.END));Runnable update=()->{int count=counter.getAsInt();badge.setText(count>99?"99+":String.valueOf(count));badge.setContentDescription(count+" notifications");badge.setVisibility(count>0?View.VISIBLE:View.GONE);};badgeUpdates.add(update);update.run();return frame;
 }
 void accessibleActions(View item,Runnable earlier,Runnable later,Runnable edit,int editLabel){
  item.setAccessibilityDelegate(new View.AccessibilityDelegate(){
   public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(host,info);if(earlier!=null)info.addAction(new android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(R.id.move_earlier_action,getString(R.string.move_earlier)));if(later!=null)info.addAction(new android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(R.id.move_later_action,getString(R.string.move_later)));if(edit!=null)info.addAction(new android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(R.id.edit_item_action,getString(editLabel)));}
   public boolean performAccessibilityAction(View host,int action,Bundle arguments){Runnable run=action==R.id.move_earlier_action?earlier:action==R.id.move_later_action?later:action==R.id.edit_item_action?edit:null;if(run==null)return super.performAccessibilityAction(host,action,arguments);run.run();return true;}
  });
 }
 void moveGroupApp(String pkg,int offset){List<AppCatalog.Entry> apps=choices();for(int i=0;i<apps.size();i++)if(apps.get(i).pkg.equals(pkg)){int target=i+offset;if(target>=0&&target<apps.size()&&AppCatalog.move(apps,pkg,apps.get(target).pkg)){saveChoices(apps);showMenu();}return;}}
 void removeGroupApp(AppCatalog.Entry app){renameDialog=new AlertDialog.Builder(this).setTitle("Remove "+app.label+"?").setMessage("Remove from this card. The app stays installed.").setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->{List<AppCatalog.Entry> current=choices();current.removeIf(entry->entry.pkg.equals(app.pkg));saveChoices(current);showMenu();}).create();showEditor(renameDialog);}
 void showMenu(){
  iconTarget=null;pickerOpen=false;iconPickerOpen=false;badgeUpdates.clear();
  List<AppCatalog.Entry> apps=AppCatalog.available(choices(),this::launchable);
  LinearLayout card=cardShell();
  if(screen==RecentMenuActivity.class)addBack(card,cardTitle());else addNavigation(card);
  if(editable())card.setOnLongClickListener(v->{editFolder();return true;});
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);
  LinearLayout viewport=new LinearLayout(this);viewport.setTag("grid-viewport");viewport.setGravity(Gravity.CENTER);viewport.setPadding(0,dp(12),0,dp(12));
  GridLayout grid=new GridLayout(this);grid.setTag("group-grid");int columns=4;grid.setColumnCount(columns);
  scroll.setOnDragListener((v,event)->{if(!(event.getLocalState() instanceof String))return false;if(event.getAction()==DragEvent.ACTION_DRAG_LOCATION){if(event.getY()<dp(36))scroll.smoothScrollBy(0,-dp(20));else if(event.getY()>scroll.getHeight()-dp(36))scroll.smoothScrollBy(0,dp(20));}return true;});
  int width=panelWidth();int cellWidth=(width-dp(36))/columns;int iconSize=appIconSize(44,56);
  int cellHeight=hideLabels()?Math.max(dp(60),iconSize+dp(12)):Math.max(dp(84),iconSize+appLabelHeight(12,0)+dp(8));
  for(AppCatalog.Entry app:apps){
   LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);cell.setPadding(dp(2),dp(4),dp(2),dp(2));String title=ActivityTargets.title(this,app);cell.setContentDescription(title);cell.setClickable(true);cell.setFocusable(true);cell.setOnClickListener(v->launch(app));
   cell.setOnLongClickListener(v->{
    if(!editable())recentOptions(app);
    else if(!v.isInTouchMode()||!v.isPressed()||!v.startDragAndDrop(ClipData.newPlainText("card-app",app.pkg),new View.DragShadowBuilder(v),app.pkg,0))appOptions(app);
    return true;
   });
   if(editable())cell.setOnDragListener((v,event)->{if(!(event.getLocalState() instanceof String))return false;switch(event.getAction()){
    case DragEvent.ACTION_DRAG_STARTED:return true;
    case DragEvent.ACTION_DRAG_ENTERED:v.setAlpha(.55f);return true;
    case DragEvent.ACTION_DRAG_EXITED:case DragEvent.ACTION_DRAG_ENDED:v.setAlpha(1f);return true;
    case DragEvent.ACTION_DROP:if(app.pkg.equals(event.getLocalState())){v.setAlpha(1);appOptions(app);return true;}List<AppCatalog.Entry> selected=choices();if(AppCatalog.move(selected,(String)event.getLocalState(),app.pkg)){saveChoices(selected);showMenu();}v.setAlpha(1f);return true;
    default:return true;
   }});
   if(editable()){int position=apps.indexOf(app);accessibleActions(cell,position>0?()->moveGroupApp(app.pkg,-1):null,position<apps.size()-1?()->moveGroupApp(app.pkg,1):null,()->removeGroupApp(app),R.string.remove_from_group);}
   android.util.TypedValue ripple=new android.util.TypedValue();getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless,ripple,true);if(ripple.resourceId!=0)cell.setForeground(getDrawable(ripple.resourceId));
   ImageView icon=new ImageView(this);FolderIcons.renderApp(this,icon,app.pkg,iconSize);icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);cell.addView(badgeIcon(icon,iconSize,()->NotificationTracker.count(app.pkg)),new LinearLayout.LayoutParams(iconSize,iconSize));
   TextView label=new TextView(this);label.setText(title);label.setTextColor(0xfff2f2f2);label.setTextSize(12);label.setMaxLines(2);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setTag("app-label");label.setGravity(Gravity.CENTER);label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,appLabelHeight(12,0));lp.topMargin=dp(2);if(!hideLabels())cell.addView(label,lp);
   GridLayout.LayoutParams gp=new GridLayout.LayoutParams();gp.width=cellWidth;gp.height=cellHeight;grid.addView(cell,gp);
  }
  if(editable()){
   LinearLayout add=new LinearLayout(this);
   add.setOrientation(LinearLayout.VERTICAL);
   add.setGravity(Gravity.CENTER);
   TextView plus=appLabel("+");
   plus.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,28);
   plus.setBackground(iconPlate(true));
   add.addView(plus,new LinearLayout.LayoutParams(iconSize,iconSize));
   if(!hideLabels())add.addView(appLabel("Add app"));
   add.setContentDescription("Add apps");
   add.setOnClickListener(v->showAppPicker());
   GridLayout.LayoutParams layout=new GridLayout.LayoutParams();
   layout.width=cellWidth;
   layout.height=cellHeight;
   grid.addView(add,layout);
  }
  viewport.addView(grid,new LinearLayout.LayoutParams(-2,-2));scroll.addView(viewport,new ScrollView.LayoutParams(-1,-1));card.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));if(apps.isEmpty()&&!editable())card.addView(appLabel(emptyMessage()),new LinearLayout.LayoutParams(-1,dp(44)));displayPanel(card);

  getSharedPreferences("menu-state",0).edit().putInt("visibleApps",apps.size()).putInt("gravity",Gravity.END|Gravity.CENTER_VERTICAL).putInt("width",width).putInt("rightMargin",dp(8)).apply();
 }
}
