package dev.glide.edge;

import android.content.*;
import android.provider.Settings;
import android.util.Log;

public final class Startup extends BroadcastReceiver {
    static final String STORE="device", ENABLED="boot";
    @Override public void onReceive(Context context,Intent intent) {
        if(!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        if(!context.getSharedPreferences(STORE,Context.MODE_PRIVATE).getBoolean(ENABLED,true)
                || !Settings.canDrawOverlays(context)) return;
        try {
            context.startForegroundService(new Intent(context,EdgeService.class));
        } catch(IllegalStateException | SecurityException denied) {
            Log.w("Glide","Android prevented startup after unlock",denied);
        }
    }
}
