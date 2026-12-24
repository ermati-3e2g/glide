package dev.glide.edge;

import android.graphics.*;
import static dev.glide.edge.Art.*;

// A case is drawn behind the panel's controls. Coordinates are in scaled dp.
final class Housing {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path outline=new Path();
    private final Look look;
    private final int color;
    private final int trim;
    private final int accent;
    private float w,h;
    private Shader finish;

    Housing(Look look) {
        this.look=look;
        color=look.caseColor();
        accent=look.color(false);
        trim=Color.luminance(color)>.32?0xff20232d:0xffd6e0ea;
    }

    void draw(Canvas c,float width,float height,int shape) {
        if(width<=0||height<=0||look.shellOpacity==0) return;
        if(w!=width||h!=height) {
            w=width; h=height;
            finish=new LinearGradient(0,0,w,h,new int[]{ColorUtils.mix(color,WHITE,.20f),color,
                    ColorUtils.mix(color,Color.BLACK,.33f)},new float[]{0,.4f,1},Shader.TileMode.CLAMP);
        }
        int layer=c.saveLayerAlpha(0,0,w,h,Math.round(255*look.shellOpacity));
        outline.rewind();
        float r=look.angular()?13:look.railWidth()/(2*look.scale)+6;
        switch(shape) {
            case 1 -> {
                float a=Math.min(44,w*.42f);
                outline.addRoundRect(1,1,w-1,h-1,new float[]{a,a,a,a,14,14,14,14},Path.Direction.CW);
            }
            case 2 -> {
                float n=Math.min(17,w/5);
                outline.moveTo(n,1); outline.lineTo(w-n,1); outline.lineTo(w-1,n);
                outline.lineTo(w-1,h-n); outline.lineTo(w-n,h-1); outline.lineTo(n,h-1);
                outline.lineTo(1,h-n); outline.lineTo(1,n); outline.close();
            }
            case 4 -> outline.addRoundRect(1,1,w-1,h-1,new float[]{10,10,10,10,31,31,10,10},Path.Direction.CW);
            default -> {
                if(shape==3) r=18;
                if(shape==5) r=8;
                outline.addRoundRect(1,1,w-1,h-1,r,r,Path.Direction.CW);
            }
        }
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        if(shape>=2) p.setShader(finish);
        c.drawPath(outline,p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(shape>=2?1.5f:1);
        p.setColor(trim); p.setAlpha(shape>=2?135:68);
        c.drawPath(outline,p);
        p.setStyle(Paint.Style.FILL);
        c.clipPath(outline);
        if(shape==3) radio(c);
        if(shape==4) pocket(c);
        if(shape==5) synth(c);
        c.restoreToCount(layer);
    }

    private void rect(Canvas c,float l,float t,float r,float b,float round,int tint) {
        p.setColor(tint); c.drawRoundRect(l,t,r,b,round,round,p);
    }
    private void dot(Canvas c,float x,float y,float radius,int tint) {
        p.setColor(tint); c.drawCircle(x,y,radius,p);
    }
    private void radio(Canvas c) {
        rect(c,11,10,w-11,29,5,0xff08151b);
        for(int i=0;i<=20;i++) {
            float x=16+(w-32)*i/20;
            rect(c,x,14,x+1,i%5==0?23:19,.4f,0xff8faba8);
        }
        rect(c,w*.62f,12,w*.62f+2,27,1,look.color(true));
        rect(c,15,25,w-15,26,.5f,accent);
        for(float x=11;x<w-36;x+=4)
            for(int i=0;i<4;i++) dot(c,x,h-22+i*4,1.2f,0xaa05080b);
        dot(c,w-21,h-16,12,0xff14191d);
        dot(c,w-21,h-16,10,0xffa8bbc4);
        dot(c,w-21,h-16,8,0xff566373);
        rect(c,w-19,h-24,w-17,h-18,1,WHITE);
    }
    private void pocket(Canvas c) {
        rect(c,9,9,w-9,25,4,0xff141925);
        dot(c,16,17,2,accent);
        for(int i=0;i<3;i++) rect(c,w-32+6*i,14,w-29+6*i,20,1,0xff7f8798);
        float y=h-22;
        rect(c,10,y-4,32,y+4,1,0xff171a24);
        rect(c,17,y-11,25,y+11,1,0xff171a24);
        dot(c,21,y,3,0xff393f46);
        dot(c,w-32,y+4,7.5f,INK); dot(c,w-16,y-4,7.5f,INK);
        dot(c,w-32,y+4,5.8f,accent); dot(c,w-16,y-4,5.8f,look.color(true));
        for(float x=42;x<w-44;x+=5) rect(c,x,y-2,x+2,y+7,1,0x88000000);
    }
    private void synth(Canvas c) {
        rect(c,8,8,w-8,27,3,0xff111621);
        for(int i=0;i<5;i++) {
            float x=15+(w-30)*i/4;
            dot(c,x,17,5.7f,0xff49515c);
            dot(c,x,17,4.3f,0xff222934);
            dot(c,x+(i%3-1)*2,14.5f,1,i%2==0?accent:look.color(true));
        }
        int n=w>120?14:7;
        float key=(w-18)/n;
        rect(c,6,h-32,w-6,h-6,3,0xff080c12);
        for(int i=0;i<n;i++) rect(c,9+i*key,h-30,8+(i+1)*key,h-9,1,i==2?accent:0xffdeded5);
        for(int i=1;i<n;i++) if(i%7!=0&&i%7!=3)
            rect(c,9+i*key-key*.29f,h-30,9+i*key+key*.29f,h-17,1,0xff121923);
    }
    private static class ColorUtils {
        static int mix(int a,int b,float t) {
            return Color.rgb(Math.round(Color.red(a)*(1-t)+Color.red(b)*t),
                    Math.round(Color.green(a)*(1-t)+Color.green(b)*t),
                    Math.round(Color.blue(a)*(1-t)+Color.blue(b)*t));
        }
    }
}
