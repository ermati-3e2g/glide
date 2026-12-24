package dev.glide.edge;

import android.content.Context;
import android.graphics.*;
import android.media.AudioManager;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import static android.view.ViewGroup.LayoutParams.*;
import static dev.glide.edge.Art.*;

// One layout for the floating window and the isolated preview.
final class Panel {
    final LinearLayout view;
    final Rail volume, light;
    final View grip;
    final int width, height;
    private final Rail.Source source;
    private final Look look;
    private final Context context;
    private LinearLayout buttons;
    private int previousVolume;
    private final boolean live;
    private long lastChange;
    private float fraction;
    private boolean changedLight;

    private void animateCase(boolean light,float level) {
        if(look.shellOpacity==0 || !android.animation.ValueAnimator.areAnimatorsEnabled()) return;
        changedLight=light;
        fraction=level;
        lastChange=SystemClock.uptimeMillis();
        view.invalidate();
    }

    Panel(Context context, Rail.Source source, Look look, boolean right, int available) {
        this.context=context;
        this.source=source;
        this.look=look;
        live=source instanceof Levels;
        float unit=context.getResources().getDisplayMetrics().density*look.scale;
        view=new LinearLayout(context) {
            private final Housing housing=new Housing(look);
            @Override protected void onDraw(Canvas c) {
                c.save();
                c.scale(unit,unit);
                long now=SystemClock.uptimeMillis();
                float energy=lastChange==0?0:Math.max(0,1-(now-lastChange)/440f);
                if(energy>0) postInvalidateOnAnimation();
                housing.motion(energy,(now%640)/640f,fraction,changedLight);
                housing.draw(c,getWidth()/unit,getHeight()/unit,look.shell);
                c.restore();
            }
        };
        view.setWillNotDraw(false);
        view.setAlpha(look.opacity);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setGravity(Gravity.CENTER_HORIZONTAL);
        view.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        int pad=dp(context,12*look.scale),gap=dp(context,10*look.scale);
        int rail=dp(context,Math.max(48,look.railWidth()));
        int controls=look.buttons(),buttonSize=dp(context,Math.max(48,46*look.scale));
        int railsWidth=look.dual()?rail*2+gap:rail;
        width=pad*2+Math.max(railsWidth,controls*buttonSize);
        int head=look.device()?Math.round(29*unit):look.shell==1?Math.round(10*unit):0;
        int foot=look.device()?Math.round((look.shell==3?22:30)*unit):0;
        int gripHeight=look.placement==Look.FLOAT?dp(context,36):0;
        height=Math.min(dp(context,look.panelHeight())+(controls>0?buttonSize:0)+head+foot+gripHeight,available);
        view.setPadding(pad,dp(context,9*look.scale)+head,pad,pad+foot);
        if(gripHeight>0) {
            grip=new View(context) {
                private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(Canvas c) {
                    float x=getWidth()*.5f,y=getHeight()*.45f;
                    float half=Math.min(getWidth()*.43f,dp(context,24));
                    paint.setColor(0xbb0b101a);
                    c.drawRoundRect(x-half,y-dp(context,7),x+half,y+dp(context,7),40,40,paint);
                    paint.setColor(WHITE);
                    c.drawRoundRect(x-half*.65f,y-dp(context,1.5f),x+half*.65f,y+dp(context,1.5f),20,20,paint);
                }
            };
            grip.setContentDescription("Drag to reposition or tap to close");
            view.addView(grip,MATCH_PARENT,gripHeight);
        } else grip=null;
        LinearLayout tracks=new LinearLayout(context);
        view.addView(tracks,new LinearLayout.LayoutParams(railsWidth,0,1));
        volume=look.audio?new Rail(context,source,false,look):null;
        light=look.display?new Rail(context,source,true,look):null;
        if(volume!=null) volume.onChange=this::animateCase;
        if(light!=null) light.onChange=this::animateCase;
        if(look.dual()) {
            var inner=new LinearLayout.LayoutParams(rail,MATCH_PARENT);
            inner.rightMargin=gap;
            tracks.addView(right?light:volume,inner);
            tracks.addView(right?volume:light,rail,MATCH_PARENT);
        } else tracks.addView(look.audio?volume:light,rail,MATCH_PARENT);
        if(controls>0) {
            buttons=new LinearLayout(context);
            view.addView(buttons,MATCH_PARENT,buttonSize);
            if(look.skip) button(KeyEvent.KEYCODE_MEDIA_PREVIOUS,"Previous track");
            if(look.play) button(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,"Play or pause");
            if(look.skip) button(KeyEvent.KEYCODE_MEDIA_NEXT,"Next track");
            if(look.mute) button(KeyEvent.KEYCODE_VOLUME_MUTE,"Mute or unmute media");
        }
    }

    void react() {
        animateCase(false,.65f);
        if(volume!=null) volume.react();
        if(light!=null) light.react();
    }
    void refresh() {
        if(volume!=null) volume.refresh();
        if(light!=null) light.refresh();
        if(buttons!=null && look.mute) {
            View mute=buttons.getChildAt(buttons.getChildCount()-1);
            boolean muted=source.read(false)==0;
            if(muted!=mute.isSelected()) { mute.setSelected(muted); mute.invalidate(); }
            mute.setContentDescription(mute.isSelected()?"Unmute media":"Mute media");
        }
    }

    private void button(int code,String description) {
        View button=new View(context) {
            private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path triangle=new Path();
            @Override protected void onDraw(Canvas c) {
                float s=Math.min(getWidth(),getHeight())/48f;
                c.translate(getWidth()/2f,getHeight()/2f+2*s);
                c.scale(s,s);
                int background=isPressed()||isSelected()?look.color(false):look.keyColor();
                p.setColor(background);
                if(look.button==0) c.drawCircle(0,0,20,p);
                else if(look.button==1) c.drawRoundRect(-20,-19,20,19,8,8,p);
                else if(isPressed()||isSelected()) c.drawCircle(0,0,17,p);
                int tint=Look.contrast(background);
                if(look.button==2&&!isPressed()&&!isSelected()) {
                    tint=look.key==0?Look.contrast(look.caseColor()):look.keyColor();
                }
                if(code==KeyEvent.KEYCODE_VOLUME_MUTE) {
                    icon(c,p,false,isSelected(),tint);
                    return;
                }
                p.setColor(tint);
                if(code==KeyEvent.KEYCODE_MEDIA_PREVIOUS) c.scale(-1,1);
                if(code==KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
                    c.drawRoundRect(3,-7,5.5f,7,1,1,p);
                    c.drawRoundRect(8,-7,10.5f,7,1,1,p);
                    c.translate(-3,0);
                } else c.drawRoundRect(5,-7,8,7,1,1,p);
                triangle.rewind();
                triangle.moveTo(-7,-7); triangle.lineTo(4,0); triangle.lineTo(-7,7); triangle.close();
                c.drawPath(triangle,p);
            }
        };
        button.setContentDescription(description);
        button.setOnClickListener(v->{
            if(live) send(code);
            else {
                if(code==KeyEvent.KEYCODE_VOLUME_MUTE) {
                    int value=source.read(false);
                    if(value>0) previousVolume=value;
                    source.write(false,value==0?Math.max(1,previousVolume):0);
                }
                react();
            }
            refresh();
        });
        buttons.addView(button,new LinearLayout.LayoutParams(0,MATCH_PARENT,1));
        if(code==KeyEvent.KEYCODE_VOLUME_MUTE) refresh();
    }

    private void send(int code) {
        AudioManager audio=context.getSystemService(AudioManager.class);
        try {
            if(code==KeyEvent.KEYCODE_VOLUME_MUTE)
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC,AudioManager.ADJUST_TOGGLE_MUTE,0);
            else {
                long now=SystemClock.uptimeMillis();
                audio.dispatchMediaKeyEvent(new KeyEvent(now,now,KeyEvent.ACTION_DOWN,code,0));
                audio.dispatchMediaKeyEvent(new KeyEvent(now,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,code,0));
            }
        } catch(SecurityException e) {
            Toast.makeText(context,"Android blocked this media action",Toast.LENGTH_SHORT).show();
        }
    }
}
