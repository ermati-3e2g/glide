package dev.glide.edge;

import android.graphics.Canvas;
import android.graphics.Path;

import static dev.glide.edge.Look.*;

final class IllustratedCase extends Illustration {
    private final int a,b;
    private final PostcardCase postcard;
    private float pulse,wave,level;

    void motion(float energy,float oscillation,float fraction) {
        pulse=energy;
        wave=oscillation;
        level=fraction;
    }

    IllustratedCase(Look look) {
        super(look);
        a=look.color(false);
        b=look.color(true);
        postcard=new PostcardCase(look);
    }

    void outline(Path out,float w,float h,int type) {
        float m=w/2;
        switch(type) {
            case MISSION, FORGE, MACHINE, TERMINAL, REWIND, STATION, ARENA, CAVERN, SUNSET -> {
                float cut=type==FORGE?22:12;
                out.moveTo(1,cut);
                out.lineTo(cut,1);
                out.lineTo(w-cut,1);
                out.lineTo(w-1,cut);
                out.lineTo(w-1,h-10);
                out.lineTo(w-10,h-1);
                out.lineTo(10,h-1);
                out.lineTo(1,h-10);
            }
            case PANDA -> {
                out.moveTo(1,31);
                out.cubicTo(0,2,w*.14f,-10,w*.29f,13);
                out.quadTo(m,6,w*.71f,13);
                out.cubicTo(w*.86f,-10,w,2,w-1,31);
                out.lineTo(w-1,h-31);
                out.quadTo(w-1,h-1,w-31,h-1);
                out.lineTo(31,h-1);
                out.quadTo(1,h-1,1,h-31);
            }
            case COTTAGE, PAGODA, ATRIUM, HAUNTED, CAMPSITE, CUCKOO, WINDMILL -> {
                out.moveTo(1,24);
                out.lineTo(m,1); out.lineTo(w-1,24);
                out.lineTo(w-1,32); out.lineTo(w-5,32);
                out.lineTo(w-5,h-8); out.quadTo(w-5,h-1,w-12,h-1);
                out.lineTo(12,h-1); out.quadTo(5,h-1,5,h-8);
                out.lineTo(5,32); out.lineTo(1,32);
            }
            case CAMERA, GIFT, LAB, ICE_TRUCK, BARISTA, CANDY_SHOP -> {
                float start=type==CAMERA?w*.16f:w*.33f;
                out.moveTo(1,17);
                out.quadTo(1,9,9,9);
                out.lineTo(start,9); out.lineTo(start+4,1);
                out.lineTo(start+w*.29f,1); out.lineTo(start+w*.32f,9);
                out.lineTo(w-9,9); out.quadTo(w-1,9,w-1,17);
                out.lineTo(w-1,h-12); out.quadTo(w-1,h-1,w-12,h-1);
                out.lineTo(12,h-1); out.quadTo(1,h-1,1,h-12);
            }
            default -> {
                float r=switch(type) {
                    case JUKEBOX, FAN, AIRSHIP, ORCHESTRA, COSMOS -> Math.min(48,w*.48f);
                    case KIT, BRASS, ATLAS -> 18;
                    case LAGOON -> 32;
                    case POP -> 6;
                    case AQUARIUM, MARINER, HIVE, SONAR, LOTUS, MAPLE, ICEBERG -> 29;
                    case TREASURE, PASTURE -> 20;
                    case DENIM, BENTO -> 19;
                    default -> 9;
                };
                float base=type==JUKEBOX?10:type==DENIM?32:r;
                out.addRoundRect(1,1,w-1,h-1,new float[]{r,r,r,r,base,base,base,base},Path.Direction.CW);
            }
        }
        out.close();
    }

    // Artwork stays inside the two end caps, with a clear center for the controls.
    void draw(Canvas c,float width,float h,int type) {
        if(type>=ICEBERG) {
            postcard.draw(c,width,h,type,pulse,wave,level);
            return;
        }
        c.save();
        // Keep the cap artwork proportional when the media controls sit beside the rails.
        float artWidth=switch(type) {
            case JUKEBOX, LAGOON, PANDA, PAGODA, COTTAGE, REWIND, HIVE -> width;
            default -> Math.min(width,166);
        };
        c.translate((width-artWidth)/2,0);
        float scaleY=Math.min(1,artWidth/142);
        c.scale(artWidth/142,scaleY);
        h/=scaleY;
        float y=h-21;
        switch(type) {
            case LAGOON -> {
                // A little sailboat on two overlapping swells.
                c.save();
                c.translate(71+12*wave,17-3*pulse);
                c.rotate(8*wave);
                shape(c,PAPER,-2,-12,-2,4,-16,4);
                shape(c,b,1,-8,12,4,1,4);
                shape(c,0xffdc693d,-18,6,18,6,12,12,-11,12);
                c.restore();
                for(int j=0;j<2;j++) {
                    float base=y-6+11*j;
                    path.rewind();
                    path.moveTo(0,h);
                    for(int x=0;x<=144;x+=2) {
                        float t=base+(4+2*pulse)*(float)Math.sin(x*.105f+j*3+wave);
                        path.lineTo(x,t);
                    }
                    path.lineTo(144,h);
                    path.close();
                    pen.setColor(j==0?a:0xff1a7292);
                    c.drawPath(path,pen);
                }
                for(int x=21;x<132;x+=20) star(c,x,16+x%10,3+pulse,PAPER);
            }
            case PANDA -> {
                for(int x=18;x<142;x+=106) {
                    dot(c,x,13,15,NIGHT);
                    dot(c,x,14,8,0xffec9ea7);
                }
                oval(c,71,24,55,14,0xfffffbef);
                for(int x=49;x<112;x+=44) {
                    oval(c,x,24,10,8,NIGHT);
                    oval(c,x,23,3,3-2.5f*pulse,PAPER);
                    oval(c,x<71?34:108,31,6,3,0xfffa9fae);
                }
                oval(c,71,25,4,2.5f,NIGHT);
                arc(c,71,26,5,5,15,150,1.5f,NIGHT);
                line(c,30,y+4,112,y-3,8,LEAF);
                for(int x=45;x<110;x+=25) line(c,x,y+2-(x-45)*.08f,x,y+5-(x-45)*.08f,2,NIGHT);
                for(int x=39;x<=103;x+=64) {
                    oval(c,x,y+3-4*pulse,13,11,NIGHT);
                    for(int i=-1;i<=1;i++) dot(c,x+i*5,y-4*pulse,1.7f,PAPER);
                }
            }
            case POP -> {
                for(int i=0;i<2;i++) {
                    float cy=i==0?19:y;
                    for(int x=7;x<142;x+=7) for(int j=-1;j<=1;j++) dot(c,x+3*j,cy+7*j,1.6f,GLASS);
                    c.save();
                    c.translate(71,cy);
                    c.scale(1+.08f*pulse,1+.12f*pulse);
                    shape(c,i==0?a:b,-58,6,-29,-2,-46,-12,-7,-7,4,-15,12,-7,49,-12,
                            36,-3,61,3,20,6,28,14,-9,9,-35,14,-24,6);
                    if(i==0) shape(c,NIGHT,-3,-12,12,-12,2,-2,11,-2,-9,13,-3,3,-12,3);
                    else for(int j=-1;j<=1;j++) dot(c,11*j,0,3+wave*j,NIGHT);
                    c.restore();
                }
            }
            case COSMOS -> {
                for(int i=0;i<11;i++) star(c,20+i*10,14+(i*7)%17,2+i%3,GLASS);
                c.save();
                c.rotate(-14+wave*11,71,20);
                dot(c,71,20,12,b);
                arc(c,71,20,29,5,0,360,2,PAPER);
                arc(c,71,19,10,8,180,180,3,b);
                c.restore();
                for(int i=0;i<7;i++){
                    float radius=3+8*(1-Math.abs(i-3)/3f);
                    float x=23+16*i;
                    dot(c,x,y,radius,a);
                    if(i!=3) dot(c,x+(i-3)*2+wave*2,y,radius,NIGHT);
                }
            }
            case REWIND -> {
                box(c,11,6,131,32,6,NIGHT);
                box(c,44,13,98,25,3,0xff453744);
                line(c,53,19,89,19,2,GLASS);
                for(int x=30;x<130;x+=82) {
                    c.save();
                    c.rotate(wave*55+pulse*120,x,19);
                    dot(c,x,19,11,PAPER); dot(c,x,19,8,NIGHT);
                    for(int i=0;i<6;i++) {
                        line(c,x,12,x,14,2,PAPER);
                        c.rotate(60,x,19);
                    }
                    c.restore();
                }
                for(int j=0;j<3;j++) box(c,0,y-12+j*5,142,y-7+j*5,0,j==0?a:j==1?b:NIGHT);
                shape(c,SHADE,17,h,28,y-4,114,y-4,125,h);
                for(int x=39;x<=105;x+=32) dot(c,x,y+8,x==71?3:5,NIGHT);
            }
            case ATLAS -> {
                dot(c,94,15-5*pulse,10,b);
                shape(c,0xff508b82,4,33,39,9,65,27,78,17,101,33);
                shape(c,NIGHT,19,33,65,4,89,24,105,14,138,33);
                shape(c,PAPER,49,14,65,4,80,17,65,11,59,16,56,12);
                for(int j=0;j<4;j++) {
                    path.rewind();
                    path.moveTo(0,y+j*5-6);
                    path.cubicTo(40,y+j*6-29+wave*8,76,y+j*4+21,142,y-15+j*6);
                    pen.setStyle(android.graphics.Paint.Style.STROKE);
                    pen.setStrokeWidth(1.5f); pen.setColor(j==2?b:a); c.drawPath(path,pen);
                    pen.setStyle(android.graphics.Paint.Style.FILL);
                }
            }
            case BRASS -> {
                box(c,12,22,130,30,4,GOLD);
                for(int i=0;i<3;i++) {
                    float x=42+29*i;
                    float lift=i==Math.round(level*2)?7*pulse:0;
                    line(c,x,10+lift,x,28,5,PAPER);
                    line(c,x-8,9+lift,x+8,9+lift,5,a);
                    box(c,x-6,19,x+6,33,3,0xffd58930);
                    x=33+38*i;
                    arc(c,x,y-7,13,17,0,180,6,GOLD);
                    arc(c,x,y-7,13,17,10,155,1.4f,PAPER);
                    dot(c,x,y-4,3+2*pulse,b);
                }
            }
            case AMP -> {
                box(c,7,6,135,33,4,NIGHT);
                for(int i=0;i<5;i++) {
                    float x=23+24*i;
                    dot(c,x,19,10,0xff404755);
                    dot(c,x,19,8,PAPER);
                    c.save();
                    c.rotate(-55+i*25+wave*42+pulse*(level*120-60),x,19);
                    line(c,x,17,x,12,2,NIGHT);
                    c.restore();
                }
                box(c,8,y-14,134,y+14,6,NIGHT);
                for(int x=12;x<=130;x+=5) line(c,x,y-9,x,y+9,2,GLASS);
                for(int x=34;x<110;x+=37) {
                    dot(c,x,y,13,0xff373744); dot(c,x,y,10,NIGHT);
                    dot(c,x,y,5+2*wave+2*pulse,a);
                }
            }
            case KIT -> {
                for(int x=34;x<=108;x+=74) {
                    line(c,x,10,x,33,3,PAPER);
                    c.save();
                    c.rotate((x==34?1:-1)*(8+wave*13),x,18);
                    oval(c,x,18,25,6,GOLD); oval(c,x,15,7,5,GOLD);
                    line(c,x-15,17,x-6,16,1.5f,PAPER);
                    c.restore();
                }
                for(int i=0;i<3;i++){
                    float x=34+i*37;
                    dot(c,x,y,15,i==1?a:b);
                    dot(c,x,y,12,NIGHT);
                    dot(c,x,y,9+wave*2,GLASS);
                    star(c,x,y,7+pulse*3,PAPER);
                }
            }
            case ORCHESTRA -> {
                for(int i=0;i<2;i++) {
                    c.save();
                    if(i==1) c.scale(-1,1,71,0);
                    for(int x=0;x<4;x++) {
                        arc(c,39,3,32,15+5*x-6*pulse,0,175,4,x==3?GOLD:0xffbc3152);
                    }
                    c.restore();
                }
                star(c,71,19,10+pulse*3,GOLD);
                for(int i=0;i<3;i++) line(c,15,y-6+i*6,127,y-6+i*6,1,GLASS);
                for(int i=0;i<5;i++){
                    float x=24+i*23,t=y+6-i*5%13+(i%2==0?wave:-wave)*4;
                    oval(c,x,t,5,3.5f,PAPER); line(c,x+4,t,x+4,t-10,2,PAPER);
                }
            }
            case MISSION -> {
                box(c,12,8,130,32,5,NIGHT);
                for(int i=0;i<12;i++) {
                    float x=20+i*5;
                    line(c,x,26,x,24-i*7%12-4*wave*(i%2==0?1:-1),3,i<8?a:b);
                }
                for(int i=0;i<3;i++) dot(c,92+i*13,20,4,i==0?RED:i==1?GOLD:LEAF);
                for(int i=0;i<3;i++){
                    float x=17+i*39;
                    shape(c,SHADE,x,y-9,x+30,y-9,x+24,y+10,x+6,y+10);
                    line(c,x+8,y+5,x+22,y+5,4,b);
                }
            }
            case AQUARIUM -> {
                for(int i=0;i<9;i++) {
                    float x=16+14*i+wave*2,t=12+i*11%16-pulse*5;
                    arc(c,x,t,3+i%4,3+i%4,0,360,1.3f,GLASS);
                    dot(c,x-1,t-2,1.5f,PAPER);
                    oval(c,x,y+14,12,5+i*5%9,i%2==0?a:b);
                }
                for(int x=20;x<130;x+=46) {
                    line(c,x,y+6,x+2,y-10,4,LEAF);
                    line(c,x+1,y,x+10,y-6,4,LEAF);
                    line(c,x,y+1,x-5,y-5,4,LEAF);
                }
            }
            case FORGE -> {
                shape(c,GOLD,46,10,60,19,71,6,82,19,96,10,90,30,52,30);
                shape(c,RED,71,15,76,22,71,28,66,22);
                if(pulse>0) star(c,71,22,pulse*9,PAPER);
                for(int x=18;x<=124;x+=106) dot(c,x,26,4,GLASS);
                for(int i=0;i<7;i++) {
                    float x=10+18*i;
                    shape(c,SHADE,x,y-10,x+14,y-10,x+14,y+3,x+7,y+11,x,y+3);
                    dot(c,x+7,y-3,2,GOLD);
                }
            }
            case COTTAGE -> {
                shape(c,0xff9c3c30,0,24,71,0,142,24,142,31,0,31);
                for(int x=7;x<142;x+=13) dot(c,x,27,6,0xffdb6950);
                dot(c,71,19,11,0xff633927);
                dot(c,71,19,8,GOLD);
                line(c,71,12,71,26,2,NIGHT);
                line(c,64,19,78,19,2,NIGHT);
                for(int x=20;x<=122;x+=17) {
                    line(c,x,y+12,x,y-2,2,LEAF);
                    blossom(c,x+wave*3,y-3,7+pulse,x%2==0?PAPER:a);
                }
            }
            case NOTEBOOK -> {
                for(int x=13;x<135;x+=13) {
                    dot(c,x,23,4,NIGHT);
                    line(c,x,1,x,22,4,0xff8091a4);
                    line(c,x-1,1,x-1,21,1,PAPER);
                }
                for(int i=0;i<3;i++) line(c,12,y-9+i*10,130,y-9+i*10,1,SHADE);
                line(c,31,y-14,31,y+16,1.5f,RED);
                star(c,113-45*pulse,y+wave*4,10,RED);
            }
            case HIVE -> {
                box(c,0,0,142,15,0,GOLD);
                for(int i=0;i<9;i++) box(c,i*16,8,i*16+16,18+i*13%15,8,GOLD);
                for(int x=31;x<115;x+=40) {
                    c.save();
                    c.translate(5*wave,-4*pulse);
                    oval(c,x-4,y-6,5,6,PAPER);
                    oval(c,x+4,y-6,5,6,PAPER);
                    oval(c,x,y+2,11,7,GOLD);
                    for(int j=-5;j<=1;j+=6) line(c,x+j,y-3,x+j,y+7,3,NIGHT);
                    dot(c,x+7,y+1,1.6f,NIGHT);
                    c.restore();
                }
            }
            case PAGODA -> {
                shape(c,NIGHT,0,23,71,0,142,23,142,30,0,30);
                line(c,24,21,118,21,2,GOLD);
                line(c,51,12,91,12,2,GOLD);
                for(int x=16;x<=126;x+=22) dot(c,x,30,4,GOLD);
                dot(c,71,y-6*pulse,14,b);
                for(int x=53;x<90;x+=36) line(c,x,y-6,x,y+14,5,NIGHT);
                line(c,44,y-9,98,y-9,5,NIGHT);
                line(c,49,y,93,y,3,NIGHT);
            }
            case AIRSHIP -> {
                for(int x=35;x<=107;x+=24) {
                    dot(c,x,20,10,GOLD); dot(c,x,20,7,NIGHT);
                    line(c,x-3,20,x,17,2,PAPER);
                }
                line(c,40,y,102,y,4,GOLD);
                for(int x=40;x<=102;x+=62) {
                    c.save();
                    c.rotate(70*wave,x,y);
                    oval(c,x,y,6,13,PAPER);
                    oval(c,x,y,14,5,PAPER);
                    dot(c,x,y,5,RED);
                    c.restore();
                }
            }
            case BENTO -> {
                line(c,19,15-5*pulse,124,21,4,0xff8b452d);
                line(c,19,22+5*pulse,123,29,4,0xffb66140);
                box(c,88,12,100,32,3,RED);
                for(int x=32;x<=110;x+=39) {
                    dot(c,x,y,13,NIGHT); dot(c,x,y,10,PAPER);
                    box(c,x-6,y-5,x+3,y+5,2,RED);
                    box(c,x+2,y-5,x+6,y+5,2,LEAF);
                }
            }
            case DENIM -> {
                for(int x=6;x<136;x+=8) {
                    line(c,x,29,x+4,29,1.5f,GOLD);
                    float t=y+10-Math.abs(x-71)*.28f;
                    line(c,x,t,x+4,t,1.5f,GOLD);
                }
                for(int x=25;x<=120;x+=90) box(c,x-6,0,x+6,33,2,SHADE);
                dot(c,71,16,10,GOLD); dot(c,71,16,7,0xffaf6337);
                c.rotate(wave*35,71,16);
                star(c,71,16,5+2*pulse,GOLD);
            }
            case MARINER -> {
                c.save();
                c.rotate(wave*34,71,19);
                for(int i=0;i<4;i++) {
                    line(c,56,19,86,19,2.5f,GOLD);
                    c.rotate(45,71,19);
                }
                c.restore();
                arc(c,71,19,10,10,0,360,3,GOLD);
                dot(c,71,19,4,PAPER);
                for(int i=0;i<2;i++) for(int x=11;x<135;x+=24)
                    arc(c,x,y-9+i*10,12,9,0,180,3,i==0?a:PAPER);
            }
            case WINDOW -> {
                box(c,1,1,141,34,4,SHADE);
                dot(c,15,18,5,RED); dot(c,30,18,5,GOLD); dot(c,45,18,5,LEAF);
                box(c,59,12,130,24,5,GLASS);
                box(c,12,y-5,130,y+5,4,SHADE);
                box(c,12,y-5,87+(118*level-75)*pulse,y+5,4,0xff388ff1);
            }
            case CONCERT -> {
                box(c,10,6,132,32,5,0xff7e1c3d);
                for(int x=16;x<=126;x+=10) {
                    dot(c,x,10,1.7f,GOLD); dot(c,x,28,1.7f,GOLD);
                }
                for(int x=43;x<=99;x+=28) star(c,x,19,8+3*wave,PAPER);
                for(int x=10;x<138;x+=13) {
                    shape(c,GLASS,x-7,y-11,x+7,y-11,x+3,y+8,x-3,y+8);
                    dot(c,x,y+8,4,x%2==0?a:b);
                }
            }
            case MACHINE -> {
                box(c,14,7,128,31,4,NIGHT);
                for(int x=43;x<=99;x+=14) {
                    box(c,x-5,11,x+5,27,2,RED);
                    box(c,x-2,14,x+2,24,1,NIGHT);
                }
                star(c,26,19,7,b); star(c,116,19,7,b);
                line(c,22,y-7,55,y+8-15*pulse,10,a);
                line(c,120,y-7,87,y+8-15*pulse,10,b);
                dot(c,71+wave*12,y-5-5*pulse,7,PAPER);
            }
            case TERMINAL -> {
                box(c,12,6,130,32,4,NIGHT);
                line(c,22,13,29,19,3,LEAF);
                line(c,29,19,22,25,3,LEAF);
                line(c,36+26*pulse,25,45+26*pulse,25,3,LEAF);
                for(int i=0;i<4;i++) dot(c,116-i*9,19,2.6f,i==0?GOLD:LEAF);
                for(int i=0;i<3;i++) for(int x=13;x<130;x+=12)
                    box(c,x,y-11+i*9,x+8,y-5+i*9,1,SHADE);
                box(c,49,y+7,93,y+13,1,LEAF);
            }
            case GIFT -> {
                box(c,0,18,142,27,0,GOLD);
                for(int x=53;x<=89;x+=36) {
                    oval(c,x,17,19,10,a);
                    oval(c,x,18,13,5,SHADE);
                }
                dot(c,71,18,11,GOLD);
                star(c,71,18,7+5*pulse,PAPER);
                for(int x=17;x<=125;x+=18) star(c,x,y+5*(x%4-2),x%4==1?10:6,b);
            }
            case LAB -> {
                for(int x=16;x<120;x+=22) {
                    line(c,x,19,x+22,28,2,PAPER);
                    dot(c,x,19,5,LEAF);
                    dot(c,x+22,28,4,RED);
                }
                for(int i=0;i<5;i++) {
                    int x=25+i*23;
                    box(c,x-6,y-12,x+6,y+13,5,GLASS);
                    box(c,x-4,y-3+i%3*4-6*pulse,x+4,y+11,4,i%2==0?a:b);
                    line(c,x-7,y-12,x+7,y-12,2,PAPER);
                }
            }
            case FAN -> {
                c.save();
                c.rotate(-66+24*pulse,71,33);
                for(int i=0;i<12;i++) {
                    shape(c,i%2==0?a:PAPER,71,33,68,5,74,5);
                    c.rotate(12-4*pulse,71,33);
                }
                c.restore();
                dot(c,71,32,3,GOLD);
                for(int i=0;i<5;i++) blossom(c,27+i*22,y+(i%2)*6-3,10-i%2*4,i%2==0?a:b);
            }
            case CAMERA -> {
                box(c,26,6,58,13,2,NIGHT);
                box(c,14,17,43,30,2,PAPER);
                for(int x=18;x<43;x+=5) line(c,x,19,x,28,2,SHADE);
                dot(c,68,22,13,NIGHT); dot(c,68,22,9,0xff3065a9);
                dot(c,68,22,6-4*pulse,NIGHT); dot(c,65,19,3,PAPER);
                dot(c,92,23,4,RED);
                box(c,104,16,126,30,2,NIGHT);
                box(c,14,y-8,128,y+7,4,NIGHT);
                for(int i=0;i<4;i++) box(c,51+i*10,y+2,61+i*10,h,0,
                        i==0?RED:i==1?GOLD:i==2?LEAF:a);
            }
            case JUKEBOX -> {
                for(int i=0;i<3;i++) {
                    float x=(3+i*3)*142/width;
                    int col=i==0?a:i==1?PAPER:b;
                    arc(c,71,35,71-x,30-i*5,180,180,2.2f,col);
                    line(c,x,35,x,h-28,1.8f*142/width,col);
                    line(c,142-x,35,142-x,h-28,1.8f*142/width,col);
                }
                box(c,25,y-12,117,y+12,9,NIGHT);
                for(int x=32;x<117;x+=6) line(c,x,y-7,x,y+7,2,GLASS);
                dot(c,71,y,10+2*pulse,a); dot(c,71,y,6,NIGHT);
                star(c,71,y,5,b);
            }
        }
        c.restore();
    }
}
