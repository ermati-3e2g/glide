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
    // Positions are persisted in presets. Append new choices to each list.
    static final int STUDIO=6, KITTY=7, BOT=8, DIVER=9, CABINET=10, DECO=11;
    static final String[] CASES={"Classic","Arch","Cut","Radio","Pocket","Synth",
            "Studio","Kitty","Bot","Diver","Cabinet","Deco"};
    static final String[] PAINTS={"Auto","Ink","Plum","Ocean","Pine","Rust","Clay","Pearl",
            "Cobalt","Rose","Moss","Butter","Lagoon","Grape","Cherry","Graphite"};
    static final int[] TINTS={0xff131b23,0xff070912,0xff523968,0xff235279,0xff19594e,0xff8e4033,0xffbf8770,0xffdedbd1,
            0xff24326a,0xffffb9c4,0xff384f34,0xffffdc88,0xff103d49,0xff37214e,0xff811e49,0xff22212b};
    final int shell, tint, placement, upper, lower, speed;
    final float opacity, shellOpacity;
    final boolean pinned;
    static final int MINIMAL=0, RIPPLE=1, PALS=2, DECK=3, PIXEL=4, COMIC=5, ORBIT=6, TAPE=7, MATERIAL=8;
    static final int VINYL=9, DAISY=10, BOBA=11, KOI=12, PULSE=13, PRISM=14;
    static final int CUSTOM=3, MIN_SCALE=75, MAX_SCALE=145;
    static final String[] STYLES={"Minimal","Ripple","Pals","Hi-Fi","Arcade","Comic","Orbit","Cassette","Contour",
            "Vinyl","Daisy","Boba","Koi","Pulse","Prism"};
    static final String[] COLORS={"Dawn","Bloom","Tide","Dusk","Laser","Citrus","Frost","Lava","Matcha","Candy","Mono","Soda",
            "Disco","Honey","Taro","Reef","Plasma","Jade","Peony","Glacier"};
    static final int[] VOLUME={Art.MINT,0xffffa9ca,0xff86d7ff,0xffc6afff,0xff79ff58,0xfff4fc78,0xff9af0ff,0xffff8077,0xffc5e88d,0xffff98e4,0xffedf2f5,0xff7cf7dc,
            0xfffe729d,0xffffcd55,0xffc3a0ff,0xff54eada,0xff4fe3ff,0xff71e7ac,0xffffaec0,0xffb3edff};
    static final int[] LIGHT={Art.PEACH,0xffffdf8d,0xffb2f5ca,0xffffac91,0xffffb43e,0xffff9855,0xffb8bcff,0xffffdf78,0xffffdfb8,0xff80e8ff,0xffb6c5d0,0xffff8bb1,
            0xffffaa53,0xfffff4ce,0xffffc69c,0xffff9065,0xffff67da,0xffffd681,0xffe0f398,0xffebedff};
    static final int[] SKY={0xff293b54,0xff582e54,0xff14345b,0xff322255,0xff102e26,0xff514720,0xff142953,0xff471b32,0xff1e3933,0xff462262,0xff19232f,0xff133745,
            0xff461b41,0xff3d4327,0xff482870,0xff0c3245,0xff15104c,0xff0b342d,0xff682947,0xff23365d};
    static final int[] HORIZON={0xff7397a5,0xffb27293,0xff348ca1,0xff8167a6,0xff448963,0xffba9046,0xff718fc3,0xffc35347,0xff7e9a63,0xffae6cba,0xff778896,0xff409b9c,
            0xffe65d61,0xffc29040,0xffb884c1,0xff238992,0xff8644bc,0xff349378,0xffdc7a93,0xff7eabd2};
    static final int[] HANDLE={52,72,96};
    private static final int[] WIDTH={48,54,63};
    private static final int[] SPAN={138,171,206};
    final int style, palette, size, length, percent;
    final boolean numbers, audio, display, mute, play, skip;
    final float scale;
    record Design(String name, int style, int palette, int shell, int tint, int track) {
        void apply(SharedPreferences prefs) {
            prefs.edit().putInt(STYLE,style).putInt(PALETTE,palette).putInt(CASE,shell)
                    .putInt(PAINT,tint).putInt(BACK,track).apply();
        }

        boolean matches(Look look) {
            return style==look.style && palette==look.palette && shell==look.shell
                    && tint==look.tint && track==look.back;
        }
    }
    static final Design[] DESIGNS={
            new Design("Side A",VINYL,12,STUDIO,5,15),
            new Design("Wildflower",DAISY,13,BOT,11,10),
            new Design("Milk tea",BOBA,14,KITTY,9,13),
            new Design("Tide pool",KOI,15,DIVER,12,1),
            new Design("After hours",PULSE,16,CABINET,13,1),
            new Design("Grand hotel",PRISM,17,DECO,1,12)
    };
    Look(SharedPreferences prefs) { this(prefs,prefs.getInt(STYLE,RIPPLE)); }
    Look(SharedPreferences prefs,int style) {
        this(prefs,style,null);
    }
    Look(SharedPreferences prefs,Design design) {
        this(prefs,design.style,design);
    }
    private Look(SharedPreferences prefs,int style,Design design) {
        this.style=style;
        day=prefs.getBoolean(DAY,false);
        back=design==null?prefs.getInt(BACK,0):design.track;
        key=prefs.getInt(KEY,0);
        button=prefs.getInt(BUTTON,0);
        palette=design==null?prefs.getInt(PALETTE,0):design.palette;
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
        shell=design==null?prefs.getInt(CASE,0):design.shell;
        tint=design==null?prefs.getInt(PAINT,0):design.tint;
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
