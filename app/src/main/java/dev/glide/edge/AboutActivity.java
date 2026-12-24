package dev.glide.edge;

import android.os.*;
import android.widget.*;

public final class AboutActivity extends SettingsPage {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        LinearLayout header=stack(true);
        header.addView(label("About Glide",26,WHITE,true),weight());
        TextView done=action("Done");
        done.setOnClickListener(v->finish());
        header.addView(done); add(header,0);
        add(label("Quick access to volume, brightness and playback from the edge of your screen.",16,SOFT,false),16);
        section("App details");
        detail("Version",BuildConfig.VERSION_NAME+"  ("+BuildConfig.VERSION_CODE+")");
        detail("Built",BuildConfig.BUILD_DATE);
        detail("Build type",BuildConfig.BUILD_TYPE);
        detail("Package",getPackageName());
        detail("Device",Build.MODEL+"  ·  Android "+Build.VERSION.RELEASE);
        section("Privacy");
        add(label("Your presets stay on this device. Glide has no internet permission. Android grants overlay access for the handle and system settings access for brightness.",15,SOFT,false),10);
        section("Startup");
        add(label("When Start after restart is on, Glide starts after the first unlock. Android can delay startup if background activity is restricted.",15,SOFT,false),10);
    }
    private void detail(String name,String value) {
        LinearLayout row=stack(true);
        row.setBackground(dev.glide.edge.Art.round(this,SURFACE,14));
        row.setPadding(d(14),d(14),d(14),d(14));
        row.addView(label(name,14,SOFT,false),weight());
        row.addView(label(value,14,WHITE,true));
        add(row,5);
    }
}
