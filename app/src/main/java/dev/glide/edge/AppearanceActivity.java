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

    @Override int maxWidth() { return wide?940:510; }

    @Override View createPage() {
        var config=getResources().getConfiguration();
        wide=config.screenWidthDp>=640 && config.screenWidthDp>config.screenHeightDp;
        LinearLayout root=stack(wide);
        LinearLayout stage=stack(false);
        LinearLayout settings=stack(false);
        if(wide) {
            root.addView(stage,new LinearLayout.LayoutParams(0,MATCH_PARENT,1));
            root.addView(settings,new LinearLayout.LayoutParams(0,MATCH_PARENT,1));
            stage.setPadding(0,0,d(14),0);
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
        stage.addView(preview,wide?new LinearLayout.LayoutParams(MATCH_PARENT,0,1)
                :new LinearLayout.LayoutParams(MATCH_PARENT,d(h)));
        TextView info=label("Try the sliders here without changing your phone.",13,SOFT,false);
        info.setGravity(Gravity.CENTER);
        info.setPadding(0,d(7),0,d(10));
        stage.addView(info);
        tabs=choices("tab",new String[]{"Styles","Colors","Size","Case","Looks"});
        settings.setPadding(0,wide?d(6):0,0,0);
        settings.addView(tabs);
        options=new ScrollView(this);
        options.setVerticalScrollBarEnabled(false);
        options.addView(body,MATCH_PARENT,WRAP_CONTENT);
        body.setPadding(0,d(7),0,d(14));
        settings.addView(options,new LinearLayout.LayoutParams(MATCH_PARENT,0,1));
        return root;
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        levels=new Levels(this);
        sample.sync(levels);
        page=saved==null?0:saved.getInt("tab",0);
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
        Look look=new Look(prefs);
        int accent=accent(look.color(false));
        done.setTextColor(accent);
        highlight(tabs,page,accent);
        body.removeAllViews();
        if(page<2) {
            grid(look);
            if(page==1) {
                paints("Slider background",BACK,look.back,accent);
                paints("Media buttons",KEY,look.key,accent);
                LinearLayout shapes=choices(BUTTON,new String[]{"Round","Square","Icons"});
                highlight(shapes,look.button,accent);
                add(shapes,8);
            }
        }
        else if(page==2) sizeSettings(look);
        else if(page==3) caseSettings(look);
        else designs(look);
        TextView reset=action("Restore original look");
        reset.setOnClickListener(v->{
            prefs.edit().putInt(STYLE,MINIMAL).remove(PALETTE).remove(SIZE).remove(SCALE)
                    .remove(BACK).remove(KEY).remove(BUTTON).remove(LENGTH).remove(NUMBERS).remove(CASE).remove(PAINT).remove(ALPHA).remove(SHELL).apply();
            showPage(false);
        });
        add(reset,10);
        render(look,play);
    }

    private void designs(Look selected) {
        add(label("Tap a look to apply its sliders, palette and case.",14,SOFT,false),6);
        LinearLayout row=null;
        for(int i=0;i<DESIGNS.length;i++) {
            if(i%3==0) {
                row=stack(true);
                add(row,8);
            }
            Design design=DESIGNS[i];
            Look look=new Look(prefs,design);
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
            },d(53),d(92));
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
    }

    private void grid(Look look) {
        boolean styles=page==0;
        String[] labels=styles?STYLES:COLORS;
        int cols=styles?3:4;
        LinearLayout row=null;
        for(int i=0;i<labels.length;i++) {
            if(i%cols==0) { row=stack(true); add(row,6); }
            final int index=i;
            boolean active=(styles?look.style:look.palette)==i;
            int accent=accent(styles?look.color(false):VOLUME[i]);
            LinearLayout item=stack(false);
            item.setPadding(0,d(9),0,d(8));
            item.setGravity(Gravity.CENTER);
            item.setSelected(active);
            var card=round(this,active?((accent&0xffffff)|0x25000000):SURFACE,active?23:15);
            if(active) card.setStroke(d(1.5f),accent);
            item.setBackground(card);
            item.setContentDescription(labels[i]+(styles?" style":" palette"));
            item.setOnClickListener(v->{
                prefs.edit().putInt(styles?STYLE:PALETTE,index).apply();
                showPage(true);
            });
            View art=new View(this) {
                private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Look detail=styles?new Look(prefs,index):null;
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
                        paint.setColor(VOLUME[index]);
                        c.drawCircle(r,r,r,paint);
                        paint.setColor(LIGHT[index]);
                        c.drawCircle(getWidth()-r,r,r,paint);
                    }
                }
            };
            item.addView(art,d(styles?54:43),d(styles?48:25));
            TextView name=label(labels[i],13,active?accent:WHITE,true);
            name.setGravity(Gravity.CENTER);
            name.setPadding(0,d(5),0,0);
            item.addView(name);
            var slot=weight();
            slot.setMargins(d(3),0,d(3),0);
            row.addView(item,slot);
        }
    }

    private void paints(String name,String setting,int selected,int accent) {
        add(label(name+"  ·  "+PAINTS[selected],15,WHITE,true),12);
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
                    p.setColor(TINTS[index]); c.drawCircle(x,y,r-d(3),p);
                    if(index==0) {
                        p.setColor(Art.WHITE); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(d(12));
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
        LinearLayout row=null;
        for(int i=0;i<CASES.length;i++) {
            final int shape=i;
            if(i%3==0) { row=stack(true); add(row,6); }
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
            item.addView(drawing,d(34),d(43));
            TextView title=label(CASES[i],13,look.shell==i?accent:WHITE,true);
            title.setGravity(Gravity.CENTER);
            item.addView(title);
            item.setOnClickListener(v->{prefs.edit().putInt(CASE,shape).apply(); showPage(false);});
            var slot=weight(); slot.setMargins(d(3),0,d(3),0);
            row.addView(item,slot);
        }
        paints("Case color",PAINT,look.tint,accent);
        add(percentBar("Panel opacity",15,100,prefs.getInt(ALPHA,100),accent,
                n->{prefs.edit().putInt(ALPHA,n).apply(); render(new Look(prefs),false);}),6);
        add(percentBar("Case opacity",0,100,prefs.getInt(SHELL,100),accent,
                n->{prefs.edit().putInt(SHELL,n).apply(); render(new Look(prefs),false);}),0);
        add(label("Panel opacity affects everything. Case opacity fades just the background.",13,SOFT,false),0);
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
                    render(new Look(prefs),false);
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
        float shrink=Math.min(1f,Math.min((preview.getWidth()-d(30))/(float)panel.getLayoutParams().width,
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
