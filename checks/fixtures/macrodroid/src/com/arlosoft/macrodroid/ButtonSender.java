package com.arlosoft.macrodroid;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Emulate MacroDroid's Send Intent action from a separate Android UID. */
public final class ButtonSender extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent request) {
        context.sendBroadcast(new Intent(request.getAction()).setPackage("dev.vlad.socialmenu"));
    }
}
