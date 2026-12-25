package dev.glide.edge;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.SeekBar;

import static dev.glide.edge.Art.*;

// The live level source and stream are supplied by the service, never XML.
@android.annotation.SuppressLint("ViewConstructor")
final class Rail extends View {
    interface Source {
        int read(boolean light);
        int max(boolean light);
        boolean write(boolean light,int value);
    }
    private final Source levels;
    private final Meter meter;
    private final Look look;
    private ValueAnimator reaction;
    private float phase=1;
    private float gearLevel=Float.NaN;
    private final boolean light;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int caption, slop;
    private int value = -1, max, start, firstLevel;
    private float origin;
    private boolean dragging, blocked, holdingSlide;
    interface Change { void level(boolean light,float fraction); }
    Change onChange;

    Rail(Context context, Source levels, boolean light, Look look) {
        super(context);
        this.light = light;
        this.levels = levels;
        this.look=look;
        meter=new Meter(light,look);
        setAlpha(look.sliderOpacity);
        caption = look.numbers ? dp(context,30*look.scale) : 0;
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        if (look.angular()) paint.setTypeface(Typeface.MONOSPACE);
        paint.setTextSize(dp(context,Math.max(12,14*look.scale)));
        setFocusable(true);
        setContentDescription(light ? "Screen brightness" : "Media volume");
        refresh();
    }

    void refresh() {
        if (isPressed()) return;
        int limit = levels.max(light);
        int current = levels.read(light);
        if (limit != max || current != value) {
            max = limit;
            setValue(current);
        }
    }

    private void setValue(int next) {
        value = Math.max(0,Math.min(max,next));
        if(onChange!=null) onChange.level(light,value/(float)Math.max(1,max));
        setStateDescription(percent());
        invalidate();
    }

    private String percent() {
        return Math.round(100f*value/max) + "%";
    }

    private boolean adjust(int next) {
        next = Math.max(0,Math.min(max,next));
        if (next == value || blocked) return false;
        if (!levels.write(light,next)) {
            blocked = true;
            return false;
        }
        setValue(next);
        if(look.haptics) feedback.tick(this,light,next,max);
        return true;
    }

    private final TouchFeedback feedback=new TouchFeedback();
    void react() {
        if (look.style==Look.MINIMAL || look.style==Look.GEAR || !ValueAnimator.areAnimatorsEnabled()) return;
        if (reaction==null) {
            reaction=ValueAnimator.ofFloat(0,1);
            reaction.setDuration(450);
            reaction.addUpdateListener(a->{
                phase=(float)a.getAnimatedValue();
                invalidate();
            });
        }
        reaction.start();
    }

    @Override protected void onDetachedFromWindow() {
        if (reaction!=null) reaction.cancel();
        phase=1;
        gearLevel=Float.NaN;
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (look.numbers) {
            boolean pale=Color.luminance(look.caseColor())>.32 && look.shellOpacity>.6f;
            int label=Look.readable(pale?INK:look.color(light),look.shellOpacity>.6f?look.caseColor():INK);
            paint.setColor(label);
            paint.setShadowLayer(dp(getContext(),2),0,1,Look.contrast(label));
            canvas.drawText(percent(),getWidth()/2f,caption*.64f,paint);
        }
        canvas.save();
        int drawWidth=drawWidth();
        canvas.translate((getWidth()-drawWidth)/2f,caption);
        float target=(float)value/max,shown=target;
        if(look.style==Look.GEAR) {
            // Only the drawing interpolates. Audio, brightness, the label and
            // accessibility all use the actual setting immediately.
            if(!Float.isNaN(gearLevel) && drawWidth>0 && ValueAnimator.areAnimatorsEnabled()) {
                float span=(getHeight()-caption)*54f/drawWidth-76;
                shown=Clockwork.advance(gearLevel,target,span);
                if(shown!=target) postInvalidateOnAnimation();
            }
            gearLevel=shown;
        }
        meter.draw(canvas,drawWidth,getHeight()-caption,shown,phase,isPressed());
        canvas.restore();
    }

    private int drawWidth() {
        return Math.min(dp(getContext(),look.railWidth()),Math.min(getWidth(),
                Math.max(1,Math.round((getHeight()-caption)/2.25f))));
    }

    private float indicator(int span) {
        float t=1f-(float)value/max, unit=drawWidth()/54f;
        return caption+switch(look.style) {
            case Look.DECK -> 9*unit+t*(span-51*unit);
            case Look.PIXEL -> 6*unit+t*(span-46*unit);
            case Look.COMIC -> 4*unit+t*(span-8*unit);
            case Look.ORBIT -> 18*unit+t*(span-60*unit);
            case Look.TAPE -> 43*unit+t*(span-93*unit);
            case Look.MATERIAL -> 5*unit+t*(span-10*unit);
            case Look.VINYL, Look.DAISY, Look.KOI -> 23*unit+t*(span-78*unit);
            case Look.BOBA -> 20*unit+t*(span-57*unit);
            case Look.PULSE, Look.PRISM -> 12*unit+t*(span-54*unit);
            case Look.TROMBONE -> unit*IllustratedRail.slideGrip(span/unit,(float)value/max);
            default -> look.style>=Look.LAUNCH?22*unit+t*(span-76*unit):t*span;
        };
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        float y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> {
                if(light && levels instanceof Levels live) live.cancelLightCheck();
                refresh();
                origin = y;
                firstLevel = start = value;
                holdingSlide=look.style==Look.TROMBONE &&
                        Math.abs(y-indicator(getHeight()-caption))<=dp(getContext(),12);
                dragging = blocked = false;
                setPressed(true);
                invalidate();
                getParent().requestDisallowInterceptTouchEvent(true);
            }
            case MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> {
                if (!isPressed()) return true;
                if (Math.abs(origin-y) > slop) dragging = true;
                int span = Math.max(1,getHeight()-caption);
                if (dragging) {
                    // Dragging the trombone brace follows the hand. Elsewhere retain fine travel.
                    float travel=span;
                    if(holdingSlide) {
                        float unit=drawWidth()/54f;
                        travel=Math.max(1,unit*(IllustratedRail.slideGrip(span/unit,0)
                                -IllustratedRail.slideGrip(span/unit,1)));
                    }
                    int delta = Math.round((origin-y)*max/travel);
                    adjust(start + delta);
                    // Reverse immediately after overshooting either end of the slider.
                    if (start + delta < 0 || start + delta > max) {
                        start = value;
                        origin = y;
                    }
                } else if (event.getActionMasked()==MotionEvent.ACTION_UP) {
                    float fillY = indicator(span);
                    adjust(value + (y < fillY ? 1 : -1));
                    performClick();
                }
                if (event.getActionMasked()==MotionEvent.ACTION_UP) {
                    setPressed(false);
                    if(light && !blocked && levels instanceof Levels live)
                        live.finishLight(firstLevel,value);
                    invalidate();
                    if (!blocked) react();
                }
            }
            case MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> {
                setPressed(false);
                invalidate();
            }
        }
        return true;
    }

    @Override public boolean performClick() {
        super.performClick();
        return true;
    }

    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(SeekBar.class.getName());
        info.setRangeInfo(new AccessibilityNodeInfo.RangeInfo(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,0,max,value));
        info.setScrollable(true);
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);
        if (value < max) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        if (value > 0) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
    }

    @Override public boolean performAccessibilityAction(int action, Bundle args) {
        blocked = false;
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) return adjust(value+1);
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) return adjust(value-1);
        if (action == AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.getId()
                && args != null && args.containsKey(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)) {
            return adjust(Math.round(args.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)));
        }
        return super.performAccessibilityAction(action,args);
    }
}
