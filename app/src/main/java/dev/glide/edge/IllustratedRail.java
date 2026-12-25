package dev.glide.edge;

import android.graphics.Canvas;
import android.graphics.Path;

import static dev.glide.edge.Art.*;
import static dev.glide.edge.Look.*;

final class IllustratedRail extends Illustration {
    private final boolean light;
    private final int color, track, ink, detail;
    private final Path clip=new Path();
    private final PostcardRail postcard;

    IllustratedRail(Look look,boolean light) {
        super(look);
        this.light=light;
        color=look.color(light);
        track=look.track(0xff192838);
        ink=Look.contrast(track);
        detail=ink==INK?0x69405472:GLASS;
        postcard=look.style>=PENGUIN?new PostcardRail(look,light,track):null;
    }

    void draw(Canvas c,float h,float value,float kick,boolean pressed) {
        float y=22+(1-value)*(h-76);
        float base=h-54;
        float r=switch(look.style) {
            case FILM, PIANO, ZIPPER, PENCIL, CIRCUIT, ROADSTER, METRO, OWL, BASKETBALL -> 6;
            case JELLYFISH, BALLOON, CLOUD, LAVA_LAMP, FLASK, SUB, GEAR, SUNDAE, FROG -> 26;
            default -> 15;
        };
        clip.rewind();
        clip.addRoundRect(0,0,54,h,r,r,Path.Direction.CW);
        c.clipPath(clip);
        c.drawColor(track);
        switch(look.style) {
            case LAUNCH -> launch(c,y,base,kick);
            case JELLYFISH -> jelly(c,y,base,kick);
            case SABER -> saber(c,y,base,pressed);
            case MUSHROOM -> mushroom(c,y,base,kick);
            case PENCIL -> pencil(c,y,base);
            case HONEYCOMB -> honeycomb(c,y,base,kick);
            case LANTERN -> lantern(c,y,base,kick);
            case BALLOON -> balloon(c,y,base,kick);
            case RAMEN -> ramen(c,y,base,kick);
            case ZIPPER -> zipper(c,y,base);
            case COMPASS -> compass(c,y,base,value,kick);
            case CLOUD -> cloud(c,y,base,kick);
            case PIANO -> piano(c,y,base);
            case PINBALL -> pinball(c,y,base,kick);
            case CIRCUIT -> circuit(c,y,base);
            case RIBBON -> ribbon(c,y,base,kick);
            case FLASK -> flask(c,y,base,kick);
            case SAKURA -> sakura(c,y,base,kick);
            case FILM -> film(c,y,base);
            case LAVA_LAMP -> lava(c,y,base,kick);
            case TROMBONE -> trombone(c,h,value,kick);
            case GUITAR -> guitar(c,y,base,kick);
            case DRUMS -> drums(c,y,base,kick);
            case VIOLIN -> violin(c,y,base,kick);
            default -> {
                if(postcard!=null) postcard.draw(c,y,base,value,kick,pressed);
            }
        }
        c.save();
        c.translate(27,h-17);
        c.scale(.85f,.85f);
        icon(c,pen,light,value==0,Look.readable(color,track));
        c.restore();
    }

    private void launch(Canvas c,float y,float b,float k) {
        for(int i=0;i<14;i++) {
            float x=6+i*19%43, row=12+(i*31)%(int)b;
            if(i%4==0) star(c,x,row,3,GLASS);
            else dot(c,x,row,1,GLASS);
        }
        box(c,24,y,30,b+17,3,color);
        box(c,26,y,28,b+17,1,WHITE);
        c.translate(27,y);
        shape(c,GOLD,-6,8,0,18+5*k,6,8);
        shape(c,color,-14,12,-12,3,0,-8,12,3,14,12,0,6);
        oval(c,0,-3,8,14,PAPER);
        shape(c,RED,-6,-12,0,-20,6,-12);
        dot(c,0,-4,5,NIGHT);
        dot(c,0,-4,3,color);
        box(c,-6,7,6,11,1,RED);
        c.translate(-27,-y);
    }

    private void jelly(Canvas c,float y,float b,float k) {
        for(int i=0;i<7;i++) arc(c,i%2==0?10:44,14+i*b/7,2,2,0,360,1,detail);
        for(int strand=-1;strand<=1;strand++) {
            float last=27+strand*9;
            for(float row=y;row<b+18;row+=3) {
                float x=27+strand*9+3*(float)Math.sin((row-y)/6+strand+k);
                line(c,last,row,x,row+3,2.2f,color);
                last=x;
            }
        }
        oval(c,27,y-3,18+k,14,color);
        for(int i=0;i<4;i++) dot(c,13.5f+i*9,y+5,4.7f,color);
        arc(c,27,y-3,13,10,207,54,2.5f,GLASS);
        face(c,27,y-3,6,Look.contrast(color));
    }

    private void saber(Canvas c,float y,float b,boolean pressed) {
        box(c,24,12,30,b+14,3,SHADE);
        for(int i=3;i>0;i--) {
            float r=4+i*(pressed?5:4);
            box(c,27-r,y-r,27+r,b+10,r,(color&0xffffff)|0x20000000);
        }
        box(c,21,y-5,33,b+10,6,color);
        box(c,25,y-2,29,b+10,2,WHITE);
        box(c,17,b+3,37,b+21,3,0xff848c9c);
        for(int i=0;i<3;i++) line(c,17,b+10+i*4,37,b+10+i*4,2,NIGHT);
        dot(c,27,b+6,2,RED);
        for(int side:new int[]{-1,1}) {
            float x=27+side*14;
            shape(c,color,x,y,x+side*6,y-4,x+side*6,y+4);
        }
    }

    private void mushroom(Canvas c,float y,float b,float k) {
        box(c,24,y,30,b+14,3,LEAF);
        for(int i=0;i<5;i++) {
            float row=b+9-i*(b-15)/5;
            if(row>y+12) oval(c,i%2==0?35:19,row,9,4,LEAF);
            else star(c,i%2==0?40:14,row,2.6f,GLASS);
        }
        box(c,16,y,38,y+16,6,NIGHT);
        box(c,17,y,37,y+14,6,PAPER);
        face(c,27,y+7,5,NIGHT);
        box(c,8,y-16-k*2,46,y+3,11,color);
        box(c,8,y-5,46,y+3,3,color);
        dot(c,27,y-9,5,WHITE);
        dot(c,14,y-4,3,WHITE);
        dot(c,40,y-4,3,WHITE);
    }

    private void pencil(Canvas c,float y,float b) {
        for(int i=0;i<=12;i++) {
            float row=22+(b-22)*i/12;
            line(c,4,row,i%3==0?13:8,row,1.3f,ink);
        }
        box(c,18,y+13,40,b+18,2,color);
        box(c,18,y+13,25,b+18,0,GLASS);
        box(c,34,y+13,40,b+18,0,SHADE);
        shape(c,0xffebba87,18,y+13,29,y-4,40,y+13);
        shape(c,NIGHT,25,y+2,29,y-4,33,y+2);
        box(c,17,b+9,41,b+21,4,RED);
        box(c,17,b+7,41,b+13,1,0xffbbc1c9);
        dot(c,29,y-9,1.6f,color);
    }

    private void honeycomb(Canvas c,float y,float b,float k) {
        for(int col=-1;col<=1;col++) {
            float x=27+col*13;
            for(float row=13+Math.abs(col)*7.5f;row<b+14;row+=15) {
                shape(c,row>=y?color:SHADE,x-8,row,x-4,row-6.8f,x+4,row-6.8f,
                        x+8,row,x+4,row+6.8f,x-4,row+6.8f);
            }
        }
        oval(c,21,y-7-k*3,6,8,WHITE);
        oval(c,33,y-7-k*3,6,8,WHITE);
        oval(c,27,y,14,9,NIGHT);
        oval(c,27,y,11,7,GOLD);
        line(c,23,y-6,23,y+6,4,NIGHT);
        line(c,30,y-6,30,y+6,4,NIGHT);
        dot(c,36,y-1,1.6f,NIGHT);
    }

    private void lantern(Canvas c,float y,float b,float k) {
        line(c,27,6,27,b+18,1.5f,detail);
        for(float row=b+14;row>y+14;row-=9) dot(c,27,row,2,color);
        c.save();
        c.rotate(8*k,27,y-18);
        box(c,19,y-19,35,y-12,2,GOLD);
        box(c,19,y+12,35,y+17,2,GOLD);
        box(c,10,y-14,44,y+14,11,color);
        oval(c,27,y,9,14,GLASS);
        for(int i=-2;i<=2;i++) line(c,11,y+i*5,43,y+i*5,1,SHADE);
        dot(c,27,y,6,NIGHT);
        star(c,27,y,5,GOLD);
        c.restore();
    }

    private void balloon(Canvas c,float y,float b,float k) {
        for(int i=0;i<5;i++) {
            float x=i%2==0?7:47,row=26+i*(b-13)/5;
            oval(c,x,row,9,3,GLASS);
            dot(c,x,row-2,4,GLASS);
        }
        line(c,27,y,27,b+17,1.8f,color);
        line(c,18,y+1,24,y+13,1.4f,PAPER);
        line(c,36,y+1,30,y+13,1.4f,PAPER);
        box(c,21,y+11,33,y+18,2,0xffd7955b);
        oval(c,27,y-6,16+k,14,color);
        oval(c,27,y-6,9,14,PAPER);
        oval(c,27,y-6,4,14,color);
    }

    private void ramen(Canvas c,float y,float b,float k) {
        for(int i=0;i<4;i++) {
            float x=17+i*6;
            for(float row=y;row<b+4;row+=8) {
                float dx=2*(float)Math.sin(i+row+k);
                line(c,x,row,x+dx,row+4,2.5f,color);
                line(c,x+dx,row+4,x,row+8,2.5f,color);
            }
        }
        line(c,9,y+4,46,y-7,3,ink==INK?0xff935039:PAPER);
        line(c,9,y+1,44,y-13,3,ink==INK?0xff935039:PAPER);
        oval(c,27,b+3,20,6,GOLD);
        dot(c,35,b,7,PAPER);
        dot(c,35,b,4,0xffff9f24);
        shape(c,RED,6,b+4,48,b+4,37,b+19,17,b+19);
        line(c,12,b+9,42,b+9,2,PAPER);
    }

    private void zipper(Canvas c,float y,float b) {
        for(float row=10;row<=b+16;row+=6) {
            float gap=Math.min(12,Math.max(0,(y-row)*.33f));
            int metal=row>=y?color:ink;
            box(c,17-gap,row,28-gap,row+3,1,metal);
            box(c,26+gap,row+3,37+gap,row+6,1,metal);
        }
        box(c,16,y-6,38,y+7,4,NIGHT);
        box(c,18,y-5,36,y+5,3,color);
        box(c,20,y,34,y+19,4,PAPER);
        box(c,23,y+6,31,y+15,2,NIGHT);
    }

    // The moving hand brace is also the tap-to-step boundary in Rail.
    static float slideGrip(float height,float value) {
        return 35+(1-value)*(height-76)*.46f;
    }

    private void trombone(Canvas c,float height,float value,float kick) {
        float travel=(height-76)*.46f;
        float bell=31+(height-76)*.33f;
        int shadow=0xffb16a26, silver=ink==INK?0xff5d7183:0xffc6d5df;
        // Mouthpiece, fixed inner slide, rear tuning crook and bell section.
        for(int x=9;x<=25;x+=16) {
            line(c,x,18,x,36+travel,2.8f,silver);
            line(c,x-.6f,18,x-.6f,36+travel,.9f,WHITE);
        }
        shape(c,silver,4,13,14,13,10,21,8,21);
        line(c,4,13,14,13,2.4f,PAPER);
        line(c,9,25,25,25,2.6f,GOLD);
        line(c,25,15,25,27,4,GOLD);
        arc(c,33,15,8,9,180,180,4,GOLD);
        arc(c,33,15,8,9,202,112,1,PAPER);
        line(c,25,20,41,20,2,GOLD);
        line(c,41,15,41,bell-4,4.2f,GOLD);
        line(c,40,15,40,bell-4,1,PAPER);
        path.rewind();
        path.moveTo(39,bell-25);
        path.cubicTo(38,bell-10,37,bell-6,30,bell);
        path.lineTo(52,bell);
        path.cubicTo(45,bell-6,44,bell-10,43,bell-25);
        path.close();
        pen.setColor(GOLD);
        c.drawPath(path,pen);
        line(c,40,bell-14,37,bell-4,1.5f,PAPER);
        oval(c,41,bell,11.5f,4.5f,GOLD);
        oval(c,41,bell,9.5f,3,shadow);
        oval(c,41,bell-.6f,6,1.9f,0xff71341b);
        // The complete outer slide translates without changing its length.
        c.save();
        c.translate(0,slideGrip(height,value));
        float bend=(height-76)*.54f-3;
        arc(c,17,bend,8,8,0,180,5,shadow);
        arc(c,17,bend,8,8,0,180,3.5f,color);
        for(int x=9;x<=25;x+=16) {
            line(c,x,-3,x,bend,5,shadow);
            line(c,x,-3,x,bend,3.5f,color);
            line(c,x-.8f,0,x-.8f,bend,.9f,WHITE);
            box(c,x-3.4f,-5,x+3.4f,2,1,GOLD);
            line(c,x-2,-4,x+2,-4,1,PAPER);
        }
        line(c,9,0,25,0,4,color);
        box(c,12,-3,22,3,2,0xff6f3224);
        for(int x=14;x<=20;x+=3) line(c,x,-2,x,2,1,GOLD);
        c.restore();
        if(kick>.02f) for(int i=-1;i<=1;i++)
            line(c,41+i*5,bell+8,41+i*7,bell+8+5*kick,1.5f,color);
    }

    private void guitar(Canvas c,float y,float b,float k) {
        oval(c,27,b-14,17,14,color);
        oval(c,27,b+3,22,17,color);
        oval(c,27,b+4,19,14,SHADE);
        dot(c,27,b-5,10,PAPER);
        dot(c,27,b-5,8,NIGHT);
        box(c,19,14,35,b-15,2,0xff83452e);
        box(c,18,3,36,22,5,color);
        for(int i=0;i<3;i++) line(c,15,7+i*5,39,7+i*5,2,GOLD);
        for(float t=24;t<b-16;t+=9) line(c,19,t,35,t,1,GLASS);
        box(c,14,b+8,40,b+13,2,NIGHT);
        for(int x=22;x<=32;x+=2) {
            float dx=k*(x%4==0?3:-3);
            line(c,x,14,x+dx,y,.85f,PAPER);
            line(c,x+dx,y,x,b+10,.85f,PAPER);
        }
        c.save();
        c.rotate(-15+25*k,34,y);
        oval(c,34,y-3,11,8,color);
        shape(c,color,23,y-3,45,y-3,34,y+12);
        star(c,34,y-2,6,NIGHT);
        c.restore();
    }

    private void drums(Canvas c,float y,float b,float k) {
        for(int i=0;i<2;i++) {
            c.save();
            if(i==1) c.scale(-1,1,27,y);
            line(c,12,16,19,y-5-6*k,3,GOLD);
            dot(c,19,y-5-6*k,3,PAPER);
            line(c,21,y+15,11,b+18,3,detail);
            c.restore();
        }
        box(c,7,y,47,y+14,3,color);
        oval(c,27,y+14,20,5,color);
        arc(c,27,y+14,20,5,0,180,2,PAPER);
        for(int i=0;i<5;i++){
            line(c,8+7*i,y+4,12+7*i,y+15,1.6f,NIGHT);
            line(c,12+7*i,y+15,15+7*i,y+4,1.6f,NIGHT);
        }
        oval(c,27,y,21,7,PAPER);
        oval(c,27,y,17,4,0xffb0b7c8);
        if(k>0) arc(c,27,y,16*k,5*k,0,360,1.6f,PAPER);
    }

    private void violin(Canvas c,float y,float b,float k) {
        line(c,24,9,24,b,6,0xffb76a40);
        dot(c,24,9,6,color); dot(c,24,9,3,SHADE);
        line(c,16,15,32,15,3,GOLD);
        line(c,16,21,32,21,3,GOLD);
        oval(c,24,b-20,14,13,color);
        oval(c,24,b+3,17,16,color);
        box(c,15,b-23,33,b+4,3,color);
        box(c,20,25,28,b-13,2,NIGHT);
        shape(c,NIGHT,18,b+2,30,b+2,26,b+19,22,b+19);
        for(int x=21;x<=27;x+=2) line(c,x,23,x,b+5,.8f,PAPER);
        for(int x=13;x<=35;x+=22) {
            line(c,x+2,b-10,x-2,b,2,NIGHT);
            dot(c,x+2,b-10,2,NIGHT);
        }
        c.save();
        c.rotate(-23+12*k,24,y);
        line(c,4,y,46,y,2,PAPER);
        line(c,4,y-4,46,y-4,3,GOLD);
        box(c,39,y-7,49,y+3,2,0xff80472d);
        line(c,5,y-4,5,y,2,GOLD);
        c.restore();
    }

    private void compass(Canvas c,float y,float b,float v,float k) {
        for(float i=12;i<b+19;i+=7) dot(c,27+9*(float)Math.sin(i*.09),i,1.7f,i>=y?color:detail);
        dot(c,27,y,20,GOLD);
        dot(c,27,y,18,NIGHT);
        for(int i=0;i<12;i++) {
            line(c,27,y-16,27,y-14,1.5f,PAPER);
            c.rotate(30,27,y);
        }
        c.save();
        c.rotate(100*v-50+k*6,27,y);
        shape(c,RED,27,y-15,32,y+2,22,y+2);
        shape(c,color,27,y+15,32,y-2,22,y-2);
        dot(c,27,y,3,GOLD);
        c.restore();
    }

    private void cloud(Canvas c,float y,float b,float k) {
        for(int i=0;i<4;i++) {
            for(float row=y+10+i%2*6+k*4;row<b+12;row+=14)
                line(c,15+i*9,row,13+i*9,row+6,2.4f,color);
        }
        oval(c,27,b+15,17,3,color);
        dot(c,37,y-9,9,GOLD);
        dot(c,24,y-5,12,PAPER);
        box(c,6,y-5,48,y+10,8,PAPER);
        face(c,27,y,7,NIGHT);
    }

    private void piano(Canvas c,float y,float b) {
        float step=(b+12)/11;
        for(int i=0;i<11;i++) {
            float t=5+i*step;
            box(c,4,t,50,t+step-1,2,t+step>=y?color:PAPER);
            if(i>0 && i!=3 && i!=7) box(c,4,t-step*.28f,29,t+step*.28f,1,NIGHT);
        }
        dot(c,39,y,6,NIGHT);
        dot(c,39,y,3,RED);
    }

    private void pinball(Canvas c,float y,float b,float k) {
        for(int i=0;i<6;i++) {
            float x=i%2==0?6:48,t=16+i*(b-8)/6;
            dot(c,x,t,7,i%2==0?RED:GOLD);
            dot(c,x,t,4,NIGHT);
            dot(c,x,t,2,PAPER);
        }
        for(float t=y+10;t<b+8;t+=6) line(c,21,t+3,33,t,2,color);
        line(c,9,b+7,22,b+15-9*k,6,color);
        line(c,45,b+7,32,b+15-9*k,6,color);
        dot(c,27,y,12,0xff8c99bd);
        dot(c,26,y-2,10,0xffdbeaff);
        dot(c,23,y-5,4,WHITE);
    }

    private void circuit(Canvas c,float y,float b) {
        for(int i=0;i<4;i++) {
            float x=9+i*12, dx=i<2?5:-5;
            float t=10+i%2*12;
            line(c,x,t,x,t+12,2,detail);
            line(c,x,t+12,x+dx,t+20,2,detail);
            line(c,x+dx,t+20,x+dx,b+14,2,detail);
            line(c,x+dx,y,x+dx,b+14,2,color);
            dot(c,x,t,3,ink);
            dot(c,x+dx,b+14,3,color);
            line(c,8,y-9+i*6,46,y-9+i*6,3,GOLD);
        }
        box(c,12,y-14,42,y+14,4,color);
        box(c,14,y-12,40,y+12,2,NIGHT);
        box(c,20,y-7,34,y+7,1,color);
        dot(c,17,y-9,1.4f,PAPER);
    }

    private void ribbon(Canvas c,float y,float b,float k) {
        box(c,20,0,34,b+19,0,SHADE);
        box(c,20,y,34,b+19,0,color);
        line(c,24,y,24,b+17,2,GLASS);
        c.save();
        c.rotate(6*k,27,y);
        for(int i=0;i<2;i++){
            shape(c,color,27,y,17,y+19,14,y+13,7,y+14,19,y-3);
            oval(c,15,y-4,11,9,color);
            oval(c,15,y-3,7,4,SHADE);
            c.scale(-1,1,27,y);
        }
        dot(c,27,y,7,GOLD);
        star(c,27,y,5,PAPER);
        c.restore();
    }

    private void flask(Canvas c,float y,float b,float k) {
        box(c,10,12,44,b+20,17,GLASS);
        box(c,13,14,41,b+17,14,NIGHT);
        box(c,13,y,41,b+4,0,color);
        dot(c,27,b+3,14,color);
        oval(c,27,y,14,4,PAPER);
        for(int i=0;i<5;i++) {
            float row=y+5+(b+4-y)*(i*.19f);
            dot(c,19+i*13%16,row,2+i%3+k,SHADE);
        }
        for(float t=23;t<b;t+=10) line(c,12,t,18,t,1.4f,PAPER);
        box(c,8,8,46,16,4,ink);
    }

    private void sakura(Canvas c,float y,float b,float k) {
        line(c,21,13,32,b+17,4,0xffac7165);
        for(int i=0;i<7;i++) {
            float t=13+i*b/7,x=i%2==0?11:42;
            line(c,21+10*t/b,t+10,x,t,2,0xffac7165);
            blossom(c,x,t,6+i%3,t>=y?color:GLASS);
        }
        c.save();
        c.rotate(k*20,27,y);
        blossom(c,27,y,18,PAPER);
        blossom(c,27,y,13,color);
        dot(c,27,y,3,RED);
        c.restore();
    }

    private void film(Canvas c,float y,float b) {
        for(float t=6;t<=b+16;t+=8) {
            box(c,3,t,8,t+4,1,PAPER);
            box(c,46,t,51,t+4,1,PAPER);
        }
        for(float t=5;t<=b;t+=24) {
            box(c,11,t,43,t+21,1,t>=y?color:GLASS);
            dot(c,35,t+6,3,PAPER);
            shape(c,SHADE,11,t+21,22,t+7,30,t+16,36,t+12,43,t+21);
        }
        box(c,8,y-12,46,y+12,3,RED);
        box(c,11,y-9,43,y+9,1,NIGHT);
        shape(c,PAPER,23,y-6,23,y+6,33,y);
    }

    private void lava(Canvas c,float y,float b,float k) {
        shape(c,detail,15,14,39,14,49,b+5,5,b+5);
        shape(c,ink,18,5,36,5,39,15,15,15);
        shape(c,ink,6,b+5,48,b+5,40,b+11,45,b+19,9,b+19,14,b+11);
        for(int i=1;i<=4;i++) {
            float t=y+(b-y)*i/4;
            oval(c,27+(i%2==0?6:-6),t,5+i,5+i*1.2f+k,color);
        }
        oval(c,27,y,11+k,12-k,color);
        oval(c,23,y-5,3,4,GLASS);
    }
}
