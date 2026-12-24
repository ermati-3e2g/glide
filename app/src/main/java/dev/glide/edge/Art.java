package dev.glide.edge;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

final class Art {
    static final int INK = 0xff10171d, SURFACE = 0xff1c252d, TRACK = 0xff34424b,
            MINT = 0xff90e6d1, PEACH = 0xffffbf85, WHITE = 0xfff0f6f7, SOFT = 0xffaebfc8;

    static int dp(Context c, float value) {
        return Math.round(c.getResources().getDisplayMetrics().density * value);
    }

    static GradientDrawable round(Context c, int color, float radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(c, radius));
        bg.setColor(color);
        return bg;
    }

    static void icon(Canvas c, Paint p, boolean light, boolean muted, int color) {
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.1f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        if (light) {
            c.drawCircle(0, 0, 4.7f, p);
            for (int i = 0; i < 8; i++) {
                c.drawLine(0, 8, 0, 10.4f, p);
                c.rotate(45);
            }
        } else {
            Path path = new Path();
            path.moveTo(-10,-3); path.lineTo(-6,-3); path.lineTo(-1,-7.5f);
            path.lineTo(-1,7.5f); path.lineTo(-6,3); path.lineTo(-10,3); path.close();
            p.setStyle(Paint.Style.FILL_AND_STROKE);
            c.drawPath(path,p);
            p.setStyle(Paint.Style.STROKE);
            if (muted) {
                c.drawLine(4,-3,10,3,p); c.drawLine(4,3,10,-3,p);
            } else {
                c.drawArc(-6,-6,6,6,-44,88,false,p);
                c.drawArc(-10,-10,10,10,-44,88,false,p);
            }
        }
        p.setStyle(Paint.Style.FILL);
    }

    static final class Landscape extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean right;
        private boolean miniature;
        private Look look;
        private Meter light, volume;
        private LinearGradient sky;
        Landscape(Context c) {
            super(c);
            setBackground(round(c,SURFACE,28));
            setClipToOutline(true);
        }

        void apply(Look look, boolean right, boolean miniature) {
            this.look=look;
            this.right=right;
            this.miniature=miniature;
            light=new Meter(true,look);
            volume=new Meter(false,look);
            updateSky(getHeight());
            invalidate();
        }

        private void updateSky(int h) {
            int horizon=Look.HORIZON[look.palette];
            sky = new LinearGradient(0,0,0,Math.max(h,1),new int[]{
                    look.day?androidx.core.graphics.ColorUtils.blendARGB(horizon,0xffe0f3ff,.63f):Look.SKY[look.palette],
                    look.day?androidx.core.graphics.ColorUtils.blendARGB(horizon,0xfffff2df,.72f):horizon,
                    look.day?0xffffedca:look.color(true)},
                    new float[]{0,.56f,1},Shader.TileMode.CLAMP);
        }

        @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            if (look!=null) updateSky(h);
        }

        @Override protected void onDraw(Canvas c) {
            if (look==null) return;
            float w = getWidth(), h = getHeight();
            float unit = Math.min(w/354,h/168);
            c.save();
            if (!right) { c.translate(w,0); c.scale(-1,1); }
            p.setShader(sky);
            c.drawRect(0,0,w,h,p);
            p.setShader(null);
            for (int i=0; i<28; i++) {
                p.setColor((i%3==0 ? 0x88ffffff : 0x44ffffff));
                c.drawCircle(w*((i*43+11)%101)/101,h*((i*17+3)%43)/100,unit*(i%3==0?1:.7f),p);
            }
            p.setColor(0x24ffdda4);
            c.drawCircle(w*.31f,h*.49f,34*unit,p);
            p.setColor(look.day?0xffffefbf:look.palette==0 ? 0xffffd4a0 : look.color(true));
            c.drawCircle(w*.31f,h*.49f,25*unit,p);
            if (!look.day && look.palette==3) {
                p.setShader(sky);
                c.drawCircle(w*.31f+10*unit,h*.49f-8*unit,22*unit,p);
                p.setShader(null);
            }
            c.scale(w/354,h/168);
            hill(c,look.day?0xffb6d4ce:0xff557782,92, 64,28,108,151,191,83, 268,22,300,61,354,81);
            hill(c,look.day?0xff91bcb8:0xff345961,108, 61,71,86,129,162,101, 242,71,272,128,354,78);
            hill(c,look.day?0xff73a3a2:0xff23434c,90, 52,93,98,151,196,119, 260,98,308,100,354,111);
            hill(c,look.day?0xff527e87:0xff142c36,121, 93,169,152,141,222,133, 284,126,308,103,354,109);
            c.restore();
            if (!miniature) return;
            c.save();
            int panelWidth=look.dual()?86:49;
            c.translate(right ? w-(panelWidth+17)*unit : 17*unit, h/2-68*unit);
            c.scale(unit,unit);
            p.setColor(0xe811181f);
            float radius=look.angular()?10:25;
            c.drawRoundRect(0,0,panelWidth,136,radius,radius,p);
            c.translate(9,10);
            boolean lightFirst=look.dual()?right:look.display;
            (lightFirst?light:volume).draw(c,31,116,lightFirst?.4f:.66f,1,false);
            if (look.dual()) {
                c.translate(37,0);
                (right?volume:light).draw(c,31,116,right?.66f:.4f,1,false);
            }
            c.restore();
        }

        private void hill(Canvas c, int color, int y, int... a) {
            Path path = new Path();
            path.moveTo(0,y);
            for (int i=0;i<a.length;i+=6) path.cubicTo(a[i],a[i+1],a[i+2],a[i+3],a[i+4],a[i+5]);
            path.lineTo(354,168); path.lineTo(0,168); path.close();
            p.setColor(color);
            c.drawPath(path,p);
        }
    }
}
