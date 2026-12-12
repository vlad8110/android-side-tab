package dev.vlad.socialmenu;
import android.content.Context;
final class CardNames {
 static String title(Context context,String key){
  String fallback="settings".equals(key)?"Settings":"development".equals(key)?"Dev tools":"Social & dating";
  String name=context.getSharedPreferences("card-names",0).getString(key,fallback);
  return name==null||name.trim().isEmpty()?fallback:name.trim();
 }
}
