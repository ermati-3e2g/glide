package dev.glide.edge;

import android.graphics.*;
import static dev.glide.edge.Art.*;

// Draw in a 54-unit wide coordinate system. All movement follows touch or level.
final class Skins {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private final boolean light;
    private final int color;
    private final int style;
    private final Look look;
    private final IllustratedRail illustrated;
    private static final int BLACK=0xff090f18, STEEL=0xffadbdca;
    private static final String[] SUN={"00000100000","01000100010","00100000100","00011111000","00011111000","11011111011","00011111000","00011111000","00100000100","01000100010","00000100000"};
    private static final String[] SOUND={"00000000000","00001000100","00011000010","00111001001","11111000101","11111000101","11111000101","00111001001","00011000010","00001000100","00000000000"};
    private static final String[] MUTE={"00000000000","00001000000","00011000000","00111001001","11111000110","11111000110","11111001001","00111000000","00011000000","00001000000","00000000000"};

    Skins(Look look,boolean light) {
        this.look=look;
        this.light=light;
        color=look.color(light);
        style=look.style;
        illustrated=style>=Look.LAUNCH?new IllustratedRail(look,light):null;
    }

    void draw(Canvas c,int width,int height,float value,float phase,boolean down) {
        c.save();
        c.clipRect(0,0,width,height);
        float unit=width/54f;
        c.scale(unit,unit);
        float h=height/unit;
        float kick=(float)Math.sin(phase*Math.PI);
        p.setStyle(Paint.Style.FILL);
        p.setAntiAlias(true);
        switch(style) {
            case Look.DECK -> deck(c,h,value,kick);
            case Look.PIXEL -> pixel(c,h,value,kick);
            case Look.COMIC -> comic(c,h,value,kick);
            case Look.ORBIT -> orbit(c,h,value,kick);
            case Look.TAPE -> tape(c,h,value,kick);
            case Look.MATERIAL -> contour(c,h,value,down);
            case Look.VINYL -> vinyl(c,h,value,kick);
            case Look.DAISY -> daisy(c,h,value,kick);
            case Look.BOBA -> boba(c,h,value,kick);
            case Look.KOI -> koi(c,h,value,kick);
            case Look.PULSE -> pulse(c,h,value,kick,down);
            case Look.PRISM -> prism(c,h,value,kick);
            default -> illustrated.draw(c,h,value,kick,down);
        }
        c.restore();
    }

    private void box(Canvas c,float x,float y,float end,float bottom,float r,int tint) {
        p.setColor(tint);
        c.drawRoundRect(x,y,end,bottom,r,r,p);
    }
    private void dot(Canvas c,float x,float y,float r,int tint) {
        p.setColor(tint);
        c.drawCircle(x,y,r,p);
    }
    private void glyph(Canvas c,float y,float scale,float value,int tint) {
        c.save(); c.translate(27,y); c.scale(scale,scale);
        icon(c,p,light,value==0,tint);
        c.restore();
    }

    // Rack-style meter with a calibrated LED strip, thumb cap and beveled housing.
    private void deck(Canvas c,float h,float v,float kick) {
        box(c,0,0,54,h,4,0xff66758a);
        box(c,1,1,53,h-1,3,look.track(0xff273142));
        box(c,4,4,50,h-33,2,look.day?0xffc0cbd7:BLACK);
        float len=h-51;
        for (int i=0;i<24;i++) {
            float y=9+len*i/24;
            int tint=i<3?0xffff7862:i<7?0xffffdb61:color;
            boolean lit=v*24>=24-i-.5f;
            box(c,8,y,22,y+len/24*.7f,.25f,lit?tint:look.track(0xff293440));
            if(i%3==0) box(c,25,y,29,y+1,0,STEEL);
        }
        box(c,36,10,39,h-40,1,0xff485462);
        float top=9+(1-v)*len;
        box(c,29,top-5,47,top+6,1,0xff596575);
        box(c,29,top-5,47,top+3,1,STEEL);
        box(c,29,top-5,47,top-4,0,WHITE);
        box(c,30,top-1,46,top+1,0,BLACK);
        box(c,31,top-1,45,top+.5f,0,color);
        glyph(c,h-16,.88f+.07f*kick,v,Look.readable(color,look.track(0xff273142)));
    }

    private void pixel(Canvas c,float h,float v,float kick) {
        p.setAntiAlias(false);
        box(c,4,0,50,h,0,look.track(TRACK)); box(c,0,4,54,h-4,0,look.track(TRACK));
        box(c,5,5,49,h-35,0,look.day?0xffb1bfd1:BLACK);
        float step=(h-46)/12;
        for(int i=0;i<12;i++) {
            float y=h-40-step*(i+1);
            boolean lit=v*12>=i+.5f;
            box(c,9,y,45,y+step-2,0,lit?color:look.track(0xff243039));
            if(lit) {
                box(c,9,y,13,y+step-2,0,0x77ffffff);
                box(c,41,y,45,y+step-2,0,0x44000000);
            }
        }
        String[] sprite=light?SUN:v==0?MUTE:SOUND;
        for(int y=0;y<11;y++) for(int x=0;x<11;x++) {
            if(sprite[y].charAt(x)=='0') continue;
            float top=h-29+2*y-Math.round(3*kick);
            box(c,16+2*x,top,18+2*x,top+2,0,Look.readable(color,look.track(TRACK)));
        }
    }

    private void comic(Canvas c,float h,float v,float kick) {
        box(c,0,0,54,h,17,WHITE);
        box(c,2,2,52,h-2,15,BLACK);
        path.rewind();
        path.addRoundRect(4,4,50,h-4,13,13,Path.Direction.CW);
        c.save(); c.clipPath(path); c.drawColor(look.track(0xff324154));
        float y=4+(h-8)*(1-v);
        box(c,4,y,50,h,0,color);
        for(int i=0;i<h/6;i++) for(int j=0;j<9;j++)
            dot(c,j*6+(i%2)*3,i*6,1.25f,0x50101922);
        if(v>0&&v<1) {
            box(c,3,y-2,51,y+2,0,BLACK);
            box(c,3,y+2,51,y+3.5f,0,WHITE);
        }
        c.restore();
        path.rewind();
        for(int i=0;i<24;i++) {
            float rad=(i%2==0?21:15)+kick*2;
            float x=27+rad*(float)Math.cos(i*Math.PI/12), yy=h-26+rad*(float)Math.sin(i*Math.PI/12);
            if(i==0) path.moveTo(x,yy); else path.lineTo(x,yy);
        }
        path.close();
        p.setStyle(Paint.Style.FILL_AND_STROKE); p.setStrokeWidth(3); p.setColor(BLACK); c.drawPath(path,p);
        p.setStyle(Paint.Style.FILL); p.setColor(WHITE); c.drawPath(path,p);
        glyph(c,h-26,.91f,v,BLACK);
    }

    private void orbit(Canvas c,float h,float v,float kick) {
        box(c,0,0,54,h,27,look.track(0xff0c142b));
        for(int i=1;i<20;i++) dot(c,6+i*17%42,16+i*31%(int)Math.max(1,h-38),i%3==0?1:.55f,0x99ebfaff);
        float y=18+(h-60)*(1-v);
        box(c,24,15,30,h-38,3,TRACK);
        for(int i=3;i>0;i--) box(c,23-4*i,y-4*i,31+4*i,h-33,4+4*i,0x1c000000|(color&0xffffff));
        box(c,22,y,32,h-36,5,color);
        box(c,25,y,29,h-36,2,WHITE);
        c.save(); c.translate(27,y); c.rotate(-24+kick*12);
        dot(c,0,0,9+kick,color);
        p.setColor(WHITE); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.65f);
        c.drawOval(-16,-4,16,4,p); p.setStyle(Paint.Style.FILL);
        dot(c,-3,-4,2,WHITE); c.restore();
        glyph(c,h-20,1,v,Look.readable(color,look.track(0xff0c142b)));
    }

    private void tape(Canvas c,float h,float v,float kick) {
        box(c,0,0,54,h,7,0xffe3decb);
        for(int i=0;i<3;i++) box(c,0,10+4*i,54,14+4*i,0,i==0?color:i==1?0xffed896c:0xff302f43);
        box(c,6,27,48,h-33,5,look.track(BLACK));
        float y=43+(1-v)*(h-93);
        box(c,24,42,30,h-49,2,0xff495051);
        box(c,24,y,30,h-49,2,color);
        for(int j=0;j<2;j++) {
            c.save(); c.translate(27,j==0?43:h-50);
            c.rotate(360*v+kick*24);
            dot(c,0,0,14,0xff3a3437); dot(c,0,0,11,color); dot(c,0,0,8,BLACK);
            for(int i=0;i<6;i++) { box(c,-1,-9,1,-5,0,color); c.rotate(60); }
            c.restore();
        }
        box(c,10,y-3,44,y+3,2,INK);
        box(c,11,y-1.5f,43,y+1.5f,1,WHITE);
        glyph(c,h-17,.92f,v,BLACK);
    }

    private void ring(Canvas c,float x,float y,float radius,float weight,int tint) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(weight);
        dot(c,x,y,radius,tint);
        p.setStyle(Paint.Style.FILL);
    }

    private void line(Canvas c,float x,float y,float endX,float endY,float weight,int tint) {
        p.setStrokeWidth(weight);
        p.setColor(tint);
        c.drawLine(x,y,endX,endY,p);
    }

    private void oval(Canvas c,float x,float y,float rx,float ry,int tint) {
        p.setColor(tint);
        c.drawOval(x-rx,y-ry,x+rx,y+ry,p);
    }

    private void symbol(Canvas c,float h,float value,int track) {
        glyph(c,h-18,.88f,value,Look.readable(color,track));
    }

    private void vinyl(Canvas c,float h,float v,float kick) {
        int track=look.track(0xff29242e);
        box(c,0,0,54,h,12,track);
        float y=23+(1-v)*(h-78);
        box(c,24,13,30,h-42,3,BLACK);
        box(c,25,y,29,h-43,2,color);
        for(int i=0;i<=12;i++) {
            float tick=23+i*(h-78)/12;
            line(c,6,tick,i%3==0?15:10,tick,1.3f,Look.contrast(track));
        }
        c.save();
        c.translate(27,y);
        c.rotate(v*470+kick*24);
        dot(c,0,0,21,BLACK);
        ring(c,0,0,20.5f,1,STEEL);
        for(int i=11;i<=19;i+=2) ring(c,0,0,i,.8f,0xff414251);
        p.setColor(0x44ffffff);
        c.drawArc(-20,-20,20,20,10,32,true,p);
        c.drawArc(-20,-20,20,20,190,32,true,p);
        dot(c,0,0,9,color);
        dot(c,0,-5,1.6f,BLACK);
        dot(c,0,0,2.4f,BLACK);
        c.restore();
        line(c,48,y-18,44,y+2,2,STEEL);
        line(c,44,y+2,37,y+9,2,STEEL);
        dot(c,48,y-18,3.3f,STEEL);
        dot(c,37,y+9,2.5f,color);
        symbol(c,h,v,track);
    }

    private void daisy(Canvas c,float h,float v,float kick) {
        int track=look.track(0xff1d372d);
        box(c,0,0,54,h,27,track);
        float y=23+(1-v)*(h-78);
        box(c,25,21,29,h-36,2,0x41000000);
        box(c,25,y,29,h-36,2,0xff85d59b);
        for(int i=0;i<6;i++) {
            float bud=h-42-i*(h-70)/6;
            if(bud<y+9) break;
            c.save();
            c.translate(27,bud);
            c.scale(i%2==0?1:-1,1);
            c.rotate(-34+kick*6);
            oval(c,9,0,10,4.6f,i%2==0?0xff6dc588:0xffb0e793);
            line(c,2,0,13,0,1,0x55072c1f);
            c.restore();
        }
        c.save();
        c.translate(27,y);
        c.rotate(v*85+kick*18);
        for(int petal=0;petal<8;petal++) {
            oval(c,0,-12,4.5f,8+kick*2,color);
            c.rotate(45);
        }
        dot(c,0,0,8,0xff593827);
        dot(c,0,0,5.7f,0xffffae37);
        dot(c,-1.6f,-2,1.6f,0xffffedbb);
        c.restore();
        symbol(c,h,v,track);
    }

    private void boba(Canvas c,float h,float v,float kick) {
        int track=look.track(0xff463146);
        float y=20+(1-v)*(h-57);
        int rim=Look.contrast(track);
        line(c,31,36,40,2,7,BLACK);
        line(c,31,36,40,2,4,color);
        path.rewind();
        path.moveTo(3,16);
        path.lineTo(51,16);
        path.lineTo(47,h-11);
        path.quadTo(47,h-1,37,h-1);
        path.lineTo(17,h-1);
        path.quadTo(7,h-1,7,h-11);
        path.close();
        c.save();
        c.clipPath(path);
        c.drawColor(track);
        box(c,0,y,54,h,0,color);
        oval(c,27,y,24,3+kick*2,0x88ffffff);
        for(int i=0;i<8;i++) {
            float x=14+(i%4)*8.5f+(i<4?0:1);
            float pearlY=h-7-(i/4)*9-((i*7)%3)-kick*(i%3+1)*1.5f;
            dot(c,x,pearlY,3.8f,0xff2e1824);
            dot(c,x-1,pearlY-1.5f,1,0x88ffffff);
        }
        line(c,10,25,12,h-29,2.7f,0x60ffffff);
        c.restore();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.4f);
        p.setColor(0x928b8996);
        c.drawPath(path,p);
        p.setStyle(Paint.Style.FILL);
        box(c,0,11,54,19,4,BLACK);
        box(c,1,11,53,16,3,color);
        dot(c,27,h-38,13,track);
        glyph(c,h-38,.8f,v,rim);
    }

    private void koi(Canvas c,float h,float v,float kick) {
        int track=look.track(0xff123746);
        float y=23+(1-v)*(h-78);
        box(c,0,0,54,h,26,track);
        for(int i=0;i<8;i++) {
            float bubbleY=16+(h-58)*i/8;
            ring(c,i%2==0?10:44,bubbleY,1.4f+i%3,.9f,0x6792dfed);
        }
        box(c,24,19,30,h-36,3,0x4908141c);
        box(c,25,y,29,h-36,2,color);
        ring(c,27,y,19+kick*5,1,0x8887e9ff);
        ring(c,27,y,15+kick*3,.8f,0x6687e9ff);
        c.save();
        c.translate(27,y);
        c.rotate((light?-1:1)*(14+kick*12));
        for(int sign=-1;sign<=1;sign+=2) {
            c.save();
            c.scale(sign,1);
            c.rotate(30);
            oval(c,2,15,3.2f,6.5f,color);
            oval(c,8,-6,5,2.7f,0xffe7f6ed);
            c.restore();
        }
        oval(c,0,-1,7.5f,14.6f,0xfff9f3dd);
        oval(c,0,-10,5.7f,4.8f,color);
        oval(c,2,-1,5,4.5f,color);
        oval(c,-2,6,3.5f,3,color);
        dot(c,-5,-9,1.45f,BLACK);
        dot(c,5,-9,1.45f,BLACK);
        c.restore();
        symbol(c,h,v,track);
    }

    private void pulse(Canvas c,float h,float v,float kick,boolean down) {
        int track=look.track(0xff13162a);
        box(c,0,0,54,h,13,track);
        float y=12+(1-v)*(h-54);
        for(int i=0;i<=24;i++) {
            float row=12+(h-54)*i/24;
            float wave=(float)Math.sin(i*.74+v*5+kick);
            float half=4+(i*13%6)+9*wave*wave;
            int tint=row>y?color:Look.contrast(track);
            if(row<=y) tint=(tint&0xffffff)|0x40000000;
            box(c,27-half,row-1.5f,27+half,row+1.5f,2,tint);
        }
        float margin=down?0:3;
        box(c,margin,y-4,54-margin,y+4,4,BLACK);
        box(c,margin+1,y-2,53-margin,y+2,2,WHITE);
        symbol(c,h,v,track);
    }

    private void prism(Canvas c,float h,float v,float kick) {
        int track=look.track(0xff182735);
        box(c,0,0,54,h,9,track);
        float y=12+(1-v)*(h-54);
        float step=(h-54)/8;
        for(int i=0;i<8;i++) {
            float top=12+i*step;
            c.save();
            c.translate(27,top+step/2);
            c.scale(1,(step-2)/20);
            path.rewind();
            path.moveTo(-20,0);
            path.lineTo(0,-10);
            path.lineTo(20,0);
            path.lineTo(0,10);
            path.close();
            p.setColor(color);
            if(top+step/2<=y) p.setAlpha(55);
            c.drawPath(path,p);
            c.clipPath(path);
            box(c,-20,-10,0,0,0,0x6affffff);
            box(c,0,0,20,10,0,0x68041231);
            c.restore();
        }
        line(c,4,y,50,y,4,BLACK);
        line(c,4,y,50,y,1.8f,WHITE);
        c.save();
        c.rotate(45+kick*90,27,y);
        box(c,20,y-7,34,y+7,1,BLACK);
        box(c,22,y-5,32,y+5,1,WHITE);
        box(c,24,y-3,30,y+3,0,color);
        c.restore();
        symbol(c,h,v,track);
    }

    private void contour(Canvas c,float h,float v,boolean down) {
        float y=5+(h-10)*(1-v);
        if(y>10) box(c,8,0,46,y-7,10,look.track(TRACK));
        if(y<h-10) box(c,8,y+7,46,h,10,color);
        float inset=down?5:0;
        box(c,inset,y-3,54-inset,y+3,3,Look.contrast(look.caseColor()));
        if(y<h-37) glyph(c,h-19,.84f,v,Look.contrast(color));
        else glyph(c,20,.84f,v,Look.contrast(look.track(TRACK)));
    }
}
