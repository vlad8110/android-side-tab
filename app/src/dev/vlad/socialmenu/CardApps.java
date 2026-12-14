package dev.vlad.socialmenu;
import android.content.Context;import java.util.*;
final class CardApps {
 static List<AppCatalog.Entry> load(Context context,String key){String saved=context.getSharedPreferences("card-apps",0).getString(key,null);if(saved!=null)try{org.json.JSONArray items=new org.json.JSONArray(saved);List<AppCatalog.Entry> result=new ArrayList<>();for(int i=0;i<items.length();i++){org.json.JSONObject item=items.getJSONObject(i);result.add(new AppCatalog.Entry(item.getString("label"),item.getString("package")));}return result;}catch(org.json.JSONException ignored){}return new ArrayList<>((key.equals("custom")||ShortcutOrder.custom(key))?Collections.emptyList():key.equals("settings")?AppCatalog.SETTINGS:key.equals("development")?AppCatalog.DEVELOPMENT:AppCatalog.CONFIGURED);}
}
