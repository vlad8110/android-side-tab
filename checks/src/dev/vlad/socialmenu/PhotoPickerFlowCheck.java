package dev.vlad.socialmenu;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;

/** Uses the real system photo picker, rather than intercepting its result. */
public final class PhotoPickerFlowCheck extends Instrumentation {
 boolean restore;
 View find(View v,String text){if(v instanceof TextView&&text.equals(((TextView)v).getText().toString()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=find(((ViewGroup)v).getChildAt(i),text);if(f!=null)return f;}return null;}
 AccessibilityNodeInfo thumbnail(AccessibilityNodeInfo node){if(node==null)return null;String id=String.valueOf(node.getViewIdResourceName()),desc=String.valueOf(node.getContentDescription()).toLowerCase(java.util.Locale.ROOT);if(id.contains("icon_thumbnail")||id.endsWith("/thumbnail")||desc.startsWith("photo taken")||desc.startsWith("image taken"))return node;for(int i=0;i<node.getChildCount();i++){AccessibilityNodeInfo found=thumbnail(node.getChild(i));if(found!=null)return found;}return null;}
 String tree(AccessibilityNodeInfo n){if(n==null)return "null";String result=n.getViewIdResourceName()+" "+n.getClassName()+" "+n.getContentDescription()+" "+n.getText()+"\n";for(int i=0;i<n.getChildCount();i++)result+=tree(n.getChild(i));return result;}
 public void onCreate(Bundle b){super.onCreate(b);restore="restore".equals(b.getString("mode"));start();}
 public void onStart(){Bundle out=new Bundle();Uri uri=null;try{
  if(restore){new WallpaperCard(getTargetContext());long deadline=SystemClock.elapsedRealtime()+8000;while(WallpaperSource.current()==null&&SystemClock.elapsedRealtime()<deadline)SystemClock.sleep(50);if(WallpaperSource.current()==null||WallpaperSource.current().getWidth()!=WallpaperSource.MAX_EDGE||WallpaperSource.current().getPixel(400,300)!=0xff3264a0)throw new AssertionError("Private selection not restored after process restart and original deletion");out.putString("stream","PASS private background restored after process restart and deleting original media\n");finish(-1,out);return;}
  android.accessibilityservice.AccessibilityServiceInfo info=getUiAutomation().getServiceInfo();info.flags|=android.accessibilityservice.AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS;getUiAutomation().setServiceInfo(info);
  TabletSetupActivity setup=(TabletSetupActivity)startActivitySync(new Intent(getTargetContext(),TabletSetupActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();SetupPages.open(this,setup,"Appearance");runOnMainSync(()->find(setup.getWindow().getDecorView(),"Choose wallpaper").performClick());SystemClock.sleep(600);sendKeyDownUpSync(KeyEvent.KEYCODE_BACK);long cancelDeadline=SystemClock.elapsedRealtime()+5000;while(!setup.hasWindowFocus()&&SystemClock.elapsedRealtime()<cancelDeadline)SystemClock.sleep(50);if(!setup.hasWindowFocus()||WallpaperSource.hasImage(getTargetContext()))throw new AssertionError("Cancelling empty real picker must return to setup without a background");uri=TestImages.create(getTargetContext());runOnMainSync(()->find(setup.getWindow().getDecorView(),"Choose wallpaper").performClick());
  long end=SystemClock.elapsedRealtime()+12000;AccessibilityNodeInfo photo=null;while(photo==null&&SystemClock.elapsedRealtime()<end){photo=thumbnail(getUiAutomation().getRootInActiveWindow());if(photo==null)SystemClock.sleep(100);}if(photo==null)throw new AssertionError("Picker thumbnail unavailable\n"+tree(getUiAutomation().getRootInActiveWindow()));
  while(photo!=null&&!photo.isClickable())photo=photo.getParent();if(photo==null||!photo.performAction(AccessibilityNodeInfo.ACTION_CLICK))throw new AssertionError("Cannot select picker photo");
  end=SystemClock.elapsedRealtime()+12000;while(WallpaperSource.current()==null&&SystemClock.elapsedRealtime()<end){AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();if(root!=null)for(AccessibilityNodeInfo n:root.findAccessibilityNodeInfosByText("Add"))if(n.isClickable())n.performAction(AccessibilityNodeInfo.ACTION_CLICK);SystemClock.sleep(100);}
  if(WallpaperSource.current()==null||!WallpaperSource.hasImage(getTargetContext()))throw new AssertionError("Real picker did not import selected image\n"+tree(getUiAutomation().getRootInActiveWindow()));
  if(WallpaperSource.current().getWidth()!=WallpaperSource.MAX_EDGE)throw new AssertionError("Real selection not scaled");if(getTargetContext().getContentResolver().delete(uri,null,null)!=1)throw new AssertionError("Original fixture could not be deleted");uri=null;runOnMainSync(setup::finish);out.putString("stream","PASS real Android photo picker selection and private image import without storage grants\n");finish(-1,out);
 }catch(Throwable e){out.putString("stream","FAILED "+e);finish(0,out);}finally{if(uri!=null)getTargetContext().getContentResolver().delete(uri,null,null);}}
}
