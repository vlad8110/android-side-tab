package dev.vlad.socialmenu;

import android.annotation.SuppressLint;
import android.view.*;
import android.widget.*;

/** Horizontal card navigation; nested controls retain their own gestures. */
@SuppressLint("ViewConstructor") // All cards are created with their navigation owner.
final class SwipeCard extends LinearLayout {
    private final MenuPanel owner;
    private final int slop;
    private final int distance;
    private final boolean eInk;
    private boolean watching, claimed, atStripStart;
    private float startX, startY;

    SwipeCard(MenuPanel owner) {
        super(owner);
        this.owner = owner;
        eInk = TabletAppearance.eInk(owner);
        slop = ViewConfiguration.get(owner).getScaledTouchSlop();
        distance = owner.dp(48);
        setOrientation(VERTICAL);
    }

    @Override protected void dispatchDraw(android.graphics.Canvas canvas) {
        if (!eInk) {
            super.dispatchDraw(canvas);
            return;
        }
        int layer = canvas.saveLayer(0, 0, getWidth(), getHeight(), TabletAppearance.INK_PAINT);
        super.dispatchDraw(canvas);
        canvas.restoreToCount(layer);
    }

    private boolean ownsHorizontalGesture(View view, float x, float y) {
        if (view instanceof HorizontalScrollView) {
            atStripStart = !view.canScrollHorizontally(-1);
            return !atStripStart;
        }
        if (view instanceof NumberPicker || view instanceof EditText ||
                view instanceof DatePicker || view instanceof TimePicker ||
                (owner instanceof NotificationsPanel && view instanceof ListView)) return true;
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup)view;
        for (int i = group.getChildCount()-1; i >= 0; i--) {
            View child = group.getChildAt(i);
            float cx = x + group.getScrollX() - child.getX(), cy = y + group.getScrollY() - child.getY();
            if (child.getVisibility()==VISIBLE && cx>=0 && cy>=0 && cx<child.getWidth() && cy<child.getHeight())
                return ownsHorizontalGesture(child,cx,cy);
        }
        return false;
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            startX = event.getX();
            startY = event.getY();
            claimed = atStripStart = false;
            watching = !ownsHorizontalGesture(this,startX,startY);
        } else if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_CANCEL) {
            watching = false;
        }
        if (watching && (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_UP)) {
            float dx = event.getX()-startX, dy = event.getY()-startY;
            int direction = NotificationSwipe.direction(dx,dy,slop);
            if (!claimed) {
                if ((atStripStart && dx < -slop) || (Math.abs(dy)>slop && direction==0) ||
                        event.getEventTime()-event.getDownTime()>=ViewConfiguration.getLongPressTimeout()) watching=false;
                else if (direction!=0 && (direction>0 || owner.canSwipeToNotifications())) {
                    // Cancel any pressed tile before it can launch an app on finger-up.
                    MotionEvent cancel=MotionEvent.obtain(event);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    super.dispatchTouchEvent(cancel);
                    cancel.recycle();
                    claimed=true;
                }
            }
            if (claimed && action==MotionEvent.ACTION_UP) {
                int swipe=NotificationSwipe.direction(dx,dy,distance);
                if (swipe>0) owner.swipeRight();
                else if (swipe<0 && owner.canSwipeToNotifications()) owner.open(NotificationsMenuActivity.class);
            }
        }
        return claimed || super.dispatchTouchEvent(event);
    }
}
