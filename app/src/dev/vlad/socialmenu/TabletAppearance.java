package dev.vlad.socialmenu;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.view.View;
final class TabletAppearance {
 static final String LARGE_ICONS="large-icons", HIDE_LABELS="hide-icon-labels";
 static boolean largeIcons(Context context){
  return context.getSharedPreferences("appearance",0).getBoolean(LARGE_ICONS,false);
 }
 static boolean hideLabels(Context context){
  return context.getSharedPreferences("appearance",0).getBoolean(HIDE_LABELS,false);
 }
 static final String E_INK = "e-ink";
 private static Boolean monochrome;
 static boolean eInk(Context context){
  return context.getSharedPreferences("appearance",0).getBoolean(E_INK,false);
 }
 // Convert the existing light-on-dark controls and icon artwork to dark ink.
 // Alpha is preserved so transparent areas still show the white paper underneath.
 static final Paint INK_PAINT = new Paint();
 static {
  float r=-0.30f, g=-0.98f, b=-0.10f;
  INK_PAINT.setColorFilter(new ColorMatrixColorFilter(new float[]{
   r,g,b,0,279, r,g,b,0,279, r,g,b,0,279, 0,0,0,1,0
  }));
 }
 static void paperSystemBars(android.view.Window window,boolean enabled){
  int bars=android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS |
      android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
  window.getInsetsController().setSystemBarsAppearance(enabled?bars:0,bars);
 }
 static boolean monochrome(Context context){
  if(context.getSharedPreferences("appearance",0).contains("monochrome"))return context.getSharedPreferences("appearance",0).getBoolean("monochrome",false);
  if(monochrome==null)try{android.os.Bundle data=context.getPackageManager().getApplicationInfo(context.getPackageName(),PackageManager.GET_META_DATA).metaData;monochrome=data!=null&&data.getBoolean("side_tab_monochrome",false);}catch(PackageManager.NameNotFoundException e){monochrome=false;}
  return monochrome;
 }
 static void apply(Context context,View view){if(eInk(context)){
  if(!(view instanceof SwipeCard))view.setLayerType(View.LAYER_TYPE_HARDWARE,INK_PAINT);
 }else if(monochrome(context)){ColorMatrix matrix=new ColorMatrix();matrix.setSaturation(0);Paint paint=new Paint();paint.setColorFilter(new ColorMatrixColorFilter(matrix));view.setLayerType(View.LAYER_TYPE_HARDWARE,paint);}}
}
