package dev.glide.edge;

import android.content.pm.ActivityInfo;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import static android.view.ViewGroup.LayoutParams.*;
import static dev.glide.edge.Art.*;

public final class FullscreenActivity extends SettingsPage {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        FrameLayout sample=new FrameLayout(this);
        Landscape night=new Landscape(this);
        night.setClipToOutline(false);
        night.apply(new Look(prefs,day),prefs.getBoolean(EdgeService.RIGHT,true),false);
        sample.addView(night,MATCH_PARENT,MATCH_PARENT);
        LinearLayout controls=stack(false);
        controls.setGravity(Gravity.CENTER);
        TextView title=label("Fullscreen",24,WHITE,true);
        title.setShadowLayer(8,0,2,INK);
        controls.addView(title,WRAP_CONTENT,WRAP_CONTENT);
        TextView help=label(EdgeService.active()?"Use the edge handle to adjust volume and brightness.":"Turn on Edge controls in Glide to try the handle.",14,WHITE,false);
        help.setShadowLayer(7,0,1,INK);
        help.setGravity(Gravity.CENTER);
        help.setPadding(d(40),d(5),d(40),d(18));
        controls.addView(help,WRAP_CONTENT,WRAP_CONTENT);
        LinearLayout actions=stack(true);
        TextView rotate=action("Rotate");
        rotate.setOnClickListener(v->rotateSample());
        actions.addView(rotate);
        TextView done=action("Done");
        done.setOnClickListener(v->finish());
        var gap=new LinearLayout.LayoutParams(WRAP_CONTENT,WRAP_CONTENT);
        gap.setMarginStart(d(12));
        actions.addView(done,gap);
        controls.addView(actions,WRAP_CONTENT,WRAP_CONTENT);
        var layout=new FrameLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT,Gravity.BOTTOM);
        layout.bottomMargin=d(40);
        sample.addView(controls,layout);
        setContentView(sample);
        WindowInsetsController bars=getWindow().getInsetsController();
        bars.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        bars.hide(WindowInsets.Type.systemBars());
    }

    // Applies only to this test activity. Leaving it returns to system rotation.
    @android.annotation.SuppressLint("SourceLockedOrientationActivity")
    private void rotateSample() {
        setRequestedOrientation(switch(getDisplay().getRotation()) {
            case Surface.ROTATION_0 -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
            case Surface.ROTATION_90 -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
            case Surface.ROTATION_270 -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT;
            default -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
        });
    }
}
