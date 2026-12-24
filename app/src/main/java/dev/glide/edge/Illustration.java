package dev.glide.edge;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import static dev.glide.edge.Art.*;

// Both rails and cases draw in local coordinates. Keep the drawing tools between frames.
abstract class Illustration {
    final Look look;
    final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path = new Path();
    static final int NIGHT=0xff0b1020, GOLD=0xffffbf56, RED=0xffff5960, LEAF=0xff80d9a5;
    static final int GLASS=0x66ffffff, SHADE=0x58071022, PAPER=0xfffff4db;

    Illustration(Look look) {
        this.look=look;
        pen.setStrokeCap(Paint.Cap.ROUND);
        pen.setStrokeJoin(Paint.Join.ROUND);
    }

    void box(Canvas c,float x,float y,float right,float bottom,float r,int color) {
        pen.setColor(color);
        c.drawRoundRect(x,y,right,bottom,r,r,pen);
    }

    void dot(Canvas c,float x,float y,float radius,int color) {
        pen.setColor(color);
        c.drawCircle(x,y,radius,pen);
    }

    void oval(Canvas c,float x,float y,float rx,float ry,int color) {
        pen.setColor(color);
        c.drawOval(x-rx,y-ry,x+rx,y+ry,pen);
    }

    void line(Canvas c,float x,float y,float endX,float endY,float width,int color) {
        pen.setColor(color);
        pen.setStrokeWidth(width);
        c.drawLine(x,y,endX,endY,pen);
    }

    void arc(Canvas c,float x,float y,float rx,float ry,float start,float sweep,float width,int color) {
        pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeWidth(width);
        pen.setColor(color);
        c.drawArc(x-rx,y-ry,x+rx,y+ry,start,sweep,false,pen);
        pen.setStyle(Paint.Style.FILL);
    }

    void shape(Canvas c,int tint,float... points) {
        path.rewind();
        path.moveTo(points[0],points[1]);
        for(int i=2;i<points.length;i+=2) path.lineTo(points[i],points[i+1]);
        path.close();
        pen.setColor(tint);
        c.drawPath(path,pen);
    }

    void star(Canvas c,float x,float y,float size,int tint) {
        shape(c,tint,x,y-size,x+size*.24f,y-size*.25f,x+size,y,x+size*.24f,y+size*.25f,
                x,y+size,x-size*.24f,y+size*.25f,x-size,y,x-size*.24f,y-size*.25f);
    }

    void blossom(Canvas c,float x,float y,float size,int tint) {
        c.save();
        c.translate(x,y);
        for(int i=0;i<5;i++) {
            oval(c,0,-size*.57f,size*.37f,size*.5f,tint);
            c.rotate(72);
        }
        dot(c,0,0,size*.28f,GOLD);
        c.restore();
    }

    void face(Canvas c,float x,float y,float span,int tint) {
        dot(c,x-span,y,1.45f,tint);
        dot(c,x+span,y,1.45f,tint);
        arc(c,x,y+1,2.4f,2,10,160,1.2f,tint);
    }
}
