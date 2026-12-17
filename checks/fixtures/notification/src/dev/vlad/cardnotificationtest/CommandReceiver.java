package dev.vlad.cardnotificationtest;
import android.app.*;import android.content.*;
/** Disposable-emulator fixture. The exported receiver is intentionally test-only. */
public final class CommandReceiver extends BroadcastReceiver {
 public void onReceive(Context context,Intent intent){NotificationManager manager=context.getSystemService(NotificationManager.class);manager.createNotificationChannel(new NotificationChannel("checks","Release checks",NotificationManager.IMPORTANCE_DEFAULT));int id=intent.getIntExtra("id",1);if("cancel".equals(intent.getStringExtra("mode"))){manager.cancel(id);return;}manager.notify(id,new Notification.Builder(context,"checks").setContentIntent(PendingIntent.getActivity(context,id,
 new Intent(context,MessageActivity.class).putExtra("item",id),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Card notification test "+id).setContentText("Temporary verification alert").setGroup("release-checks").setNumber(intent.getIntExtra("number",1)).setOngoing(intent.getBooleanExtra("ongoing",false)).build());}
}
