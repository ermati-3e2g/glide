package dev.glide.edge;

import android.graphics.*;
import static dev.glide.edge.Art.*;

// A case is drawn behind the panel's controls. Coordinates are in scaled dp.
final class Housing {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path outline=new Path();
    private final Look look;
    private final IllustratedCase illustration;
    private final int color;
    private final int trim;
    private final int accent;
    private float w,h;
    private Shader finish;
    private float pulse, wave, level;
    private int glint;

    void motion(float energy,float phase,float fraction,boolean light) {
        wave=energy*(float)Math.sin(phase*2*Math.PI);
        pulse=.8f*energy+.2f*wave;
        level=fraction;
        glint=look.color(light);
        illustration.motion(pulse,wave,level);
    }

    Housing(Look look) {
        this.look=look;
        illustration=new IllustratedCase(look);
        color=look.caseColor();
        accent=look.color(false);
        trim=Color.luminance(color)>.32?0xff20232d:0xffd6e0ea;
    }

    void draw(Canvas c,float width,float height,int shape) {
        if(width<=0||height<=0||look.shellOpacity==0) return;
        if(w!=width||h!=height) {
            w=width; h=height;
            finish=new LinearGradient(0,0,w,h,new int[]{ColorUtils.mix(color,WHITE,.20f),color,
                    ColorUtils.mix(color,Color.BLACK,look.day && look.tint>=0?.10f:.33f)},new float[]{0,.4f,1},Shader.TileMode.CLAMP);
        }
        int layer=c.saveLayerAlpha(0,0,w,h,Math.round(255*look.shellOpacity));
        outline.rewind();
        float r=look.angular()?13:look.railWidth()/(2*look.scale)+6;
        if(shape>=Look.MISSION) illustration.outline(outline,w,h,shape);
        else switch(shape) {
            case Look.KITTY -> {
                outline.moveTo(2,33);
                outline.lineTo(5,6);
                outline.quadTo(6,-2,13,3);
                outline.lineTo(28,14);
                outline.quadTo(w/2,8,w-28,14);
                outline.lineTo(w-13,3);
                outline.quadTo(w-6,-2,w-5,6);
                outline.lineTo(w-2,33);
                outline.lineTo(w-2,h-24);
                outline.quadTo(w-2,h-1,w-25,h-1);
                outline.lineTo(25,h-1);
                outline.quadTo(2,h-1,2,h-24);
                outline.close();
            }
            case Look.CABINET, Look.DECO -> {
                float cut=shape==Look.DECO?12:6;
                outline.moveTo(1,cut);
                outline.lineTo(cut,1); outline.lineTo(w-cut,1);
                outline.lineTo(w-1,cut); outline.lineTo(w-1,30);
                outline.lineTo(w-6,37); outline.lineTo(w-6,h-42);
                outline.lineTo(w-1,h-34); outline.lineTo(w-1,h-7);
                outline.lineTo(w-7,h-1); outline.lineTo(7,h-1);
                outline.lineTo(1,h-7); outline.lineTo(1,h-34);
                outline.lineTo(6,h-42); outline.lineTo(6,37);
                outline.lineTo(1,30); outline.close();
            }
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
                if(shape==Look.STUDIO) r=12;
                if(shape==Look.DIVER) r=29;
                if(shape==Look.BOT) r=20;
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
        if(pulse>0 && shape<3) {
            p.setColor(glint);
            p.setAlpha(Math.round(180*pulse));
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2+3*pulse);
            c.drawPath(outline,p);
            p.setStyle(Paint.Style.FILL);
        }
        switch(shape) {
            case 3 -> radio(c);
            case 4 -> pocket(c);
            case 5 -> synth(c);
            case Look.STUDIO -> studio(c);
            case Look.KITTY -> kitty(c);
            case Look.BOT -> bot(c);
            case Look.DIVER -> diver(c);
            case Look.CABINET -> cabinet(c);
            case Look.DECO -> deco(c);
            default -> {
                if(shape>=Look.MISSION) illustration.draw(c,w,h,shape);
            }
        }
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
        float dial=w*.62f+pulse*(16+(w-32)*level-w*.62f);
        rect(c,dial,12,dial+2,27,1,look.color(true));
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
        dot(c,16,17,2+2*pulse,accent);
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
            dot(c,x+(i%3-1)*2+wave*2,14.5f+pulse,1,i%2==0?accent:look.color(true));
        }
        int n=w>120?14:7;
        float key=(w-18)/n;
        rect(c,6,h-32,w-6,h-6,3,0xff080c12);
        int selected=pulse>0?Math.round(level*(n-1)):2;
        for(int i=0;i<n;i++) rect(c,9+i*key,h-30,8+(i+1)*key,h-9-(i==selected?3*pulse:0),1,i==selected?accent:0xffdeded5);
        for(int i=1;i<n;i++) if(i%7!=0&&i%7!=3)
            rect(c,9+i*key-key*.29f,h-30,9+i*key+key*.29f,h-17,1,0xff121923);
    }
    private void line(Canvas c,float x,float y,float endX,float endY,float width,int tint) {
        p.setColor(tint);
        p.setStrokeWidth(width);
        c.drawLine(x,y,endX,endY,p);
    }

    private void studio(Canvas c) {
        float half=Math.min(29,w/4-5);
        for(int side=-1;side<=1;side+=2) {
            float x=w/2+side*(half+2);
            rect(c,x-half,7,x+half,31,4,0xff191619);
            rect(c,x-half+2,9,x+half-2,28,2,0xffffdf9a);
            for(int i=-4;i<=4;i++) {
                float dx=i*(half-5)/4;
                float y=12+i*i*.19f;
                line(c,x+dx,y,x+dx*.83f,y+3,1,i>2?0xffdb4439:INK);
            }
            line(c,x,27,x+half*(side*.45f*(1-pulse)+pulse*(level*1.5f-.75f)+wave*.15f),13,1.5f,INK);
            dot(c,x,26,2.3f,INK);
            float speaker=w/2+side*(w/2-20);
            dot(c,speaker,h-20,14,0xff151218);
            dot(c,speaker,h-20,11,0xff51464a);
            dot(c,speaker,h-20,8,0xff30282b);
            dot(c,speaker,h-20,4+2*pulse,0xffd5974e);
        }
        for(float x=38;x<w-37;x+=4) rect(c,x,h-26,x+2,h-14,1,0x9906060a);
    }

    private void kitty(Canvas c) {
        for(int side=-1;side<=1;side+=2) {
            c.save();
            if(side==1) {c.translate(w,0); c.scale(-1,1);}
            outline.rewind();
            outline.moveTo(9,7); outline.lineTo(22,17); outline.lineTo(8,22); outline.close();
            p.setColor(0xffed7996);
            c.drawPath(outline,p);
            p.setColor(trim);
            c.drawOval(w/2-16.5f,21.5f+2*pulse,w/2-11.5f,26.5f-2*pulse,p);
            if(pulse<.6f) dot(c,w/2-14.5f,23.5f,.85f,color);
            line(c,w/2-20,27,w/2-30,25,1.2f,trim);
            line(c,w/2-20,29,w/2-29,31,1.2f,trim);
            float x=Math.min(27,w*.25f);
            dot(c,x,h-14,13,0xfff9e7dc);
            dot(c,x,h-11,5,0xffe88493);
            for(int i=-1;i<=1;i++) dot(c,x+i*6,h-20+Math.abs(i)*2,2.6f,0xffe88493);
            c.restore();
        }
        rect(c,w/2-3,25,w/2+3,29,2,trim);
        line(c,w/2,29,w/2-4,32,1.5f,trim);
        line(c,w/2,29,w/2+4,32,1.5f,trim);
    }

    private void bot(Canvas c) {
        rect(c,8,6,w-8,32,11,0xff0b1422);
        rect(c,12,9,w-12,12,2,0xff263447);
        for(int side=-1;side<=1;side+=2) {
            float x=w/2+side*Math.min(22,w*.19f);
            int led=look.color(side<0);
            rect(c,x-3,14+4*pulse,x+3,25-4*pulse,3,led);
            dot(c,x-1,16,1,WHITE);
            dot(c,x,h-20,8,INK);
            dot(c,x,h-20,5,led);
            dot(c,x-1,h-21,2,0x88ffffff);
        }
        rect(c,w/2-5,22,w/2+5,24,1,WHITE);
        for(int i=-1;i<=1;i++) rect(c,w/2+i*4-1,h-25,w/2+i*4+1,h-15,1,trim);
    }

    private void diver(Canvas c) {
        int brass=0xffe0b370;
        p.setStyle(Paint.Style.STROKE);
        rect(c,4,4,w-4,h-4,25,brass);
        p.setStyle(Paint.Style.FILL);
        for(int i=0;i<2;i++) {
            float y=i==0?20:h-21;
            for(int side=-1;side<=1;side+=2) {
                float x=side<0?15:w-15;
                dot(c,x,y,5,0xff162128);
                dot(c,x,y,4,brass);
                line(c,x-2,y-2,x+2,y+2,1.2f,INK);
            }
            rect(c,24,y-10,w-24,y+10,10,brass);
            rect(c,26,y-8,w-26,y+8,8,0xff092935);
            for(int j=0;j<2;j++) {
                p.setColor(j==0?0xff31b4c3:0xff9af1ec);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(1.6f);
                outline.rewind();
                outline.moveTo(29,y-2+j*4);
                for(float x=29;x<w-32;x+=4) {
                    outline.lineTo(x,y-2+j*4+(2+pulse)*(float)Math.sin((x+j*3)*.42+wave*2));
                }
                c.drawPath(outline,p);
                p.setStyle(Paint.Style.FILL);
            }
        }
    }

    private void cabinet(Canvas c) {
        rect(c,6,6,w-6,30,3,INK);
        for(int i=0;i<3;i++) {
            float x=w/2-12+i*10;
            int tint=i==1?WHITE:look.color(i==0);
            line(c,x,11,x+6,18,4,tint);
            line(c,x+6,18,x,25,4,tint);
        }
        for(int i=0;i<3;i++) {
            rect(c,9,12+i*5,w/2-18,14+i*5,1,accent);
            rect(c,w/2+18,12+i*5,w-9,14+i*5,1,look.color(true));
        }
        rect(c,6,h-33,w-6,h-6,4,0xff141025);
        rect(c,13,h-15,33,h-10,2,0xff646073);
        float stick=20+7*pulse+3*wave;
        line(c,23,h-12,stick,h-24,4,WHITE);
        dot(c,stick,h-24,6,0xffff5065);
        dot(c,stick-1,h-26,1.7f,WHITE);
        dot(c,w-29,h-17,6,accent);
        dot(c,w-15,h-23,5,look.color(true));
    }

    private void deco(Canvas c) {
        int gold=Color.luminance(color)>.36?0xff724127:0xffffd98b;
        for(int side=0;side<2;side++) {
            c.save();
            if(side==1) { c.translate(0,h); c.scale(1,-1); }
            for(int i=-4;i<=4;i++) {
                line(c,w/2,32,w/2+i*6,5+i*i*.8f,1.4f,gold);
            }
            for(int i=0;i<3;i++) {
                line(c,12+i*4,15+i*5,w/2-22+i*5,15+i*5,1,gold);
                line(c,w-12-i*4,15+i*5,w/2+22-i*5,15+i*5,1,gold);
            }
            c.rotate(45+40*wave,w/2,26);
            rect(c,w/2-6,20,w/2+6,32,1,gold);
            rect(c,w/2-4,22,w/2+4,30,0,color);
            rect(c,w/2-2,24,w/2+2,28,0,accent);
            c.restore();
        }
        line(c,8,37,8,h-42,1,gold);
        line(c,w-8,37,w-8,h-42,1,gold);
    }

    private static class ColorUtils {
        static int mix(int a,int b,float t) {
            return Color.rgb(Math.round(Color.red(a)*(1-t)+Color.red(b)*t),
                    Math.round(Color.green(a)*(1-t)+Color.green(b)*t),
                    Math.round(Color.blue(a)*(1-t)+Color.blue(b)*t));
        }
    }
}
