package dev.glide.edge;

import android.graphics.Canvas;
import android.view.KeyEvent;
import static dev.glide.edge.Art.*;

// Shared by the button chooser and the live panel. Coordinates use a 48 dp touch target.
final class MediaKey extends Illustration {
    MediaKey(Look look) { super(look); }

    void draw(Canvas c,int width,int height,int style,int code,boolean pressed,boolean selected) {
        c.save();
        float unit=Math.min(width,height)/48f;
        c.translate(width*.5f,height*.5f);
        c.scale(unit,unit);
        if(pressed) c.scale(.92f,.92f);
        boolean active=pressed||selected;
        int fill=active?look.color(false):look.keyColor();
        int ink=Look.readable(WHITE,fill);
        int accent=Look.readable(look.color(false),fill);
        switch(style) {
            case 0 -> dot(c,0,0,20,fill);
            case 1 -> box(c,-20,-19,20,19,8,fill);
            case 2 -> {
                if(active) dot(c,0,0,17,fill);
                else ink=look.key==0?Look.contrast(look.caseColor()):look.keyColor();
            }
            case 3 -> {
                box(c,-20,-18,20,21,7,fill);
                box(c,-20,-18,20,21,7,SHADE);
                if(!pressed) c.translate(0,-3);
                box(c,-20,-17,20,18,7,fill);
                line(c,-14,-14,14,-14,1.5f,GLASS);
                box(c,-7,12,7,14,1,accent);
            }
            case 4 -> {
                dot(c,0,0,22,NIGHT);
                for(int r=16;r<=21;r+=2) arc(c,0,0,r,r,0,360,.7f,GLASS);
                arc(c,0,0,18,18,210,24,4,GLASS);
                dot(c,0,0,14,fill);
                arc(c,0,0,14,14,0,360,1,accent);
                c.scale(.86f,.86f);
            }
            case 5 -> {
                box(c,-21,-18,21,18,10,fill);
                box(c,-21,-18,21,18,10,SHADE);
                box(c,-15,-12,15,12,5,fill);
                for(int side=-1;side<=1;side+=2) {
                    for(int x=-12;x<=12;x+=6) dot(c,x,side*15,1.35f,x==0?PAPER:accent);
                    for(int y=-8;y<=8;y+=8) dot(c,side*18,y,1.35f,accent);
                }
            }
            case 6 -> {
                for(int i=0;i<2;i++){
                    int color=i==0?accent:fill;
                    float inset=3*i;
                    box(c,-20+inset,-12+inset,20-inset,12-inset,0,color);
                    box(c,-16+inset,-16+inset,16-inset,16-inset,0,color);
                    box(c,-12+inset,-20+inset,12-inset,20-inset,0,color);
                }
                box(c,-9,-14,-2,-11,0,GLASS);
            }
            case 7 -> {
                shape(c,fill,-21,0,-11,-18,11,-18,21,0,11,18,-11,18);
                for(int i=0;i<3;i++) {
                    line(c,-9,-16,9,-16,2,accent);
                    c.rotate(120);
                }
            }
            case 8 -> {
                dot(c,0,0,20,fill);
                arc(c,0,0,19,19,0,360,1,GLASS);
                oval(c,0,-8,16,10,0x38ffffff);
                arc(c,0,0,16,16,212,51,2.2f,0x99ffffff);
                arc(c,0,0,16,16,44,68,1.5f,SHADE);
            }
            case 9 -> {
                dot(c,0,0,22,NIGHT);
                for(int i=0;i<16;i++) {
                    line(c,0,-18,0,-20,1.6f,i<11?look.color(false):GLASS);
                    c.rotate(22.5f);
                }
                dot(c,0,0,15,fill);
                dot(c,0,-12,1.5f,accent);
            }
            case 10 -> {
                for(int i=0;i<8;i++){
                    dot(c,0,-14,7.5f,look.color(i%2==0));
                    c.rotate(45);
                }
                dot(c,0,0,14,fill);
                c.scale(.85f,.85f);
            }
            case 11 -> {
                path.rewind();
                path.addRoundRect(-21,-15,21,15,4,4,android.graphics.Path.Direction.CW);
                for(int side=-1;side<=1;side+=2) {
                    path.addCircle(side*21,0,4,android.graphics.Path.Direction.CCW);
                }
                c.save();
                c.clipRect(-21,-15,21,15);
                pen.setColor(fill);
                c.drawPath(path,pen);
                c.restore();
                for(int side=-1;side<=1;side+=2){
                    for(int y=-11;y<=11;y+=5) line(c,side*14,y,side*14,y+1,1.4f,accent);
                }
            }
        }
        if(code==KeyEvent.KEYCODE_VOLUME_MUTE) {
            icon(c,pen,false,selected,ink);
        } else {
            if(code==KeyEvent.KEYCODE_MEDIA_PREVIOUS) c.scale(-1,1);
            if(code==KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
                box(c,3,-7,5.5f,7,1,ink);
                box(c,8,-7,10.5f,7,1,ink);
                c.translate(-3,0);
            } else box(c,5,-7,8,7,1,ink);
            shape(c,ink,-7,-7,4,0,-7,7);
        }
        c.restore();
    }
}
