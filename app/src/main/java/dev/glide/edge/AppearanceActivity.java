package dev.glide.edge;

import android.content.res.ColorStateList;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import static android.view.ViewGroup.LayoutParams.*;
import static dev.glide.edge.Art.*;
import static dev.glide.edge.Look.*;

public final class AppearanceActivity extends SettingsPage {
    private final Sample sample=new Sample();
    private Panel current;
    private Levels levels;
    private int realVolume=-1,realLight=-1;
    private final Runnable monitor=new Runnable() {
        @Override public void run() {
            if(sample.sync(levels) && current!=null) current.refresh();
            preview.postDelayed(this,250);
        }
    };

    @Override protected void onResume() {
        super.onResume();
        monitor.run();
    }
    @Override protected void onPause() {
        preview.removeCallbacks(monitor);
        super.onPause();
    }
    private FrameLayout preview;
    private Landscape landscape;
    private LinearLayout tabs,sizes,lengths,custom;
    private ScrollView options;
    private TextView done,mode,amount;
    private Switch numbers;
    private SeekBar scale;
    private static final int LOOKS=0, SLIDER=1, PALETTES=2, DIMENSIONS=3, HOUSING=4;
    private int page;
    private boolean wide;

    private final class Sample implements Rail.Source {
        private int volume, brightness, limit=25;
        boolean sync(Levels levels) {
            int v=levels.read(false), b=levels.read(true), m=levels.max(false);
            boolean change=false;
            if(v!=realVolume||m!=limit) { volume=realVolume=v; limit=m; change=true; }
            if(b!=realLight) { brightness=realLight=b; change=true; }
            return change;
        }
        @Override public int read(boolean light) { return light?brightness:volume; }
        @Override public int max(boolean light) { return light?100:limit; }
        @Override public boolean write(boolean light,int value) {
            if (light) brightness=value;
            else volume=value;
            return true;
        }
    }

    @Override int maxWidth() { return expandedWidth()?1320:wide?940:600; }

    private int columns() {
        return expandedWidth()?Math.min(5,getResources().getConfiguration().screenWidthDp/232):3;
    }

    private void finishRow(LinearLayout row,int columns) {
        while(row.getChildCount()<columns) row.addView(new Space(this),weight());
    }

    @Override View createPage() {
        var config=getResources().getConfiguration();
        wide=expandedWidth() || config.screenWidthDp>=680 && config.screenWidthDp>config.screenHeightDp;
        LinearLayout root=stack(wide);
        if(expandedWidth()) root.setGravity(Gravity.TOP);
        LinearLayout stage=stack(false);
        LinearLayout settings=stack(false);
        if(wide) {
            root.addView(stage,new LinearLayout.LayoutParams(0,expandedWidth()?WRAP_CONTENT:MATCH_PARENT,expandedWidth()?.82f:1));
            root.addView(settings,new LinearLayout.LayoutParams(0,MATCH_PARENT,1));
            stage.setPadding(0,0,d(expandedWidth()?24:14),0);
        } else {
            root.addView(stage,MATCH_PARENT,WRAP_CONTENT);
            root.addView(settings,new LinearLayout.LayoutParams(MATCH_PARENT,0,1));
        }
        LinearLayout header=stack(true);
        header.setPadding(0,d(wide?2:10),0,d(10));
        header.addView(label("Customize",26,WHITE,true),weight());
        done=action("Done");
        done.setOnClickListener(v->finish());
        header.addView(done);
        stage.addView(header);
        preview=new FrameLayout(this);
        preview.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        landscape=new Landscape(this);
        preview.addView(landscape,MATCH_PARENT,MATCH_PARENT);
        int h=Math.max(160,Math.min(338,Math.round(config.screenHeightDp*.40f)));
        if(expandedWidth()) h=Math.min(566,Math.max(160,config.screenHeightDp-220));
        stage.addView(preview,wide&&!expandedWidth()?new LinearLayout.LayoutParams(MATCH_PARENT,0,1)
                :new LinearLayout.LayoutParams(MATCH_PARENT,d(h)));
        TextView info=label("Try the sliders here without changing your settings.",13,SOFT,false);
        info.setGravity(Gravity.CENTER);
        info.setPadding(0,d(7),0,d(10));
        stage.addView(info);
        tabs=choices("tab",new String[]{"Looks","Slider","Colors","Size","Case"});
        settings.setPadding(0,wide?d(6):0,0,0);
        settings.addView(tabs);
        options=new ScrollView(this);
        options.setVerticalScrollBarEnabled(true);
        options.addView(body,MATCH_PARENT,WRAP_CONTENT);
        body.setPadding(0,d(7),0,d(14));
        settings.addView(options,new LinearLayout.LayoutParams(MATCH_PARENT,0,1));
        return root;
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        levels=new Levels(this);
        sample.sync(levels);
        page=saved==null?LOOKS:saved.getInt("tab",LOOKS);
        preview.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            if (r-l!=or-ol||b-t!=ob-ot) fitPreview();
        });
        showPage(false);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tab",page);
    }

    private void showPage(boolean play) {
        Look look=new Look(prefs,day);
        int accent=accent(look.color(false));
        done.setTextColor(accent);
        highlight(tabs,page,accent);
        body.removeAllViews();
        if(page==SLIDER || page==PALETTES) {
            TextView jump=action("Media button styles ↓");
            if(page==PALETTES) {
                add(label("Custom colors",16,WHITE,true),5);
                LinearLayout pair=stack(true);
                var first=weight();
                first.setMarginEnd(d(8));
                pair.addView(pick("Volume",VOLUME_INK,look.color(false)),first);
                pair.addView(pick("Brightness",LIGHT_INK,look.color(true)),weight());
                add(pair,8);
                add(jump,8);
                add(label("Choose a palette to replace both colors.",13,SOFT,false),8);
            }
            grid(look);
            if(page==PALETTES) {
                paints("Slider background",BACK,look.back,look.track(0xff192838),accent);
                paints("Media buttons",KEY,look.key,look.keyColor(),accent);
                View heading=label("Media button style",16,WHITE,true);
                add(heading,16);
                jump.setOnClickListener(v->options.smoothScrollTo(0,heading.getTop()));
                buttonStyles(look,accent);
            }
        }
        else if(page==DIMENSIONS) sizeSettings(look);
        else if(page==HOUSING) caseSettings(look);
        else designs(look);
        TextView reset=action("Restore original look");
        reset.setOnClickListener(v->{
            prefs.edit().putInt(STYLE,MINIMAL).remove(PALETTE).remove(SIZE).remove(SCALE)
                    .remove(KEY_SCALE).remove(BACK).remove(KEY).remove(BUTTON).remove(LENGTH).remove(NUMBERS).remove(CASE).remove(PAINT)
                    .remove(VOLUME_INK).remove(LIGHT_INK).remove(RAIL_ALPHA).remove(ALPHA).remove(SHELL).apply();
            showPage(false);
        });
        add(reset,10);
        render(look,play);
    }

    private void buttonStyles(Look look,int accent) {
        if(look.buttons()==0)
            add(label("Enable playback or mute under Panel controls on the home screen to show these buttons.",13,SOFT,false),6);
        int cols=expandedWidth()?4:3;
        for(int i=0;i<BUTTONS.length;i+=cols) {
            LinearLayout row=stack(true);
            add(row,7);
            for(int j=i;j<Math.min(i+cols,BUTTONS.length);j++) {
                final int style=j;
                boolean active=look.button==style;
                LinearLayout tile=stack(false);
                tile.setGravity(Gravity.CENTER);
                tile.setSelected(active);
                tile.setContentDescription(BUTTONS[style]+" media buttons");
                tile.setPadding(d(3),d(6),d(3),d(7));
                var frame=round(this,active?TRACK:SURFACE,16);
                if(active) frame.setStroke(d(1.5f),accent);
                tile.setBackground(frame);
                View sample=new View(this) {
                    private final MediaKey key=new MediaKey(look);
                    @Override protected void onDraw(Canvas c) {
                        key.draw(c,getWidth(),getHeight(),style,KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                                isPressed(),false);
                    }
                };
                sample.setBackground(round(this,look.caseColor(),13));
                tile.addView(sample,d(62),d(48));
                TextView name=label(BUTTONS[style],13,active?accent:WHITE,true);
                name.setPadding(0,d(4),0,0);
                tile.addView(name);
                tile.setOnClickListener(v->{
                    prefs.edit().putInt(BUTTON,style).apply();
                    showPage(false);
                });
                var slot=weight();
                slot.setMargins(d(3),0,d(3),0);
                row.addView(tile,slot);
            }
            finishRow(row,cols);
        }
    }

    private void designs(Look selected) {
        add(label("Tap a look to apply its sliders, palette and case.",14,SOFT,false),6);
        LinearLayout row=null;
        int maxCols=columns()==5?5:3;
        int cols=maxCols;
        for(int i=0;i<DESIGNS.length;i++) {
            if(row==null || row.getChildCount()==cols) {
                int remaining=DESIGNS.length-i;
                cols=remaining==maxCols-1?remaining:maxCols;
                row=stack(true);
                add(row,8);
            }
            Design design=DESIGNS[i];
            Look look=new Look(prefs,day,design);
            boolean active=design.matches(selected);
            int accent=accent(look.color(false));
            LinearLayout tile=stack(false);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(0,d(10),0,d(8));
            tile.setSelected(active);
            var card=round(this,active?(accent&0xffffff)|0x25000000:SURFACE,18);
            if(active) card.setStroke(d(1.5f),accent);
            tile.setBackground(card);
            tile.addView(new View(this) {
                private final Housing housing=new Housing(look);
                private final Meter light=new Meter(true,look), volume=new Meter(false,look);
                @Override protected void onDraw(Canvas canvas) {
                    float unit=getWidth()/142f;
                    canvas.scale(unit,unit);
                    housing.draw(canvas,142,246,look.shell);
                    canvas.translate(12,38);
                    light.draw(canvas,54,166,.48f,1,false);
                    canvas.translate(64,0);
                    volume.draw(canvas,54,166,.73f,1,false);
                }
            },d(expandedWidth()?70:53),d(expandedWidth()?122:92));
            TextView title=label(design.name(),13,active?accent:WHITE,true);
            title.setGravity(Gravity.CENTER);
            title.setPadding(0,d(6),0,0);
            tile.addView(title);
            tile.setContentDescription(design.name()+", "+STYLES[look.style]+", "+COLORS[look.palette]+", "+CASES[look.shell]);
            tile.setOnClickListener(v->{
                design.apply(prefs);
                showPage(true);
            });
            var slot=weight();
            slot.setMargins(d(3),0,d(3),0);
            row.addView(tile,slot);
        }
        finishRow(row,cols);
    }

    private void grid(Look look) {
        boolean styles=page==SLIDER;
        String[] labels=styles?STYLES:COLORS;
        int cols=styles?columns():expandedWidth()?5:4;
        LinearLayout row=null;
        for(int cell=0;cell<labels.length;cell++) {
            int i=styles?(cell+PENGUIN)%labels.length:cell;
            if(cell%cols==0) { row=stack(true); add(row,6); }
            final int index=i;
            boolean active=styles?look.style==i:!look.customPalette() && look.palette==i;
            int accent=accent(styles?look.color(false):look.paletteColor(i,false));
            LinearLayout item=stack(false);
            item.setPadding(0,d(9),0,d(8));
            item.setGravity(Gravity.CENTER);
            item.setSelected(active);
            var card=round(this,active?((accent&0xffffff)|0x25000000):SURFACE,active?23:15);
            if(active) card.setStroke(d(1.5f),accent);
            item.setBackground(card);
            item.setContentDescription(labels[i]+(styles?" slider":" palette"));
            item.setOnClickListener(v->{
                var change=prefs.edit().putInt(styles?STYLE:PALETTE,index);
                if(!styles) change.remove(VOLUME_INK).remove(LIGHT_INK);
                change.apply();
                showPage(true);
            });
            View art=new View(this) {
                private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Look detail=styles?new Look(prefs,day,index):null;
                private final Meter left=styles?new Meter(true,detail):null;
                private final Meter right=styles?new Meter(false,detail):null;
                @Override protected void onDraw(Canvas c) {
                    float r=getHeight()/2f;
                    if(styles) {
                        int w=Math.round(getHeight()*.34f);
                        c.translate(getWidth()/2f-w-d(2),0);
                        left.draw(c,w,getHeight(),.44f,1,false);
                        c.translate(w+d(4),0);
                        right.draw(c,w,getHeight(),.7f,1,false);
                    } else {
                        paint.setColor(look.paletteColor(index,false));
                        c.drawCircle(r,r,r,paint);
                        paint.setColor(look.paletteColor(index,true));
                        c.drawCircle(getWidth()-r,r,r,paint);
                    }
                }
            };
            item.addView(art,d(styles?60:43),d(styles?(expandedWidth()?72:54):25));
            TextView name=label(labels[i],13,active?accent:WHITE,true);
            name.setGravity(Gravity.CENTER);
            name.setPadding(0,d(5),0,0);
            item.addView(name);
            var slot=weight();
            slot.setMargins(d(3),0,d(3),0);
            row.addView(item,slot);
        }
        finishRow(row,cols);
    }

    private TextView pick(String name,String setting,int color) {
        TextView button=action(name);
        button.setPadding(d(12),0,d(12),0);
        button.setTextColor(WHITE);
        var dot=round(this,color,12);
        dot.setStroke(d(1),SOFT);
        dot.setBounds(0,0,d(21),d(21));
        button.setCompoundDrawablesRelative(dot,null,null,null);
        button.setCompoundDrawablePadding(d(6));
        button.setContentDescription("Pick "+name+" color, "+ColorPicker.code(color));
        button.setOnClickListener(v->new ColorPicker(this,name,color,chosen->{
            prefs.edit().putInt(setting,chosen).apply();
            showPage(true);
        }));
        return button;
    }

    private void paints(String name,String setting,int selected,int color,int accent) {
        Look swatches=new Look(prefs,day);
        LinearLayout title=stack(true);
        title.addView(label(name,15,WHITE,true),weight());
        TextView custom=pick(name,setting,color);
        custom.setText(selected<0?ColorPicker.code(color):"Custom");
        title.addView(custom);
        add(title,12);
        LinearLayout paintRow=null;
        for(int i=0;i<PAINTS.length;i++) {
            if(i%8==0) {
                paintRow=stack(true);
                add(paintRow,1);
            }
            final int index=i;
            View chip=new View(this) {
                private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(Canvas c) {
                    float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)-d(4);
                    p.setColor(index==selected?accent:TRACK);
                    c.drawCircle(x,y,r,p);
                    p.setColor(INK); c.drawCircle(x,y,r-d(2),p);
                    p.setColor(swatches.paintSample(setting,index)); c.drawCircle(x,y,r-d(3),p);
                    if(index==0) {
                        p.setColor(Look.contrast(swatches.paintSample(setting,0))); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(d(12));
                        c.drawText("A",x,y+d(4),p);
                    }
                }
            };
            chip.setContentDescription(PAINTS[i]);
            chip.setSelected(i==selected);
            chip.setOnClickListener(v->{prefs.edit().putInt(setting,index).apply(); showPage(false);});
            paintRow.addView(chip,new LinearLayout.LayoutParams(0,d(48),1));
        }
    }

    private void caseSettings(Look look) {
        int accent=accent(look.color(false));
        TextView finish=action("Case color & opacity ↓");
        add(finish,4);
        LinearLayout row=null;
        int cols=columns();
        for(int cell=0;cell<CASES.length;cell++) {
            int i=(cell+ICEBERG)%CASES.length;
            final int shape=i;
            if(cell%cols==0) { row=stack(true); add(row,6); }
            LinearLayout item=stack(false);
            item.setGravity(Gravity.CENTER);
            item.setPadding(0,d(6),0,d(6));
            item.setSelected(look.shell==i);
            var card=round(this,look.shell==i?TRACK:SURFACE,17);
            if(look.shell==i) card.setStroke(d(1.5f),accent);
            item.setBackground(card);
            View drawing=new View(this) {
                private final Housing shell=new Housing(look);
                private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(Canvas c) {
                    c.scale(getWidth()/118f,getHeight()/148f);
                    shell.draw(c,118,148,shape);
                    p.setColor(look.color(true));
                    c.drawRoundRect(19,43,54,105,12,12,p);
                    p.setColor(look.color(false));
                    c.drawRoundRect(64,43,99,105,12,12,p);
                }
            };
            item.addView(drawing,d(expandedWidth()?60:46),d(expandedWidth()?75:58));
            TextView title=label(CASES[i],13,look.shell==i?accent:WHITE,true);
            title.setGravity(Gravity.CENTER);
            item.addView(title);
            item.setOnClickListener(v->{prefs.edit().putInt(CASE,shape).apply(); showPage(false);});
            var slot=weight(); slot.setMargins(d(3),0,d(3),0);
            row.addView(item,slot);
        }
        finishRow(row,cols);
        int firstSetting=body.getChildCount();
        paints("Case color",PAINT,look.tint,look.caseColor(),accent);
        finish.setOnClickListener(v->options.smoothScrollTo(0,body.getChildAt(firstSetting).getTop()));
        add(percentBar("Panel opacity",15,100,prefs.getInt(ALPHA,100),accent,
                n->{prefs.edit().putInt(ALPHA,n).apply(); render(new Look(prefs,day),false);}),6);
        add(percentBar("Case opacity",0,100,prefs.getInt(SHELL,100),accent,
                n->{prefs.edit().putInt(SHELL,n).apply(); render(new Look(prefs,day),false);}),0);
        add(percentBar("Slider opacity",10,100,prefs.getInt(RAIL_ALPHA,100),accent,
                n->{
                    prefs.edit().putInt(RAIL_ALPHA,n).apply();
                    if(current.volume!=null) current.volume.setAlpha(n/100f);
                    if(current.light!=null) current.light.setAlpha(n/100f);
                }),0);
        add(label("Panel opacity fades everything. Use the other two sliders to fade just the case or controls.",13,SOFT,false),0);
    }

    private void sizeSettings(Look look) {
        int accent=accent(look.color(false));
        LinearLayout title=stack(true);
        title.addView(label("Panel size",17,WHITE,true),weight());
        mode=action(look.size==CUSTOM?"Presets":"Custom");
        mode.setTextColor(accent);
        mode.setOnClickListener(v->{
            var edit=prefs.edit();
            if(look.size==CUSTOM) edit.putInt(SIZE,prefs.getInt("previousSize",1));
            else edit.putInt("previousSize",look.size).putInt(SIZE,CUSTOM);
            edit.apply();
            showPage(false);
        });
        title.addView(mode);
        add(title,2);
        if(look.size==CUSTOM) {
            custom=stack(true);
            amount=label(getString(R.string.percentage,look.percent),16,accent,true);
            amount.setGravity(Gravity.CENTER);
            scale=new SeekBar(this);
            scale.setContentDescription("Panel scale");
            scale.setMin(MIN_SCALE); scale.setMax(MAX_SCALE); scale.setProgress(look.percent);
            scale.setProgressTintList(ColorStateList.valueOf(accent));
            scale.setThumbTintList(ColorStateList.valueOf(accent));
            scale.setMinHeight(d(52));
            scale.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onStartTrackingTouch(SeekBar bar) {}
                @Override public void onStopTrackingTouch(SeekBar bar) {}
                @Override public void onProgressChanged(SeekBar bar,int value,boolean user) {
                    if (!user) return;
                    amount.setText(getString(R.string.percentage,value));
                    prefs.edit().putInt(SCALE,value).apply();
                    render(new Look(prefs,day),false);
                }
            });
            custom.addView(scale,weight());
            custom.addView(amount,d(62),WRAP_CONTENT);
            add(custom,6);
        } else {
            sizes=choices(SIZE,new String[]{"Slim","Classic","Large"});
            highlight(sizes,look.size,accent);
            add(sizes,6);
        }
        add(percentBar("Media button size",MIN_BUTTON,MAX_BUTTON,look.keyPercent,accent,n->{
            prefs.edit().putInt(KEY_SCALE,n).apply();
            render(new Look(prefs,day),false);
        }),14);
        if(look.buttons()==0)
            add(label("Enable mute or playback in Panel controls to see the buttons.",13,SOFT,false),0);
        add(label("Handle length",17,WHITE,true),16);
        lengths=choices(LENGTH,new String[]{"Short","Medium","Long"});
        highlight(lengths,look.length,accent);
        add(lengths,7);
        numbers=new Switch(this);
        numbers.setText(R.string.show_percentages);
        numbers.setTextSize(16);
        numbers.setTextColor(WHITE);
        numbers.setMinHeight(d(52));
        numbers.setSwitchMinWidth(d(54));
        numbers.setChecked(look.numbers);
        numbers.setThumbTintList(ColorStateList.valueOf(look.numbers?accent:SOFT));
        numbers.setTrackTintList(ColorStateList.valueOf(look.numbers?(accent&0xffffff)|0x65000000:TRACK));
        numbers.setOnClickListener(v->{
            prefs.edit().putBoolean(NUMBERS,numbers.isChecked()).apply();
            showPage(false);
        });
        add(numbers,7);
    }

    private LinearLayout choices(String key,String[] names) {
        LinearLayout row=stack(true);
        row.setPadding(d(3),d(3),d(3),d(3));
        row.setBackground(round(this,SURFACE,28));
        for (int i=0;i<names.length;i++) {
            final int index=i;
            TextView button=label(names[i],names.length>4?14:15,WHITE,true);
            button.setGravity(Gravity.CENTER);
            button.setMinHeight(d(48));
            button.setOnClickListener(v->{
                if(key.equals("tab")) {
                    page=index;
                    options.scrollTo(0,0);
                } else prefs.edit().putInt(key,index).apply();
                showPage(false);
            });
            row.addView(button,weight());
        }
        return row;
    }

    private void highlight(LinearLayout row,int selected,int accent) {
        for (int i=0;i<row.getChildCount();i++) {
            TextView option=(TextView)row.getChildAt(i);
            option.setSelected(i==selected);
            option.setTextColor(i==selected?INK:SOFT);
            option.setBackground(i==selected?round(this,accent,25):null);
        }
    }

    private void fitPreview() {
        if(preview.getChildCount()<2 || preview.getHeight()==0) return;
        View panel=preview.getChildAt(1);
        float shrink=Math.min(expandedWidth()?1.4f:1f,Math.min((preview.getWidth()-d(30))/(float)panel.getLayoutParams().width,
                (preview.getHeight()-d(16))/(float)panel.getLayoutParams().height));
        panel.setScaleX(shrink);
        panel.setScaleY(shrink);
    }

    private void render(Look look,boolean play) {
        boolean right=prefs.getBoolean(EdgeService.RIGHT,true);
        landscape.apply(look,right,false);
        if (preview.getChildCount()>1) preview.removeViewAt(1);
        Panel panel=current=new Panel(this,sample,look,right,Integer.MAX_VALUE);
        var params=new FrameLayout.LayoutParams(panel.width,panel.height,
                Gravity.CENTER_VERTICAL | (right?Gravity.END:Gravity.START));
        params.setMargins(d(15),0,d(15),0);
        panel.view.setPivotX(right?panel.width:0);
        panel.view.setPivotY(panel.height/2f);
        preview.addView(panel.view,params);
        fitPreview();
        if (play) panel.react();
    }
}
