package dev.vlad.socialmenu;

import android.app.Instrumentation;
import android.view.*;
import java.util.ArrayList;

final class SetupPages {
 static void open(Instrumentation test,TabletSetupActivity setup,String name){
  test.waitForIdleSync();
  boolean[] clicked={false};
  test.runOnMainSync(()->{
   View row=setup.getWindow().getDecorView().findViewWithTag(name);
   clicked[0]=row!=null&&row.isShown()&&row.performClick();
  });
  if(!clicked[0])throw new AssertionError("Cannot open "+name);
  test.waitForIdleSync();
 }
 static void back(Instrumentation test,TabletSetupActivity setup){
  boolean[] clicked={false};
  test.runOnMainSync(()->{
   ArrayList<View> views=new ArrayList<>();
   setup.getWindow().getDecorView().findViewsWithText(views,"Back",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
   for(View view:views)if("Back".equals(view.getContentDescription()))clicked[0]=view.performClick();
  });
  if(!clicked[0])throw new AssertionError("Missing setup Back");
  test.waitForIdleSync();
 }
}
