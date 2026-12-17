package dev.vlad.socialmenu;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import java.util.function.BooleanSupplier;

/** Observe the initial down and the matching release. Never consume a key. */
final class VolumeDownHold {
    private static final long HOLD_MS=350;
    // MacroDroid can launch after Android delivers key-up. Protect a card the
    // user has already closed or left. The next physical press resets this.
    private static final long RELEASE_GRACE_MS=2000;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final BooleanSupplier open;
    private long down=-1,ignoreUntil;
    private boolean launched;
    VolumeDownHold(BooleanSupplier open){this.open=open;}

    private final Runnable fire=this::activate;
    private void activate(){
        if(down>=0&&!launched)launched=open.getAsBoolean();
    }
    void event(KeyEvent event){
        if(event.getKeyCode()!=KeyEvent.KEYCODE_VOLUME_DOWN)return;
        if(event.getAction()==KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0){
            reset();
            down=event.getDownTime();
            main.postAtTime(fire,down+HOLD_MS);
        }else if(event.getAction()==KeyEvent.ACTION_UP&&event.getDownTime()==down){
            main.removeCallbacks(fire);
            if(launched)ignoreUntil=SystemClock.uptimeMillis()+RELEASE_GRACE_MS;
            down=-1;
            launched=false;
        }
    }
    // MacroDroid can send its launch either during the press or just after release.
    boolean alreadyOpened(){
        main.removeCallbacks(fire);
        long now=SystemClock.uptimeMillis();
        return (launched&&now-down<15000)||now<ignoreUntil;
    }
    void reset(){
        main.removeCallbacks(fire);
        down=-1;
        ignoreUntil=0;
        launched=false;
    }
}
