package dev.vlad.socialmenu;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.view.View;
final class TabletAppearance {
 private static Boolean monochrome;
 static boolean monochrome(Context context){
  if(context.getSharedPreferences("appearance",0).contains("monochrome"))return context.getSharedPreferences("appearance",0).getBoolean("monochrome",false);
  if(monochrome==null)try{android.os.Bundle data=context.getPackageManager().getApplicationInfo(context.getPackageName(),PackageManager.GET_META_DATA).metaData;monochrome=data!=null&&data.getBoolean("side_tab_monochrome",false);}catch(PackageManager.NameNotFoundException e){monochrome=false;}
  return monochrome;
 }
 static void apply(Context context,View view){if(monochrome(context)){ColorMatrix matrix=new ColorMatrix();matrix.setSaturation(0);Paint paint=new Paint();paint.setColorFilter(new ColorMatrixColorFilter(matrix));view.setLayerType(View.LAYER_TYPE_HARDWARE,paint);}}
}
