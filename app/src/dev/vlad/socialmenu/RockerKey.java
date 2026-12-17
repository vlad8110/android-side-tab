package dev.vlad.socialmenu;

import android.content.Intent;

enum RockerKey {
    UP, DOWN, UNKNOWN;

    static RockerKey from(Class<?> screen, Intent trigger) {
        String key = trigger.getStringExtra("volume_key");
        if ("up".equalsIgnoreCase(key)) return UP;
        if ("down".equalsIgnoreCase(key)) return DOWN;
        // Existing personal MacroDroid Launch Activity actions supply only the target card.
        if (screen == MenuActivity.class || screen == DevMenuActivity.class) return UP;
        if (screen == SearchMenuActivity.class || screen == ShortcutMenuActivity.class || screen == NotificationsMenuActivity.class) return DOWN;
        return UNKNOWN;
    }
}
