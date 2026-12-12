package dev.vlad.socialmenu;
import java.util.*;
final class ScriptShortcuts {
 static final List<AppCatalog.Entry> ITEMS=Collections.unmodifiableList(Arrays.asList(new AppCatalog.Entry("Photos to Dev.log","shortcut:photos-to-devlog"),new AppCatalog.Entry("Screenshots to Dev.log","shortcut:screenshots-to-devlog")));
 static String macro(String key){for(AppCatalog.Entry entry:ITEMS)if(entry.pkg.equals(key))return entry.label;return null;}
}
