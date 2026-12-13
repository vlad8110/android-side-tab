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
 private final ButtonReceiver buttons=new ButtonReceiver();
 static boolean keepAppVisible(Context context){
  return context.getSharedPreferences("appearance",0).getBoolean("keep-app-visible",true);
 }
 static boolean openButton(Class<?> screen){
  EdgeTabService service=running.get();
  if(service==null || service.handle==null || !keepAppVisible(service)
      || !Settings.canDrawOverlays(service) || !MenuActivity.visibleCards.isEmpty()
      || service.getSystemService(KeyguardManager.class).isKeyguardLocked()
      || !service.getSystemService(PowerManager.class).isInteractive())return false;
  if(service.floating!=null && service.floating.isShowing()){
   service.floating.navigate(screen);
  }else{
   service.showFloating(screen,null);
  }
  return service.floating!=null && service.floating.isShowing();
 }
 void openShortcuts(){
  if(getSystemService(KeyguardManager.class).isKeyguardLocked()){
   startActivity(new Intent(this,UnlockShortcutsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  }else if(keepAppVisible(this)){
   showFloating(ShortcutMenuActivity.class,null);
  }else{
   startActivity(new Intent(this,ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  }
 }
 private void showFloating(Class<?> screen,Bundle state){
  if(floating!=null||!Settings.canDrawOverlays(this)||getSystemService(KeyguardManager.class).isKeyguardLocked())return;
  try{
   Display display=getSystemService(android.hardware.display.DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
   Context context=createWindowContext(display,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,null);
   FloatingPanel overlay=new FloatingPanel(context);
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
 protected void dump(java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){out.println("enabled="+getSharedPreferences("edge-tab",0).getBoolean("enabled",false)+" locked="+((KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked()+" awake="+((PowerManager)getSystemService(POWER_SERVICE)).isInteractive()+" temporaryHidden="+temporarilyHidden+" cards="+MenuActivity.visibleCards.size()+" accessibilityOverlay="+lockscreenOverlay+" handle="+(handle==null?"none":handle.getVisibility()));}
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();RecentApps.refresh(this,null);WallpaperSource.request(this,false);running=new java.lang.ref.WeakReference<>(this);manager=(WindowManager)getSystemService(WINDOW_SERVICE);NotificationManager notifications=getSystemService(NotificationManager.class);notifications.createNotificationChannel(new NotificationChannel("edge-tab","Shortcut edge tab",NotificationManager.IMPORTANCE_LOW));PendingIntent open=PendingIntent.getService(this,0,new Intent(this,EdgeTabService.class).setAction("open-card"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,EdgeTabService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);Notification n=new Notification.Builder(this,"edge-tab").setSmallIcon(android.R.drawable.ic_menu_more).setContentTitle("Shortcut tab is on").setContentText("Tap the right edge for your shortcuts").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Hide tab",stop).build()).build();startForeground(81,n);
  buttons.register(this);
  IntentFilter filter=new IntentFilter();filter.addAction(Intent.ACTION_SCREEN_OFF);filter.addAction(Intent.ACTION_SCREEN_ON);filter.addAction(Intent.ACTION_USER_PRESENT);registerReceiver(state,filter,Context.RECEIVER_NOT_EXPORTED);registered=true;
 }
 public int onStartCommand(Intent intent,int flags,int id){if(intent!=null&&"stop".equals(intent.getAction())){getSharedPreferences("edge-tab",0).edit().putBoolean("enabled",false).apply();stopSelf();return START_NOT_STICKY;}if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}getSharedPreferences("edge-tab",0).edit().putBoolean("enabled",true).apply();if(handle==null)attach();else if(intent!=null&&"raise".equals(intent.getAction())){manager.removeViewImmediate(handle);manager.addView(handle,layout);}if(intent!=null&&"hide-temporarily".equals(intent.getAction())){temporarilyHidden=true;handler.removeCallbacks(resume);handler.postDelayed(resume,1800);}if(intent!=null&&"open-card".equals(intent.getAction()))showFloating(ShortcutMenuActivity.class,null);refreshVisibility();return START_STICKY;}
 void limits(){android.graphics.Rect bounds=manager.getMaximumWindowMetrics().getBounds();android.graphics.Insets insets=manager.getMaximumWindowMetrics().getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());minY=insets.top+dp(12);maxY=Math.max(minY,bounds.height()-insets.bottom-dp(76));}
 void attach(){LockScreenTabService access=LockScreenTabService.connected.get();lockscreenOverlay=((KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked()&&access!=null;manager=(WindowManager)(lockscreenOverlay?access:this).getSystemService(WINDOW_SERVICE);handle=new View(this){Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);protected void onDraw(Canvas canvas){float w=getWidth(),h=getHeight(),left=w-dp(18);boolean mono=TabletAppearance.monochrome(EdgeTabService.this),alerts=NotificationTracker.hasCardAlerts(EdgeTabService.this);paint.setStyle(Paint.Style.FILL);paint.setColor(mono?Color.WHITE:0x5579888d);canvas.drawRoundRect(left+dp(2),0,w+dp(10),h,dp(10),dp(10),paint);if(mono){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(1));paint.setColor(Color.BLACK);canvas.drawRoundRect(left+dp(2),0,w+dp(10),h,dp(10),dp(10),paint);paint.setStyle(Paint.Style.FILL);}paint.setColor(mono?(alerts?Color.BLACK:0xff888888):(alerts?0xffef4d56:0xaac4d0d4));canvas.drawRoundRect(w-dp(mono&&alerts?11:10),dp(16),w-dp(mono&&alerts?7:8),h-dp(16),dp(1),dp(1),paint);}protected void onSizeChanged(int w,int h,int oldW,int oldH){super.onSizeChanged(w,h,oldW,oldH);setSystemGestureExclusionRects(java.util.Collections.singletonList(new Rect(0,0,w,h)));}};handle.setContentDescription("Shortcut edge tab");handle.setClickable(true);handle.setFocusable(false);handle.setOnClickListener(v->openShortcuts());layout=new WindowManager.LayoutParams(dp(32),dp(64),lockscreenOverlay?WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY:WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);layout.setFitInsetsTypes(0);layout.gravity=Gravity.END|Gravity.TOP;layout.x=0;layout.setTitle("Shortcut edge tab");limits();layout.y=EdgePosition.y(getSharedPreferences("edge-tab",0).getFloat("position",.5f),minY,maxY);
  handle.setOnTouchListener(new View.OnTouchListener(){float downY,downX;int startY;boolean moved;public boolean onTouch(View view,android.view.MotionEvent event){switch(event.getActionMasked()){case MotionEvent.ACTION_DOWN:downY=event.getRawY();downX=event.getRawX();startY=layout.y;moved=false;return true;case MotionEvent.ACTION_MOVE:if(EdgeTouch.isDrag(event.getRawX()-downX,event.getRawY()-downY,dp(14)))moved=true;if(moved){limits();layout.y=EdgePosition.clamp(startY+Math.round(event.getRawY()-downY),minY,maxY);manager.updateViewLayout(handle,layout);}return true;case MotionEvent.ACTION_UP:if(moved)getSharedPreferences("edge-tab",0).edit().putFloat("position",EdgePosition.fraction(layout.y,minY,maxY)).apply();else if(EdgeTouch.isTap(event.getRawX()-downX,event.getRawY()-downY,dp(14),dp(24)))view.performClick();return true;case MotionEvent.ACTION_CANCEL:return true;default:return false;}}});manager.addView(handle,layout);
 }
 void updateVisibility(){if(handle==null)return;boolean locked=((KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked();boolean awake=((PowerManager)getSystemService(POWER_SERVICE)).isInteractive();if(locked||!awake||!MenuActivity.visibleCards.isEmpty())dismissFloating();boolean useAccess=locked&&LockScreenTabService.connected.get()!=null;if(useAccess!=lockscreenOverlay){manager.removeViewImmediate(handle);handle=null;attach();}handle.setVisibility((!locked||lockscreenOverlay)&&awake&&floating==null&&!temporarilyHidden&&MenuActivity.visibleCards.isEmpty()?View.VISIBLE:View.GONE);}
 public void onConfigurationChanged(Configuration configuration){super.onConfigurationChanged(configuration);WallpaperSource.request(this,true);
  if(floating!=null&&floating.isShowing()){
   Bundle saved=new Bundle();
   Class<?> screen=floating.saveScreen(saved);
   dismissFloating();showFloating(screen,saved);
  }
  refreshPosition();}
 void refreshPosition(){if(handle!=null){limits();layout.y=EdgePosition.y(getSharedPreferences("edge-tab",0).getFloat("position",.5f),minY,maxY);manager.updateViewLayout(handle,layout);updateVisibility();}}
 public void onDestroy(){dismissFloating();if(running.get()==this)running.clear();handler.removeCallbacksAndMessages(null);if(registered){unregisterReceiver(state);unregisterReceiver(buttons);}if(handle!=null){manager.removeView(handle);handle=null;}super.onDestroy();}
}
