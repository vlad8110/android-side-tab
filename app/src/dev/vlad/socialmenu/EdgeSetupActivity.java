package dev.vlad.socialmenu;
import android.app.Activity;import android.content.Intent;import android.os.Bundle;import android.provider.Settings;import android.net.Uri;
public final class EdgeSetupActivity extends Activity {
 boolean requested;
 public void onCreate(Bundle state){super.onCreate(state);}
 public void onResume(){super.onResume();if(Settings.canDrawOverlays(this)){startForegroundService(new Intent(this,EdgeTabService.class));finish();}else if(!requested){requested=true;startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}else finish();}
}
