package dev.vlad.cardnotificationtest;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private TextView screen;
    private int resumes;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        screen = new TextView(this);
        screen.setText("Notification fixture");
        setContentView(screen);
    }

    @Override protected void onResume() {
        super.onResume();
        // A brief pause/resume cycle must be detectable even if the same Activity returns.
        screen.setBackgroundColor(0xff184450 + (++resumes % 64));
    }
}
