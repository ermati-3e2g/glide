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
    private GridLayout buttons;
    private final PanelLayout layout;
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
        WindowMetrics metrics=context.getSystemService(WindowManager.class).getCurrentWindowMetrics();
        Insets insets=metrics.getWindowInsets().getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
        int maxHeight=metrics.getBounds().height()-insets.top-insets.bottom-dp(context,12);
        int maxWidth=metrics.getBounds().width()-insets.left-insets.right-dp(context,16);
        layout=new PanelLayout(context,look,Math.min(available,maxHeight),maxWidth);
        float unit=context.getResources().getDisplayMetrics().density*layout.decorationScale;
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
        int rail=layout.rail,gap=layout.gap,gripHeight=layout.grip;
        width=layout.width;
        height=layout.height;
        view.setPadding(layout.pad,dp(context,9*layout.decorationScale)+layout.head,layout.pad,layout.pad+layout.foot);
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
        LinearLayout content=new LinearLayout(context);
        content.setOrientation(layout.side?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        view.addView(content,new LinearLayout.LayoutParams(MATCH_PARENT,0,1));
        LinearLayout tracks=new LinearLayout(context);
        content.addView(tracks,layout.side?new LinearLayout.LayoutParams(layout.tracks,MATCH_PARENT)
                :new LinearLayout.LayoutParams(layout.tracks,0,1));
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
        if(look.buttons()>0) {
            buttons=new GridLayout(context);
            buttons.setColumnCount(layout.columns);
            buttons.setRowCount(layout.rows);
            var slot=new LinearLayout.LayoutParams(layout.columns*layout.cell,layout.rows*layout.cell);
            if(layout.side) slot.leftMargin=layout.spacing;
            else slot.topMargin=layout.spacing;
            content.addView(buttons,slot);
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
            private final MediaKey key=new MediaKey(look);
            @Override protected void onDraw(Canvas c) {
                c.translate((getWidth()-layout.icon)/2f,(getHeight()-layout.icon)/2f);
                key.draw(c,layout.icon,layout.icon,look.button,code,isPressed(),isSelected());
            }
        };
        button.setContentDescription(description);
        button.setOnClickListener(v->{
            if(look.haptics) v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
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
        buttons.addView(button,layout.cell,layout.cell);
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
