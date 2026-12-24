package dev.glide.edge;

import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

import static android.view.ViewGroup.LayoutParams.*;
import static dev.glide.edge.Art.*;
import static dev.glide.edge.EdgeService.*;

public final class MainActivity extends SettingsPage {
    private LinearLayout accessGroup;
    private LinearLayout edgeChoices;
    private final SharedPreferences.OnSharedPreferenceChangeListener edgeChanged=(store,key)->{
        if(RIGHT.equals(key)) renderPreview();
    };
    private Landscape scene;
    private FrameLayout preview;
    private Panel panel;
    private Levels levels;
    private TextView live;
    private int volume=-1,brightnessValue=-1,max=-1;
    private final Runnable refresh=new Runnable() {
        @Override public void run() {
            if(panel==null) return;
            panel.refresh();
            int v=levels.read(false), b=levels.read(true), m=levels.max(false);
            if(v!=volume||b!=brightnessValue||m!=max) {
                live.setText(getString(R.string.live_levels,Math.round(100f*v/m),b));
                volume=v;brightnessValue=b;max=m;
            }
            preview.postDelayed(this,250);
        }
    };
    private Switch toggle,adaptive;
    private TextView status, overlay, brightness, percent, gestureHelp;
    private SeekBar handleOpacity;
    @Override int maxWidth() { return expandedWidth()?1320:510; }
    private final BroadcastReceiver changes = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { update(); }
    };

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);

        PresetActivity.backupUpgrade(this,prefs);
        levels=new Levels(this);
        LinearLayout banner=stack(true);
        ImageView mark=new ImageView(this);
        mark.setImageResource(R.drawable.mark);
        mark.setScaleType(ImageView.ScaleType.MATRIX);
        Matrix markScale = new Matrix();
        markScale.setScale(2f/3,2f/3);
        markScale.postTranslate(-d(18),-d(18));
        mark.setImageMatrix(markScale);
        banner.addView(mark,d(36),d(36));
        TextView title=label("Glide",32,WHITE,true);
        title.setLetterSpacing(-.04f);
        title.setPadding(d(9),0,0,0);
        banner.addView(title,weight());
        TextView presets=action("Presets");
        presets.setOnClickListener(v->startActivityForResult(new Intent(this,PresetActivity.class),42));
        var slotPreset=new LinearLayout.LayoutParams(WRAP_CONTENT,WRAP_CONTENT);
        slotPreset.setMarginEnd(d(6));
        banner.addView(presets,slotPreset);
        TextView customize=action("Customize");
        View.OnClickListener open=v->startActivity(new Intent(this,AppearanceActivity.class));
        customize.setOnClickListener(open);
        banner.addView(customize);
        add(banner,0);
        LinearLayout overview=body, details=body;
        if(expandedWidth()) {
            overview=stack(false);
            details=stack(false);
            LinearLayout columns=stack(true);
            columns.setGravity(Gravity.TOP);
            var left=weight();
            left.setMarginEnd(d(28));
            columns.addView(overview,left);
            columns.addView(details,weight());
            add(columns,8);
        }
        scene=new Landscape(this);
        preview=new FrameLayout(this) {
            @Override public boolean onInterceptTouchEvent(MotionEvent e) {return true;}
        };
        preview.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        preview.addView(scene,MATCH_PARENT,MATCH_PARENT);
        preview.setContentDescription("Live panel preview. Tap to customize.");
        preview.setOnClickListener(open);
        var size=new LinearLayout.LayoutParams(MATCH_PARENT,d(expandedWidth()?368:216));
        size.topMargin=d(14);
        overview.addView(preview,size);
        live=label("",14,SOFT,true);
        live.setGravity(Gravity.CENTER);
        addTo(overview,live,8);

        LinearLayout power=stack(true);
        power.setPadding(d(18),d(15),d(16),d(15));
        power.setBackground(round(this,SURFACE,24));
        LinearLayout text=stack(false);
        text.addView(label("Edge controls",19,WHITE,true));
        status=label("",14,SOFT,false);
        status.setPadding(0,d(3),0,0);
        text.addView(status);
        power.addView(text,weight());
        toggle=new Switch(this);
        toggle.setContentDescription("Edge controls");
        toggle.setSwitchMinWidth(d(54));
        toggle.setMinHeight(d(48));
        toggle.setOnClickListener(v-> {
            if (EdgeService.active()) {
                stopService(new Intent(this,EdgeService.class));
            } else if (!Settings.canDrawOverlays(this)) {
                toggle.setChecked(false);
                access(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
            } else startForegroundService(new Intent(this,EdgeService.class));
        });
        power.addView(toggle);
        power.setOnClickListener(v->toggle.performClick());
        addTo(overview,power,14);
        gestureHelp=label("",14,SOFT,false);
        addTo(overview,gestureHelp,12);
        LinearLayout links=stack(true);
        for(int index=0;index<2;index++) {
            int page=index;
            TextView shortcut=action(index==0?"Gestures":"Position");
            shortcut.setOnClickListener(v->startActivity(new Intent(this,InteractionActivity.class).putExtra("page",page)));
            var slot=weight();
            if(index==1) slot.setMarginStart(d(10));
            links.addView(shortcut,slot);
        }
        addTo(overview,links,12);

        accessGroup=stack(false);
        accessGroup.addView(label("Access",20,WHITE,true));
        LinearLayout permissions=stack(false);
        permissions.setBackground(round(this,SURFACE,22));
        overlay=permission(permissions,"Display over other apps",Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
        View line = new View(this);
        line.setBackgroundColor(0x20ffffff);
        var divider = new LinearLayout.LayoutParams(MATCH_PARENT,1);
        divider.setMargins(d(18),0,d(18),0);
        permissions.addView(line,divider);
        brightness=permission(permissions,"Modify system settings",Settings.ACTION_MANAGE_WRITE_SETTINGS);
        var permissionParams = new LinearLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT);
        permissionParams.topMargin=d(10);
        accessGroup.addView(permissions,permissionParams);
        TextView hint=label("Glide needs display access for the handle and settings access for screen brightness.",13,SOFT,false);
        hint.setPadding(0,d(9),0,0);
        accessGroup.addView(hint);
        addTo(overview,accessGroup,22);

        LinearLayout settings=stack(false);
        settings.setBackground(round(this,SURFACE,22));
        settings.setPadding(d(17),d(5),d(16),d(5));
        boolean follows=prefs.getBoolean(Look.FOLLOW_SYSTEM,false);
        TextView theme=label(follows?"Theme  ·  "+getString(day?R.string.theme_light:R.string.theme_dark):"Theme",16,WHITE,true);
        theme.setPadding(d(3),d(10),0,d(10));
        settings.addView(theme);
        settings.addView(choices(Look.FOLLOW_SYSTEM,new String[]{getString(R.string.theme_dark),
                getString(R.string.theme_light),getString(R.string.theme_follow)},follows?2:day?1:0));
        TextView hintTheme=label("Built-in colors adapt to the theme. Custom colors stay the same.",13,SOFT,false);
        hintTheme.setPadding(d(3),d(8),d(3),0);
        settings.addView(hintTheme);
        Switch feedback=new Switch(this);
        feedback.setText(R.string.haptics);
        feedback.setTextColor(WHITE);
        feedback.setTextSize(16);
        feedback.setMinHeight(d(50));
        feedback.setChecked(prefs.getBoolean(Look.HAPTICS,false));
        feedback.setOnClickListener(v->{
            prefs.edit().putBoolean(Look.HAPTICS,feedback.isChecked()).apply();
            if(feedback.isChecked()) feedback.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            renderPreview();
        });
        settings.addView(feedback);
        TextView feedbackHint=label("Light taps on sliders and media buttons follow Android’s touch feedback setting.",13,SOFT,false);
        feedbackHint.setPadding(d(3),0,d(3),d(8));
        settings.addView(feedbackHint);
        var device=getSharedPreferences(Startup.STORE,MODE_PRIVATE);
        Switch boot=new Switch(this);
        boot.setText(R.string.boot);
        boot.setTextColor(WHITE); boot.setTextSize(16);
        boot.setMinHeight(d(50)); boot.setSwitchMinWidth(d(54));
        boot.setChecked(device.getBoolean(Startup.ENABLED,true));
        boot.setOnClickListener(v->device.edit().putBoolean(Startup.ENABLED,boot.isChecked()).apply());
        settings.addView(boot);
        addTo(overview,settings,14);
        addTo(details,label("Panel controls",20,WHITE,true),22);
        LinearLayout controls=stack(false);
        controls.setBackground(round(this,SURFACE,24));
        controls.setPadding(d(17),d(5),d(16),d(5));
        control(controls,Look.AUDIO,"Media volume",true);
        control(controls,Look.DISPLAY,"Brightness",true);
        adaptive=new Switch(this);
        adaptive.setText(R.string.adaptive);
        adaptive.setTextSize(16);
        adaptive.setTextColor(WHITE);
        adaptive.setMinHeight(d(50));
        adaptive.setSwitchMinWidth(d(54));
        adaptive.setOnClickListener(v->{
            if(levels.canAdjustLight()) levels.setAdaptive(adaptive.isChecked());
            else access(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            adaptive.setChecked(levels.adaptive());
        });
        controls.addView(adaptive,MATCH_PARENT,WRAP_CONTENT);
        TextView response=label("This changes Android’s setting for all apps. Turn it off for faster manual adjustments. When on, Android can fade or override changes.",13,SOFT,false);
        response.setPadding(0,0,0,d(14));
        controls.addView(response);
        View dividerLine=new View(this);
        dividerLine.setBackgroundColor(0x24ffffff);
        controls.addView(dividerLine,MATCH_PARENT,1);
        control(controls,Look.MUTE,"Mute media",false);
        control(controls,Look.PLAY,"Play / pause",false);
        control(controls,Look.SKIP,"Previous / next",false);
        addTo(details,controls,10);
        TextView fullscreen=action("Try fullscreen and rotation");
        fullscreen.setOnClickListener(v->startActivity(new Intent(this,FullscreenActivity.class)));
        addTo(overview,fullscreen,12);
        addTo(details,label("Handle",20,WHITE,true),22);
        LinearLayout options=stack(false);
        options.setPadding(d(16),d(14),d(16),d(12));
        options.setBackground(round(this,SURFACE,24));
        edgeChoices=choices(RIGHT,new String[]{"Left edge","Right edge"},prefs.getBoolean(RIGHT,true)?1:0);
        options.addView(edgeChoices);
        LinearLayout line2=stack(true);
        line2.setPadding(d(3),d(16),d(3),0);
        line2.addView(label("Handle opacity",16,WHITE,true),weight());
        int opacity = prefs.getInt(OPACITY,40);
        percent=label(opacity+"%",15,MINT,true);
        line2.addView(percent);
        options.addView(line2);
        SeekBar alpha=handleOpacity=new SeekBar(this);
        alpha.setContentDescription("Handle opacity");
        alpha.setMin(12); alpha.setMax(100); alpha.setProgress(opacity);
        alpha.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            @Override public void onProgressChanged(SeekBar bar,int value,boolean user) {
                percent.setText(getString(R.string.percentage,value));
                if(user) prefs.edit().putInt(OPACITY,value).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        options.addView(alpha,MATCH_PARENT,d(48));
        TextView timeout=label("Hide after",16,WHITE,true);
        timeout.setPadding(d(3),0,0,d(10));
        options.addView(timeout);
        int seconds=prefs.getInt(TIME,3);
        options.addView(choices(TIME,new String[]{"2 sec","3 sec","5 sec"},seconds==2?0:seconds==3?1:2));
        addTo(details,options,10);
        TextView about=action("About Glide");
        about.setOnClickListener(v->startActivity(new Intent(this,AboutActivity.class)));
        addTo(details,about,18);
        addTo(details,label("Fine adjustments",20,WHITE,true),22);
        addTo(details,label("Drag anywhere on a slider. Tap above or below its level to change one step. Glide remembers separate handle heights in portrait and landscape.",15,SOFT,false),8);
    }

    private void addTo(LinearLayout column,View child,int gap) {
        var params=new LinearLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT);
        params.topMargin=d(gap);
        column.addView(child,params);
    }

    @Override protected void onStart() {
        super.onStart();
        IntentFilter filter=new IntentFilter(CHANGED);
        registerReceiver(changes,filter,RECEIVER_NOT_EXPORTED);
    }

    @Override protected void onStop() {
        unregisterReceiver(changes);
        super.onStop();
    }

    @Override protected void onResume() {
        super.onResume();
        prefs.registerOnSharedPreferenceChangeListener(edgeChanged);
        renderPreview();
        update();
    }

    @Override protected void onPause() {
        prefs.unregisterOnSharedPreferenceChangeListener(edgeChanged);
        preview.removeCallbacks(refresh);
        super.onPause();
    }

    @Override protected void onActivityResult(int request,int result,Intent intent) {
        super.onActivityResult(request,result,intent);
        if(request==42 && result==RESULT_OK) recreate();
    }

    private void renderPreview() {
        Look look=new Look(prefs,day);
        boolean right=prefs.getBoolean(RIGHT,true);
        highlight(edgeChoices,right?1:0);
        scene.apply(look,right,false);
        if(panel!=null) preview.removeView(panel.view);
        panel=new Panel(this,levels,look,right,Integer.MAX_VALUE);
        panel.view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        int previewHeight=expandedWidth()?d(368):Math.max(d(216),Math.min(panel.height+d(22),d(306)));
        preview.getLayoutParams().height=previewHeight;
        preview.requestLayout();
        float factor=Math.min(expandedWidth()?1.2f:1f,Math.min((previewHeight-d(22))/(float)panel.height,
                (float)d(expandedWidth()?330:255)/panel.width));
        panel.view.setScaleX(factor); panel.view.setScaleY(factor);
        panel.view.setPivotX(right?panel.width:0);
        panel.view.setPivotY(panel.height/2f);
        var params=new FrameLayout.LayoutParams(panel.width,panel.height,
                Gravity.CENTER_VERTICAL|(right?Gravity.END:Gravity.START));
        params.setMargins(d(16),0,d(16),0);
        preview.addView(panel.view,params);
        preview.removeCallbacks(refresh);
        refresh.run();
    }

    private void update() {
        boolean allowed=Settings.canDrawOverlays(this), light=Settings.System.canWrite(this);
        boolean on=EdgeService.active() && allowed;
        accessGroup.setVisibility(allowed && light ? View.GONE : View.VISIBLE);
        toggle.setChecked(on);
        Look look=new Look(prefs,day);
        gestureHelp.setText(getString(R.string.swipe_hint,Look.SWIPES[look.upper],Look.SWIPES[look.lower]));
        int opacity=prefs.getInt(OPACITY,40);
        handleOpacity.setProgress(opacity);
        percent.setText(getString(R.string.percentage,opacity));
        String active=look.dual()?"Volume and brightness":look.audio?"Media volume":"Brightness";
        if(!light && look.display) active="Brightness needs access";
        status.setText(!allowed?"Allow display access to start":!on?"Off":active);
        status.setTextColor(on?MINT:SOFT);
        state(overlay,allowed);
        state(brightness,light);
        adaptive.setChecked(levels.adaptive());
    }

    private void control(LinearLayout parent,String key,String title,boolean slider) {
        Switch option=new Switch(this);
        option.setText(title);
        option.setChecked(prefs.getBoolean(key,slider));
        option.setTextColor(WHITE);
        option.setTextSize(16);
        option.setMinHeight(d(51));
        option.setSwitchMinWidth(d(54));
        option.setOnClickListener(v->{
            if(slider && !option.isChecked() &&
                    !prefs.getBoolean(key.equals(Look.AUDIO)?Look.DISPLAY:Look.AUDIO,true)) {
                option.setChecked(true);
                Toast.makeText(this,"Keep one slider on, or turn off Edge controls.",Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putBoolean(key,option.isChecked()).apply();
            renderPreview();
            update();
        });
        parent.addView(option,MATCH_PARENT,WRAP_CONTENT);
    }

    private void state(TextView row, boolean ready) {
        row.setText(ready?"Allowed":"Allow  ›");
        row.setTextColor(ready?MINT:PEACH);
    }

    private void access(String action) {
        try {
            startActivity(new Intent(action,Uri.parse("package:"+getPackageName())));
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(action));
        }
    }

    private TextView permission(LinearLayout parent,String name,String action) {
        LinearLayout row=stack(true);
        row.setPadding(d(18),d(14),d(18),d(14));
        row.setMinimumHeight(d(56));
        row.addView(label(name,15,WHITE,true),weight());
        TextView state=label("",14,MINT,true);
        state.setPadding(d(6),0,0,0);
        row.addView(state);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x2690e6d1),null,round(this,WHITE,22)));
        row.setOnClickListener(v->access(action));
        parent.addView(row,MATCH_PARENT,WRAP_CONTENT);
        return state;
    }

    private LinearLayout choices(String key, String[] labels, int index) {
        LinearLayout row=stack(true);
        row.setPadding(d(3),d(3),d(3),d(3));
        row.setBackground(round(this,INK,28));
        for (int i=0;i<labels.length;i++) {
            final int selected=i;
            TextView option=label(labels[i],15,WHITE,true);
            option.setGravity(Gravity.CENTER);
            option.setMinHeight(d(48));
            option.setOnClickListener(v->{
                if (key.equals(Look.FOLLOW_SYSTEM)) {
                    if(selected==index) return;
                    var change=prefs.edit();
                    if(selected==2) change.putBoolean(Look.FOLLOW_SYSTEM,true);
                    else change.remove(Look.FOLLOW_SYSTEM).putBoolean(Look.DAY,selected==1);
                    change.apply();
                    recreate();
                    return;
                } else if (key.equals(RIGHT)) {
                    prefs.edit().putBoolean(RIGHT,selected==1).apply();
                } else prefs.edit().putInt(TIME,new int[]{2,3,5}[selected]).apply();
                highlight(row,selected);
            });
            var slot=weight();
            if(key.equals(Look.FOLLOW_SYSTEM) && i==2) slot.weight=1.65f;
            row.addView(option,slot);
        }
        highlight(row,index);
        return row;
    }

    private void highlight(LinearLayout row,int index) {
        for (int i=0;i<row.getChildCount();i++) {
            TextView button=(TextView)row.getChildAt(i);
            button.setSelected(i==index);
            button.setTextColor(i==index?INK:SOFT);
            button.setBackground(i==index?round(this,MINT,26):null);
        }
    }

}
