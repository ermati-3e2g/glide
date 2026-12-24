package dev.glide.edge;

import android.graphics.*;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import static android.view.ViewGroup.LayoutParams.*;
import static dev.glide.edge.Art.*;
import static dev.glide.edge.Look.*;

public final class InteractionActivity extends SettingsPage {
    private boolean position,wide;
    private int accent;
    private View map;
    private SeekBar horizontal,vertical,handleHeight;
    private final SharedPreferences.OnSharedPreferenceChangeListener sync=(store,key)->{
        if(EdgeService.RIGHT.equals(key)) { render(); return; }
        if(!position) return;
        if(handleHeight!=null && (EdgeService.HEIGHT.equals(key) || "landHeight".equals(key))) {
            handleHeight.setProgress(handleValue());
        }
        if(horizontal==null || vertical==null) return;
        if(axis(wide,true).equals(key) || axis(wide,false).equals(key)) {
            horizontal.setProgress(axisValue(true));
            vertical.setProgress(axisValue(false));
            map.invalidate();
        }
    };

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        position=getIntent().getIntExtra("page",0)==1;
        wide=getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE;
    }

    private void render() {
        Look look=new Look(prefs,day);
        horizontal=vertical=null;
        accent=accent(look.color(false));
        body.removeAllViews();
        LinearLayout header=stack(true);
        header.addView(label(position?"Panel position":"Gestures",25,WHITE,true),weight());
        TextView done=action("Done");
        done.setOnClickListener(v->finish());
        header.addView(done);
        add(header,0);
        if(position) placement(look);
        else gestures(look);
    }

    private void gestures(Look look) {
        add(label("Drag the center dot to move the handle. Swipe above or below it to use your shortcuts. Slide up to increase or down to decrease.",15,SOFT,false),15);
        LinearLayout demo=stack(true);
        demo.setBackground(round(this,SURFACE,22));
        demo.setPadding(d(18),d(12),d(18),d(12));
        LinearLayout words=stack(false),bars=stack(false);
        for(int i=0;i<2;i++) {
            int value=i==0?look.upper:look.lower;
            int color=value<2?accent(look.color(value==1)):SOFT;
            TextView text=label((i==0?"Upper half   ·   ":"Lower half   ·   ")+SWIPES[value],16,color,true);
            text.setGravity(Gravity.CENTER_VERTICAL);
            words.addView(text,MATCH_PARENT,d(40));
            View bar=new View(this);
            bar.setBackground(round(this,color,6));
            var params=new LinearLayout.LayoutParams(d(6),d(31));
            params.setMargins(0,d(2),0,d(2));
            bars.addView(bar,params);
            if(i==0) {
                View grip=new View(this);
                grip.setBackground(round(this,WHITE,6));
                var center=new LinearLayout.LayoutParams(d(6),d(6));
                center.setMargins(0,d(2),0,d(2));
                bars.addView(grip,center);
            }
        }
        if(!prefs.getBoolean(EdgeService.RIGHT,true)) {
            demo.addView(bars); words.setPadding(d(20),0,0,0);
        }
        demo.addView(words,weight());
        if(bars.getParent()==null) demo.addView(bars);
        add(demo,18);
        TextView motion=action("Show gesture demo");
        motion.setOnClickListener(v->new MotionDemo(this).show());
        add(motion,10);
        if(look.upper==look.lower) {
            String warning=look.upper==0?"Both halves change volume. Assign Brightness to one half to swipe for brightness.":
                    look.upper==1?"Both halves change brightness. Assign Volume to one half to swipe for volume.":
                    "Neither half adjusts levels. Choose Volume or Brightness to enable direct swipes.";
            add(label(warning,14,PEACH,true),10);
        }
        section("Upper half");
        select(SWIPES,look.upper,i->prefs.edit().putInt(TOP,i).apply());
        section("Lower half");
        select(SWIPES,look.lower,i->prefs.edit().putInt(BOTTOM,i).apply());
        add(percentBar("Swipe sensitivity",50,200,look.speed,accent,
                n->prefs.edit().putInt(SPEED,n).apply()),24);
        add(label("Higher sensitivity takes less movement. Tap to open the panel. Long press the handle or panel to open Glide settings.",14,SOFT,false),0);
        Switch transfer=new Switch(this);
        transfer.setText(R.string.edge_transfer);
        transfer.setTextSize(16);
        transfer.setTextColor(WHITE);
        transfer.setMinHeight(d(52));
        transfer.setChecked(look.transfer);
        transfer.setOnClickListener(v->prefs.edit().putBoolean(TRANSFER,transfer.isChecked()).apply());
        add(transfer,12);
        add(label("Drag sideways from anywhere on the handle. Release past the middle of the screen to switch sides. Your handle height stays the same.",14,SOFT,false),0);
        add(percentBar("Handle opacity",12,100,prefs.getInt(EdgeService.OPACITY,40),accent,
                n->prefs.edit().putInt(EdgeService.OPACITY,n).apply()),18);
        add(label("Swipe actions are independent of the sliders shown in the panel.",13,SOFT,false),0);
        TextView reset=action("Reset gestures");
        reset.setOnClickListener(v->{prefs.edit().remove(TOP).remove(BOTTOM).remove(SPEED).remove(TRANSFER).apply(); render();});
        add(reset,16);
    }

    private void placement(Look look) {
        section("Handle height");
        select(new String[]{"Portrait","Landscape"},wide?1:0,i->wide=i==1);
        LinearLayout height=percentBar("Top to bottom",0,100,handleValue(),accent,
                n->prefs.edit().putInt(wide?"landHeight":EdgeService.HEIGHT,n).apply());
        handleHeight=(SeekBar)height.getChildAt(1);
        add(height,8);
        section("Panel placement");
        select(new String[]{"Follow","Fixed","Float"},look.placement,i->prefs.edit().putInt(POSITION,i).apply());
        String help=switch(look.placement) {
            case FOLLOW -> "The panel opens beside the handle. Drag the center dot along the edge to move it.";
            case FIXED -> "Choose a screen position below. The panel opens here even if you move the handle.";
            default -> "Drag the grip at the top of the open panel to move it. Tap the grip to return to the handle.";
        };
        add(label(help,15,SOFT,false),14);
        if(look.placement==FOLLOW) return;
        if(look.placement==FLOAT) {
            Switch pin=new Switch(this);
            pin.setText(R.string.stay_open);
            pin.setTextSize(16);
            pin.setTextColor(WHITE);
            pin.setMinHeight(d(52));
            pin.setChecked(look.pinned);
            pin.setOnClickListener(v->prefs.edit().putBoolean(PIN,pin.isChecked()).apply());
            add(pin,10);
            add(label("Keeps the panel visible through outside taps and the idle timeout. It closes on rotation or screen lock.",13,SOFT,false),0);
        }
        section("Screen position");
        var screen=getWindowManager().getCurrentWindowMetrics().getBounds();
        int shortEdge=Math.min(screen.width(),screen.height());
        int longEdge=Math.max(screen.width(),screen.height());
        PanelLayout layout=new PanelLayout(this,look,(wide?shortEdge:longEdge)-d(64),(wide?longEdge:shortEdge)-d(16));
        map=new View(this) {
            private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas c) {
                var bounds=getWindowManager().getCurrentWindowMetrics().getBounds();
                int shorter=Math.min(bounds.width(),bounds.height());
                float aspect=Math.max(bounds.width(),bounds.height())/(float)shorter;
                float ratio=wide?aspect:1/aspect;
                float h=Math.min(getHeight()*.94f,(getWidth()-d(8))/ratio);
                float w=h*ratio;
                float x=(getWidth()-w)/2f,y=(getHeight()-h)/2f;
                p.setColor(TRACK); c.drawRoundRect(x,y,x+w,y+h,d(14),d(14),p);
                p.setColor(SURFACE); c.drawRoundRect(x+d(2),y+d(2),x+w-d(2),y+h-d(2),d(12),d(12),p);
                float unit=Math.min(w,h)/shorter;
                float pw=Math.min(w-d(8),unit*layout.width);
                float ph=Math.min(h-d(8),unit*layout.height);
                float left=x+d(4)+(w-pw-d(8))*axisValue(true)/100f;
                float top=y+d(4)+(h-ph-d(8))*axisValue(false)/100f;
                p.setColor(accent);
                c.drawRoundRect(left,top,left+pw,top+ph,d(5),d(5),p);
                p.setColor(INK);
                c.drawCircle(left+pw/2,top+ph/2,d(2),p);
            }
        };
        var params=new LinearLayout.LayoutParams(MATCH_PARENT,d(162));
        params.topMargin=d(10); body.addView(map,params);
        for(boolean x:new boolean[]{true,false}) {
            LinearLayout group=percentBar(x?"Left to right":"Top to bottom",0,100,axisValue(x),accent,n->{
                prefs.edit().putInt(axis(wide,x),n).apply(); map.invalidate();
            });
            SeekBar bar=(SeekBar)group.getChildAt(1);
            if(x) horizontal=bar; else vertical=bar;
            add(group,6);
        }
        TextView center=action("Center panel");
        center.setOnClickListener(v->{prefs.edit().putInt(axis(wide,true),50).putInt(axis(wide,false),50).apply(); render();});
        add(center,8);
    }

    private int axisValue(boolean x) {
        return prefs.getInt(axis(wide,x),x?(prefs.getBoolean(EdgeService.RIGHT,true)?100:0):50);
    }

    private int handleValue() {
        int portrait=prefs.getInt(EdgeService.HEIGHT,60);
        return wide?prefs.getInt("landHeight",portrait):portrait;
    }

    private void select(String[] labels,int choice,java.util.function.IntConsumer change) {
        LinearLayout row=stack(true);
        row.setBackground(round(this,SURFACE,28)); row.setPadding(d(3),d(3),d(3),d(3));
        for(int i=0;i<labels.length;i++) {
            final int index=i;
            TextView b=label(labels[i],labels.length==4?14:15,i==choice?INK:SOFT,true);
            b.setMinHeight(d(48)); b.setGravity(Gravity.CENTER);
            b.setSelected(i==choice);
            if(i==choice) b.setBackground(round(this,accent,24));
            b.setOnClickListener(v->{change.accept(index); render();});
            row.addView(b,weight());
        }
        add(row,9);
    }

    @Override protected void onResume() {
        super.onResume();
        render();
        prefs.registerOnSharedPreferenceChangeListener(sync);
    }

    @Override protected void onPause() {
        prefs.unregisterOnSharedPreferenceChangeListener(sync);
        super.onPause();
    }
}
