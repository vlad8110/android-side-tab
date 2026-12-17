package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import java.util.*;
/** Main hub; hardware entry activities remain independent of display names. */
final class ShortcutPanel extends MenuPanel {
 ShortcutPanel(Host host){super(host,ShortcutMenuActivity.class);}
 @Override String cardTitle(){return "Main card";}
 int favoriteSlot;long recentGeneration;
 @Override void restore(Bundle state){super.restore(state);if(state!=null)favoriteSlot=state.getInt("favorite-slot",0);}
 @Override void save(Bundle state){state.putInt("favorite-slot",favoriteSlot);super.save(state);}
 @Override String pickerTitle(){return "Choose favorite";}
 AppCatalog.Entry favorite(int slot){
  String target=saved(slot);
  if(target==null)return null;
  String pkg=AppCatalog.Entry.packageOf(target);
  if(!launchable(pkg))return null;
  for(AppCatalog.Entry entry:ScriptShortcuts.ITEMS)if(entry.pkg.equals(target))return entry;
  try{
   String name=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString();
   return AppCatalog.Entry.fromTarget(name,target);
  }catch(android.content.pm.PackageManager.NameNotFoundException|SecurityException unavailable){return null;}
 }
 @Override List<AppCatalog.Entry> choices(){AppCatalog.Entry app=favorite(favoriteSlot);return new ArrayList<>(app==null?Collections.emptyList():Collections.singletonList(app));}
 @Override void saveChoices(List<AppCatalog.Entry> apps){android.content.SharedPreferences.Editor e=getSharedPreferences("favorite-apps",0).edit();if(apps.isEmpty())e.remove("slot-"+favoriteSlot);else e.putString("slot-"+favoriteSlot,apps.get(apps.size()-1).target());e.apply();}
 static final int FAVORITE_COUNT=12;
 private static final int ROWS=FAVORITE_COUNT/4+1; // Include the Recent Apps row.
 private int favoritesHeight, iconSize, labelHeight, labelLines, rowHeight;
 @Override int panelHeight(){return pickerOpen||favoritesHeight==0?super.panelHeight():favoritesHeight;}

 // Measure the navigation and both headings before populating the four equal rows.
 private int fixedHeight(LinearLayout card,LinearLayout content){
  int width=View.MeasureSpec.makeMeasureSpec(panelWidth(),View.MeasureSpec.EXACTLY);
  int natural=View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED);
  card.measure(width,natural);
  content.measure(width,natural);
  return card.getMeasuredHeight()+content.getMeasuredHeight();
 }
 private void fitRows(LinearLayout card,LinearLayout content){
  iconSize=appIconSize(34,48);
  labelLines=2;
  labelHeight=hideLabels()?0:appLabelHeight(11,3);
  int preferred=hideLabels()?Math.max(dp(52),iconSize+dp(12)):iconSize+labelHeight+dp(8);
  int fixed=fixedHeight(card,content);
  int limit=safeHeight-dp(12);
  if(fixed+ROWS*preferred>limit){
   int inset=dp(safeHeight<dp(320)?2:4);
   card.setPadding(card.getPaddingLeft(),inset,card.getPaddingRight(),inset);
   content.setPadding(0,0,0,0);
   View divider=card.findViewWithTag("navigation-divider");
   LinearLayout.LayoutParams margins=(LinearLayout.LayoutParams)divider.getLayoutParams();
   margins.topMargin=margins.bottomMargin=dp(2);
   divider.setLayoutParams(margins);
   fixed=fixedHeight(card,content);
   limit=safeHeight;
  }
  int available=(limit-fixed)/ROWS;
  if(labelHeight>0&&iconSize+labelHeight+dp(2)>available){
   labelLines=1;
   labelHeight=appLabelHeight(11,1,1);
  }
  iconSize=Math.max(dp(26),Math.min(iconSize,available-labelHeight-dp(2)));
  // Keep reachable touch targets and allow scrolling in exceptionally short windows.
  rowHeight=Math.max(Math.max(dp(48),iconSize+labelHeight+dp(2)),Math.min(preferred,available));
  favoritesHeight=Math.min(limit,Math.max(dp(484),fixed+ROWS*rowHeight+dp(8)));
 }
 LinearLayout cell(String desc){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setGravity(Gravity.CENTER);c.setPadding(dp(2),0,dp(2),0);c.setContentDescription(desc);c.setClickable(true);c.setFocusable(true);return c;}
 void cellContent(LinearLayout c,ImageView icon,String title,java.util.function.IntSupplier count){
  int size=iconSize;c.addView(badgeIcon(icon,size,count),new LinearLayout.LayoutParams(size,size));
  if(hideLabels())return;
  TextView label=appLabel(title);label.setTextSize(11);label.setSingleLine(false);label.setMaxLines(labelLines);label.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);label.setPadding(0,dp(labelLines==1?1:3),0,0);label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);c.addView(label,new LinearLayout.LayoutParams(-1,labelHeight));
 }
 View appCell(AppCatalog.Entry app,String description){LinearLayout c=cell(description);ImageView icon=new ImageView(this);FolderIcons.renderApp(this,icon,app.pkg,iconSize);cellContent(c,icon,ActivityTargets.title(this,app),()->NotificationTracker.count(app.pkg));c.setOnClickListener(v->launch(app));c.setOnLongClickListener(v->{recentOptions(app);return true;});return c;}
 void addRowCell(LinearLayout row,View cell){row.addView(cell,new LinearLayout.LayoutParams(0,-1,1));}
 void moveFavorite(int from,int to){List<String> slots=new ArrayList<>();for(int i=0;i<FAVORITE_COUNT;i++)slots.add(getSharedPreferences("favorite-apps",0).getString("slot-"+i,null));if(!ShortcutOrder.move(slots,from,to))return;android.content.SharedPreferences.Editor edit=getSharedPreferences("favorite-apps",0).edit();for(int i=0;i<FAVORITE_COUNT;i++)if(slots.get(i)==null)edit.remove("slot-"+i);else edit.putString("slot-"+i,slots.get(i));edit.apply();showMenu();}
 void wireDrag(View item,String token,boolean draggable,java.util.function.Consumer<String> drop){
  int position=Integer.parseInt(token.substring(9));
  if(draggable){
   accessibleActions(item,position>0?()->moveFavorite(position,position-1):null,position<FAVORITE_COUNT-1?()->moveFavorite(position,position+1):null,()->manageFavorite(position),R.string.edit_favorite);
   item.setOnLongClickListener(v->{
    if(!v.isInTouchMode()||!v.isPressed()){manageFavorite(position);return true;}
    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    if(!v.startDragAndDrop(ClipData.newPlainText("side-tab-order",token),new View.DragShadowBuilder(v),token,0))manageFavorite(position);
    return true;
   });
  }
  item.setOnDragListener((v,event)->{
   Object state=event.getLocalState();if(!(state instanceof String)||!((String)state).startsWith("favorite:"))return false;
   switch(event.getAction()){
    case DragEvent.ACTION_DRAG_ENTERED:v.setAlpha(.6f);break;
    case DragEvent.ACTION_DRAG_EXITED:case DragEvent.ACTION_DRAG_ENDED:v.setAlpha(1);break;
    case DragEvent.ACTION_DROP:v.setAlpha(1);drop.accept((String)state);break;
   }return true;
  });
 }
 String saved(int slot){return getSharedPreferences("favorite-apps",0).getString("slot-"+slot,null);}
 void manageFavorite(int slot){
  favoriteSlot=slot;
  String pkg=saved(slot);
  AppCatalog.Entry current=favorite(slot);
  boolean missing=current==null;
  String[] options=missing?new String[]{"Replace app","Remove app"}:new String[]{"Change app","Remove app","Change icon","Change launch target"};
  showEditor(new AlertDialog.Builder(this).setTitle(missing?"Unavailable · "+pkg:"Favorite "+(slot+1)).setItems(options,(d,which)->{
   if(which==0)showAppPicker();
   else if(which==2)changeIcon(current.pkg);
   else if(which==3)changeTarget(current);
   else{saveChoices(Collections.emptyList());showMenu();}
  }).setNegativeButton("Cancel",null).create());
 }
 void editFavorites(){String[] labels=new String[FAVORITE_COUNT];for(int i=0;i<FAVORITE_COUNT;i++){AppCatalog.Entry app=favorite(i);labels[i]=(i+1)+". "+(app==null?(saved(i)==null?"Add app":"Unavailable · "+saved(i)):ActivityTargets.title(this,app));}showEditor(new AlertDialog.Builder(this).setTitle("Edit Favorites").setItems(labels,(d,which)->{favoriteSlot=which;if(saved(which)==null)showAppPicker();else manageFavorite(which);}).setNegativeButton("Cancel",null).create());}
 void heading(LinearLayout card,String name,Runnable click){TextView h=control(name,click==null?()->{}:click);h.setTextSize(13);h.setTextColor(0xffb8b8b8);h.setGravity(Gravity.CENTER_VERTICAL);int minimum=dp(safeHeight<dp(320)?24:28);h.setMinHeight(minimum);if("Favorites".equals(name)){h.setContentDescription("Edit Favorites");h.setOnLongClickListener(v->{editFavorites();return true;});h.setTooltipText("Edit Favorites");
   android.graphics.drawable.Drawable pencil=getDrawable(android.R.drawable.ic_menu_edit).mutate();
   pencil.setTint(0xffc4c4c4);pencil.setBounds(0,0,dp(16),dp(16));h.setCompoundDrawablePadding(dp(5));h.setCompoundDrawablesRelative(null,null,pencil,null);
  }card.addView(h,new LinearLayout.LayoutParams("Favorites".equals(name)?-2:-1,Math.max(minimum,h.getPaint().getFontMetricsInt().bottom-h.getPaint().getFontMetricsInt().top+dp(2))));}
 @Override void showMenu(){
  iconTarget=null;iconPickerOpen=false;pickerOpen=false;badgeUpdates.clear();LinearLayout card=cardShell();addNavigation(card);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(true);
  scroll.setOnDragListener((v,event)->{Object token=event.getLocalState();if(!(token instanceof String)||!((String)token).startsWith("favorite:"))return false;if(event.getAction()==DragEvent.ACTION_DRAG_LOCATION){if(event.getY()<dp(36))scroll.smoothScrollBy(0,-dp(24));else if(event.getY()>scroll.getHeight()-dp(36))scroll.smoothScrollBy(0,dp(24));}return true;});
  LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setGravity(Gravity.CENTER_VERTICAL);content.setPadding(0,dp(4),0,dp(4));
  heading(content,"Favorites",this::editFavorites);GridLayout favorites=new GridLayout(this);favorites.setColumnCount(4);favorites.setTag("favorites-row");
  content.addView(favorites,new LinearLayout.LayoutParams(-1,-2));
  heading(content,"Recent Apps",()->open(RecentMenuActivity.class));
  fitRows(card,content);
  int width=(panelWidth()-dp(36))/4;
  for(int i=0;i<FAVORITE_COUNT;i++){
   final int slot=i;AppCatalog.Entry app=favorite(i);View c;
   if(app==null&&saved(i)!=null){
    LinearLayout missing=cell("Unavailable favorite "+(i+1)+" "+saved(i));
    ImageView warning=new ImageView(this);warning.setImageResource(android.R.drawable.ic_dialog_alert);
    cellContent(missing,warning,"Unavailable",()->0);
    missing.setOnClickListener(v->manageFavorite(slot));c=missing;
   }else if(app==null){LinearLayout add=cell("Choose favorite "+(i+1));ImageView plus=new ImageView(this);plus.setImageResource(android.R.drawable.ic_input_add);plus.setColorFilter(0xffc4c4c4);cellContent(add,plus,"Add app",()->0);add.setOnClickListener(v->{favoriteSlot=slot;showAppPicker();});c=add;}
   else c=appCell(app,"Favorite "+(i+1)+": "+ActivityTargets.title(this,app));
   wireDrag(c,"favorite:"+slot,saved(slot)!=null,source->{try{int from=Integer.parseInt(source.substring(9));if(from==slot&&saved(slot)!=null)manageFavorite(slot);else moveFavorite(from,slot);}catch(NumberFormatException ignored){}});
   if(app!=null)c.setTooltipText("Hold and release to edit. Hold and drag to reorder.");
   GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=width;lp.height=rowHeight;favorites.addView(c,lp);
  }
  LinearLayout recents=new LinearLayout(this);recents.setTag("recents-row");content.addView(recents,new LinearLayout.LayoutParams(-1,rowHeight));
  scroll.addView(content,new ScrollView.LayoutParams(-1,-1));card.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  renderRecent(recents,RecentApps.cached(this,4));long request=++recentGeneration;RecentApps.refresh(this,4,apps->{if(!disposed&&!pickerOpen&&recentGeneration==request)renderRecent(recents,apps);});displayPanel(card);
 }
 void renderRecent(LinearLayout row,List<AppCatalog.Entry> apps){row.removeAllViews();for(int i=0;i<4;i++)addRowCell(row,i<apps.size()?appCell(apps.get(i),"Recent app: "+apps.get(i).label):new View(this));}
}
