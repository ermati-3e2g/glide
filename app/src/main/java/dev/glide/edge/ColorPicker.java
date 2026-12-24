package dev.glide.edge;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.text.*;
import android.view.*;
import android.widget.*;

import java.util.Locale;
import java.util.TreeSet;
import java.util.Set;
import java.util.function.IntConsumer;

import static android.view.ViewGroup.LayoutParams.*;
import static dev.glide.edge.Art.round;

// Swatches belong to the device. Each design carries the actual RGB values it uses.
final class ColorPicker {
    private final SettingsPage ui;
    private final SharedPreferences library;
    private final TreeSet<String> saved;
    private final float[] hsv=new float[3];
    private final LinearLayout chips;
    private final TextView remove, sample;
    private final EditText hex;
    private final Shade shade;
    private final SeekBar hue;
    private final AlertDialog dialog;
    private boolean editing;
    private int current;

    static String code(int color) {
        return String.format(Locale.ROOT,"#%06X",color&0xffffff);
    }

    ColorPicker(SettingsPage ui,String title,int color,IntConsumer apply) {
        this.ui=ui;
        library=ui.getSharedPreferences("swatches",0);
        saved=new TreeSet<>(library.getStringSet("colors",Set.of()));
        LinearLayout layout=ui.stack(false);
        layout.setPadding(ui.d(22),ui.d(10),ui.d(22),0);
        ScrollView scroll=new ScrollView(ui);
        scroll.addView(layout);
        shade=new Shade();
        layout.addView(shade,MATCH_PARENT,ui.d(152));
        hue=new SeekBar(ui);
        hue.setContentDescription("Hue");
        hue.setMax(359);
        hue.setPadding(ui.d(10),0,ui.d(10),0);
        GradientDrawable spectrum=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.RED,Color.YELLOW,Color.GREEN,Color.CYAN,Color.BLUE,Color.MAGENTA,Color.RED});
        spectrum.setCornerRadius(ui.d(8));
        spectrum.setSize(ui.d(180),ui.d(14));
        hue.setProgressDrawable(spectrum);
        hue.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar bar,int at,boolean user) {
                if(user) { hsv[0]=at; update(true); }
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        layout.addView(hue,MATCH_PARENT,ui.d(48));
        LinearLayout row=ui.stack(true);
        sample=ui.label("Aa",16,ui.WHITE,true);
        sample.setGravity(Gravity.CENTER);
        row.addView(sample,ui.d(58),ui.d(42));
        hex=new EditText(ui);
        hex.setSingleLine(true);
        hex.setHint("#RRGGBB");
        hex.setContentDescription("Hex color");
        hex.setTextColor(ui.WHITE);
        hex.setTextSize(16);
        hex.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hex.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        var input=ui.weight();
        input.setMarginStart(ui.d(12));
        row.addView(hex,input);
        layout.addView(row);
        LinearLayout header=ui.stack(true);
        header.addView(ui.label("Saved colors",15,ui.WHITE,true),ui.weight());
        remove=ui.action("Remove");
        remove.setOnClickListener(v->{
            saved.remove(code(current));
            saveLibrary();
            refresh();
        });
        header.addView(remove);
        layout.addView(header);
        HorizontalScrollView strip=new HorizontalScrollView(ui);
        chips=ui.stack(true);
        strip.addView(chips);
        layout.addView(strip,MATCH_PARENT,ui.d(54));
        layout.addView(ui.label("Use a color to save it. Removing a swatch keeps your designs intact.",13,ui.SOFT,false));
        dialog=new AlertDialog.Builder(ui).setTitle(title).setView(scroll)
                .setPositiveButton("Use color",(d,which)->{
                    saved.add(code(current));
                    saveLibrary();
                    apply.accept(current);
                })
                .setNegativeButton("Cancel",null).create();
        dialog.show();
        Window window=dialog.getWindow();
        if(window!=null) {
            window.setBackgroundDrawable(round(ui,ui.INK,26));
            int width=ui.getWindowManager().getCurrentWindowMetrics().getBounds().width();
            window.setLayout(Math.min(ui.d(456),width-ui.d(40)),WRAP_CONTENT);
        }
        hex.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) {}
            public void afterTextChanged(Editable s) {
                if(editing) return;
                String text=s.toString().trim();
                if(!text.matches("#?[0-9a-fA-F]{6}")) {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    remove.setEnabled(false);
                    return;
                }
                choose(Color.parseColor(text.startsWith("#")?text:"#"+text),false);
            }
        });
        refresh();
        choose(color,true);
    }

    private void saveLibrary() {
        library.edit().putStringSet("colors",new TreeSet<>(saved)).apply();
    }

    private void refresh() {
        chips.removeAllViews();
        if(saved.isEmpty()) chips.addView(ui.label("No saved colors yet",14,ui.SOFT,false));
        for(String text:saved) {
            int color=Color.parseColor(text);
            View chip=new View(ui);
            var swatch=round(ui,color,22);
            swatch.setStroke(ui.d(1),ui.SOFT);
            chip.setBackground(swatch);
            chip.setContentDescription(text);
            chip.setOnClickListener(v->choose(color,true));
            var slot=new LinearLayout.LayoutParams(ui.d(42),ui.d(42));
            slot.setMargins(ui.d(3),ui.d(5),ui.d(3),ui.d(5));
            chips.addView(chip,slot);
        }
        removalState();
    }

    private void removalState() {
        boolean canRemove=saved.contains(code(current));
        remove.setEnabled(canRemove);
        remove.setAlpha(canRemove?1f:.4f);
    }

    private void choose(int color,boolean writeHex) {
        Color.colorToHSV(color,hsv);
        hue.setProgress(Math.min(359,Math.round(hsv[0])));
        update(writeHex);
    }

    private void update(boolean writeHex) {
        current=Color.HSVToColor(hsv);
        int pure=Color.HSVToColor(new float[]{hsv[0],1,1});
        hue.setThumbTintList(ColorStateList.valueOf(pure));
        shade.tint(pure);
        if(writeHex) {
            editing=true;
            hex.setText(code(current));
            hex.setSelection(hex.length());
            editing=false;
        }
        var swatch=round(ui,current,12);
        swatch.setStroke(ui.d(1),ui.SOFT);
        sample.setBackground(swatch);
        sample.setTextColor(Look.contrast(current));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
        removalState();
    }

    @android.annotation.SuppressLint("ViewConstructor")
    private final class Shade extends View {
        private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        private int pure;
        private Shader gradient;
        Shade() {
            super(ui);
            setContentDescription("Saturation left to right, brightness bottom to top. Or enter a hex color below.");
            setClickable(true);
        }
        void tint(int color) {
            if(pure!=color) {pure=color; gradient=null;}
            invalidate();
        }
        @Override protected void onSizeChanged(int w,int h,int oldW,int oldH) {gradient=null;}
        @Override protected void onDraw(Canvas c) {
            float w=getWidth(),h=getHeight();
            if(gradient==null) gradient=new ComposeShader(
                    new LinearGradient(0,0,w,0,Color.WHITE,pure,Shader.TileMode.CLAMP),
                    new LinearGradient(0,0,0,h,Color.TRANSPARENT,Color.BLACK,Shader.TileMode.CLAMP),
                    PorterDuff.Mode.SRC_OVER);
            pen.setStyle(Paint.Style.FILL);
            pen.setShader(gradient);
            c.drawRoundRect(0,0,w,h,ui.d(14),ui.d(14),pen);
            pen.setShader(null);
            float x=hsv[1]*w,y=(1-hsv[2])*h;
            pen.setStyle(Paint.Style.STROKE);
            pen.setColor(Color.BLACK); pen.setStrokeWidth(ui.d(4));
            c.drawCircle(x,y,ui.d(8),pen);
            pen.setColor(Color.WHITE); pen.setStrokeWidth(ui.d(2));
            c.drawCircle(x,y,ui.d(8),pen);
        }
        @Override public boolean performClick(){super.performClick(); return true;}
        @Override public boolean onTouchEvent(MotionEvent e) {
            if(e.getActionMasked()==MotionEvent.ACTION_CANCEL) return true;
            getParent().requestDisallowInterceptTouchEvent(true);
            hsv[1]=Math.max(0,Math.min(1,e.getX()/getWidth()));
            hsv[2]=1-Math.max(0,Math.min(1,e.getY()/getHeight()));
            update(true);
            if(e.getActionMasked()==MotionEvent.ACTION_UP) performClick();
            return true;
        }
    }
}
