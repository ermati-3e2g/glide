package dev.glide.edge;

import android.graphics.*;

import static dev.glide.edge.Art.*;

// Each rail keeps its paths, paints and gradient between animation frames.
final class Meter {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mask=new Path(), water=new Path();
    private final boolean light;
    private final Look look;
    private final int color;
    private int width, height;
    private Shader gradient;
    private final Skins skin;

    Meter(boolean light, Look look) {
        this.light=light;
        this.look=look;
        color=look.color(light);
        skin=look.style>Look.PALS ? new Skins(look,light) : null;
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
    }

    private void resize(int w, int h) {
        width=w; height=h;
        mask.rewind();
        mask.addRoundRect(0,0,w,h,w/2f,w/2f,Path.Direction.CW);
        int bottom=Color.rgb((int)(Color.red(color)*.76f),(int)(Color.green(color)*.85f),
                (int)(Color.blue(color)*.94f));
        gradient=new LinearGradient(0,0,0,h,color,bottom,Shader.TileMode.CLAMP);
    }

    // phase runs from 0 to 1 for a single response to a touch, then rests at 1.
    void draw(Canvas c,int w,int h,float level,float phase,boolean pressed) {
        if(w<=0 || h<=0) return;
        if(skin!=null) {
            skin.draw(c,w,h,level,phase,pressed);
            return;
        }
        if (width!=w || height!=h) resize(w,h);
        float r=w*.5f, y=h*(1-level);
        float pulse=(float)Math.sin(phase*Math.PI);
        c.save();
        c.clipPath(mask);
        c.drawColor(look.track(TRACK));
        water.rewind();
        water.moveTo(0,y);
        if (look.style==Look.RIPPLE) {
            float amplitude=Math.min(Math.min(y,h-y),w*(.07f+.04f*pulse));
            float tilt=amplitude*(float)Math.cos(level*15+phase*2*Math.PI);
            water.cubicTo(w*.36f,y-amplitude*2-tilt,w*.64f,y+amplitude*2-tilt,w,y);
            p.setShader(gradient);
        } else water.lineTo(w,y);
        water.lineTo(w,h); water.lineTo(0,h); water.close();
        p.setColor(color);
        c.drawPath(water,p);
        p.setShader(null);
        if (look.style!=Look.MINIMAL && phase<1) {
            c.save();
            c.translate(r,h-r);
            c.scale(w/52f,w/52f);
            for(int i=0;i<3;i++) {
                float x=(i-1)*(10+phase*7);
                float lift=18+phase*(i==1?37:22);
                p.setColor(h-r-lift*w/52f>y ? Look.contrast(color) : color);
                p.setAlpha((int)(205*pulse));
                if (look.style==Look.PALS) {
                    float radius=(i==1?3.8f:2.6f)*pulse;
                    p.setStrokeWidth(1.6f);
                    c.drawLine(x-radius,-lift,x+radius,-lift,p);
                    c.drawLine(x,-lift-radius,x,-lift+radius,p);
                } else {
                    p.setStrokeWidth(1.25f);
                    p.setStyle(Paint.Style.STROKE);
                    c.drawCircle(x,-lift,(i==1?3:2)*pulse,p);
                    p.setStyle(Paint.Style.FILL);
                }
            }
            c.restore();
        }
        drawSymbol(c,level,phase,pressed,Look.contrast(look.track(TRACK)));
        c.clipPath(water);
        drawSymbol(c,level,phase,pressed,Look.contrast(color));
        c.restore();
    }

    private void drawSymbol(Canvas c,float level,float phase,boolean pressed,int tint) {
        c.save();
        float s=width/52f;
        float bounce=look.style==Look.MINIMAL?0:(float)Math.sin(phase*Math.PI);
        c.translate(width*.5f,height-width*.5f-s*bounce*3);
        c.scale(s*(1+.09f*bounce),s*(1+.09f*bounce));
        if (look.style==Look.PALS) {
            face(c,level,pressed,tint);
        } else {
            if (look.style==Look.RIPPLE && light) c.rotate(level*90+bounce*18);
            icon(c,p,light,level==0,tint);
        }
        c.restore();
    }

    private void face(Canvas c,float level,boolean pressed,int tint) {
        p.setColor(tint);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.9f);
        if (light) {
            c.drawCircle(0,0,9,p);
            c.save();
            c.rotate(level*90);
            for (int i=0;i<8;i++) {
                c.drawLine(0,12,0,13.5f+2*level,p);
                c.rotate(45);
            }
            c.restore();
        } else {
            c.drawArc(-11,-11,11,11,180,180,false,p);
            p.setStyle(Paint.Style.FILL);
            c.drawRoundRect(-13,-2,-8,7,2.4f,2.4f,p);
            c.drawRoundRect(8,-2,13,7,2.4f,2.4f,p);
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.9f);
        if (level<.12f) {
            c.drawLine(-5,0,-2.5f,0,p);
            c.drawLine(2.5f,0,5,0,p);
        } else {
            c.drawLine(-3.8f,-1.8f,-3.8f,-.5f,p);
            if (pressed) c.drawLine(2.4f,-1,5,-1,p);
            else c.drawLine(3.8f,-1.8f,3.8f,-.5f,p);
        }
        if (level<.12f) c.drawCircle(0,3,1.1f,p);
        else if (level>.82f) {
            p.setStyle(Paint.Style.FILL);
            c.drawArc(-3,0,3,6,0,180,true,p);
        } else c.drawArc(-2.6f,.3f,2.6f,4.7f,12,156,false,p);
        p.setStyle(Paint.Style.FILL);
    }
}
