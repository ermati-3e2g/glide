package dev.glide.edge;

import android.content.Context;
import android.graphics.*;
import android.view.*;

import static dev.glide.edge.Art.*;

// Constructed only by the overlay service with a live gesture host.
@android.annotation.SuppressLint("ViewConstructor")
final class EdgeHandle extends View {
    interface Host {
        void open();
        void move(int delta,boolean save);
        void slideAcross(int delta,boolean save);
        void readout(boolean light,int value);
        void endSwipe();
    }
    private final Host host;
    private final Look look;
    private final Levels levels;
    private final int slop;
    private final boolean right;
    private final float opacity;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private float downX,downY,origin;
    private int action,limit,initial,last;
    private boolean active,drag,blocked,across;

    EdgeHandle(Context c,Host host,Look look,Levels levels,boolean right,float opacity) {
        super(c);
        this.host=host;
        this.look=look;
        this.levels=levels;
        this.right=right;
        this.opacity=opacity;
        slop=ViewConfiguration.get(c).getScaledTouchSlop();
        setClickable(true);
        setContentDescription("Open Glide. Upper swipe "+Look.SWIPES[look.upper]+
                ". Lower swipe "+Look.SWIPES[look.lower]+". Drag the center dot to move. Hold for settings."+
                (look.transfer?" Drag across the screen to switch sides.":""));
    }
    private int d(float n) { return dp(getContext(),n); }

    @Override protected void onDraw(Canvas c) {
        float x=right?getWidth()-d(5):d(5);
        float a=active?.96f:opacity;
        p.setColor(0xff091119); p.setAlpha(Math.round(a*160));
        c.drawRoundRect(x-d(3.5f),d(3),x+d(3.5f),getHeight()-d(3),d(4),d(4),p);
        float mid=getHeight()/2f;
        for(int i=0;i<2;i++) {
            int zone=i==0?look.upper:look.lower;
            p.setColor(active && zone<2 && action==zone?look.color(zone==1):0xfff1fffc);
            p.setAlpha(Math.round(a*255));
            float gap=d(5);
            c.drawRoundRect(x-d(2.3f),i==0?d(4):mid+gap,x+d(2.3f),
                    i==0?mid-gap:getHeight()-d(4),d(3),d(3),p);
        }
        p.setColor(active && action==2?look.color(false):0xfff1fffc);
        p.setAlpha(Math.round(a*255));
        c.drawCircle(x,mid,d(active && action==2?4.5f:3.2f),p);
    }
    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH) {
        super.onSizeChanged(w,h,oldW,oldH);
        setSystemGestureExclusionRects(look.transfer
                ?java.util.List.of(new Rect(0,0,w,h)):java.util.List.of());
    }

    @Override public boolean performClick() {
        super.performClick();
        host.open();
        return true;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int type=e.getActionMasked();
        if(type==MotionEvent.ACTION_DOWN) {
            levels.cancelLightCheck();
            downX=e.getRawX(); downY=e.getRawY();
            float offset=e.getY()-getHeight()/2f;
            float grip=Math.min(d(13),getHeight()*.16f);
            action=Math.abs(offset)<=grip?2:offset<0?look.upper:look.lower;
            active=true; drag=blocked=across=false;
            invalidate();
            return true;
        }
        if(!active) return true;
        boolean cancel=type==MotionEvent.ACTION_CANCEL||type==MotionEvent.ACTION_POINTER_DOWN;
        float dx=e.getRawX()-downX,dy=e.getRawY()-downY;
        if(!cancel && !drag && Math.max(Math.abs(dx),Math.abs(dy))>slop) {
            drag=true;
            // Lock to the first deliberate direction. An ignored sideways drag
            // must never turn into a tap or a brightness/volume adjustment.
            if(Math.abs(dx)>Math.abs(dy)) {
                across=look.transfer && (right?dx<0:dx>0);
                action=across?2:3;
            }
            if(action==2) performHapticFeedback(HapticFeedbackConstants.GESTURE_START);
            if(action<2) {
                boolean light=action==1;
                limit=levels.max(light);
                firstLevel=last=initial=levels.read(light);
                origin=downY+Math.copySign(slop,dy);
            }
        }
        if(!cancel && drag) {
            if(across) host.slideAcross(Math.round(dx),type==MotionEvent.ACTION_UP);
            else if(action==2) host.move(Math.round(dy),type==MotionEvent.ACTION_UP);
            else if(action<2 && !blocked) adjust(e.getRawY());
        }
        if(type==MotionEvent.ACTION_UP||cancel) {
            active=false;
            invalidate();
            if(drag && action<2) {
                if(action==1 && !cancel && !blocked) levels.finishLight(firstLevel,last);
                host.endSwipe();
            }
            if(cancel && across) host.slideAcross(0,false);
            else if(cancel && drag && action==2) host.move(0,false);
            if(!cancel&&!drag&&Math.abs(e.getRawX()-downX)<2*slop) performClick();
        }
        return true;
    }

    private final TouchFeedback feedback=new TouchFeedback();
    private int firstLevel;
    private void adjust(float y) {
        boolean light=action==1;
        float distance=d(220)*100f/look.speed;
        float travel=origin-y;
        int delta=Math.round(travel*limit/distance);
        // Gesture recognition already consumed touch slop. Even a short
        // deliberate swipe past it should produce a brightness step.
        if(light && delta==0 && travel!=0) delta=travel>0?1:-1;
        int raw=initial+delta;
        int target=Math.max(0,Math.min(limit,raw));
        if(target!=last) {
            if(!levels.write(light,target)) { blocked=true; return; }
            if(look.haptics) feedback.tick(this,light,target,limit);
            last=target;
        }
        if(raw!=target) { initial=target; origin=y; }
        host.readout(light,Math.round(last*100f/limit));
    }

    @Override protected void onDetachedFromWindow() {
        active=false;
        super.onDetachedFromWindow();
    }
}
