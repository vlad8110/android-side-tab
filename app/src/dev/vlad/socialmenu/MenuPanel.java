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
 String folderId;
 final Host host;
 final Class<?> screen;
 boolean pickerOpen,iconPickerOpen,disposed;
 AlertDialog renameDialog;

 static MenuPanel create(Host host,Class<?> screen){
  if(screen==ShortcutMenuActivity.class)return new ShortcutPanel(host);
  if(screen==NotificationsMenuActivity.class)return new NotificationsPanel(host);
  if(screen==RecentMenuActivity.class)return new RecentPanel(host);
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
  iconPickerOpen=state.getBoolean("icon-picker-open",false);
 }
 void save(Bundle state){
  if(folderId!=null)state.putString(FOLDER_ID,folderId);
  state.putBoolean("picker-open",pickerOpen);
  state.putBoolean("icon-picker-open",iconPickerOpen);
 }
 void resume(){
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
 void open(Class<?> target){host.navigate(target);}
 int dp(float value){return Math.round(getResources().getDisplayMetrics().density*value);}
 boolean launchable(String pkg){if(ScriptShortcuts.macro(pkg)!=null)return launchable("com.arlosoft.macrodroid");try{return getPackageManager().getApplicationInfo(pkg,0).enabled&&getPackageManager().getLaunchIntentForPackage(pkg)!=null;}catch(Exception e){return false;}}
 void launch(AppCatalog.Entry app){try{String macro=ScriptShortcuts.macro(app.pkg);Intent target=macro==null?getPackageManager().getLaunchIntentForPackage(app.pkg):new Intent("com.arlosoft.macrodroid.ShortcutDispatch").setClassName("com.arlosoft.macrodroid","com.arlosoft.macrodroid.ShortcutDispatchActivity").putExtra("com.arlosoft.macrodroid.MACRO_NAME",macro);if(target==null){showMenu();return;}target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(target);NotificationTracker.appOpened(app.pkg);finish();}catch(Exception e){Toast.makeText(this,"This app is no longer available",Toast.LENGTH_SHORT).show();showMenu();}}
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
 void saveChoices(List<AppCatalog.Entry> apps){org.json.JSONArray items=new org.json.JSONArray();try{for(AppCatalog.Entry app:apps){org.json.JSONObject item=new org.json.JSONObject();item.put("label",app.label);item.put("package",app.pkg);items.put(item);}getSharedPreferences("card-apps",0).edit().putString(choicesKey(),items.toString()).apply();NotificationTracker.changed();}catch(org.json.JSONException e){Toast.makeText(this,"Could not save app choices",Toast.LENGTH_SHORT).show();}}
 String pickerTitle(){return "Add apps";}
 void showAppPicker(){showPicker(false);}
 void showPicker(boolean icons){
  iconPickerOpen=icons;
  String iconId=icons?FolderIcons.selected(this,choicesKey()):null;
  List<AppCatalog.Entry> members=icons?AppCatalog.available(choices(),this::launchable):Collections.emptyList();
  String first=members.isEmpty()?null:members.get(0).pkg;

  Set<String> selected=new HashSet<>();if(!icons)for(AppCatalog.Entry app:choices())selected.add(app.pkg);
  Map<String,AppCatalog.Entry> byPackage=new HashMap<>();Intent launcher=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
  for(android.content.pm.ResolveInfo info:getPackageManager().queryIntentActivities(launcher,0)){String pkg=info.activityInfo.packageName;if(!selected.contains(pkg)&&launchable(pkg))byPackage.put(pkg,new AppCatalog.Entry(info.loadLabel(getPackageManager()).toString(),pkg));}
  if(!icons&&screen==DevMenuActivity.class)for(AppCatalog.Entry shortcut:ScriptShortcuts.ITEMS)if(!selected.contains(shortcut.pkg)&&launchable(shortcut.pkg))byPackage.put(shortcut.pkg,shortcut);
  List<AppCatalog.Entry> installed=new ArrayList<>(byPackage.values());installed.sort((a,b)->a.label.compareToIgnoreCase(b.label));
  List<AppCatalog.Entry> options=icons?FolderIcons.options(installed,iconId):installed;
  LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(12),0,dp(12),0);EditText search=new EditText(this);search.setSingleLine(true);search.setHint(icons?"Search icons and apps":"Search apps");search.setTextColor(0xfff2f2f2);search.setHintTextColor(0xff9ea8ae);content.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));
  ListView list=new ListView(this);list.setDividerHeight(0);
  if(icons)list.setContentDescription(getString(R.string.folder_icons));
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
    TextView label=appLabel(app.label);
    label.setTextSize(15);label.setPadding(dp(12),0,0,0);label.setGravity(Gravity.CENTER_VERTICAL);
    row.addView(label,new LinearLayout.LayoutParams(0,dp(48),1));
    if(app.pkg.equals(iconId)){
     TextView mark=appLabel("✓");mark.setTextSize(20);
     row.addView(mark,new LinearLayout.LayoutParams(dp(24),dp(48)));
     row.setStateDescription(getString(R.string.icon_selected));
    }
    row.setContentDescription((icons?"Use ":"Add ")+app.label);
    return row;
   }
  };
  list.setAdapter(adapter);pickerOpen=true;LinearLayout card=cardShell();
  addBack(card,icons?getString(R.string.choose_folder_icon):pickerTitle());
  content.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  card.addView(content,new LinearLayout.LayoutParams(-1,0,1));displayPanel(card);
  list.setOnItemClickListener((parent,view,position,id)->{
   AppCatalog.Entry app=filtered.get(position);
   if(icons)FolderIcons.select(this,choicesKey(),app.pkg);
   else{List<AppCatalog.Entry> apps=choices();apps.add(app);saveChoices(apps);}
   showMenu();
  });
  search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){filtered.clear();String query=s.toString().trim().toLowerCase(Locale.ROOT);for(AppCatalog.Entry app:options)if(app.label.toLowerCase(Locale.ROOT).contains(query))filtered.add(app);adapter.notifyDataSetChanged();}public void afterTextChanged(android.text.Editable e){}});
  host.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
 }
 private int cardWidth,cardHeight;
 // Read the window bounds once on entry, not for every app icon during layout.
 private void measurePanel(){
  WindowMetrics metrics=getSystemService(WindowManager.class).getCurrentWindowMetrics();
  android.graphics.Insets safe=metrics.getWindowInsets().getInsetsIgnoringVisibility(PanelBackdrop.SAFE_AREA);
  cardWidth=Math.min(dp(360),metrics.getBounds().width()-safe.left-safe.right-dp(56));
  cardHeight=Math.min(dp(400),metrics.getBounds().height()-Math.max(dp(100),safe.top+safe.bottom+dp(16)));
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
 int panelWidth(){return cardWidth;}
 int panelHeight(){return cardHeight;}
 LinearLayout cardShell(){LinearLayout card=new SwipeCard(this);card.setPadding(dp(18),dp(14),dp(18),dp(14));return card;}
 android.graphics.drawable.Drawable iconPlate(boolean outline){GradientDrawable plate=new GradientDrawable();plate.setColor(outline?0x66181818:0xff202020);plate.setCornerRadius(dp(12));if(outline)plate.setStroke(dp(1),0x77525252);return plate;}
 void divider(LinearLayout card){View line=new View(this);line.setBackgroundColor(TabletAppearance.eInk(this)?android.graphics.Color.WHITE:0x55525252);LinearLayout.LayoutParams layout=new LinearLayout.LayoutParams(-1,dp(1));layout.topMargin=dp(6);layout.bottomMargin=dp(6);card.addView(line,layout);}
 TextView appLabel(String text){TextView label=new TextView(this);label.setTag("app-label");label.setText(text);label.setTextColor(0xfff2f2f2);label.setTextSize(12);label.setSingleLine(true);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setGravity(Gravity.CENTER);return label;}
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
  FrameLayout frame=new FrameLayout(this);frame.setBackground(iconPlate(false));frame.addView(icon,new FrameLayout.LayoutParams(size,size));TextView badge=new TextView(this);badge.setTextColor(0xffffffff);badge.setTextSize(9);badge.setGravity(Gravity.CENTER);badge.setMinWidth(dp(18));badge.setPadding(dp(3),0,dp(3),0);GradientDrawable background=new GradientDrawable();background.setColor(TabletAppearance.monochrome(this)?0xff000000:0xffc9424b);if(TabletAppearance.monochrome(this))background.setStroke(dp(1),0xffffffff);background.setCornerRadius(dp(10));badge.setBackground(background);frame.addView(badge,new FrameLayout.LayoutParams(-2,dp(18),Gravity.TOP|Gravity.END));Runnable update=()->{int count=counter.getAsInt();badge.setText(count>99?"99+":String.valueOf(count));badge.setContentDescription(count+" notifications");badge.setVisibility(count>0?View.VISIBLE:View.GONE);};badgeUpdates.add(update);update.run();return frame;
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
  pickerOpen=false;iconPickerOpen=false;badgeUpdates.clear();
  boolean development=screen==DevMenuActivity.class;
  List<AppCatalog.Entry> apps=AppCatalog.available(choices(),this::launchable);
  LinearLayout card=cardShell();
  LinearLayout header=cardHeader();
  if(editable()){
   ImageButton folder=new ImageButton(this);
   folder.setBackground(iconPlate(false));
   folder.setPadding(dp(6),dp(6),dp(6),dp(6));
   FolderIcons.render(this,folder,FolderIcons.selected(this,choicesKey()),apps.isEmpty()?null:apps.get(0).pkg,dp(36));
   folder.setContentDescription(getString(R.string.choose_folder_icon));
   folder.setTooltipText(getString(R.string.choose_folder_icon));
   folder.setOnClickListener(v->showPicker(true));
   header.addView(folder,new LinearLayout.LayoutParams(dp(48),dp(48)));
  }
  TextView title=new TextView(this);title.setText(cardTitle());title.setTextColor(0xfff2f2f2);title.setTextSize(16);title.setPadding(dp(4),0,0,0);header.addView(title,new LinearLayout.LayoutParams(0,dp(42),1));title.setGravity(Gravity.CENTER);title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));title.setMaxLines(1);title.setEllipsize(android.text.TextUtils.TruncateAt.END);title.setContentDescription("Rename "+cardTitle());title.setTooltipText("Tap to rename");android.graphics.drawable.Drawable pencil=getDrawable(android.R.drawable.ic_menu_edit).mutate();pencil.setTint(0xfff2f2f2);pencil.setBounds(0,0,dp(16),dp(16));title.setCompoundDrawables(null,null,null,null);title.setCompoundDrawablePadding(dp(6));if(editable())title.setOnClickListener(v->renameCard(choicesKey()));else{title.setCompoundDrawables(null,null,null,null);title.setContentDescription(cardTitle());}
  TextView close=new TextView(this);close.setText("✎");close.setTextColor(0xffc4c4c4);close.setTextSize(26);close.setGravity(Gravity.CENTER);close.setContentDescription("Rename group");close.setOnClickListener(v->renameCard(choicesKey()));if(editable())header.addView(close,new LinearLayout.LayoutParams(dp(44),dp(44)));else header.addView(new View(this),new LinearLayout.LayoutParams(dp(44),dp(44)));card.addView(header);
  close.setOnDragListener((v,event)->{if(!(event.getLocalState() instanceof String))return false;switch(event.getAction()){
   case DragEvent.ACTION_DRAG_STARTED:close.setText("−");close.setContentDescription("Remove dragged app");return true;
   case DragEvent.ACTION_DRAG_ENTERED:close.setTextColor(0xffff8c8c);return true;
   case DragEvent.ACTION_DRAG_EXITED:close.setTextColor(0xffc4c4c4);return true;
   case DragEvent.ACTION_DRAG_ENDED:close.setText("✎");close.setTextColor(0xffc4c4c4);close.setContentDescription("Rename group");return true;
   case DragEvent.ACTION_DROP:String pkg=(String)event.getLocalState();List<AppCatalog.Entry> selected=choices();for(AppCatalog.Entry app:selected)if(app.pkg.equals(pkg)){removeGroupApp(app);break;}return true;
   default:return true;
  }});
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(false);GridLayout grid=new GridLayout(this);grid.setTag("group-grid");int columns=4;grid.setColumnCount(columns);
  scroll.setOnDragListener((v,event)->{if(!(event.getLocalState() instanceof String))return false;if(event.getAction()==DragEvent.ACTION_DRAG_LOCATION){if(event.getY()<dp(36))scroll.smoothScrollBy(0,-dp(20));else if(event.getY()>scroll.getHeight()-dp(36))scroll.smoothScrollBy(0,dp(20));}return true;});
  int width=panelWidth();int cellWidth=(width-dp(36))/columns;int cellHeight=Math.max(dp(88),(panelHeight()-dp(14)*2-dp(HEADER_HEIGHT))/3);
  for(AppCatalog.Entry app:apps){
   LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);cell.setPadding(dp(2),dp(4),dp(2),dp(2));cell.setContentDescription(app.label);cell.setClickable(true);cell.setFocusable(true);cell.setOnClickListener(v->launch(app));if(editable())cell.setOnLongClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);return v.startDragAndDrop(ClipData.newPlainText("card-app",app.pkg),new View.DragShadowBuilder(v),app.pkg,0);});
   if(editable())cell.setOnDragListener((v,event)->{if(!(event.getLocalState() instanceof String))return false;switch(event.getAction()){
    case DragEvent.ACTION_DRAG_STARTED:return true;
    case DragEvent.ACTION_DRAG_ENTERED:v.setAlpha(.55f);return true;
    case DragEvent.ACTION_DRAG_EXITED:case DragEvent.ACTION_DRAG_ENDED:v.setAlpha(1f);return true;
    case DragEvent.ACTION_DROP:List<AppCatalog.Entry> selected=choices();if(AppCatalog.move(selected,(String)event.getLocalState(),app.pkg)){saveChoices(selected);showMenu();}v.setAlpha(1f);return true;
    default:return true;
   }});
   if(editable()){int position=apps.indexOf(app);accessibleActions(cell,position>0?()->moveGroupApp(app.pkg,-1):null,position<apps.size()-1?()->moveGroupApp(app.pkg,1):null,()->removeGroupApp(app),R.string.remove_from_group);}
   android.util.TypedValue ripple=new android.util.TypedValue();getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless,ripple,true);if(ripple.resourceId!=0)cell.setForeground(getDrawable(ripple.resourceId));
   ImageView icon=new ImageView(this);icon.setImageBitmap(ThemedIcons.render(this,app.pkg,dp(44)));icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);cell.addView(badgeIcon(icon,dp(44),()->NotificationTracker.count(app.pkg)),new LinearLayout.LayoutParams(dp(44),dp(44)));
   TextView label=new TextView(this);label.setText(app.label);label.setTextColor(0xfff2f2f2);label.setTextSize(12);label.setMaxLines(1);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setTag("app-label");label.setGravity(Gravity.CENTER);label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(24));lp.topMargin=dp(2);cell.addView(label,lp);
   GridLayout.LayoutParams gp=new GridLayout.LayoutParams();gp.width=cellWidth;gp.height=cellHeight;grid.addView(cell,gp);
  }
  int slots=Math.max(12,((apps.size()+4)/4)*4);for(int i=apps.size();i<slots;i++){View empty;if(editable()){LinearLayout add=new LinearLayout(this);add.setOrientation(LinearLayout.VERTICAL);add.setGravity(Gravity.CENTER);TextView plus=appLabel("+");plus.setTextSize(28);plus.setBackground(iconPlate(true));add.addView(plus,new LinearLayout.LayoutParams(dp(44),dp(44)));add.addView(appLabel("Add app"));add.setContentDescription("Add apps");add.setOnClickListener(v->showAppPicker());empty=add;}else empty=new View(this);GridLayout.LayoutParams gp=new GridLayout.LayoutParams();gp.width=cellWidth;gp.height=cellHeight;grid.addView(empty,gp);}
  scroll.addView(grid,new ScrollView.LayoutParams(-1,-2));card.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));if(apps.isEmpty()&&!editable())card.addView(appLabel(emptyMessage()),new LinearLayout.LayoutParams(-1,dp(44)));displayPanel(card);

  getSharedPreferences("menu-state",0).edit().putInt("visibleApps",apps.size()).putInt("gravity",Gravity.END|Gravity.CENTER_VERTICAL).putInt("width",width).putInt("rightMargin",dp(8)).apply();
 }
}
