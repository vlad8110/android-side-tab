package dev.vlad.socialmenu;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import java.util.*;
/** Main hub; hardware entry activities remain independent of display names. */
final class ShortcutPanel extends MenuPanel {
 ShortcutPanel(Host host){super(host,ShortcutMenuActivity.class);}
 int favoriteSlot;long recentGeneration;
 @Override void restore(Bundle state){super.restore(state);if(state!=null)favoriteSlot=state.getInt("favorite-slot",0);}
 @Override void save(Bundle state){state.putInt("favorite-slot",favoriteSlot);super.save(state);}
 @Override String pickerTitle(){return "Choose favorite";}
 AppCatalog.Entry favorite(int slot){String pkg=getSharedPreferences("favorite-apps",0).getString("slot-"+slot,null);if(pkg==null||!launchable(pkg))return null;try{if(ScriptShortcuts.macro(pkg)!=null){for(AppCatalog.Entry entry:ScriptShortcuts.ITEMS)if(entry.pkg.equals(pkg))return entry;}return new AppCatalog.Entry(getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString(),pkg);}catch(Exception e){return null;}}
 @Override List<AppCatalog.Entry> choices(){AppCatalog.Entry app=favorite(favoriteSlot);return new ArrayList<>(app==null?Collections.emptyList():Collections.singletonList(app));}
 @Override void saveChoices(List<AppCatalog.Entry> apps){android.content.SharedPreferences.Editor e=getSharedPreferences("favorite-apps",0).edit();if(apps.isEmpty())e.remove("slot-"+favoriteSlot);else e.putString("slot-"+favoriteSlot,apps.get(apps.size()-1).pkg);e.apply();}
 int iconSize(){return Math.min(dp(44),Math.max(dp(20),(panelHeight()-dp(120))/3-dp(24)));}
 LinearLayout cell(String desc){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setGravity(Gravity.CENTER);c.setPadding(dp(2),0,dp(2),0);c.setContentDescription(desc);c.setClickable(true);return c;}
 void cellContent(LinearLayout c,ImageView icon,String title,java.util.function.IntSupplier count){c.addView(badgeIcon(icon,iconSize(),count),new LinearLayout.LayoutParams(iconSize(),iconSize()));c.addView(appLabel(title),new LinearLayout.LayoutParams(-1,dp(24)));}
 View appCell(AppCatalog.Entry app,String description){LinearLayout c=cell(description);ImageView icon=new ImageView(this);icon.setImageBitmap(ThemedIcons.render(this,app.pkg,iconSize()));cellContent(c,icon,app.label,()->NotificationTracker.count(app.pkg));c.setOnClickListener(v->launch(app));return c;}
 void addRowCell(LinearLayout row,View cell){row.addView(cell,new LinearLayout.LayoutParams(0,-1,1));}
 void group(LinearLayout row,String key,Class<?> target){String name=CardNames.title(this,key);LinearLayout c=cell("Open "+name);List<AppCatalog.Entry> available=AppCatalog.available(CardApps.load(this,key),this::launchable);ImageView icon=new ImageView(this);String first=available.isEmpty()?null:available.get(0).pkg;
  c.setTag(FolderIcons.render(this,icon,FolderIcons.selected(this,key),first,iconSize()));
  cellContent(c,icon,name,()->NotificationTracker.total(this,key));c.setOnClickListener(v->host.navigate(target,ShortcutOrder.custom(key)?key:null));wireDrag(c,"group:"+key,true,source->moveGroup(source.substring(6),key));c.setTooltipText("Hold and drag to reorder. Open to change name or icon.");addRowCell(row,c);}
 List<String> groupOrder(){return ShortcutOrder.groups(getSharedPreferences("group-order",0).getString("ids",null));}
 void moveGroup(String source,String target){List<String> order=groupOrder();if(ShortcutOrder.move(order,order.indexOf(source),order.indexOf(target))){getSharedPreferences("group-order",0).edit().putString("ids",String.join(",",order)).apply();showMenu();}}
 void moveFavorite(int from,int to){List<String> slots=new ArrayList<>();for(int i=0;i<4;i++)slots.add(getSharedPreferences("favorite-apps",0).getString("slot-"+i,null));if(!ShortcutOrder.move(slots,from,to))return;android.content.SharedPreferences.Editor edit=getSharedPreferences("favorite-apps",0).edit();for(int i=0;i<4;i++)if(slots.get(i)==null)edit.remove("slot-"+i);else edit.putString("slot-"+i,slots.get(i));edit.apply();showMenu();}
 void wireDrag(View item,String token,boolean draggable,java.util.function.Consumer<String> drop){String prefix=token.substring(0,token.indexOf(':')+1);if(draggable){boolean isGroup=token.startsWith("group:");String key=token.substring(token.indexOf(':')+1);int position=isGroup?groupOrder().indexOf(key):Integer.parseInt(key),count=isGroup?groupOrder().size():4;accessibleActions(item,position>0?()->{if(isGroup)moveGroup(key,groupOrder().get(position-1));else moveFavorite(position,position-1);}:null,position<count-1?()->{if(isGroup)moveGroup(key,groupOrder().get(position+1));else moveFavorite(position,position+1);}:null,()->{if(isGroup)renameCard(key);else manageFavorite(position);},isGroup?R.string.rename_group:R.string.edit_favorite);}if(draggable)item.setOnLongClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);return v.startDragAndDrop(ClipData.newPlainText("side-tab-order",token),new View.DragShadowBuilder(v),token,0);});item.setOnDragListener((v,event)->{Object state=event.getLocalState();if(!(state instanceof String)||!((String)state).startsWith(prefix))return false;switch(event.getAction()){case DragEvent.ACTION_DRAG_STARTED:return true;case DragEvent.ACTION_DRAG_ENTERED:v.setAlpha(.6f);return true;case DragEvent.ACTION_DRAG_EXITED:case DragEvent.ACTION_DRAG_ENDED:v.setAlpha(1f);return true;case DragEvent.ACTION_DROP:v.setAlpha(1f);drop.accept((String)state);return true;default:return true;}});}
 void manageFavorite(int slot){favoriteSlot=slot;showEditor(new AlertDialog.Builder(this).setTitle("Favorite "+(slot+1)).setItems(new String[]{"Change app","Remove app"},(d,which)->{if(which==0)showAppPicker();else{saveChoices(Collections.emptyList());showMenu();}}).setNegativeButton("Cancel",null).create());}
 void editFavorites(){String[] labels=new String[4];for(int i=0;i<4;i++){AppCatalog.Entry app=favorite(i);labels[i]=(i+1)+". "+(app==null?"Add app":app.label);}showEditor(new AlertDialog.Builder(this).setTitle("Edit Favorites").setItems(labels,(d,which)->{favoriteSlot=which;if(favorite(which)==null)showAppPicker();else manageFavorite(which);}).setNegativeButton("Cancel",null).create());}
 void heading(LinearLayout card,String name,Runnable click){TextView h=control(name,click==null?()->{}:click);h.setTextSize(14);h.setTextColor(0xffb8b8b8);h.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));if("Favorites".equals(name)){h.setContentDescription("Edit Favorites");android.graphics.drawable.Drawable edit=getDrawable(android.R.drawable.ic_menu_edit).mutate();edit.setTint(0xffb8b8b8);edit.setBounds(0,0,dp(14),dp(14));h.setCompoundDrawables(null,null,edit,null);h.setTooltipText("Change or remove Favorites");}h.setGravity(Gravity.CENTER_VERTICAL);card.addView(h,new LinearLayout.LayoutParams(-1,dp("Favorites".equals(name)?44:28)));}
 @Override void showMenu(){pickerOpen=false;badgeUpdates.clear();LinearLayout card=cardShell();
  LinearLayout top=new LinearLayout(this);top.setTag("group-row");List<String> order=groupOrder();
  LinearLayout folders=top;
  if(order.size()>3){
   HorizontalScrollView strip=new HorizontalScrollView(this);
   strip.setHorizontalScrollBarEnabled(true);
   strip.setScrollbarFadingEnabled(false);
   strip.setFillViewport(true);
   folders=new LinearLayout(this);
   strip.addView(folders);
   top.addView(strip,new LinearLayout.LayoutParams(0,-1,3));
  }
  for(String key:order){
   Class<?> target=ShortcutOrder.custom(key)?CustomFolderActivity.class:
       "social".equals(key)?MenuActivity.class:"development".equals(key)?DevMenuActivity.class:SettingsMenuActivity.class;
   group(folders,key,target);
   if(folders!=top)folders.getChildAt(folders.getChildCount()-1)
       .setLayoutParams(new LinearLayout.LayoutParams((panelWidth()-dp(36))/4,-1));
  }
  LinearLayout alerts=cell("Open Notifications");ImageView bell=new ImageView(this);bell.setImageResource(R.drawable.shortcut_bell);cellContent(alerts,bell,"Notifications",()->NotificationTracker.allTotal());alerts.setOnClickListener(v->open(NotificationsMenuActivity.class));addRowCell(top,alerts);card.addView(top,new LinearLayout.LayoutParams(-1,0,1));divider(card);
  heading(card,"Favorites",this::editFavorites);LinearLayout favorites=new LinearLayout(this);favorites.setTag("favorites-row");for(int i=0;i<4;i++){final int slot=i;AppCatalog.Entry app=favorite(i);View c;if(app==null){LinearLayout add=cell("Choose favorite "+(i+1));ImageView plus=new ImageView(this);plus.setImageResource(android.R.drawable.ic_input_add);plus.setColorFilter(0xffc4c4c4);cellContent(add,plus,"Add app",()->0);add.setOnClickListener(v->{favoriteSlot=slot;showAppPicker();});c=add;}else{c=appCell(app,"Favorite "+(i+1)+": "+app.label);}wireDrag(c,"favorite:"+slot,app!=null,source->{try{moveFavorite(Integer.parseInt(source.substring(9)),slot);}catch(NumberFormatException ignored){}});if(app!=null)c.setTooltipText("Hold and drag to reorder. Use Favorites edit to change or remove.");addRowCell(favorites,c);}card.addView(favorites,new LinearLayout.LayoutParams(-1,0,1));
  heading(card,"Recent Apps",()->open(RecentMenuActivity.class));LinearLayout recents=new LinearLayout(this);recents.setTag("recents-row");card.addView(recents,new LinearLayout.LayoutParams(-1,0,1));renderRecent(recents,RecentApps.cached(this));long request=++recentGeneration;RecentApps.refresh(this,apps->{if(!disposed&&!pickerOpen&&recentGeneration==request)renderRecent(recents,apps);});displayPanel(card);
 }
 void renderRecent(LinearLayout row,List<AppCatalog.Entry> apps){row.removeAllViews();for(int i=0;i<4;i++)addRowCell(row,i<apps.size()?appCell(apps.get(i),"Recent app: "+apps.get(i).label):new View(this));}
}
