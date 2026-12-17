package dev.vlad.socialmenu;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;
final class NotificationsPanel extends MenuPanel {
 NotificationsPanel(Host host){super(host,NotificationsMenuActivity.class);}
 AppCatalog.Entry snoozeTarget;
 Calendar customTime;
 int duration=60;
 ListView list;List<AppCatalog.Entry> rows=new ArrayList<>();
 @Override void restore(Bundle state){super.restore(state);if(state!=null&&state.containsKey("snooze-package")){duration=state.getInt("duration",60);snoozeTarget=new AppCatalog.Entry(state.getString("snooze-label"),state.getString("snooze-package"));if(state.containsKey("snooze-time")){customTime=Calendar.getInstance();customTime.setTimeInMillis(state.getLong("snooze-time"));}}}
 @Override void save(Bundle state){super.save(state);if(snoozeTarget!=null){state.putInt("duration",duration);state.putString("snooze-package",snoozeTarget.pkg);state.putString("snooze-label",snoozeTarget.label);if(customTime!=null)state.putLong("snooze-time",customTime.getTimeInMillis());}}
 @Override String cardTitle(){return "Notifications";}
 @Override boolean editable(){return false;}
 @Override String emptyMessage(){
  if(!NotificationTracker.enabled(this))return "Start Side Tab in setup to resume notifications.";
  if(!getSystemService(android.app.NotificationManager.class).isNotificationListenerAccessGranted(new android.content.ComponentName(this,NotificationTracker.class)))return "Enable notification access in setup to see alerts.";
  return "No notifications. New alerts will appear here.";}
 @Override List<AppCatalog.Entry> choices(){
  List<AppCatalog.Entry> apps=new ArrayList<>();
  for(Map.Entry<String,Integer> count:NotificationTracker.counts.entrySet())if(count.getValue()>0&&launchable(count.getKey()))try{
   String name=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(count.getKey(),0)).toString();apps.add(new AppCatalog.Entry(name,count.getKey()));
  }catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
  apps.sort((a,b)->{NotificationLedger.Entry aa=NotificationTracker.previews.get(a.pkg),bb=NotificationTracker.previews.get(b.pkg);int order=Long.compare(bb==null?0:bb.posted,aa==null?0:aa.posted);return order!=0?order:a.label.compareToIgnoreCase(b.label);});return apps;
 }
 TextView label(String value,int size,int color){TextView text=new TextView(this);text.setText(value);text.setTextSize(size);text.setTextColor(color);text.setEllipsize(TextUtils.TruncateAt.END);return text;}
 void snooze(AppCatalog.Entry app,long until,String duration){boolean saved=NotificationTracker.changeAlertState(app.pkg,until);Toast.makeText(this,saved?"Snoozed "+duration:"Could not save snooze. Try again.",Toast.LENGTH_SHORT).show();}
 void dismiss(AppCatalog.Entry app){boolean saved=NotificationTracker.changeAlertState(app.pkg,0);Toast.makeText(this,saved?"Dismissed":"Could not dismiss. Try again.",Toast.LENGTH_SHORT).show();}
 void openAlert(AppCatalog.Entry app,NotificationLedger.Entry preview){
  if(NotificationTracker.openItem(this,preview)){NotificationTracker.appOpened(app.pkg);finish();}
  else launch(app);
 }
 void snoozeOptions(AppCatalog.Entry app){duration=60;customTime=null;snoozeTarget=app;showMenu();}
 @Override void swipeRight(){if(snoozeTarget==null)finish();else handleBack();}
 void handleBack(){if(customTime!=null){customTime=null;showMenu();}else if(snoozeTarget!=null){snoozeTarget=null;showMenu();}else mainPanel();}
 void snoozePicker(LinearLayout card,AppCatalog.Entry app){
  ScrollView scroll=new ScrollView(this);LinearLayout optionsCard=new LinearLayout(this);optionsCard.setOrientation(LinearLayout.VERTICAL);scroll.addView(optionsCard);card.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  TextView heading=label("Snooze "+app.label,15,0xffe7edf2);heading.setTypeface(null,Typeface.BOLD);heading.setPadding(dp(8),dp(12),dp(8),dp(10));optionsCard.addView(heading);
  LinearLayout presets=new LinearLayout(this);
  optionsCard.addView(presets);
  String[] options={"30 minutes","2 hours","Tomorrow at 9 AM"};
  for(int i=0;i<options.length;i++){
   final int which=i;
   TextView option=control(options[i],()->{
    Calendar until=Calendar.getInstance();
    if(which<2)until.add(Calendar.MINUTE,which==0?30:120);
    else{
     until.add(Calendar.DAY_OF_YEAR,1);
     until.set(Calendar.HOUR_OF_DAY,9);until.set(Calendar.MINUTE,0);
     until.set(Calendar.SECOND,0);until.set(Calendar.MILLISECOND,0);
    }
    snoozeTarget=null;
    snooze(app,until.getTimeInMillis(),which==0?"for 30 minutes":which==1?"for 2 hours":"until tomorrow at 9 AM");
    showMenu();
   });
   option.setSingleLine(false);option.setTextSize(12);option.setMinHeight(dp(48));
   presets.addView(option,new LinearLayout.LayoutParams(0,-2,1));
  }
  LinearLayout wheels=new LinearLayout(this);
  optionsCard.addView(wheels);
  NumberPicker days=wheel(wheels,"Days",365,duration/1440);
  NumberPicker hours=wheel(wheels,"Hours",23,duration/60%24);
  NumberPicker minutes=wheel(wheels,"Minutes",59,duration%60);
  TextView confirm=control("Snooze",()->{
   if(duration<=0)return;
   long until=System.currentTimeMillis()+duration*60000L;
   snoozeTarget=null;
   snooze(app,until,"until "+returnTime(until));
   showMenu();
  });
  confirm.setBackground(iconPlate(true));
  Runnable update=()->{
   duration=days.getValue()*1440+hours.getValue()*60+minutes.getValue();
   confirm.setEnabled(duration>0);
   confirm.setAlpha(duration>0?1f:.6f);
   confirm.setText(duration>0?"Snooze until "+returnTime(System.currentTimeMillis()+duration*60000L):"Select a duration");
   confirm.setContentDescription(confirm.getText());
  };
  for(NumberPicker picker:new NumberPicker[]{days,hours,minutes})picker.setOnValueChangedListener((v,old,value)->update.run());
  update.run();
  optionsCard.addView(confirm,new LinearLayout.LayoutParams(-1,dp(48)));
  optionsCard.addView(control("Turn off notifications for "+app.label,()->openSettings(
   new android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,app.pkg))),new LinearLayout.LayoutParams(-1,dp(48)));
  optionsCard.addView(control("Custom time",()->{
   customTime=Calendar.getInstance();customTime.add(Calendar.MINUTE,Math.max(1,duration));
   customTime.set(Calendar.SECOND,0);customTime.set(Calendar.MILLISECOND,0);showMenu();
  }),new LinearLayout.LayoutParams(-1,dp(48)));
 }
 private String returnTime(long time){
  return android.text.format.DateUtils.formatDateTime(this,time,android.text.format.DateUtils.FORMAT_SHOW_DATE|
    android.text.format.DateUtils.FORMAT_ABBREV_MONTH|android.text.format.DateUtils.FORMAT_SHOW_TIME);
 }
 private NumberPicker wheel(LinearLayout parent,String title,int max,int value){
  LinearLayout column=new LinearLayout(this);column.setOrientation(LinearLayout.VERTICAL);
  column.addView(appLabel(title));
  NumberPicker picker=new NumberPicker(this);
  picker.setMinValue(0);picker.setMaxValue(max);picker.setValue(value);
  picker.setTag("duration-"+title);picker.setWrapSelectorWheel(false);picker.setContentDescription(title);
  picker.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
  picker.setTextColor(0xffeeeeee);
  column.addView(picker,new LinearLayout.LayoutParams(-1,dp(112)));
  parent.addView(column,new LinearLayout.LayoutParams(0,-2,1));
  return picker;
 }
 void customSnoozePicker(LinearLayout card,AppCatalog.Entry app){
  TextView heading=label("Return "+app.label,15,0xffe7edf2);heading.setTypeface(null,Typeface.BOLD);heading.setPadding(dp(8),dp(10),dp(8),dp(4));card.addView(heading);
  TextView local=label("Choose a date and time · Phone’s local time",11,0xffb9c6cc);local.setPadding(dp(8),0,dp(8),dp(4));card.addView(local);
  ScrollView scroll=new ScrollView(this);LinearLayout pickers=(LinearLayout)LayoutInflater.from(this).inflate(R.layout.custom_snooze,null);DatePicker date=pickers.findViewWithTag("snooze_date");TimePicker time=pickers.findViewWithTag("snooze_time");
  Calendar today=Calendar.getInstance();today.set(Calendar.HOUR_OF_DAY,0);today.set(Calendar.MINUTE,0);today.set(Calendar.SECOND,0);today.set(Calendar.MILLISECOND,0);date.setMinDate(today.getTimeInMillis());
  date.init(customTime.get(Calendar.YEAR),customTime.get(Calendar.MONTH),customTime.get(Calendar.DAY_OF_MONTH),(view,y,m,d)->{customTime.set(Calendar.YEAR,y);customTime.set(Calendar.MONTH,m);customTime.set(Calendar.DAY_OF_MONTH,d);});time.setIs24HourView(android.text.format.DateFormat.is24HourFormat(this));time.setHour(customTime.get(Calendar.HOUR_OF_DAY));time.setMinute(customTime.get(Calendar.MINUTE));time.setOnTimeChangedListener((view,h,m)->{customTime.set(Calendar.HOUR_OF_DAY,h);customTime.set(Calendar.MINUTE,m);});
  scroll.addView(pickers);card.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  TextView error=label("",12,0xffff8790);error.setTag("snooze_error");error.setMaxLines(2);error.setVisibility(View.GONE);error.setPadding(dp(8),dp(4),dp(8),dp(4));error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);card.addView(error);
  TextView confirm=label("Snooze",15,0xffa9dce7);confirm.setGravity(Gravity.CENTER);confirm.setBackgroundResource(android.R.drawable.list_selector_background);confirm.setOnClickListener(v->{pickers.clearFocus();Calendar chosen=Calendar.getInstance();chosen.clear();chosen.setLenient(false);chosen.set(date.getYear(),date.getMonth(),date.getDayOfMonth(),time.getHour(),time.getMinute(),0);long until;try{until=chosen.getTimeInMillis();}catch(IllegalArgumentException invalid){error.setText(R.string.invalid_local_time);error.setVisibility(View.VISIBLE);return;}if(until<=System.currentTimeMillis()){error.setText(R.string.future_time);error.setVisibility(View.VISIBLE);return;}if(!NotificationTracker.changeAlertState(app.pkg,until)){error.setText(R.string.save_failed);error.setVisibility(View.VISIBLE);return;}customTime=null;snoozeTarget=null;Toast.makeText(this,"Snoozed until "+android.text.format.DateFormat.getMediumDateFormat(this).format(new Date(until))+" at "+android.text.format.DateFormat.getTimeFormat(this).format(new Date(until)),Toast.LENGTH_SHORT).show();showMenu();});card.addView(confirm,new LinearLayout.LayoutParams(-1,dp(48)));
 }
 void displayCard(LinearLayout card,int width){displayPanel(card);}

 @android.annotation.SuppressLint("ClickableViewAccessibility") // GestureDetector invokes row.performClick for taps; accessibility actions are registered below.
 void rowGestures(View row,AppCatalog.Entry app,NotificationLedger.Entry preview){row.setClickable(true);row.setLongClickable(true);row.setOnClickListener(v->openAlert(app,preview));row.setOnLongClickListener(v->{snoozeOptions(app);return true;});final float[] down={0,0};final boolean[] dragging={false},held={false};GestureDetector detector=new GestureDetector(this,new GestureDetector.SimpleOnGestureListener(){public boolean onDown(MotionEvent e){return true;}public boolean onSingleTapUp(MotionEvent e){if(!dragging[0]&&!held[0])row.performClick();return true;}public void onLongPress(MotionEvent e){if(!dragging[0]){held[0]=true;row.performLongClick();}}});row.setOnTouchListener((v,event)->{if(event.getActionMasked()==MotionEvent.ACTION_DOWN){down[0]=event.getRawX();down[1]=event.getRawY();dragging[0]=false;held[0]=false;}float dx=event.getRawX()-down[0],dy=event.getRawY()-down[1];if(event.getActionMasked()==MotionEvent.ACTION_MOVE&&NotificationSwipe.direction(dx,dy,ViewConfiguration.get(this).getScaledTouchSlop())!=0){dragging[0]=true;row.getParent().requestDisallowInterceptTouchEvent(true);row.setTranslationX(dx);row.setAlpha(Math.max(.4f,1-Math.abs(dx)/Math.max(1,row.getWidth())));}detector.onTouchEvent(event);if(event.getActionMasked()==MotionEvent.ACTION_UP){int direction=held[0]?0:NotificationSwipe.direction(dx,dy,dp(72));if(direction<0)dismiss(app);else if(direction>0)snooze(app,System.currentTimeMillis()+3600000,"for 1 hour");row.animate().translationX(0).alpha(1).setDuration(120).start();}else if(event.getActionMasked()==MotionEvent.ACTION_CANCEL)row.animate().translationX(0).alpha(1).setDuration(120).start();return true;});row.setAccessibilityDelegate(new View.AccessibilityDelegate(){public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(host,info);info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_DISMISS);}public boolean performAccessibilityAction(View host,int action,Bundle args){if(action==android.view.accessibility.AccessibilityNodeInfo.ACTION_DISMISS){dismiss(app);return true;}return super.performAccessibilityAction(host,action,args);}});}
 String receivedTime(long posted){
  if(posted<=0)return getString(R.string.notification_time_unavailable);
  String time=android.text.format.DateFormat.getTimeFormat(this).format(new Date(posted));
  if(android.text.format.DateUtils.isToday(posted))return time;
  return android.text.format.DateUtils.formatDateTime(this,posted,android.text.format.DateUtils.FORMAT_SHOW_DATE|android.text.format.DateUtils.FORMAT_ABBREV_MONTH)+" · "+time;
 }
 @Override void showMenu(){
  String anchor=null;int top=0;if(list!=null&&!rows.isEmpty()){int first=list.getFirstVisiblePosition();if(first<rows.size())anchor=rows.get(first).pkg;if(list.getChildCount()>0)top=list.getChildAt(0).getTop();}
  badgeUpdates.clear();rows=choices();boolean eInk=TabletAppearance.eInk(this);int width=panelWidth();int rowHeight=Math.max(dp(1)+1,(panelHeight()-dp(28)-dp(HEADER_HEIGHT)-dp(13)-dp(24))/4);
  LinearLayout card=cardShell();
  if(snoozeTarget!=null&&NotificationTracker.count(snoozeTarget.pkg)==0){snoozeTarget=null;customTime=null;}
  if(snoozeTarget!=null){
   addBack(card,"Notifications");
   if(customTime!=null)customSnoozePicker(card,snoozeTarget);else snoozePicker(card,snoozeTarget);
   displayCard(card,width);return;
  }
  addNavigation(card);
  list=new ListView(this);list.setId(android.R.id.list);list.setDivider(new android.graphics.drawable.ColorDrawable(0x303f4e56));list.setDividerHeight(dp(1));list.setVerticalScrollBarEnabled(true);list.setOverScrollMode(View.OVER_SCROLL_NEVER);list.setClipToPadding(true);list.setContentDescription("Notification apps. Scroll up or down for more.");
  list.setAdapter(new BaseAdapter(){public int getCount(){return rows.size();}public Object getItem(int position){return rows.get(position);}public long getItemId(int position){return rows.get(position).pkg.hashCode();}
   public View getView(int position,View recycled,ViewGroup parent){AppCatalog.Entry app=rows.get(position);NotificationLedger.Entry preview=NotificationTracker.previews.get(app.pkg);String heading=preview==null?"":preview.title;String body=preview==null?"":preview.body;
    LinearLayout row=new LinearLayout(NotificationsPanel.this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);int pad=eInk?dp(6):rowHeight<dp(58)?0:dp(4);row.setPadding(dp(4),pad,dp(4),pad);row.setMinimumHeight(eInk?rowHeight-dp(1):0);row.setLayoutParams(new AbsListView.LayoutParams(-1,eInk?ViewGroup.LayoutParams.WRAP_CONTENT:rowHeight-dp(1)));
    ImageView icon=new ImageView(NotificationsPanel.this);icon.setImageBitmap(ThemedIcons.render(NotificationsPanel.this,app.pkg,dp(48)));row.addView(badgeIcon(icon,dp(48),()->NotificationTracker.count(app.pkg)),new LinearLayout.LayoutParams(dp(48),dp(48)));
    LinearLayout words=new LinearLayout(NotificationsPanel.this);words.setOrientation(LinearLayout.VERTICAL);LinearLayout.LayoutParams wordsLayout=new LinearLayout.LayoutParams(0,-2,1);wordsLayout.leftMargin=dp(12);row.addView(words,wordsLayout);
    LinearLayout metadata=new LinearLayout(NotificationsPanel.this);metadata.setGravity(Gravity.CENTER_VERTICAL);words.addView(metadata);
    TextView name=label(app.label,11,0xffaebbc2);name.setMaxLines(1);metadata.addView(name,new LinearLayout.LayoutParams(0,-2,1));
    String received=receivedTime(preview==null?NotificationTracker.receivedTimes.getOrDefault(app.pkg,0L):preview.posted);
    TextView time=label(received,11,0xffaebbc2);time.setTag("notification-received-time");time.setSingleLine(true);time.setPadding(dp(6),0,0,0);metadata.addView(time);
    if(!heading.isEmpty()&&!heading.equals(app.label)){TextView subject=label(heading,13,0xfff0f3f5);subject.setTypeface(null,Typeface.BOLD);subject.setMaxLines(1);words.addView(subject);}
    TextView message=label(body.isEmpty()?"Open app to view notifications.":body,13,0xffd4dce1);message.setMaxLines(2);words.addView(message);
    rowGestures(row,app,preview);row.setContentDescription(app.label+", "+NotificationTracker.count(app.pkg)+" notifications. "+heading+". "+body+". "+getString(R.string.notification_received,received));return row;
   }});
  list.setOnItemClickListener((parent,view,position,id)->view.performClick());
  list.setOnScrollListener(new AbsListView.OnScrollListener(){public void onScroll(AbsListView v,int first,int visible,int total){}public void onScrollStateChanged(AbsListView v,int state){if(!eInk&&state==SCROLL_STATE_IDLE&&v.getChildCount()>0){int offset=v.getChildAt(0).getTop();if(offset!=0){int position=v.getFirstVisiblePosition()+(Math.abs(offset)>rowHeight/2?1:0);list.smoothScrollToPositionFromTop(Math.min(rows.size()-1,position),0,120);}}}});
  int visibleRows=4;card.addView(list,eInk&&!rows.isEmpty()?new LinearLayout.LayoutParams(-1,0,1):new LinearLayout.LayoutParams(-1,Math.max(0,Math.min(rows.size(),visibleRows)*rowHeight-dp(1))));
  if(rows.isEmpty()){TextView empty=label(emptyMessage(),13,0xffb9c6cc);empty.setPadding(dp(8),dp(20),dp(8),dp(20));card.addView(empty);}
  else {TextView hint=label(rows.size()>visibleRows?"Scroll for more · Hold for snooze options":"← Dismiss · Snooze → · Hold for options",10,0xff9baeb5);hint.setGravity(Gravity.CENTER);card.addView(hint,new LinearLayout.LayoutParams(-1,dp(24)));}
  displayCard(card,width);
  if(anchor!=null)for(int i=0;i<rows.size();i++)if(rows.get(i).pkg.equals(anchor)){list.setSelectionFromTop(i,top);break;}
 }
 @Override void updateBadges(){if(snoozeTarget!=null&&NotificationTracker.count(snoozeTarget.pkg)>0)return;showMenu();}
}
