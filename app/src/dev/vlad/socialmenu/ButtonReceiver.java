package dev.vlad.socialmenu;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import java.util.HashMap;
import java.util.Map;

/** An optional MacroDroid entry point that never launches an Activity. */
final class ButtonReceiver extends BroadcastReceiver {
    private static final String MACRODROID = "com.arlosoft.macrodroid";
    private static final String PERMISSION = MACRODROID + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION";
    private final Map<String, Class<?>> targets = new HashMap<>();

    void register(Context service) {
        String prefix = service.getPackageName() + ".OPEN_";
        targets.put(prefix + "SEARCH", SearchMenuActivity.class);
        targets.put(prefix + "SHORTCUTS", ShortcutMenuActivity.class);
        targets.put(prefix + "SOCIAL", MenuActivity.class);
        targets.put(prefix + "DEV", DevMenuActivity.class);
        targets.put(prefix + "SETTINGS", SettingsMenuActivity.class);
        targets.put(prefix + "NOTIFICATIONS", NotificationsMenuActivity.class);
        IntentFilter filter = new IntentFilter();
        for (String action : targets.keySet()) filter.addAction(action);
        service.registerReceiver(this, filter, PERMISSION, null, Context.RECEIVER_EXPORTED);
    }

    @Override public void onReceive(Context context, Intent intent) {
        Class<?> target = targets.get(intent.getAction());
        if (target == null) return;
        // Android enforces the sender permission. Refuse a missing, redefined or
        // weaker permission if MacroDroid is removed or changes its manifest.
        try {
            PermissionInfo info = context.getPackageManager().getPermissionInfo(PERMISSION, 0);
            if (MACRODROID.equals(info.packageName)
                    && info.getProtection() == PermissionInfo.PROTECTION_SIGNATURE
                    && info.getProtectionFlags() == 0) {
                if(target==SearchMenuActivity.class&&LockScreenTabService.duplicateSearch())return;
                EdgeTabService.openButton(target, RockerKey.from(target, intent));
            }
        } catch (PackageManager.NameNotFoundException ignored) {
            // Launch Activity remains available without this integration.
        }
    }
}
