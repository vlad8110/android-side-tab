package dev.vlad.socialmenu;
import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
public final class EdgeTabService extends Service {
 static java.lang.ref.WeakReference<EdgeTabService> running=new java.lang.ref.WeakReference<>(null);
 private FloatingPanel floating;
 private boolean stopped;
 private final ButtonReceiver buttons=new ButtonReceiver();
 static boolean keepAppVisible(Context context){
  return context.getSharedPreferences("appearance",0).getBoolean("keep-app-visible",true);
 }
 static boolean openButton(Class<?> screen,RockerKey key){
  EdgeTabService service=running.get();
  if(service==null || service.handle==null || !keepAppVisible(service)
      || !Settings.canDrawOverlays(service) || !MenuActivity.visibleCards.isEmpty()
      || service.getSystemService(KeyguardManager.class).isKeyguardLocked()
      || !service.getSystemService(PowerManager.class).isInteractive())return false;
  // A repeated Search request must leave the existing field, IME, scroll
  // position and rocker alone, even if the external action arrives very late.
  if(screen==SearchMenuActivity.class && service.floating!=null && service.floating.showingSearch())return true;
  if(service.floating!=null && service.floating.isRetracting())service.dismissFloating();
  if(service.floating!=null && service.floating.isShowing()){
   service.floating.navigate(screen);
  }else{
   service.showFloating(screen,null);
  }
  if(service.floating==null || !service.floating.isShowing())return false;
  if(key!=null)service.floating.showTriggerPulse(key);
  return true;
 }
 static final String ALERTS_FIRST="alerts-first";
 static Class<?> edgeDestination(Context context){
  return context.getSharedPreferences("appearance",0).getBoolean(ALERTS_FIRST,true)
      && NotificationTracker.hasCardAlerts(context)?NotificationsMenuActivity.class:ShortcutMenuActivity.class;
 }
 static Intent edgeActivity(Context context){
  return new Intent(context,edgeDestination(context)).setAction(MenuActivity.PREVIEW).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
 }
 void openShortcuts(){
  if(getSystemService(KeyguardManager.class).isKeyguardLocked()){
   startActivity(new Intent(this,UnlockShortcutsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  }else if(keepAppVisible(this)){
   showFloating(edgeDestination(this),null);
  }else{
   startActivity(edgeActivity(this));
  }
 }
 private void showFloating(Class<?> screen,Bundle state){
  if(floating!=null||!Settings.canDrawOverlays(this)||getSystemService(KeyguardManager.class).isKeyguardLocked())return;
  try{
   Display display=getSystemService(android.hardware.display.DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
   Context context=createWindowContext(display,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,null);
   FloatingPanel overlay=new FloatingPanel(context,layout.y);
   overlay.setOnDismissListener(dialog->{
    if(floating==overlay){floating=null;updateVisibility();}
   });
   floating=overlay;
   overlay.open(screen,state);
   updateVisibility();
  }catch(WindowManager.BadTokenException|WindowManager.InvalidDisplayException|SecurityException denied){
   dismissFloating();
   android.widget.Toast.makeText(this,"Cannot show the card. Check Display over other apps in setup.",android.widget.Toast.LENGTH_LONG).show();
  }
 }
 void foldersChanged(){
  dismissFloating();
  updateVisibility();
 }
 private void dismissFloating(){
  if(floating!=null){floating.dismiss();floating=null;}
 }
 final Runnable cardUpdate=()->updateVisibility();
 static void notificationCountsChanged(){EdgeTabService service=running.get();if(service!=null){if(service.handle!=null)service.handle.invalidate();if(service.floating!=null)service.floating.refreshBadges();}}
 static void cardsChanged(){EdgeTabService service=running.get();if(service!=null){service.handler.removeCallbacks(service.cardUpdate);service.handler.postDelayed(service.cardUpdate,60);}}
 WindowManager manager;View handle;WindowManager.LayoutParams layout;int minY,maxY;final Handler handler=new Handler(Looper.getMainLooper());boolean registered;boolean temporarilyHidden;boolean lockscreenOverlay;
 int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
 final Runnable visibilityCheck=new Runnable(){public void run(){updateVisibility();if(((PowerManager)getSystemService(POWER_SERVICE)).isInteractive())handler.postDelayed(this,1000);}};
 void refreshVisibility(){handler.removeCallbacks(visibilityCheck);handler.post(visibilityCheck);}
 final BroadcastReceiver state=new BroadcastReceiver(){public void onReceive(Context c,Intent i){refreshVisibility();if(Intent.ACTION_USER_PRESENT.equals(i.getAction()))RecentApps.refresh(EdgeTabService.this,null);}};
 final Runnable resume=()->{temporarilyHidden=false;updateVisibility();};
 protected void dump(java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){out.println("enabled="+getSharedPreferences("edge-tab",0).getBoolean("enabled",false)+" locked="+((KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked()+" awake="+((PowerManager)getSystemService(POWER_SERVICE)).isInteractive()+" temporaryHidden="+temporarilyHidden+" cards="+MenuActivity.visibleCards.size()+" accessibilityOverlay="+lockscreenOverlay+" drawer="+(floating==null?"closed":floating.isRetracting()?"retracting":"open")+" attached="+(handle!=null&&handle.isAttachedToWindow())+" handle="+(handle==null?"none":handle.getVisibility()));}
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();RecentApps.refresh(this,null);WallpaperSource.request(this);running=new java.lang.ref.WeakReference<>(this);manager=(WindowManager)getSystemService(WINDOW_SERVICE);NotificationManager notifications=getSystemService(NotificationManager.class);notifications.createNotificationChannel(new NotificationChannel("edge-tab","Shortcut edge tab",NotificationManager.IMPORTANCE_LOW));PendingIntent open=PendingIntent.getService(this,0,new Intent(this,EdgeTabService.class).setAction("open-card"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,EdgeTabService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);Notification n=new Notification.Builder(this,"edge-tab").setSmallIcon(android.R.drawable.ic_menu_more).setContentTitle("Shortcut tab is on").setContentText("Tap the right edge for your shortcuts").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Stop side tab",stop).build()).build();startForeground(81,n);
  buttons.register(this);
  IntentFilter filter=new IntentFilter();filter.addAction(Intent.ACTION_SCREEN_OFF);filter.addAction(Intent.ACTION_SCREEN_ON);filter.addAction(Intent.ACTION_USER_PRESENT);registerReceiver(state,filter,Context.RECEIVER_NOT_EXPORTED);registered=true;
 }
 public int onStartCommand(Intent intent,int flags,int id){if(intent!=null&&"stop".equals(intent.getAction())){NotificationTracker.setEnabled(this,false);stopSelf();return START_NOT_STICKY;}if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}NotificationTracker.setEnabled(this,true);if(intent!=null&&"raise".equals(intent.getAction()))detachHandle();ensureHandle();if(intent!=null&&"hide-temporarily".equals(intent.getAction())){temporarilyHidden=true;handler.removeCallbacks(resume);handler.postDelayed(resume,1800);}if(intent!=null&&"open-card".equals(intent.getAction()))showFloating(ShortcutMenuActivity.class,null);refreshVisibility();return START_STICKY;}
 void limits(){android.graphics.Rect bounds=manager.getMaximumWindowMetrics().getBounds();android.graphics.Insets insets=manager.getMaximumWindowMetrics().getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());minY=insets.top+dp(12);maxY=Math.max(minY,bounds.height()-insets.bottom-dp(76));}
 void attach(){LockScreenTabService access=LockScreenTabService.connected.get();lockscreenOverlay=((KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked()&&access!=null;manager=(WindowManager)(lockscreenOverlay?access:this).getSystemService(WINDOW_SERVICE);handle=new EdgeHandle(this);handle.setContentDescription("Shortcut edge tab");handle.setClickable(true);handle.setFocusable(false);handle.setOnClickListener(v->openShortcuts());layout=new WindowManager.LayoutParams(dp(32),dp(64),lockscreenOverlay?WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY:WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);layout.setFitInsetsTypes(0);layout.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;layout.gravity=EdgeHandle.DOCK_EDGE|Gravity.TOP;layout.x=0;layout.setTitle("Shortcut edge tab");limits();layout.y=EdgePosition.y(getSharedPreferences("edge-tab",0).getFloat("position",.5f),minY,maxY);
  handle.setOnTouchListener(new View.OnTouchListener(){float downY,downX;int startY;boolean moved;public boolean onTouch(View view,android.view.MotionEvent event){switch(event.getActionMasked()){case MotionEvent.ACTION_DOWN:downY=event.getRawY();downX=event.getRawX();startY=layout.y;moved=false;return true;case MotionEvent.ACTION_MOVE:if(EdgeTouch.isDrag(event.getRawX()-downX,event.getRawY()-downY,dp(14)))moved=true;if(moved){limits();layout.y=EdgePosition.clamp(startY+Math.round(event.getRawY()-downY),minY,maxY);manager.updateViewLayout(handle,layout);}return true;case MotionEvent.ACTION_UP:if(moved)getSharedPreferences("edge-tab",0).edit().putFloat("position",EdgePosition.fraction(layout.y,minY,maxY)).apply();else if(EdgeTouch.isTap(event.getRawX()-downX,event.getRawY()-downY,dp(14),dp(24)))view.performClick();return true;case MotionEvent.ACTION_CANCEL:return true;default:return false;}}});manager.addView(handle,layout);
 }
 private void detachHandle(){
  if(handle!=null&&handle.getParent()!=null){
   try{manager.removeViewImmediate(handle);}catch(IllegalArgumentException alreadyRemoved){/* Window lost during a display transition. */}
  }
  handle=null;
 }
 private boolean ensureHandle(){
  if(stopped)return false;
  boolean locked=getSystemService(KeyguardManager.class).isKeyguardLocked();
  boolean useAccess=locked&&LockScreenTabService.connected.get()!=null;
  // WindowManager can detach an overlay independently of the service. A non-null
  // View alone does not mean there is still a window on the active display.
  if(handle!=null&&handle.getParent()!=null&&lockscreenOverlay==useAccess)return true;
  detachHandle();
  if(!Settings.canDrawOverlays(this))return false;
  try{attach();return true;}
  catch(WindowManager.BadTokenException|WindowManager.InvalidDisplayException|SecurityException transientFailure){
   detachHandle();return false; // Retry on the next screen/visibility check.
  }
 }
 void updateVisibility(){
  boolean locked=getSystemService(KeyguardManager.class).isKeyguardLocked();
  boolean awake=getSystemService(PowerManager.class).isInteractive();
  if(locked||!awake||!MenuActivity.visibleCards.isEmpty()||
      (floating!=null&&!floating.isShowing()))dismissFloating();
  if(!awake){if(handle!=null)handle.setVisibility(View.GONE);return;}
  if(!ensureHandle())return;
  handle.setVisibility((!locked||lockscreenOverlay)&&floating==null&&!temporarilyHidden
      &&MenuActivity.visibleCards.isEmpty()?View.VISIBLE:View.GONE);
 }
 public void onConfigurationChanged(Configuration configuration){super.onConfigurationChanged(configuration);
  refreshAppearance();}
 void refreshAppearance(){
  if(handle!=null)handle.invalidate();
  if(floating!=null&&floating.isRetracting())dismissFloating();
  if(floating!=null&&floating.isShowing()){
   Bundle saved=new Bundle();
   Class<?> screen=floating.saveScreen(saved);
   dismissFloating();refreshPosition();showFloating(screen,saved);
  }
  refreshPosition();}
 void refreshPosition(){
  if(!ensureHandle())return;
  limits();
  layout.width=dp(32);layout.height=dp(64);
  layout.y=EdgePosition.y(getSharedPreferences("edge-tab",0).getFloat("position",.5f),minY,maxY);
  manager.updateViewLayout(handle,layout);
  updateVisibility();
 }
 public void onDestroy(){stopped=true;dismissFloating();if(running.get()==this)running.clear();handler.removeCallbacksAndMessages(null);if(registered){unregisterReceiver(state);unregisterReceiver(buttons);}detachHandle();super.onDestroy();}
}
