package dev.vlad.socialmenu;

import android.content.ClipData;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Shared compact controls. Stable folder IDs, icons, counts and drag behavior are retained. */
final class CardTabs {
 private CardTabs() {}
 private static int tabIcon(MenuPanel owner){
  return owner.dp(TabletAppearance.largeIcons(owner)?(owner.hideLabels()?34:24):18);
 }
 static Class<?> target(String key){return ShortcutOrder.custom(key)?CustomFolderActivity.class:"social".equals(key)?MenuActivity.class:"development".equals(key)?DevMenuActivity.class:SettingsMenuActivity.class;}
 static LinearLayout build(MenuPanel owner){
  LinearLayout row=new LinearLayout(owner);row.setTag("group-row");row.setGravity(Gravity.CENTER_VERTICAL);
  List<String> order=owner.groupOrder();LinearLayout folders=row;
  int width=Math.max(owner.dp(64),(owner.panelWidth()-owner.dp(84))/4);
  if(order.size()>3){
   HorizontalScrollView strip=new HorizontalScrollView(owner);strip.setHorizontalScrollBarEnabled(true);strip.setFillViewport(true);
   folders=new LinearLayout(owner);strip.addView(folders);row.addView(strip,new LinearLayout.LayoutParams(0,-1,3));
  }
  for(String key:order){
   String name=CardNames.title(owner,key);List<AppCatalog.Entry> apps=AppCatalog.available(CardApps.load(owner,key),owner::launchable);
   ImageView icon=new ImageView(owner);String first=apps.isEmpty()?null:apps.get(0).pkg;
   String artwork=FolderIcons.render(owner,icon,FolderIcons.selected(owner,key),first,tabIcon(owner));
   boolean active=owner.screen!=ShortcutMenuActivity.class&&owner.screen!=NotificationsMenuActivity.class&&owner.screen!=RecentMenuActivity.class&&key.equals(owner.choicesKey());
   LinearLayout tab=tab(owner,icon,name,()->NotificationTracker.total(owner,key),active);tab.setTag(artwork);tab.setContentDescription("Open "+name);
   Runnable open=()->owner.host.navigate(target(key),ShortcutOrder.custom(key)?key:null);
   tab.setOnClickListener(v->{if(active)return;if(apps.size()==1)owner.launch(apps.get(0));else open.run();});
   int index=order.indexOf(key);
   owner.accessibleActions(tab,index>0?()->owner.moveGroup(key,order.get(index-1)):null,index<order.size()-1?()->owner.moveGroup(key,order.get(index+1)):null,()->owner.renameCard(key),R.string.rename_group);
   tab.setOnLongClickListener(v->{
    if(active){owner.editFolder();return true;}
    if(!v.isInTouchMode()||!v.isPressed()){open.run();return true;}
    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    boolean started=v.startDragAndDrop(ClipData.newPlainText("side-tab-order","group:"+key),new View.DragShadowBuilder(v),"group:"+key,0);
    if(!started)open.run();return true;
   });
   tab.setOnDragListener((v,event)->{
    Object token=event.getLocalState();if(!(token instanceof String))return false;
    if(!((String)token).startsWith("group:")){
     if(!active||!owner.editable())return false;
     AppCatalog.Entry dragged=null;for(AppCatalog.Entry app:owner.choices())if(app.pkg.equals(token)){dragged=app;break;}if(dragged==null)return false;
     switch(event.getAction()){
      case DragEvent.ACTION_DRAG_ENTERED:v.setAlpha(.6f);break;
      case DragEvent.ACTION_DRAG_EXITED:case DragEvent.ACTION_DRAG_ENDED:v.setAlpha(1);break;
      case DragEvent.ACTION_DROP:v.setAlpha(1);owner.removeGroupApp(dragged);break;
     }return true;
    }
    switch(event.getAction()){
     case DragEvent.ACTION_DRAG_ENTERED:v.setAlpha(.6f);break;
     case DragEvent.ACTION_DRAG_EXITED:case DragEvent.ACTION_DRAG_ENDED:v.setAlpha(1);break;
     case DragEvent.ACTION_DROP:v.setAlpha(1);String source=((String)token).substring(6);if(source.equals(key)){if(active)owner.editFolder();else open.run();}else owner.moveGroup(source,key);break;
    }return true;
   });
   tab.setTooltipText(active?"Hold for folder options":"Hold and release to open. Hold and drag to reorder.");
   if(active&&folders!=row){
    HorizontalScrollView strip=(HorizontalScrollView)folders.getParent();
    strip.post(()->strip.scrollTo(Math.max(0,tab.getRight()-strip.getWidth()),0));
   }
   folders.addView(tab,folders==row?new LinearLayout.LayoutParams(0,-1,1):new LinearLayout.LayoutParams(width,-1));
  }
  ImageView lens=new ImageView(owner);
  lens.setImageResource(R.drawable.tab_search);
  LinearLayout search=tab(owner,lens,owner.getString(R.string.search_tab),null,false);
  search.setContentDescription(owner.getString(R.string.search_apps));
  search.setTooltipText(owner.getString(R.string.search_apps));
  search.setFocusable(true);
  search.setBackgroundResource(android.R.drawable.list_selector_background);
  search.setOnClickListener(v->owner.openSearch());
  row.addView(search,new LinearLayout.LayoutParams(0,-1,1));
  boolean onMain=owner.screen==ShortcutMenuActivity.class;
  ImageView icon=new ImageView(owner);
  icon.setImageResource(onMain?R.drawable.shortcut_bell:R.drawable.group_star);
  LinearLayout toggle=tab(owner,icon,onMain?"Alerts":"Favorites",onMain?NotificationTracker::allTotal:null,false);
  toggle.setContentDescription(onMain?"Open Notifications":"Open Favorites");
  toggle.setOnClickListener(v->{
   if(onMain)owner.open(NotificationsMenuActivity.class);
   else owner.mainPanel();
  });
  row.addView(toggle,new LinearLayout.LayoutParams(0,-1,1));return row;
 }
 private static LinearLayout tab(MenuPanel owner,ImageView icon,String title,java.util.function.IntSupplier count,boolean active){
  LinearLayout tab=new LinearLayout(owner);tab.setGravity(Gravity.CENTER);tab.setPadding(owner.dp(3),0,owner.dp(3),0);tab.setFocusable(true);tab.setClickable(true);tab.setSelected(active);
  tab.setOrientation(LinearLayout.VERTICAL);
  if(active){GradientDrawable selected=new GradientDrawable();selected.setColor(0x33ffffff);selected.setCornerRadius(owner.dp(18));tab.setBackground(selected);tab.setStateDescription(owner.getString(R.string.icon_selected));}
  int size=tabIcon(owner);
  tab.addView(count==null?icon:owner.badgeIcon(icon,size,count),new LinearLayout.LayoutParams(size,size));
  if(owner.hideLabels()){tab.setTooltipText(title);return tab;}
  TextView label=owner.appLabel(title);label.setTag("tab-label");label.setTextSize(11);label.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));label.setPadding(0,owner.dp(2),0,0);label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  tab.addView(label,new LinearLayout.LayoutParams(-2,-2));return tab;
 }
}
