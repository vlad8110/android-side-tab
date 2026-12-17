package dev.vlad.socialmenu;

import android.app.Instrumentation;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;

public final class SearchCheck extends Instrumentation {
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    private void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    private void main(Runnable action){
        Throwable[] failure={null};
        runOnMainSync(()->{try{action.run();}catch(Throwable t){failure[0]=t;}});
        waitForIdleSync();
        if(failure[0]!=null)throw new AssertionError(failure[0]);
    }
    private MenuActivity waitFor(Class<?> type){
        long until=SystemClock.elapsedRealtime()+5000;
        while(SystemClock.elapsedRealtime()<until){
            MenuActivity active=MenuActivity.activeMenu.get();
            if(type.isInstance(active)&&active.hasWindowFocus())return active;
            SystemClock.sleep(50);
        }
        throw new AssertionError("Missing "+type.getSimpleName());
    }
    private void exercise(Context app,boolean ink,boolean large,boolean hidden){
        app.getSharedPreferences("appearance",0).edit().putBoolean("e-ink",ink)
                .putBoolean("large-icons",large).putBoolean("hide-icon-labels",hidden).commit();
        java.util.Set<String> pinned=new java.util.LinkedHashSet<>();
        Intent launcher=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        android.content.pm.ResolveInfo home=app.getPackageManager().resolveActivity(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
        for(android.content.pm.ResolveInfo info:app.getPackageManager().queryIntentActivities(launcher,0)){
            String pkg=info.activityInfo.packageName;
            if(!app.getPackageName().equals(pkg)&&!"com.android.systemui".equals(pkg)
                    &&(home==null||!pkg.equals(home.activityInfo.packageName))&&RecentAppOrder.visible(pkg))pinned.add(pkg);
        }
        SharedPreferences.Editor favorites=app.getSharedPreferences("favorite-apps",0).edit();
        int slot=0;
        for(String pkg:pinned){
            if(slot==12)break;
            favorites.putString("slot-"+slot++,pkg);
        }
        favorites.commit();
        int expected=Math.min(12,pinned.size());
        MenuActivity hub=(MenuActivity)startActivitySync(new Intent(app,ShortcutMenuActivity.class)
             .setAction(MenuActivity.PREVIEW).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));
        waitForIdleSync();
        main(()->{
            ViewGroup nav=hub.getWindow().getDecorView().findViewWithTag("group-row");
            ViewGroup favoriteRow=hub.getWindow().getDecorView().findViewWithTag("favorites-row");
            ViewGroup first=(ViewGroup)favoriteRow.getChildAt(0);
            ScrollView viewport=(ScrollView)favoriteRow.getParent().getParent();
            View recents=viewport.findViewWithTag("recents-row");
            check(!viewport.canScrollVertically(1)&&!viewport.canScrollVertically(-1)
                    &&recents.getBottom()<=viewport.getHeight(),"Favorites overflow, large="+large
                    +" hidden="+hidden+" recents bottom="+recents.getBottom()+" viewport="+viewport.getHeight());
            check(first.getHeight()>=hub.panel().dp(48)&&recents.getHeight()>=hub.panel().dp(48),"App touch targets");
            int icon=first.getChildAt(0).getWidth(),requested=hub.panel().dp(large?48:34);
            check(icon==requested||(hub.panel().panelHeight()<hub.panel().dp(456)
                    &&icon>=hub.panel().dp(26)&&icon<requested),"Favorite icon size");
            check((first.getChildCount()==1)==hidden&&first.getContentDescription()!=null,"Favorite label and accessibility");
            check((nav.findViewWithTag("tab-label")==null)==hidden,"Folder tab labels");
            View button=nav.getChildAt(nav.getChildCount()-2);
            check("Search apps".equals(button.getContentDescription()),"Search beside Alerts");
            TextView title=button.findViewWithTag("tab-label");
            check(hidden?title==null:title!=null&&"Search".contentEquals(title.getText()),"Search follows label preference");
            check(button.getWidth()>=hub.panel().dp(48),"Search target");
            button.performClick();
        });
        MenuActivity search=waitFor(SearchMenuActivity.class);
        View root=search.getWindow().getDecorView();
        GridView grid=root.findViewWithTag("suggestion-grid");
        EditText field=root.findViewWithTag("app-search");
        long until=SystemClock.elapsedRealtime()+6000;
        while(grid.getCount()==0&&SystemClock.elapsedRealtime()<until)SystemClock.sleep(50);
        main(()->{
            check(!field.hasFocus()&&grid.getCount()==expected&&expected>0,"Suggested apps before typing");
            ViewGroup first=(ViewGroup)grid.getChildAt(0);
            boolean compact=search.panel().panelHeight()<search.panel().dp(440);
            int size=compact?(large?40:34):(large?56:44);
            check(first.getChildAt(0).getWidth()==search.panel().dp(size),"Search icon size");
            ImageView image=(ImageView)first.getChildAt(0);
            check(image.getColorFilter()==null,"No extra gray filter on E Ink or standard icons");
            check((first.getChildCount()==1)==hidden&&first.getContentDescription()!=null,"Search label and accessibility");
            check(grid.getNumColumns()==4,"Four apps per row");
            if(expected==12){
                check(grid.getLastVisiblePosition()==11,"Show third row");
                View last=grid.getChildAt(11);
                check(last!=null&&last.getBottom()<=grid.getHeight(),"Third row bottom="+(last==null?-1:last.getBottom())+" grid="+grid.getHeight()+" large="+large+" hidden="+hidden);
            }
            field.setText("CaRd NoTiFiCaTiOn TeSt");
            check(grid.getCount()==1&&"dev.vlad.cardnotificationtest".equals(((AppCatalog.Entry)grid.getItemAtPosition(0)).pkg),"Case insensitive search");
            field.setText("no-such-app-here");
            check(grid.getCount()==0,"No stale match");
            field.setText("");
            check(grid.getCount()==expected&&expected>0,"Clear restores suggestions");
            ArrayList<View> views=new ArrayList<>();
            root.findViewsWithText(views,"Back",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
            check(views.get(0).performClick(),"Back");
        });
        MenuActivity back=waitFor(ShortcutMenuActivity.class);
        main(back::finish);
    }
    private void exclusions(Context app){
        TabletSetupActivity setup=(TabletSetupActivity)startActivitySync(new Intent(app,TabletSetupActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        SetupPages.open(this,setup,"Suggestions");
        View root=setup.getWindow().getDecorView();
        EditText filter=root.findViewWithTag("suggestion-filter");
        main(()->filter.setText("Card notification test"));
        String pkg="dev.vlad.cardnotificationtest";
        long end=SystemClock.elapsedRealtime()+6000;
        while(root.findViewWithTag(pkg)==null&&SystemClock.elapsedRealtime()<end)SystemClock.sleep(60);
        main(()->{
            View row=root.findViewWithTag(pkg);
            check(row!=null&&row.performClick(),"Exclude fixture through settings");
        });
        main(setup::finish);
        app.getSharedPreferences("favorite-apps",0).edit().clear().putString("slot-0",pkg).commit();
        MenuActivity search=(MenuActivity)startActivitySync(new Intent(app,SearchMenuActivity.class)
                .setAction(MenuActivity.PREVIEW).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        View decor=search.getWindow().getDecorView();
        GridView grid=decor.findViewWithTag("suggestion-grid");
        EditText field=decor.findViewWithTag("app-search");
        main(()->field.setText("Card notification test"));
        end=SystemClock.elapsedRealtime()+6000;
        while(grid.getCount()!=1&&SystemClock.elapsedRealtime()<end)SystemClock.sleep(60);
        main(()->{
            check(grid.getCount()==1&&pkg.equals(((AppCatalog.Entry)grid.getItemAtPosition(0)).pkg),"Excluded app searchable");
            field.setText("");
            for(int i=0;i<grid.getCount();i++)
                check(!pkg.equals(((AppCatalog.Entry)grid.getItemAtPosition(i)).pkg),"Excluded favorite or recent suggested");
            search.finish();
        });
    }
    private void verifyArea(Context app){
        getUiAutomation().grantRuntimePermission(app.getPackageName(),SuggestionArea.PERMISSION);
        check(!SuggestionArea.enabled(app),"Permission alone must not enable location");
        SuggestionArea.enable(app,true);
        SuggestionArea area=new SuggestionArea(app);
        android.location.Location sample=new android.location.Location("test");
        sample.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        sample.setLatitude(10);
        check(area.accept(sample),"Accept an opted-in fix");
        area.record("com.android.settings");
        check(Integer.valueOf(1).equals(area.counts().get("com.android.settings")),"Learn a nearby launch");
        sample.setLatitude(20);
        check(area.accept(sample)&&area.counts().isEmpty(),"Keep areas separate");
        SuggestionArea.enable(app,false);
        check(app.getSharedPreferences("suggestion-areas",0).getAll().isEmpty()&&!area.available(),"Forget locations when off");
    }
    @Override public void onStart(){
        Bundle result=new Bundle();
        try{
            Context app=getTargetContext();
            check(!SuggestionArea.enabled(app),"Location must start disabled");
            check(RockerKey.from(SearchMenuActivity.class,new Intent())==RockerKey.DOWN,"Volume Down mapping");
            for(boolean ink:new boolean[]{false,true}){
                exercise(app,ink,false,false);
                exercise(app,ink,true,false);
                exercise(app,ink,false,true);
                exercise(app,ink,true,true);
            }
            exclusions(app);verifyArea(app);
            result.putString("stream","PASS search navigation, matching, clear, Back, E Ink, optional location and button");
            finish(-1,result);
        }catch(Throwable t){result.putString("stream","FAILED "+android.util.Log.getStackTraceString(t));finish(0,result);}
    }
}
