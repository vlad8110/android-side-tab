package dev.vlad.socialmenu;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.List;
import java.util.UUID;

/** Folder IDs stay stable across renames, reordering and automation launches. */
final class FolderStore {
    private final Context app;
    private final SharedPreferences prefs;

    FolderStore(Context context){
        app=context.getApplicationContext();
        prefs=app.getSharedPreferences("group-order",0);
    }

    List<String> visible(){
        return ShortcutOrder.visible(prefs.getString("ids",null),prefs.getString("hidden",null));
    }

    List<String> hidden(){
        return ShortcutOrder.hidden(prefs.getString("hidden",null));
    }

    private List<String> all(){
        return ShortcutOrder.groups(prefs.getString("ids",null));
    }

    private void save(List<String> order){
        prefs.edit().putString("ids",String.join(",",order)).apply();
    }

    void add(String title){
        String id="folder-"+UUID.randomUUID().toString().replace("-","");
        app.getSharedPreferences("card-names",0).edit().putString(id,title).apply();
        List<String> order=all();
        order.add(0,id);
        save(order);
    }

    boolean move(String source,String target){
        List<String> order=all();
        if(!ShortcutOrder.move(order,order.indexOf(source),order.indexOf(target)))return false;
        save(order);
        return true;
    }

    void remove(String id){
        List<String> order=all();
        if(!order.remove(id))return;
        if(ShortcutOrder.custom(id)){
            save(order);
            for(String section:new String[]{"card-names","card-apps","folder-icons"})
                app.getSharedPreferences(section,0).edit().remove(id).apply();
        }else{
            // Hardware launch activities still need their built-in folder data.
            List<String> hidden=hidden();
            if(!hidden.contains(id))hidden.add(id);
            prefs.edit().putString("hidden",String.join(",",hidden)).apply();
        }
    }

    void restore(String id){
        List<String> hidden=hidden();
        if(!hidden.remove(id))return;
        SharedPreferences.Editor edit=prefs.edit();
        if(hidden.isEmpty())edit.remove("hidden");
        else edit.putString("hidden",String.join(",",hidden));
        edit.apply();
    }
}
