package dev.glide.edge;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.media.AudioManager;
import android.os.Build;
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

    Levels(Context context) {
        this.context = context;
        audio = context.getSystemService(AudioManager.class);
        displays = context.getSystemService(DisplayManager.class);
    }

    boolean canAdjustLight() { return Settings.System.canWrite(context); }

    @Override public int max(boolean light) {
        return light ? 100 : Math.max(1, audio.getStreamMaxVolume(STREAM_MUSIC));
    }

    @Override public int read(boolean light) {
        if (!light) return audio.getStreamVolume(STREAM_MUSIC);
        if (Build.VERSION.SDK_INT >= 36 && Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1) {
            try {
                float value = displays.getBrightness(Display.DEFAULT_DISPLAY, DisplayManager.BRIGHTNESS_UNIT_PERCENTAGE);
                if (Float.isFinite(value) && value >= 0) return Math.min(100, Math.round(value));
            } catch (SecurityException | IllegalArgumentException ignored) {
                // Still show the stored value if the current display isn't readable.
            }
        }
        int raw = getInt(context.getContentResolver(), SCREEN_BRIGHTNESS, 128);
        return Math.round(100f * (float)Math.sqrt(Math.max(0, raw - 1) / 254f));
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
                if (getInt(resolver, SCREEN_BRIGHTNESS_MODE, 0) == SCREEN_BRIGHTNESS_MODE_AUTOMATIC) {
                    return fail("Turn off adaptive brightness to adjust this older Android version");
                }
                int raw = 1 + Math.round(254f * level * level / 10000f);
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
