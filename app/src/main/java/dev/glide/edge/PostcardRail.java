package dev.glide.edge;

import android.graphics.Canvas;
import static dev.glide.edge.Look.*;

// A moving illustration centered on the same value used by Rail's tap and drag logic.
final class PostcardRail extends Illustration {
    private final int a, ink, faint, ground, other;
    private static final int ORANGE=0xfff4823c, MINT=0xff8ceac1, ICE=0xff94e7ff, PINK=0xffff90ae;
    PostcardRail(Look look,boolean light,int track) {
        super(look);
        a=look.color(light);
        other=look.color(!light);
        ground=track;
        ink=Look.contrast(track);
        faint=(ink&0xffffff)|0x52000000;
    }

    void draw(Canvas c,float y,float base,float value,float kick,boolean down) {
        c.save();
        c.translate(27,0);
        float t=base+12;
        switch(look.style) {
            case PENGUIN -> {
                for(int i=0;i<t;i+=24) {
                    star(c,-17,i+5,3,faint); star(c,15,i+13,2,faint);
                }
                for(int x=-6;x<=6;x+=12) line(c,x,y,x,t,3,a);
            }
            case ROADSTER -> {
                for(int i=-1;i<=1;i++) {
                    line(c,18*i,0,18*i,t,2,faint);
                    for(int j=5;j<t;j+=14) line(c,18*i,j,18*i,j+5,2.5f,j<y?ink:a);
                }
                for(int i=-1;i<=1;i+=2) line(c,i*9,y,i*9,t,3,a);
            }
            case METRO -> {
                for(int i=6;i<t;i+=10) line(c,-15,i,15,i,3,i<y?faint:a);
                for(int i=-1;i<=1;i+=2) line(c,10*i,0,10*i,t,2,ink);
            }
            case BUTTERFLY, FOX -> {
                line(c,0,y,0,t,3,a);
                for(int i=0;i<t-8;i+=19) {
                    int side=i%2==0?1:-1, leaf=i<y?faint:a;
                    c.save(); c.translate(9*side,i+4); c.rotate(-32*side);
                    oval(c,0,0,10,4,leaf); line(c,-7,0,6,0,1,ground); c.restore();
                    if(look.style==BUTTERFLY) blossom(c,-15*side,i+8,4,i<y?faint:other);
                }
            }
            case OWL -> {
                for(int i=4;i<t-7;i+=12) {
                    float r=13+i%8;
                    box(c,-r,i,r,i+10,2,i<y?faint:i%24==4?a:other);
                    line(c,-r+4,i+2,-r+4,i+8,1.5f,ground);
                    line(c,-r+10,i+5,5,i+5,1,ground);
                }
            }
            case LATTE -> {
                box(c,-17,y,17,t,9,0xff994f32);
                box(c,-12,y,12,t-3,8,a);
                for(int i=8;i<t-8;i+=18) {
                    oval(c,0,i,5,7,i<y?faint:0xff76402a);
                    arc(c,3,i,4,6,120,125,1.4f,ground);
                }
            }
            case SUB, FROG -> {
                box(c,-26,y,26,t,9,a);
                for(int i=0;i<t-9;i+=20) {
                    float x=i%40==0?14:-15;
                    if(look.style==FROG) {
                        oval(c,x,i+5,8,4,i<y?faint:0xff3a9856);
                        line(c,x,i+5,x+7,i+5,1.2f,i<y?ground:a);
                    } else arc(c,x,i+5,4,4,0,360,1.4f,i<y?faint:ground);
                }
            }
            case GLIDER, KITE -> {
                float last=0;
                for(int i=0;i<t-4;i+=4) {
                    float x=8*(float)Math.sin((i+4)*.115f);
                    if(i>=y || i%12!=0) line(c,last,i,x,i+4,2,i<y?faint:a);
                    if(look.style==KITE && i>y && i%24==0)
                        shape(c,other,x-6,i-4,x+6,i+4,x+6,i-4,x-6,i+4);
                    last=x;
                }
            }
            case GHOST -> {
                for(int i=4;i<t-6;i+=18) {
                    int x=i%36==4?14:-14;
                    star(c,x,i,4,i<y?faint:a); dot(c,-x,i+6,1.5f,ink);
                }
                line(c,0,y,0,t,6,a);
            }
            case CAMPFIRE -> {
                for(int i=5;i<t-4;i+=13) {
                    int x=i%2==0?8:-8;
                    shape(c,i<y?faint:a,x,i-6,x+9,i+4,x-9,i+4);
                    dot(c,-x,i,1.5f,i<y?faint:GOLD);
                }
            }
            case LOLLIPOP -> {
                line(c,0,y,0,t,8,a);
                for(int i=0;i<t;i+=12) {
                    if(i>y) line(c,-3,i+2,3,i-2,2,ground);
                    dot(c,i%24==0?-16:16,i,3,i<y?faint:other);
                }
            }
            case UFO -> {
                shape(c,a,-7,y,7,y,21,t,-21,t);
                for(int i=6;i<y-10;i+=23) star(c,i%2==0?-11:14,i,3,ink);
                for(int i=0;i<3;i++) line(c,(i-1)*3,y,(i-1)*11,t,1.5f,GLASS);
            }
            case SUNDAE -> {
                for(int i=8;i<t;i+=14) {
                    if(i>y) {
                        oval(c,0,i,16,7,i%28==8?a:other);
                        oval(c,-7,i-2,5,2,GLASS);
                    } else line(c,-13+i%27,i,-9+i%27,i+3,3,faint);
                }
            }
            case ANCHOR -> {
                for(int i=4;i<t-4;i+=9) {
                    float r=i%2==0?5:2;
                    arc(c,0,i,r,6,0,360,2.5f,i<y?faint:a);
                }
            }
            case GEAR -> {
                for(int i=-1;i<=1;i+=2) {
                    line(c,i*20,4,i*20,t,3,ink);
                    for(int j=5;j<t;j+=9) line(c,i*20,j,i*15,j,3,j<y?faint:a);
                }
                line(c,0,y,0,t,3,a);
            }
            case BASKETBALL -> {
                box(c,-15,0,15,27,1,faint);
                arc(c,0,27,14,14,0,180,2,ink);
                line(c,-23,t/2,23,t/2,2,faint);
                arc(c,0,t/2,12,12,0,360,1.5f,faint);
                for(int j=0;j<t;j+=12) dot(c,0,j,2.5f,j<y?faint:a);
            }
            case CRYSTAL -> {
                for(int i=7;i<t-7;i+=15) {
                    float x=i%2==0?-6:6;
                    shape(c,i<y?faint:a,x,i-10,x+10,i,x,i+10,x-10,i);
                    shape(c,GLASS,x,i-10,x+10,i,x,i+10);
                }
            }
        }
        c.translate(0,y);
        if(down) c.scale(1.06f,1.06f);
        marker(c,value,kick);
        c.restore();
    }

    private void marker(Canvas c,float value,float k) {
        switch(look.style) {
            case PENGUIN -> {
                c.rotate(12*k);
                oval(c,0,0,15,18,NIGHT);
                oval(c,0,5,11,11,PAPER);
                for(int s=-1;s<=1;s+=2) {
                    oval(c,7*s,16,6,2.8f,GOLD);
                    dot(c,5*s,-6,4,PAPER); dot(c,5*s,-6,1.8f,NIGHT);
                }
                shape(c,ORANGE,-4,-3,4,-3,0,1);
                line(c,-12,2,12,2,4,a); line(c,9,2,13,9,4,a);
            }
            case ROADSTER -> {
                box(c,-15,-13,15,14,5,NIGHT);
                box(c,-12,-19,12,18,6,a);
                shape(c,NIGHT,-8,-11,8,-11,10,-3,-10,-3);
                box(c,-9,7,9,12,2,NIGHT);
                for(int x=-8;x<=8;x+=16) {
                    box(c,x-3,-18,x+3,-14,2,PAPER);
                    line(c,x,15,x,18+2*k,3,RED);
                }
            }
            case METRO -> {
                box(c,-18,-17,18,17,7,ink);
                box(c,-16,-14,16,14,5,a);
                box(c,-13,-11,13,2,3,NIGHT); line(c,0,-11,0,2,2,a);
                for(int x=-10;x<=10;x+=20) dot(c,x,8,3+k,PAPER);
                line(c,-11,16,11,16,3,NIGHT);
            }
            case BUTTERFLY -> {
                for(int s=-1;s<=1;s+=2) {
                    c.save(); c.scale(s*(1-.35f*k),1); c.rotate(28);
                    oval(c,6,-12,9,13,a); oval(c,7,-13,5,7,other);
                    oval(c,12,3,8,7,other); dot(c,13,3,3,a);
                    c.restore();
                    line(c,0,-5,s*5,-15,1.4f,ink);
                }
                oval(c,0,0,2.7f,11,ink);
            }
            case OWL -> {
                shape(c,a,-16,-16,0,-9,16,-16,13,8,-13,8);
                oval(c,0,2,16,15,a);
                for(int x=-7;x<=7;x+=14) {
                    dot(c,x,-2,7,PAPER); oval(c,x,-2,4,4-3*k,NIGHT);
                    dot(c,x-1,-3,1,PAPER);
                }
                shape(c,ORANGE,-3,4,3,4,0,9);
                line(c,-17,16,17,16,3,0xff995434);
            }
            case LATTE -> {
                int china=look.day?0xffecd4b0:PAPER;
                arc(c,12,3,8,8,-110,220,4,china);
                box(c,-15,-7,14,13,8,china); oval(c,0,-7,15,6,china);
                oval(c,0,-7,12,4,0xff794230); oval(c,0,-7,6,2,a);
                for(int x=-6;x<=6;x+=6) line(c,x,-15,x+2*k,-19,1.8f,ink);
                line(c,-16,15,16,15,3,a);
            }
            case SUB -> {
                shape(c,ORANGE,-10,0,-22,-9,-22,10);
                line(c,3,-6,3,-15,4,GOLD); line(c,3,-15,9,-15,4,GOLD);
                oval(c,1,1,18,12,GOLD);
                for(int x=-5;x<13;x+=13) {
                    dot(c,x,0,5,NIGHT); dot(c,x-1,-1,2.7f,ICE);
                }
                dot(c,19,-11-k*5,2.3f,ink);
            }
            case GLIDER -> {
                c.rotate(14*k-8);
                shape(c,ink,0,-19,20,14,0,7,-20,14);
                shape(c,a,0,-19,0,7,-20,14);
                shape(c,other,0,-19,7,10,0,17);
                line(c,0,-14,0,14,1,ground);
            }
            case GHOST -> {
                c.rotate(8*k);
                dot(c,0,-2,16,a);
                shape(c,a,-16,-2,16,-2,16,16,8,10,0,16,-8,10,-16,16);
                face(c,0,-4,6,Look.contrast(a));
                for(int x=-9;x<=9;x+=18) oval(c,x,0,3,1.6f,PINK);
            }
            case CAMPFIRE -> {
                line(c,-14,10,14,16,6,0xffab5c37); line(c,14,10,-14,16,6,0xffce8551);
                shape(c,RED,-13,5,-11,-9,-5,-3,0,-17-3*k,13,-1,11,10,-8,12);
                oval(c,0,4,9,9,GOLD); shape(c,PAPER,-5,10,1,-5,6,10);
            }
            case FOX -> {
                shape(c,ORANGE,-18,-17,-7,-10,7,-10,18,-17,16,5,0,17,-16,5);
                shape(c,PAPER,-16,2,0,9,16,2,0,17);
                for(int x=-7;x<=7;x+=14) oval(c,x,-2,1.6f,2.5f-1.5f*k,NIGHT);
                dot(c,0,9,3,NIGHT);
            }
            case LOLLIPOP -> {
                c.rotate(280*value+30*k);
                dot(c,0,0,18,PAPER); dot(c,0,0,16,a);
                for(int i=0;i<6;i++) { arc(c,0,-8,5,8,-90,180,4,PAPER); c.rotate(60); }
                dot(c,0,0,4,other);
            }
            case UFO -> {
                dot(c,0,-4,12,ICE); dot(c,0,-5,8,MINT);
                oval(c,-3,-6,1.4f,2.7f,NIGHT); oval(c,3,-6,1.4f,2.7f,NIGHT);
                oval(c,0,3,22,8,0xff7e89ae); oval(c,0,0,21,5,0xffcfdeff);
                for(int i=-1;i<=1;i++) dot(c,12*i,4,2+k,i==0?GOLD:a);
            }
            case KITE -> {
                c.rotate(-13+22*k);
                shape(c,a,0,-18,16,-4,0,18,-16,-4);
                shape(c,other,0,-18,16,-4,0,-4);
                shape(c,other,-16,-4,0,-4,0,18);
                line(c,0,-18,0,18,1.4f,ink); line(c,-16,-4,16,-4,1.4f,ink);
            }
            case SUNDAE -> {
                shape(c,0xffd68742,-12,1,12,1,0,19);
                line(c,-6,7,8,7,1.3f,GOLD);
                oval(c,0,0,16,7,PINK); oval(c,-1,-6,13,6,PAPER);
                oval(c,1,-11,9,5,a); dot(c,-1,-16-k,3,RED);
            }
            case ANCHOR -> {
                c.rotate(12*k);
                arc(c,0,-12,5,5,0,360,3,a); line(c,0,-7,0,16,4,a);
                line(c,-10,-3,10,-3,3,a); arc(c,0,0,16,16,16,148,4,a);
                for(int s=-1;s<=1;s+=2) shape(c,a,s*18,0,s*20,10,s*10,7);
            }
            case GEAR -> {
                c.rotate(value*240+30*k);
                for(int i=0;i<10;i++) { box(c,-3,-19,3,-11,1,a); c.rotate(36); }
                dot(c,0,0,15,a); dot(c,0,0,10,ground);
                for(int i=0;i<5;i++) { line(c,0,0,0,-10,3,a); c.rotate(72); }
                dot(c,0,0,5,GOLD);
            }
            case BASKETBALL -> {
                c.rotate(value*360+30*k);
                dot(c,0,0,18,NIGHT); dot(c,0,0,16.5f,ORANGE);
                line(c,-16,0,16,0,2,NIGHT); line(c,0,-16,0,16,2,NIGHT);
                arc(c,19,0,12,16,124,112,2,NIGHT); arc(c,-19,0,12,16,-56,112,2,NIGHT);
            }
            case FROG -> {
                oval(c,0,3,17,13,0xff70cd72);
                for(int x=-9;x<=9;x+=18) {
                    dot(c,x,-7,8,0xff70cd72); dot(c,x,-7,5,PAPER);
                    oval(c,x,-7,3,3-k*2,NIGHT); oval(c,x,5,3,1.6f,PINK);
                }
                arc(c,0,2,6,5,5,170,1.6f,NIGHT);
            }
            case CRYSTAL -> {
                shape(c,a,-20,-5,-10,-15,10,-15,20,-5,0,18);
                shape(c,other,-20,-5,20,-5,0,18);
                shape(c,GLASS,-10,-15,0,18,10,-15);
                line(c,-19,-5,19,-5,1.4f,PAPER);
                star(c,14,-10,5+3*k,PAPER);
            }
        }
    }
}
