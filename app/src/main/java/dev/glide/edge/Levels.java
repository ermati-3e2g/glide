package dev.glide.edge;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Display;
import android.widget.Toast;

import static android.media.AudioManager.STREAM_MUSIC;
import static android.provider.Settings.System.*;

final class Levels implements Rail.Source {
    private final Context context;
    private final AudioManager audio;
    private final DisplayManager displays;
    private Toast notice;
    private final Handler verification=new Handler(Looper.getMainLooper());

    Levels(Context context) {
        this.context = context;
        audio = context.getSystemService(AudioManager.class);
        displays = context.getSystemService(DisplayManager.class);
    }

    boolean canAdjustLight() { return Settings.System.canWrite(context); }

    void cancelLightCheck() { verification.removeCallbacksAndMessages(null); }

    // The display API accepts a request without returning the applied level.
    // Allow it to settle. Retry once only if manual mode is still active
    // and the display remains at the original value, never chase other levels.
    void finishLight(int before,int target) {
        cancelLightCheck();
        if(before==target || adaptive()) return;
        verification.postDelayed(()->{
            if(adaptive() || !canAdjustLight() || read(true)!=before) return;
            if(!write(true,target)) return;
            verification.postDelayed(()->{
                if(!adaptive() && read(true)==before)
                    fail("Brightness stayed the same. Check app or display limits.");
            },400);
        },240);
    }

    boolean adaptive() {
        return getInt(context.getContentResolver(),SCREEN_BRIGHTNESS_MODE,SCREEN_BRIGHTNESS_MODE_MANUAL)
                ==SCREEN_BRIGHTNESS_MODE_AUTOMATIC;
    }

    // Only changed by an explicit tap in settings. Gestures and presets never
    // change the device's brightness mode, even if adaptive changes ramp slowly.
    void setAdaptive(boolean enabled) {
        try {
            if (canAdjustLight() && putInt(context.getContentResolver(),SCREEN_BRIGHTNESS_MODE,
                    enabled?SCREEN_BRIGHTNESS_MODE_AUTOMATIC:SCREEN_BRIGHTNESS_MODE_MANUAL)
                    && adaptive()==enabled) return;
        } catch (SecurityException | IllegalArgumentException | UnsupportedOperationException ignored) {
            // Device policy may prevent mode changes even with WRITE_SETTINGS.
        }
        fail("Change adaptive brightness in Android display settings");
    }

    @Override public int max(boolean light) {
        return light ? 100 : Math.max(1, audio.getStreamMaxVolume(STREAM_MUSIC));
    }

    @Override public int read(boolean light) {
        if (!light) return audio.getStreamVolume(STREAM_MUSIC);
        if (Build.VERSION.SDK_INT >= 36 && Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1) {
            try {
                float value = displays.getBrightness(Display.DEFAULT_DISPLAY, DisplayManager.BRIGHTNESS_UNIT_PERCENTAGE);
                if (Float.isFinite(value) && value >= 0) return Math.min(100, Math.round(value));
            } catch (SecurityException | IllegalArgumentException | UnsupportedOperationException ignored) {
                // Still show the stored value if the current display isn't readable.
            }
        }
        int raw = getInt(context.getContentResolver(), SCREEN_BRIGHTNESS, 128);
        // Invert the monotone legacy curve used by write(). Each percentage
        // has its own integer setting, including the dimmest steps.
        return Math.min(100,Math.round(((float)Math.sqrt(1+.0616f*Math.max(0,raw-1))-1)/.0308f));
    }

    @Override public boolean write(boolean light, int level) {
        try {
            if (!light) {
                if (audio.isVolumeFixed()) return fail("This device controls its own volume");
                audio.setStreamVolume(STREAM_MUSIC, level, 0);
            } else if (!canAdjustLight()) {
                return fail("Allow brightness control in Glide");
            } else if (Build.VERSION.SDK_INT >= 36 && Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1) {
                displays.setBrightness(Display.DEFAULT_DISPLAY, level, DisplayManager.BRIGHTNESS_UNIT_PERCENTAGE);
            } else {
                var resolver = context.getContentResolver();
                if (adaptive()) {
                    return fail("Turn off Adaptive brightness in Glide to adjust this display");
                }
                int raw = 1 + level + Math.round(154f * level * level / 10000f);
                if (!putInt(resolver, SCREEN_BRIGHTNESS, raw)) return fail("Brightness unavailable");
            }
            return true;
        } catch (SecurityException | IllegalArgumentException | UnsupportedOperationException e) {
            return fail(light ? "Android blocked this brightness change" : "Media volume unavailable");
        }
    }

    private boolean fail(String message) {
        if (notice != null) notice.cancel();
        notice = Toast.makeText(context, message, Toast.LENGTH_SHORT);
        notice.show();
        return false;
    }
}
