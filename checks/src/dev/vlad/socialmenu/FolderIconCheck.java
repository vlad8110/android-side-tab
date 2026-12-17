package dev.vlad.socialmenu;

import android.app.Instrumentation;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

/** Exercise the visible picker, not the underlying preferences. */
public final class FolderIconCheck extends Instrumentation {
    @Override public void onCreate(Bundle args) { super.onCreate(args); start(); }

    private MenuActivity open(Class<?> type) {
        MenuActivity card = (MenuActivity) startActivitySync(new Intent(getTargetContext(), type)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK));
        waitForIdleSync();
        return card;
    }

    private View find(View root, String description) {
        if (description.equals(root.getContentDescription())) return root;
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = find(group.getChildAt(i), description);
                if (found != null) return found;
            }
        }
        return null;
    }

    private View require(MenuActivity card, String description) {
        View view = find(card.getWindow().getDecorView(), description);
        if (view == null) throw new AssertionError("Missing " + description);
        return view;
    }

    private void openIcons(MenuActivity card) {
        require(card,"Open "+card.panel().cardTitle()).performLongClick();
        card.panel().renameDialog.getListView().performItemClick(null,1,1);
    }

    private void pick(MenuActivity card, String id) {
        runOnMainSync(() -> openIcons(card));
        waitForIdleSync();
        runOnMainSync(() -> {
            ListView list = (ListView) require(card, "Folder icons");
            for (int i = 0; i < list.getCount(); i++) {
                if (((AppCatalog.Entry) list.getItemAtPosition(i)).pkg.equals(id)) {
                    list.performItemClick(list.getAdapter().getView(i, null, list), i, list.getItemIdAtPosition(i));
                    return;
                }
            }
            throw new AssertionError("Icon unavailable " + id);
        });
        waitForIdleSync();
    }

    private void expect(MenuActivity hub, String name, Object icon) {
        Object actual = require(hub, "Open " + name).getTag();
        if (!icon.equals(actual)) throw new AssertionError("Wrong icon for " + name + ": " + actual);
    }

    @Override public void onStart() {
        Bundle out = new Bundle();
        try {
            MenuActivity initial = open(ShortcutMenuActivity.class);
            Object original = require(initial, "Open Socials").getTag();
            Object settings = require(initial, "Open Settings").getTag();
            MenuActivity social = open(MenuActivity.class);
            int count = social.panel().choices().size();
            require(social, "Open Socials");
            pick(social, "symbol:star");
            runOnMainSync(() -> { openIcons(social); social.panel().handleBack(); });
            if (social.panel().choices().size() != count) throw new AssertionError("Picker changed membership");
            MenuActivity dev = open(DevMenuActivity.class);
            pick(dev, "com.android.settings");
            getTargetContext().getSharedPreferences("card-names", 0).edit().putString("social", "Friends").commit();
            ShortcutMenuActivity hub = (ShortcutMenuActivity) open(ShortcutMenuActivity.class);
            runOnMainSync(() -> hub.panel().moveGroup("social", "settings"));
            expect(hub, "Friends", "symbol:star");
            expect(hub, "Dev", "com.android.settings");
            expect(hub, "Settings", settings);
            pick(open(MenuActivity.class), "auto");
            MenuActivity restored = open(ShortcutMenuActivity.class);
            expect(restored, "Friends", original);
            expect(restored, "Dev", "com.android.settings");
            runOnMainSync(restored::finish);
            out.putString("stream", "PASS independent folder icons, cancel, rename, reorder and automatic reset");
            finish(-1, out);
        } catch (Throwable error) {
            out.putString("stream", "FAILED " + error);
            finish(0, out);
        }
    }
}
