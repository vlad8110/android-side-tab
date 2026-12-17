package dev.vlad.cardnotificationtest;

public final class QuickView extends android.app.Activity {
    @Override public void onCreate(android.os.Bundle state) {
        super.onCreate(state);
        android.widget.TextView screen=new android.widget.TextView(this);
        screen.setText("Quick view opened");
        setContentView(screen);
    }
}
