package dev.glide.edge;

import android.content.Context;
import static dev.glide.edge.Art.dp;

// Pixel sizes shared by the preview, overlay and position map.
final class PanelLayout {
    final int width,height,head,foot,pad,grip,gap,rail,tracks;
    final int cell,icon,columns,rows,spacing;
    final boolean side;
    final float decorationScale;

    PanelLayout(Context c,Look look,int available,int maxWidth) {
        int count=look.buttons();
        grip=look.placement==Look.FLOAT?dp(c,36):0;
        // On short displays reserve space for the rails before sizing the end caps.
        int reserve=dp(c,118+(look.numbers?30*look.scale:0));
        decorationScale=look.device()?Math.min(look.scale,
                Math.max(.65f,(available-grip-reserve)/(float)dp(c,80))):look.scale;
        pad=dp(c,12*decorationScale);
        gap=dp(c,10*look.scale);
        head=dp(c,(look.device()?29:look.shell==1?10:0)*decorationScale);
        foot=dp(c,(look.device()?(look.shell==Look.RADIO?22:30):0)*decorationScale);
        rail=dp(c,Math.max(48,look.railWidth()));
        tracks=look.dual()?rail*2+gap:rail;
        int trim=dp(c,9*decorationScale)+pad+head+foot+grip;
        int maxIcon=(available-trim)/(count>2?2:1);
        icon=Math.min(dp(c,48*look.keyPercent/100f),Math.max(dp(c,48),maxIcon));
        cell=Math.max(dp(c,48),icon);
        spacing=count==0?0:dp(c,8);
        int base=dp(c,look.panelHeight())+head+foot+grip;
        int across=Math.max(1,Math.min(count,(maxWidth-2*pad)/cell));
        // Keep four buttons in a compact block instead of stretching the artwork.
        if(count==4 && across>=2) across=2;
        int below=(count+across-1)/across;
        int sideCols=Math.min(Math.min(2,count),(maxWidth-2*pad-tracks-spacing)/cell);
        if(count<=3 && count*cell+trim<=available && sideCols>0) sideCols=1;
        int sideRows=sideCols>0?(count+sideCols-1)/sideCols:0;
        side=count>0 && base+spacing+below*cell>available && sideCols>0
                && sideRows*cell+trim<=available;
        columns=side?sideCols:across;
        rows=side?sideRows:below;
        int gridWidth=columns*cell;
        int content=side?tracks+spacing+gridWidth:Math.max(tracks,gridWidth);
        // Leave room for the end caps even if there's only one rail and no buttons.
        int minimum=look.device()?Math.min(maxWidth,dp(c,118*decorationScale)):0;
        width=Math.max(minimum,2*pad+content);
        height=Math.min(available,side?Math.max(base,trim+rows*cell):base+spacing+rows*cell);
    }
}
