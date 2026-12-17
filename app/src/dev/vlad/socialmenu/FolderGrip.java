package dev.vlad.socialmenu;

import android.annotation.SuppressLint;
import android.view.*;
import android.widget.*;
import java.util.function.Consumer;

/** Drag a complete folder entry, including its actions. Only a completed drop changes storage. */
@SuppressLint("ViewConstructor") // Bound to the settings list at creation.
final class FolderGrip extends ImageView {
    private final ScrollView scroll;
    private final LinearLayout list;
    private final View item;
    private final Consumer<String> move;
    private final int slop, edge, step;
    private final int[] location=new int[2];
    private float startY, fingerY;
    private int startScroll, destination;
    private boolean tracking,dragging;

    FolderGrip(TabletSetupActivity owner,ScrollView scroll,LinearLayout list,View item,Consumer<String> move){
        super(owner);
        this.scroll=scroll;
        this.list=list;
        this.item=item;
        this.move=move;
        slop=ViewConfiguration.get(owner).getScaledTouchSlop();
        edge=owner.dp(40);
        step=owner.dp(7);
        setImageResource(R.drawable.setup_grip);
        int pad=owner.dp(12);
        setPadding(pad,pad,pad,pad);
        setBackgroundResource(android.R.drawable.list_selector_background);
        setFocusable(true);
    }

    @Override public boolean onTouchEvent(MotionEvent event){
        if(event.getActionMasked()==MotionEvent.ACTION_DOWN)tracking=true;
        if(!tracking)return false;
        fingerY=event.getRawY();
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                startY=fingerY;
                startScroll=scroll.getScrollY();
                getParent().requestDisallowInterceptTouchEvent(true);
                setPressed(true);
                return true;
            case MotionEvent.ACTION_MOVE:
                if(!dragging&&Math.abs(fingerY-startY)>slop){
                    dragging=true;
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    item.setTranslationZ(step);
                    item.setBackgroundColor(0xff30454b);
                }
                if(dragging)position();
                return true;
            case MotionEvent.ACTION_UP:
                if(dragging){
                    position();
                    View target=list.getChildAt(destination);
                    reset();
                    if(target!=item)move.accept((String)target.getTag());
                }else{
                    reset();
                    performClick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_POINTER_DOWN:
                reset();
                return false;
            default:return true;
        }
    }

    @Override public boolean performClick(){return super.performClick();}

    private void position(){
        float dy=fingerY-startY+scroll.getScrollY()-startScroll;
        dy=Math.max(-item.getTop(),Math.min(dy,list.getHeight()-item.getBottom()));
        item.setTranslationY(dy);
        int from=list.indexOfChild(item);
        destination=from;
        for(int i=0;i<list.getChildCount();i++){
            View other=list.getChildAt(i);
            if(other==item)continue;
            float middle=other.getTop()+other.getHeight()/2f;
            boolean before=i<from&&item.getTop()+dy<middle;
            boolean after=i>from&&item.getBottom()+dy>middle;
            if(before)destination=Math.min(destination,i);
            if(after)destination=i;
            other.setTranslationY(before?item.getHeight():after?-item.getHeight():0);
        }
        removeCallbacks(autoScroll);
        int direction=direction();
        if(direction!=0&&scroll.canScrollVertically(direction))postOnAnimation(autoScroll);
    }

    private int direction(){
        scroll.getLocationOnScreen(location);
        float y=fingerY-location[1];
        return y<edge?-1:y>scroll.getHeight()-edge?1:0;
    }

    private final Runnable autoScroll=this::scrollStep;
    private void scrollStep(){
        if(!dragging||!isAttachedToWindow())return;
        scroll.scrollBy(0,direction()*step);
        position();
    }

    private void reset(){
        removeCallbacks(autoScroll);
        tracking=false;
        setPressed(false);
        getParent().requestDisallowInterceptTouchEvent(false);
        if(!dragging)return;
        dragging=false;
        item.setTranslationZ(0);
        item.setBackground(null);
        for(int i=0;i<list.getChildCount();i++)list.getChildAt(i).setTranslationY(0);
    }
}
