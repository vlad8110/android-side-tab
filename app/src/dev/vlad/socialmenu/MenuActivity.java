package dev.vlad.socialmenu;
import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import java.lang.ref.WeakReference;
import java.util.*;

/** Full-screen preview and exported automation entry points. */
public class MenuActivity extends Activity implements MenuPanel.Host {
 static final String PREVIEW="dev.vlad.socialmenu.PREVIEW";
 static final Set<MenuActivity> visibleCards=Collections.newSetFromMap(new IdentityHashMap<>());
 static WeakReference<MenuActivity> activeMenu=new WeakReference<>(null);
 private final TriggerPulse triggerPulse=new TriggerPulse();
 private boolean pendingPulse;
 private MenuPanel panel;
 MenuPanel panel(){return panel;}

 private void claimMenu(){
  MenuActivity previous=activeMenu.get();
  if(previous!=null&&previous!=this)previous.finish();
  activeMenu=new WeakReference<>(this);
 }
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  // Preserve the existing Launch Activity components without keeping an Activity
  // in front of the user's app. Navigation inside setup's preview stays full-screen.
  pendingPulse=state==null && isButtonEntry() && !PREVIEW.equals(getIntent().getAction());
  if(pendingPulse && EdgeTabService.openButton(getClass(),RockerKey.from(getClass(),getIntent()))){
   pendingPulse=false;
   finish();
   return;
  }
  claimMenu();
  configureWindow();
  panel=MenuPanel.create(this,getClass());
  if(getClass()==CustomFolderActivity.class)panel.folderId=getIntent().getStringExtra(MenuPanel.FOLDER_ID);
  panel.restore(state);
  getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
      android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,panel::handleBack);
 }
 private boolean isButtonEntry(){
  Class<?> screen=getClass();
  return screen==MenuActivity.class || screen==DevMenuActivity.class
      || screen==SettingsMenuActivity.class || screen==NotificationsMenuActivity.class;
 }
 @Override protected void onStart(){
  super.onStart();visibleCards.add(this);EdgeTabService.cardsChanged();
 }
 @Override protected void onResume(){
  super.onResume();
  if(getSystemService(KeyguardManager.class).isKeyguardLocked()){finish();return;}
  panel.resume();
 }
 @Override public void onWindowFocusChanged(boolean focused){
  super.onWindowFocusChanged(focused);
  if(focused)showPendingPulse();
 }
 private void showPendingPulse(){
  if(pendingPulse && !isFinishing()){
   pendingPulse=false;
   triggerPulse.show(getWindow(),false,RockerKey.from(getClass(),getIntent()));
  }
 }
 @Override protected void onNewIntent(Intent intent){
  super.onNewIntent(intent);setIntent(intent);claimMenu();panel.showMenu();
  pendingPulse=isButtonEntry() && !PREVIEW.equals(intent.getAction());
  if(hasWindowFocus())showPendingPulse();
 }
 @Override protected void onSaveInstanceState(Bundle state){
  panel.save(state);super.onSaveInstanceState(state);
 }
 @Override protected void onStop(){
  triggerPulse.clear();
  visibleCards.remove(this);EdgeTabService.cardsChanged();super.onStop();
 }
 @Override protected void onDestroy(){
  if(panel!=null)panel.dispose();
  if(activeMenu.get()==this)activeMenu.clear();
  super.onDestroy();
 }
 @Override public void navigate(Class<?> target,String folderId){
  startActivity(new Intent(this,target).setAction(PREVIEW).putExtra(MenuPanel.FOLDER_ID,folderId));
  finish();
 }
 @Override public void closePanel(){finish();}
 // Android 15+ draws non-floating windows edge-to-edge automatically for this target.
 @SuppressWarnings("deprecation")
 private void configureWindow(){
  Window window=getWindow();
  if(android.os.Build.VERSION.SDK_INT<35)window.setDecorFitsSystemWindows(false);
  window.setWindowAnimations(0);
 }
 @Override public void displayPanel(LinearLayout card){
  Window w=getWindow();
  WindowManager.LayoutParams a=w.getAttributes();
  PanelBackdrop backdrop=new PanelBackdrop(this);
  backdrop.addPanel(panel,card);
  boolean match=backdrop.showsWallpaper();
  boolean wasMatching=(a.flags&WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)!=0;
  if(match){
   a.flags|=WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER;
   if(android.os.Build.VERSION.SDK_INT>=34)a.setWallpaperTouchEventsEnabled(false);
  }else a.flags&=~WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER;
  w.setAttributes(a);
  TabletAppearance.apply(this,card);
  super.setContentView(backdrop);
  TabletAppearance.paperSystemBars(w,TabletAppearance.eInk(this));
  panel.animateEntry(card);
  backdrop.requestApplyInsets();
  // Hide the app underneath while Android draws the home wallpaper behind this window.
  if(match!=wasMatching)setTranslucent(!match);
 }
}
