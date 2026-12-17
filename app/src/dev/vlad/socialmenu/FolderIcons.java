package dev.vlad.socialmenu;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.ImageView;
import java.util.ArrayList;
import java.util.List;

/** Persist symbolic names or package names, never resource IDs or folder positions. */
final class FolderIcons {
    private enum Symbol {
        Folder("folder", R.drawable.shortcut_folder),
        Star("star", R.drawable.group_star),
        Heart("heart", R.drawable.group_heart),
        Chat("chat", R.drawable.group_chat),
        Work("work", R.drawable.group_work),
        Code("code", R.drawable.group_code),
        Home("home", R.drawable.group_home),
        Games("games", R.drawable.group_games),
        Music("music", R.drawable.group_music);

        final String id;
        final int resource;
        Symbol(String name, int resource) {
            this.id = "symbol:" + name;
            this.resource = resource;
        }
    }

    static final String AUTO = "auto";
    static boolean isPreset(String id) { return symbol(id) != null; }

    private static Symbol symbol(String id) {
        for (Symbol s : Symbol.values()) if (s.id.equals(id)) return s;
        return null;
    }

    static String selected(Context card, String key) {
        String id = card.getSharedPreferences("folder-icons", 0).getString(key, AUTO);
        if (AUTO.equals(id) || symbol(id) != null || IconPacks.valid(id) || CardApps.launchable(card,id)) return id;
        // An uninstalled or disabled app should not leave an invisible shortcut.
        return AUTO;
    }

    static void select(MenuPanel card, String key, String id) {
        SharedPreferences.Editor edit = card.getSharedPreferences("folder-icons", 0).edit();
        if (AUTO.equals(id)) edit.remove(key);
        else edit.putString(key, id);
        edit.apply();
    }

    static List<AppCatalog.Entry> options(List<AppCatalog.Entry> apps, String selected) {
        List<AppCatalog.Entry> options = new ArrayList<>();
        options.add(new AppCatalog.Entry("Automatic (first app)", AUTO));
        for (Symbol s : Symbol.values()) options.add(new AppCatalog.Entry(s.name(), s.id));
        options.addAll(apps);
        for (int i = 2; i < options.size(); i++) {
            if (selected.equals(options.get(i).pkg)) {
                options.add(1, options.remove(i));
                break;
            }
        }
        return options;
    }

    static String appIcon(MenuPanel card,String pkg){
        String id=card.getSharedPreferences("app-icons",0).getString(pkg,AUTO);
        return AUTO.equals(id)||isPreset(id)||IconPacks.valid(id)||card.launchable(id)?id:AUTO;
    }

    static void selectApp(MenuPanel card,String pkg,String id){
        SharedPreferences.Editor prefs=card.getSharedPreferences("app-icons",0).edit();
        if(AUTO.equals(id))prefs.remove(pkg);else prefs.putString(pkg,id);
        prefs.apply();
    }

    static void renderApp(MenuPanel card,ImageView icon,String pkg,int size){
        render(card,icon,appIcon(card,pkg),pkg,size);
    }

    static String render(Context card, ImageView icon, String id, String first, int size) {
        if(id.startsWith("pack:")){
            android.graphics.drawable.Drawable image=IconPacks.drawable(card,id);
            if(image!=null){icon.setImageDrawable(image);return id;}
            id=AUTO;
        }
        if (AUTO.equals(id)) {
            if (first == null) {
                icon.setImageResource(R.drawable.shortcut_folder);
                return "empty-group";
            }
            id = first;
        }
        Symbol preset = symbol(id);
        if (preset != null) icon.setImageResource(preset.resource);
        else icon.setImageBitmap(ThemedIcons.render(card, id, size));
        return id;
    }
}
