package dev.vlad.socialmenu;
import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;

/** Supplies an overlay token only; does not inspect windows or perform actions. */
public final class LockScreenTabService extends AccessibilityService {
 static java.lang.ref.WeakReference<LockScreenTabService> connected=new java.lang.ref.WeakReference<>(null);
 @Override public void onServiceConnected(){connected=new java.lang.ref.WeakReference<>(this);EdgeTabService tab=EdgeTabService.running.get();if(tab!=null)tab.refreshVisibility();}
 @Override public void onAccessibilityEvent(AccessibilityEvent event){}
 @Override public void onInterrupt(){}
 @Override public boolean onUnbind(Intent intent){if(connected.get()==this)connected.clear();EdgeTabService tab=EdgeTabService.running.get();if(tab!=null)tab.updateVisibility();return super.onUnbind(intent);}
}
