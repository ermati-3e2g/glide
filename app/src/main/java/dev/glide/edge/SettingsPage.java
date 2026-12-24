package dev.glide.edge;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import static android.view.ViewGroup.LayoutParams.*;
import static dev.glide.edge.Art.*;

abstract class SettingsPage extends Activity {
    boolean day;
    int INK=Art.INK, WHITE=Art.WHITE, SURFACE=Art.SURFACE, SOFT=Art.SOFT,
            MINT=Art.MINT, PEACH=Art.PEACH, TRACK=Art.TRACK;
    int accent(int base) {
        if(!day) return Color.luminance(base)<.24?MINT:base;
        if(Color.luminance(base)<.18) return base;
        return androidx.core.graphics.ColorUtils.blendARGB(base,Art.INK,.54f);
    }
    SharedPreferences prefs;
    LinearLayout body;

    @Override protected void onCreate(Bundle saved) {
        prefs=getSharedPreferences(EdgeService.PREFS,MODE_PRIVATE);
        day=Look.isDay(prefs,getResources().getConfiguration());
        if(day) {
            setTheme(R.style.Day);
            INK=0xfff2f5f7; WHITE=0xff14202a; SURFACE=0xffffffff; SOFT=0xff485c68;
            MINT=0xff00685b; PEACH=0xff934412; TRACK=0xffdce7eb;
        }
        super.onCreate(saved);
        getWindow().setDecorFitsSystemWindows(false);
        body=stack(false);
        body.setPadding(0,d(18),0,d(26));
        View page=createPage();
        page.setOnApplyWindowInsetsListener((v,i)-> {
            Insets insets=i.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            // Insets can arrive before the first layout, when the view still has zero width.
            int width=getWindowManager().getCurrentWindowMetrics().getBounds().width();
            int margin=Math.max(d(20),(width-insets.left-insets.right-d(maxWidth()))/2);
            v.setPadding(insets.left+margin,insets.top,insets.right+margin,insets.bottom);
            return i;
        });
        setContentView(page);
    }

    boolean expandedWidth() { return getResources().getConfiguration().screenWidthDp>=840; }
    int maxWidth() { return expandedWidth()?660:510; }

    View createPage() {
        ScrollView scroll=new ScrollView(this);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(body,MATCH_PARENT,WRAP_CONTENT);
        return scroll;
    }

    int d(float n) { return dp(this,n); }
    LinearLayout percentBar(String title,int min,int max,int value,int accent,java.util.function.IntConsumer changed) {
        LinearLayout group=stack(false),row=stack(true);
        row.addView(label(title,15,WHITE,true),weight());
        TextView reading=label(getString(R.string.percentage,value),15,accent,true);
        row.addView(reading);
        group.addView(row);
        SeekBar bar=new SeekBar(this);
        bar.setContentDescription(title);
        bar.setMin(min); bar.setMax(max); bar.setProgress(value);
        bar.setThumbTintList(ColorStateList.valueOf(accent));
        bar.setProgressTintList(ColorStateList.valueOf(accent));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b,int n,boolean user) {
                reading.setText(getString(R.string.percentage,n));
                if(user) changed.accept(n);
            }
            @Override public void onStartTrackingTouch(SeekBar b) {}
            @Override public void onStopTrackingTouch(SeekBar b) {}
        });
        group.addView(bar,MATCH_PARENT,d(48));
        return group;
    }
    LinearLayout.LayoutParams weight() { return new LinearLayout.LayoutParams(0,WRAP_CONTENT,1); }
    void section(String title) { add(label(title,20,WHITE,true),22); }
    void add(View view,int gap) {
        var params=new LinearLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT);
        params.topMargin=d(gap);
        body.addView(view,params);
    }
    LinearLayout stack(boolean horizontal) {
        LinearLayout layout=new LinearLayout(this);
        layout.setOrientation(horizontal?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        if (horizontal) layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }
    TextView label(String text,int size,int color,boolean medium) {
        TextView view=new TextView(this);
        view.setText(text);
        view.setTextColor(color);
        view.setTextSize(size);
        if (medium) view.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        else view.setLineSpacing(d(2),1);
        return view;
    }
    TextView action(String text) {
        TextView button=label(text,15,MINT,true);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(d(48));
        button.setPadding(d(16),0,d(16),0);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x3290e6d1),
                round(this,SURFACE,26),null));
        return button;
    }
}
