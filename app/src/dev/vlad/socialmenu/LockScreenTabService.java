package dev.vlad.socialmenu;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.*;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

/** Supplies the lock-screen overlay token and optional passive hold detection. */
public final class LockScreenTabService extends AccessibilityService {
 static java.lang.ref.WeakReference<LockScreenTabService> connected=new java.lang.ref.WeakReference<>(null);
 private final VolumeDownHold hold=new VolumeDownHold(this::openSearch);
 private boolean openSearch(){
  if(EdgeTabService.running.get()==null||!EdgeTabService.keepAppVisible(this)
     ||!MenuActivity.visibleCards.isEmpty()||getSystemService(android.app.KeyguardManager.class).isKeyguardLocked()
     ||!getSystemService(android.os.PowerManager.class).isInteractive())return false;
  // Only use the foreground handoff when Android requires it for opt-in location.
  if(SuggestionArea.enabled(this)){
   try{
    startActivity(new Intent(this,SearchMenuActivity.class).setAction(SearchMenuActivity.FROM_HOLD)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_NO_ANIMATION));
    return true;
   }catch(SecurityException|ActivityNotFoundException ignored){/* Fall back to local time. */}
  }
  return EdgeTabService.openButton(SearchMenuActivity.class,RockerKey.DOWN);
 }
 static boolean holdEnabled(Context context){
  return context.getSharedPreferences("button-options",0).getBoolean("hold-search",false);
 }
 static void setHoldEnabled(Context context,boolean enabled){
  context.getSharedPreferences("button-options",0).edit().putBoolean("hold-search",enabled).apply();
  LockScreenTabService service=connected.get();
  if(service!=null)service.configureKeys();
 }
 private void configureKeys(){
  hold.reset();
  AccessibilityServiceInfo info=getServiceInfo();
  if(info==null)return;
  if(holdEnabled(this))info.flags|=AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
  else info.flags&=~AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
  setServiceInfo(info);
 }
 static boolean duplicateSearch(){
  LockScreenTabService service=connected.get();
  return service!=null&&service.hold.alreadyOpened();
 }
 @Override protected boolean onKeyEvent(KeyEvent event){
  if(event.getKeyCode()==KeyEvent.KEYCODE_VOLUME_DOWN&&holdEnabled(this)){
   if(event.getAction()==KeyEvent.ACTION_UP||
      (EdgeTabService.running.get()!=null&&!getSystemService(android.app.KeyguardManager.class).isKeyguardLocked()
       &&getSystemService(android.os.PowerManager.class).isInteractive()))hold.event(event);
  }
  return false;
 }
 @Override public void onServiceConnected(){connected=new java.lang.ref.WeakReference<>(this);configureKeys();EdgeTabService tab=EdgeTabService.running.get();if(tab!=null)tab.refreshVisibility();}
 @Override public void onAccessibilityEvent(AccessibilityEvent event){}
 @Override public void onInterrupt(){hold.reset();}
 @Override public boolean onUnbind(Intent intent){hold.reset();if(connected.get()==this)connected.clear();EdgeTabService tab=EdgeTabService.running.get();if(tab!=null)tab.updateVisibility();return super.onUnbind(intent);}
}
