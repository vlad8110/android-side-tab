package dev.vlad.cardnotificationtest;
import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

// Only a real tap action can reach this private activity.
public final class MessageActivity extends Activity {
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        TextView text=new TextView(this);
        text.setText("Message "+getIntent().getIntExtra("item",0));
        setContentView(text);
    }
}
