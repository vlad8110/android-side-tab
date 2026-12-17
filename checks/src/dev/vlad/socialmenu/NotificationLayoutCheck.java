package dev.vlad.socialmenu;

import android.app.Instrumentation;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import java.util.*;

/** Text must fit inside its row, not merely exist in the view hierarchy. */
public final class NotificationLayoutCheck extends Instrumentation {
    String mode;
    void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    void main(Runnable task){final Throwable[] error={null};runOnMainSync(()->{try{task.run();}catch(Throwable e){error[0]=e;}});waitForIdleSync();if(error[0]!=null)throw new AssertionError(error[0]);}
    TextView text(View root,String value){
        if(root instanceof TextView&&value.contentEquals(((TextView)root).getText()))return (TextView)root;
        if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++){TextView found=text(((ViewGroup)root).getChildAt(i),value);if(found!=null)return found;}
        return null;
    }
    public void onCreate(Bundle args){super.onCreate(args);mode=args.getString("mode","layout");start();}
    public void onStart(){Bundle result=new Bundle();NotificationsMenuActivity card=null;try{
        boolean ink=!"regular".equals(mode)&&!"monochrome".equals(mode);
        getTargetContext().getSharedPreferences("appearance",0).edit().putBoolean("e-ink",ink).putBoolean("monochrome","monochrome".equals(mode)).commit();
        LinkedHashSet<String> installed=new LinkedHashSet<>();
        for(android.content.pm.ResolveInfo info:getTargetContext().getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0))
            if(!info.activityInfo.packageName.equals(getTargetContext().getPackageName()))installed.add(info.activityInfo.packageName);
        check(installed.size()>=6,"Six fixture apps required");
        Map<String,Integer> counts=new HashMap<>();Map<String,NotificationLedger.Entry> previews=new HashMap<>();
        Calendar received=Calendar.getInstance();received.set(Calendar.HOUR_OF_DAY,12);received.set(Calendar.MINUTE,34);received.set(Calendar.SECOND,0);received.set(Calendar.MILLISECOND,0);
        String body="A long notification body that wraps onto several lines, with enough detail to expose text clipping at the bottom of a fixed-height row.";
        int i=0;for(String pkg:installed){if(i==6)break;counts.put(pkg,1);previews.put(pkg,new NotificationLedger.Entry(new NotificationCounter.Item("layout-"+i,pkg,null,1,false,false),received.getTimeInMillis()-i*60000,"Notification subject "+i,body));i++;}
        NotificationTracker.counts=counts;NotificationTracker.previews=previews;
        card=(NotificationsMenuActivity)startActivitySync(new Intent(getTargetContext(),NotificationsMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));waitForIdleSync();
        NotificationsMenuActivity shown=card;
        main(()->{
            ListView list=shown.findViewById(android.R.id.list);check(list!=null&&list.getCount()==6,"Every notification app remains reachable");
            View row=list.getChildAt(0);check(row!=null,"First row is displayed");
            if("timestamp".equals(mode)){
                TextView time=row.findViewWithTag("notification-received-time");
                check(time!=null,"Each notification preview must display its received time");
                check(time.getText().toString().equals(android.text.format.DateFormat.getTimeFormat(shown).format(received.getTime())),"Receipt uses saved post time, not current clock");
                check(String.valueOf(row.getContentDescription()).contains("Received"),"TalkBack includes receipt time");
                NotificationsPanel panel=(NotificationsPanel)shown.panel();
                long older=received.getTimeInMillis()-2L*86400000;
                check(panel.receivedTime(older).contains(" · "),"Older notifications include their date");
                check(panel.receivedTime(0).equals(shown.getString(R.string.notification_time_unavailable)),"Unknown receipt time is honest");
            }else if(ink){
                TextView message=text(row,body);check(message!=null&&message.getLineCount()>=2,"A multi-line preview is visible");
                int content=message.getHeight()-message.getCompoundPaddingTop()-message.getCompoundPaddingBottom();
                check(message.getLayout().getLineBottom(message.getLineCount()-1)<=content,"Message glyphs fit inside their text view");
                Rect visible=new Rect();check(message.getGlobalVisibleRect(visible)&&visible.height()==message.getHeight(),"E Ink row must not crop the lower preview line");
                check(row.getLayoutParams().height==ViewGroup.LayoutParams.WRAP_CONTENT,"E Ink rows grow with their text");
            }else{
                check(list.getChildCount()==4,"Regular mode preserves four-row viewport");
                check(row.getLayoutParams().height>0,"Regular mode preserves fixed-height rows");
            }
            try{View root=shown.getWindow().getDecorView();android.graphics.Bitmap bitmap=android.graphics.Bitmap.createBitmap(root.getWidth(),root.getHeight(),android.graphics.Bitmap.Config.ARGB_8888);root.draw(new android.graphics.Canvas(bitmap));try(java.io.FileOutputStream output=getTargetContext().openFileOutput("notification-layout-"+mode+".png",0)){bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,output);}bitmap.recycle();}catch(java.io.IOException e){throw new AssertionError(e);}
            list.setSelection(5);
        });waitForIdleSync();
        main(()->check(((ListView)shown.findViewById(android.R.id.list)).getLastVisiblePosition()==5,"Last notification remains reachable by scrolling"));
        if("timestamp".equals(mode)){
            main(()->{Map<String,Long> active=new HashMap<>();for(Map.Entry<String,NotificationLedger.Entry> entry:NotificationTracker.previews.entrySet())active.put(entry.getKey(),entry.getValue().posted);NotificationTracker.receivedTimes=active;NotificationTracker.previews=Collections.emptyMap();shown.panel().showMenu();});
            main(()->{ListView list=shown.findViewById(android.R.id.list);TextView time=list.getChildAt(0).findViewWithTag("notification-received-time");NotificationsPanel panel=(NotificationsPanel)shown.panel();check(time!=null&&time.getText().toString().equals(panel.receivedTime(NotificationTracker.receivedTimes.get(panel.rows.get(list.getFirstVisiblePosition()).pkg))),"Android-owned overflow displays its saved received time without a retained preview");});
        }
        main(()->{
            NotificationsPanel panel=(NotificationsPanel)shown.panel();
            panel.snoozeOptions(panel.rows.get(0));
            NotificationTracker.counts=Collections.emptyMap();
            panel.updateBadges();
            ViewGroup nav=shown.getWindow().getDecorView().findViewWithTag("group-row");
            check(nav!=null,"When a pending snooze disappears, the empty list gets its navigation back");
            View toggle=nav.getChildAt(nav.getChildCount()-1);
            check("Open Favorites".equals(toggle.getContentDescription())&&text(toggle,"Favorites")!=null,"Favorites is reachable even with no alerts left");
        });
        result.putString("stream","PASS notification "+mode+": text bounds, received time or regular-mode geometry, scrolling and Favorites after alert removal\n");finish(-1,result);
    }catch(Throwable e){result.putString("stream","FAILED "+e);finish(0,result);}finally{if(card!=null){NotificationsMenuActivity done=card;runOnMainSync(done::finish);}}}
}
