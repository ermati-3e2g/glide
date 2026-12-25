package dev.glide.edge;

import android.graphics.Canvas;
import static dev.glide.edge.Look.*;

// The two illustrations use the same 142-unit canvas regardless of the number
// of controls. Anchor each cap to its edge, leaving the middle free for buttons.
final class PostcardCase extends Illustration {
    private final int a,b,ink;
    private static final int ICE=0xff91d6fa, CORAL=0xffff8463, CHOC=0xff743e2e, PINK=0xffff99b9;
    PostcardCase(Look look) {
        super(look);
        a=Look.readable(look.color(false),look.caseColor());
        b=Look.readable(look.color(true),look.caseColor());
        ink=Look.contrast(look.caseColor());
    }

    void draw(Canvas c,float width,float height,int type,float pulse,float wave,float level) {
        float unit=Math.min(1,width/142);
        c.save();
        c.translate(width/2,0);
        c.scale(unit,unit);
        float y=height/unit-21, hop=4*pulse;
        float sweep=wave*10;
        switch(type) {
            case ICEBERG -> {
                dot(c,13,16,10+2*pulse,GOLD);
                for(int i=-1;i<=1;i++) {
                    float x=i*28,top=i==0?4:12;
                    shape(c,i==0?ICE:b,x-24,32,x,top,x+24,32);
                    shape(c,PAPER,x-11,top+13,x,top,x+11,top+13,x+3,top+9,x,top+15);
                }
                for(int i=0;i<3;i++) {
                    float x=-36+36*i+sweep*.5f;
                    shape(c,i==1?ICE:a,x-17,y,x+17,y,x+9,y+11,x-10,y+7);
                    oval(c,x,y,17,4,PAPER);
                }
            }
            case SUNSET -> {
                dot(c,0,22,16+2*pulse,CORAL);
                for(int i=0;i<4;i++) line(c,-18,18+i*4,18,18+i*4,1+i*.5f,look.caseColor());
                for(int side=-1;side<=1;side+=2) {
                    c.save(); c.scale(side,1);
                    line(c,37,34,42+sweep*.25f,14,3,ink);
                    for(int i=-1;i<2;i++) arc(c,42+i*9+sweep*.25f,16,10,6,185,162,3,a);
                    for(int i=0;i<4;i++) line(c,6+7*i,y-11,14+16*i,y+13,1.5f,b);
                    c.restore();
                }
                for(int i=0;i<4;i++) line(c,-53,y-10+i*i*2,53,y-10+i*i*2,1.5f,a);
            }
            case STATION -> {
                box(c,-55,7,55,33,4,NIGHT);
                line(c,-45,20,45,20,3,RED);
                for(int i=-2;i<=2;i++) {
                    dot(c,20*i,20,5,PAPER);
                    dot(c,20*i,20,3,i==Math.round((level-.5f)*4)&&pulse>0?RED:NIGHT);
                }
                float x=sweep*2;
                line(c,-52,y+10,52,y+10,2,ink);
                for(int i=-1;i<=1;i++) {
                    float mid=x+i*28;
                    box(c,mid-13,y-10,mid+13,y+7,3,a);
                    for(int j=-1;j<=1;j++) box(c,mid+j*7-2,y-7,mid+j*7+2,y,1,Look.contrast(a));
                    dot(c,mid-7,y+7,3,NIGHT); dot(c,mid+7,y+7,3,NIGHT);
                }
            }
            case ATRIUM -> {
                for(int i=0;i<5;i++) {
                    float x=(i-2)*23;
                    line(c,0,6,x,33,1.5f,ink);
                    blossom(c,x,29,6+pulse*2,i%2==0?a:b);
                }
                line(c,-51,y+10,51,y+10,2,ink);
                for(int i=-2;i<=2;i++) {
                    float x=20*i;
                    shape(c,CORAL,x-8,y,x+8,y,x+5,y+10,x-5,y+10);
                    oval(c,x-4,y-4-hop,4,6,LEAF); oval(c,x+3,y-5,4,7,a);
                }
            }
            case LIBRARY -> {
                for(int i=0;i<11;i++) {
                    float x=i*10-54,top=10+i*7%9-(i%2)*hop;
                    box(c,x,top,x+8,31,1,i%3==0?a:i%3==1?b:CORAL);
                    line(c,x+2,top+4,x+6,top+4,1.3f,look.caseColor());
                }
                line(c,-58,32,58,32,3,ink);
                for(int i=-1;i<=1;i+=2) {
                    c.save(); c.scale(i,1);
                    shape(c,PAPER,0,y-5,17,y-11-hop,39,y-9,39,y+8,16,y+7,0,y+12);
                    for(int j=0;j<3;j++) line(c,6,y+j*4,32,y-4+j*4,1,CHOC);
                    c.restore();
                }
                line(c,0,y-5,0,y+12,2,CHOC);
            }
            case BARISTA -> {
                box(c,-53,12,53,33,6,NIGHT);
                dot(c,-35,22,5,RED); dot(c,35,22,5,LEAF);
                dial(c,0,20,13,100*pulse+30*wave);
                box(c,-51,y-9,51,y+11,6,ink);
                for(int i=-43;i<=43;i+=6) line(c,i,y-4,i,y+6,2,look.caseColor());
                box(c,-12,y-15,12,y+3,7,PAPER); oval(c,0,y-14,12,4,CHOC);
                oval(c,0,y-14,5+pulse,2,GOLD);
            }
            case SONAR -> {
                dot(c,0,20,16,NIGHT);
                for(int r=5;r<=14;r+=4) arc(c,0,20,r,r,0,360,1,LEAF);
                c.save(); c.rotate(100*pulse,0,20); line(c,0,20,9,11,2,LEAF); c.restore();
                for(int i=0;i<5;i++) for(int s=-1;s<=1;s+=2)
                    line(c,s*(24+i*6),26,s*(24+i*6),22-i*2-hop,3,a);
                for(int x=-36;x<=36;x+=24) {
                    dot(c,x,y,10,ink); dot(c,x,y,8,0xff165890);
                    arc(c,x,y,5,5,190,80,2,ICE);
                    dot(c,x+2,y+3-hop,2,PAPER);
                }
            }
            case POSTCARD -> {
                for(int i=0;i<16;i++) {
                    float x=i*7-55;
                    line(c,x,7,x+5,13,4,i%2==0?RED:ICE);
                    line(c,x,y+7,x+5,y+13,4,i%2==0?ICE:RED);
                }
                box(c,24,16,45,33,2,PAPER); star(c,34,24,7,CORAL);
                for(int i=0;i<3;i++) line(c,-48+sweep,18+6*i,2+sweep,18+6*i,2,a);
                shape(c,PAPER,-40,y-14,40,y-14,0,y+3+hop);
                dot(c,0,y,8,RED); star(c,0,y,5,GOLD);
            }
            case HAUNTED -> {
                dot(c,0,21,12,GOLD); dot(c,5,18,10,look.caseColor());
                for(int s=-1;s<=1;s+=2) {
                    float x=32*s;
                    shape(c,ink,x-15,19-hop,x-4,22,x,18,x+4,22,x+15,19-hop,x+9,27,x+4,26,x,31,x-5,26,x-9,27);
                }
                for(int i=-2;i<=2;i++) {
                    float x=i*21;
                    box(c,x-7,y-10,x+7,y+10,7,NIGHT);
                    box(c,x-4,y-7,x+4,y+7,4,i%2==0?GOLD:ICE);
                    line(c,x,y-8,x,y+9,2,NIGHT); line(c,x-6,y,x+6,y,2,NIGHT);
                }
            }
            case CAMPSITE -> {
                shape(c,CORAL,-25,33,0,8,25,33); shape(c,NIGHT,-10-hop,33,0,15,10+hop,33);
                for(int i=-2;i<=2;i++) {
                    float x=22*i;
                    if(i!=0) star(c,x,16+Math.abs(i)*4,3+pulse,GOLD);
                    shape(c,i%2==0?LEAF:a,x-10,y+10,x,y-14+Math.abs(i)*3,x+10,y+10);
                    line(c,x,y+5,x,y+12,2,ink);
                }
            }
            case MAPLE -> {
                for(int i=-2;i<=2;i++) {
                    float x=21*i;
                    c.save(); c.translate(x,20+Math.abs(i)*3); c.rotate(i*26+sweep);
                    shape(c,i%2==0?CORAL:GOLD,0,-12,4,-4,9,-7,7,0,12,2,2,7,0,12,-2,7,-12,2,-7,0,-9,-7,-4,-4);
                    c.restore();
                }
                for(int s=-1;s<=1;s+=2) {
                    c.save(); c.scale(s,1);
                    oval(c,26,y,25,10,0xffeb6b34);
                    shape(c,PAPER,1,y,15,y-9,12,y,17,y+9);
                    c.restore();
                }
            }
            case CANDY_SHOP -> {
                awning(c,PINK,pulse);
                for(int i=-1;i<=1;i++) {
                    float x=i*35;
                    shape(c,b,x-16,y-7,x+16,y+7,x+16,y-7,x-16,y+7);
                    dot(c,x,y,10,a); dot(c,x-3,y-3,3,PAPER);
                }
            }
            case PASTURE -> {
                for(int i=-2;i<=2;i++) star(c,21*i,i%2==0?23:13,3+pulse,ink);
                oval(c,0,16,15,10,ICE); oval(c,0,21,26,7,a);
                shape(c,LEAF,-6,26,6,26,19+hop,36,-19-hop,36);
                for(int x=-45;x<=45;x+=15) line(c,x,y+13,x+4,y+6,3,LEAF);
                c.save(); c.translate(sweep,y-2-hop);
                box(c,-15,-6,12,8,5,PAPER); dot(c,-7,-2,5,NIGHT);
                for(int x=-10;x<=10;x+=10) line(c,x,6,x,12,3,NIGHT);
                dot(c,13,-5,9,PAPER); oval(c,14,0,7,4,PINK);
                for(int x=10;x<=16;x+=6) dot(c,x,-6,1.6f,NIGHT);
                c.restore();
            }
            case WINDMILL -> {
                shape(c,PAPER,-12,35,-6,16,6,16,12,35);
                c.save(); c.translate(0,20); c.rotate(20+90*pulse);
                for(int j=0;j<4;j++) {
                    shape(c,a,0,0,-2,-15,5,-16,4,-6); c.rotate(90);
                }
                dot(c,0,0,3,CORAL); c.restore();
                for(int i=-3;i<=3;i++) {
                    float x=i*15;
                    line(c,x,y+10,x+sweep*.3f,y-3,2,LEAF);
                    blossom(c,x+sweep*.3f,y-3,6,i%2==0?b:a);
                }
            }
            case ICE_TRUCK -> {
                awning(c,ICE,pulse);
                box(c,-51,y-12,51,y+3,4,b);
                for(int s=-1;s<=1;s+=2) {
                    dot(c,32*s,y+3,11,NIGHT); dot(c,32*s,y+3,6,PAPER);
                    dot(c,32*s+sweep*.3f,y+3,3,RED);
                }
                box(c,-12,y-8,12,y,2,NIGHT);
            }
            case TREASURE -> {
                box(c,-53,9,53,33,10,CHOC);
                line(c,-52,22,52,22,3,GOLD);
                for(int x=-39;x<=39;x+=39) line(c,x,10,x,32,6,GOLD);
                box(c,-9,15,9,31,4,GOLD); dot(c,0,21,3,NIGHT); line(c,0,21,0,26,3,NIGHT);
                for(int i=0;i<7;i++) {
                    float x=i*15-45;
                    for(int j=0;j<=i%3;j++) oval(c,x,y+7-j*5-hop*(i%2),9,4,GOLD);
                    star(c,x,y-i%3*5-hop,3+pulse,PAPER);
                }
            }
            case CUCKOO -> {
                dial(c,0,21,14,80*pulse+30*wave);
                for(int i=-1;i<=1;i+=2) {
                    line(c,i*44,31,i*21,22,2,a);
                    dot(c,i*33,26,4,b);
                }
                c.save(); c.rotate(34*wave,0,y-15);
                line(c,0,y-15,0,y+3,3,ink); dot(c,0,y+3,10,GOLD); dot(c,-2,y,4,PAPER);
                c.restore();
                for(int x=-36;x<=36;x+=72) blossom(c,x,y,8,a);
            }
            case ARENA -> {
                box(c,-54,6,54,33,5,NIGHT);
                for(int i=-3;i<=3;i++) for(int j=0;j<3;j++)
                    dot(c,i*13,12+j*7,2.4f,j==1||i%2==0?a:b);
                box(c,-16,9,16,30,4,CORAL);
                star(c,0,19,7+2*pulse,NIGHT);
                for(int i=-2;i<=2;i++) {
                    line(c,i*10,y-9,i*7+6,y+11,1.5f,ink);
                    line(c,i*10,y-9,i*7-6,y+11,1.5f,ink);
                }
                line(c,-26,y-9,26,y-9,4,CORAL);
            }
            case LOTUS -> {
                for(int j=-2;j<=2;j++) {
                    float x=j*22;
                    oval(c,x,28,14,5,LEAF);
                    for(int s=-1;s<=1;s++) {
                        c.save(); c.translate(x,27); c.rotate(s*(32+8*pulse));
                        oval(c,0,-8,4,10,s==0?PAPER:PINK); c.restore();
                    }
                }
                for(int j=0;j<3;j++) arc(c,0,y,14+14*j+sweep*.4f,4+j*3,0,360,1.5f,b);
                dot(c,0,y-hop,4,a);
            }
            case CAVERN -> {
                for(int i=-3;i<=3;i++) {
                    float x=i*15,len=14+(i*i*3)%12;
                    shape(c,i%2==0?a:b,x-8,6,x+8,6,x,8+len);
                    shape(c,GLASS,x,6,x+8,6,x,8+len);
                    shape(c,i%2==0?b:a,x-9,y+16,x,y+10-len,x+9,y+16);
                    shape(c,SHADE,x,y+16,x,y+10-len,x+9,y+16);
                }
                star(c,20+sweep,y-8,5+pulse*3,PAPER);
                star(c,-28,26,4+pulse*2,ink);
            }
        }
        c.restore();
    }
    private void dial(Canvas c,float x,float y,float radius,float turn) {
        dot(c,x,y,radius,NIGHT); dot(c,x,y,radius-2,PAPER);
        c.save(); c.rotate(turn,x,y);
        line(c,x,y,x-5,y-3,2,NIGHT); line(c,x,y,x,y-radius+4,2,RED);
        c.restore(); dot(c,x,y,2,NIGHT);
    }
    private void awning(Canvas c,int stripe,float pulse) {
        for(int i=0;i<9;i++) {
            float x=i*12-48;
            box(c,x-6,13,x+6,30+pulse*3*(i%2),5,i%2==0?stripe:PAPER);
        }
        line(c,-54,13,54,13,2,ink);
    }
}
