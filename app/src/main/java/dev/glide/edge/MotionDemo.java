package dev.glide.edge;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.view.*;
import android.widget.*;
import static android.view.ViewGroup.LayoutParams.*;
import static dev.glide.edge.Art.*;

// A simulation inside Glide. It never injects touches or writes to phone settings.
final class MotionDemo {
    private final SettingsPage ui;
    private final Look look;
    private final boolean right;
    private final Dialog dialog;
    private final TextView title,caption;
    private final View stage;
    private final ValueAnimator motion=ValueAnimator.ofFloat(0,1);
    private int step;
    private float fraction;

    MotionDemo(SettingsPage ui) {
        this.ui=ui;
        look=new Look(ui.prefs,ui.day);
        right=ui.prefs.getBoolean(EdgeService.RIGHT,true);
        dialog=new Dialog(ui);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout card=ui.stack(false);
        card.setBackground(round(ui,ui.INK,30));
        card.setPadding(ui.d(20),ui.d(18),ui.d(20),ui.d(16));
        LinearLayout row=ui.stack(true);
        row.addView(ui.label("Gesture demo",21,ui.WHITE,true),ui.weight());
        TextView close=ui.action("Done");
        close.setOnClickListener(v->dialog.dismiss()); row.addView(close);
        card.addView(row);
        stage=new View(ui) {
            final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas c) {
                float u=getResources().getDisplayMetrics().density;
                c.scale(u,u);
                float w=getWidth()/u,h=getHeight()/u;
                float y=h/2, x=right?w-21:21;
                int action=step==0?look.upper:step==1?look.lower:step==2?4:2;
                int color=action<2?look.color(action==1):WHITE;
                float start=y+(step==0?-26:step==1?26:0);
                float t=fraction;
                float travel=t;
                float dy=action>=3?0:(float)(-Math.sin(2*Math.PI*travel)*Math.min(56,h*.23f));
                float barY=y+(action==2?dy:0);
                p.setColor(0xff192530); c.drawRoundRect(0,0,w,h,20,20,p);
                p.setColor(0xff3c4c5c); c.drawRoundRect(x-4,barY-51,x+4,barY+51,4,4,p);
                p.setColor(color);
                c.drawRoundRect(x-4,barY-(step==1?0:51),x+4,barY+(step==0?-2:51),4,4,p);
                p.setTextAlign(Paint.Align.CENTER); p.setTextSize(16);
                p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
                String text=action<2?(50-Math.round(dy*.65f))+"%":action==4?"Tap":action==3?"Off":"Move";
                c.drawCircle(x,barY,7,p);
                if(action<2) {
                    c.save(); c.translate(w/2,y-20); icon(c,p,action==1,false,color); c.restore();
                }
                c.drawText(text,w/2,y+14,p);
                float r=action==4?10+6*(float)Math.sin(t*6*Math.PI):14;
                p.setColor(0x55ffffff); c.drawCircle(x,start+dy,r+5,p);
                p.setColor(WHITE); c.drawCircle(x,start+dy,r-5,p);
                for(int i=0;i<4;i++) {
                    p.setColor(i==step?color:0xff516575);
                    c.drawCircle(w/2+(i-1.5f)*14,h-14,3,p);
                }
            }
        };
        int height=Math.min(280,Math.max(184,ui.getResources().getConfiguration().screenHeightDp/3));
        var params=new LinearLayout.LayoutParams(MATCH_PARENT,ui.d(height));
        params.topMargin=ui.d(14);
        card.addView(stage,params);
        title=ui.label("",19,ui.WHITE,true); title.setPadding(0,ui.d(16),0,ui.d(6)); card.addView(title);
        caption=ui.label("",15,ui.SOFT,false); caption.setMinLines(3); card.addView(caption);
        LinearLayout buttons=ui.stack(true);
        TextView replay=ui.action("Replay"),next=ui.action("Next");
        replay.setOnClickListener(v->play(step)); next.setOnClickListener(v->play((step+1)%4));
        buttons.addView(replay,ui.weight());
        var slot=ui.weight(); slot.setMarginStart(ui.d(10)); buttons.addView(next,slot);
        card.addView(buttons);
        TextView note=ui.label("Demo only. Volume and brightness stay the same.",13,ui.SOFT,false);
        note.setPadding(0,ui.d(12),0,0); card.addView(note);
        ScrollView scroller=new ScrollView(ui); scroller.addView(card);
        dialog.setContentView(scroller);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        motion.setDuration(3300);
        motion.setInterpolator(new android.view.animation.LinearInterpolator());
        motion.addUpdateListener(a->{fraction=(float)a.getAnimatedValue();stage.invalidate();});
        dialog.setOnDismissListener(d->motion.cancel());
    }

    void show() {
        dialog.show();
        dialog.getWindow().setLayout(Math.min(ui.d(410),ui.getResources().getDisplayMetrics().widthPixels-ui.d(40)),WRAP_CONTENT);
        play(0);
    }
    private void play(int index) {
        step=index;
        int action=index==0?look.upper:look.lower;
        String heading=index<2?(index==0?"Upper half":"Lower half")+" · "+Look.SWIPES[action]:
                index==2?"Tap to open":"Drag the center dot";
        title.setText(heading);
        caption.setText(index==2?"Tap either half to open the panel.":index==3?
                (look.transfer?"Drag up or down to move. Drag across the screen to switch sides.":"Drag the dot up or down along the edge."):action==2?
                "Drag vertically from this half to reposition the handle.":action==3?
                "This half has no swipe action. Tap or hold still works.":
                "Start on the highlighted half. Slide up to increase or down to decrease. Lift to finish.");
        motion.cancel(); motion.start();
    }
}
