package dev.vlad.socialmenu;
import java.util.*;
/** Longer recent history in the same-sized card, without editing history. */
public final class RecentMenuActivity extends MenuActivity {
 @Override boolean editable(){return false;}
 @Override String cardTitle(){return "Recent Apps";}
 @Override List<AppCatalog.Entry> choices(){return new ArrayList<>(RecentApps.cached(this));}
}
