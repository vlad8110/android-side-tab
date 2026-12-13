package dev.vlad.socialmenu;
import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

/** The platform alone decides whether credentials are needed. */
public final class UnlockShortcutsActivity extends Activity {
 boolean requested,opened;
 @Override public void onCreate(Bundle state){super.onCreate(state);setShowWhenLocked(true);}
 @Override public void onResume(){super.onResume();if(requested)return;requested=true;
  KeyguardManager keyguard=getSystemService(KeyguardManager.class);
  if(!keyguard.isKeyguardLocked()){open();return;}
  keyguard.requestDismissKeyguard(this,new KeyguardManager.KeyguardDismissCallback(){
   @Override public void onDismissSucceeded(){open();}
   @Override public void onDismissCancelled(){finish();}
   @Override public void onDismissError(){Toast.makeText(UnlockShortcutsActivity.this,"Unlock your phone to open shortcuts",Toast.LENGTH_SHORT).show();finish();}
  });
 }
 void open(){if(opened||isFinishing()||isDestroyed())return;opened=true;
  EdgeTabService service=EdgeTabService.running.get();
  if(service!=null&&!getSystemService(KeyguardManager.class).isKeyguardLocked())service.openShortcuts();
  else if(!getSystemService(KeyguardManager.class).isKeyguardLocked())startActivity(new Intent(this,ShortcutMenuActivity.class));
  finish();}
}
