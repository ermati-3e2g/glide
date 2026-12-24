package dev.glide.edge;

import android.content.SharedPreferences;

final class Look {
    static final String DAY="day", BACK="railPaint", KEY="keyPaint", BUTTON="buttonShape";
    final boolean day;
    final int back, key, button;
    static final String STYLE="style", PALETTE="palette", SIZE="size", LENGTH="length", NUMBERS="numbers";
    static final String SCALE="scale", AUDIO="audio", DISPLAY="display";
    static final String MUTE="muteButton", PLAY="playButton", SKIP="skipButtons";
    static final String CASE="case", PAINT="paint", ALPHA="panelOpacity", SHELL="shellOpacity";
    static final String POSITION="placement", PIN="stayOpen", TOP="upperSwipe", BOTTOM="lowerSwipe", SPEED="speed";
    static final String[] SWIPES={"Volume","Brightness","Move","Off"};
    static final int FOLLOW=0, FIXED=1, FLOAT=2;
    static final String[] CASES={"Classic","Arch","Cut","Radio","Pocket","Synth"};
    static final String[] PAINTS={"Auto","Ink","Plum","Ocean","Pine","Rust","Clay","Pearl"};
    static final int[] TINTS={0xff131b23,0xff070912,0xff523968,0xff235279,0xff19594e,0xff8e4033,0xffbf8770,0xffdedbd1};
    final int shell, tint, placement, upper, lower, speed;
    final float opacity, shellOpacity;
    final boolean pinned;
    static final int MINIMAL=0, RIPPLE=1, PALS=2, DECK=3, PIXEL=4, COMIC=5, ORBIT=6, TAPE=7, MATERIAL=8;
    static final int CUSTOM=3, MIN_SCALE=75, MAX_SCALE=145;
    static final String[] STYLES={"Minimal","Ripple","Pals","Hi-Fi","Arcade","Comic","Orbit","Cassette","Contour"};
    static final String[] COLORS={"Dawn","Bloom","Tide","Dusk","Laser","Citrus","Frost","Lava","Matcha","Candy","Mono","Soda"};
    static final int[] VOLUME={Art.MINT,0xffffa9ca,0xff86d7ff,0xffc6afff,0xff79ff58,0xfff4fc78,0xff9af0ff,0xffff8077,0xffc5e88d,0xffff98e4,0xffedf2f5,0xff7cf7dc};
    static final int[] LIGHT={Art.PEACH,0xffffdf8d,0xffb2f5ca,0xffffac91,0xffffb43e,0xffff9855,0xffb8bcff,0xffffdf78,0xffffdfb8,0xff80e8ff,0xffb6c5d0,0xffff8bb1};
    static final int[] SKY={0xff293b54,0xff582e54,0xff14345b,0xff322255,0xff102e26,0xff514720,0xff142953,0xff471b32,0xff1e3933,0xff462262,0xff19232f,0xff133745};
    static final int[] HORIZON={0xff7397a5,0xffb27293,0xff348ca1,0xff8167a6,0xff448963,0xffba9046,0xff718fc3,0xffc35347,0xff7e9a63,0xffae6cba,0xff778896,0xff409b9c};
    static final int[] HANDLE={52,72,96};
    private static final int[] WIDTH={48,54,63};
    private static final int[] SPAN={138,171,206};
    final int style, palette, size, length, percent;
    final boolean numbers, audio, display, mute, play, skip;
    final float scale;
    Look(SharedPreferences prefs) { this(prefs,prefs.getInt(STYLE,RIPPLE)); }
    Look(SharedPreferences prefs,int style) {
        this.style=style;
        day=prefs.getBoolean(DAY,false);
        back=prefs.getInt(BACK,0);
        key=prefs.getInt(KEY,0);
        button=prefs.getInt(BUTTON,0);
        palette=prefs.getInt(PALETTE,0);
        size=prefs.getInt(SIZE,1);
        length=prefs.getInt(LENGTH,1);
        numbers=prefs.getBoolean(NUMBERS,true);
        percent=Math.max(MIN_SCALE,Math.min(MAX_SCALE,prefs.getInt(SCALE,100)));
        scale=size==CUSTOM?percent/100f:1;
        display=prefs.getBoolean(DISPLAY,true);
        audio=prefs.getBoolean(AUDIO,true)||!display;
        mute=prefs.getBoolean(MUTE,false);
        play=prefs.getBoolean(PLAY,false);
        skip=prefs.getBoolean(SKIP,false);
        shell=prefs.getInt(CASE,0);
        tint=prefs.getInt(PAINT,0);
        opacity=prefs.getInt(ALPHA,100)/100f;
        shellOpacity=prefs.getInt(SHELL,100)/100f;
        placement=prefs.getInt(POSITION,FOLLOW);
        pinned=placement==FLOAT && prefs.getBoolean(PIN,false);
        upper=prefs.getInt(TOP,0);
        lower=prefs.getInt(BOTTOM,1);
        speed=prefs.getInt(SPEED,100);
    }
    int color(boolean light) { return light ? LIGHT[palette] : VOLUME[palette]; }
    int panelHeight() { return Math.round(((size==CUSTOM?171:SPAN[size])+21+(numbers?30:0))*scale); }
    int railWidth() { return size==CUSTOM?Math.round(54*scale):WIDTH[size]; }
    int handleHeight() { return HANDLE[length]; }
    boolean angular() { return style==DECK||style==PIXEL||style==TAPE; }
    boolean dual() { return audio&&display; }
    int caseColor() { return tint!=0?TINTS[tint]:day?0xffeef2f5:style==DECK?0xff1a2233:TINTS[0]; }
    int track(int fallback) {
        if(back!=0) return TINTS[back];
        return day?0xffd1dbe3:fallback;
    }
    int keyColor() {
        if(key!=0) return TINTS[key];
        return android.graphics.Color.luminance(caseColor())>.36?0xffc6d1dc:0xff303e4c;
    }
    static int contrast(int color) { return android.graphics.Color.luminance(color)>.36?Art.INK:Art.WHITE; }
    boolean device() { return shell>=3; }
    static String axis(boolean landscape,boolean horizontal) {
        return (landscape?"wide":"tall")+(horizontal?"PanelX":"PanelY");
    }
    int buttons() { return (mute?1:0)+(play?1:0)+(skip?2:0); }
}
