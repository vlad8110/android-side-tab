package dev.vlad.socialmenu;
import android.content.*;
import android.service.notification.NotificationListenerService;
public final class NotificationWakeReceiver extends BroadcastReceiver {
 static void wake(Context context){NotificationTracker service=NotificationTracker.running.get();if(service!=null&&service.connected)service.handler.post(()->service.publish());else NotificationListenerService.requestRebind(new ComponentName(context,NotificationTracker.class));}
 public void onReceive(Context context,Intent intent){wake(context);}
}
