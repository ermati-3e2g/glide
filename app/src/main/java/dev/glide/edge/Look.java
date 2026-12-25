package dev.glide.edge;

import android.content.SharedPreferences;
import android.content.res.Configuration;

final class Look {
    static final String DAY="day", BACK="railPaint", KEY="keyPaint", BUTTON="buttonShape";
    static final String FOLLOW_SYSTEM="followSystem";
    static final String HAPTICS="haptics", KEY_SCALE="buttonScale";
    static final String TRANSFER="edgeTransfer";
    static final int MIN_BUTTON=70, MAX_BUTTON=145;
    final int keyPercent;
    final boolean haptics, transfer;

    // Keep the original day flag for existing installations and saved presets.
    static boolean isDay(SharedPreferences prefs,Configuration config) {
        return prefs.getBoolean(FOLLOW_SYSTEM,false)
                ? !config.isNightModeActive() : prefs.getBoolean(DAY,false);
    }
    static final String VOLUME_INK="volumeColor", LIGHT_INK="lightColor", RAIL_ALPHA="sliderOpacity";
    final int volumeInk, lightInk;
    final float sliderOpacity;
    final boolean day;
    final int back, key, button;
    static final String STYLE="style", PALETTE="palette", SIZE="size", LENGTH="length", NUMBERS="numbers";
    static final String SCALE="scale", AUDIO="audio", DISPLAY="display";
    static final String MUTE="muteButton", PLAY="playButton", SKIP="skipButtons";
    static final String CASE="case", PAINT="paint", ALPHA="panelOpacity", SHELL="shellOpacity";
    static final String POSITION="placement", PIN="stayOpen", TOP="upperSwipe", BOTTOM="lowerSwipe", SPEED="speed";
    static final String[] SWIPES={"Volume","Brightness","Move","Off"};
    static final int FOLLOW=0, FIXED=1, FLOAT=2;
    static final String[] BUTTONS={"Round","Square","Icons","Keycap","Record","Marquee",
            "Pixel","Hex","Glass","Dial","Flower","Ticket"};
    // Positions are persisted in presets. Append new choices to each list.
    static final int CLASSIC=0, RADIO=3, POCKET=4;
    static final int STUDIO=6, KITTY=7, BOT=8, DIVER=9, CABINET=10, DECO=11;
    static final int MISSION=12, AQUARIUM=13, FORGE=14, COTTAGE=15, NOTEBOOK=16;
    static final int HIVE=17, PAGODA=18, AIRSHIP=19, BENTO=20, DENIM=21;
    static final int MARINER=22, WINDOW=23, CONCERT=24, MACHINE=25, TERMINAL=26;
    static final int GIFT=27, LAB=28, FAN=29, CAMERA=30, JUKEBOX=31;
    static final int BRASS=32, AMP=33, KIT=34, ORCHESTRA=35;
    static final int LAGOON=36, PANDA=37, POP=38, COSMOS=39, REWIND=40, ATLAS=41;
    static final int ICEBERG=42, SUNSET=43, STATION=44, ATRIUM=45;
    static final int LIBRARY=46, BARISTA=47, SONAR=48, POSTCARD=49;
    static final int HAUNTED=50, CAMPSITE=51, MAPLE=52, CANDY_SHOP=53;
    static final int PASTURE=54, WINDMILL=55, ICE_TRUCK=56, TREASURE=57;
    static final int CUCKOO=58, ARENA=59, LOTUS=60, CAVERN=61;
    static final String[] CASES={"Classic","Arch","Cut","Radio","Pocket","Synth",
            "Studio","Kitty","Bot","Diver","Cabinet","Deco",
            "Mission","Aquarium","Forge","Cottage","Notebook","Hive","Pagoda","Airship","Bento","Denim",
            "Mariner","Window","Concert","Machine","Terminal","Gift","Lab","Fan","Camera","Jukebox",
            "Brass","Amp","Kit","Orchestra","Lagoon","Panda","Pop","Cosmos","Rewind","Atlas",
            "Iceberg","Sunset","Station","Atrium","Library",
            "Barista","Sonar","Postcard","Haunted","Campsite",
            "Maple","Candy shop","Pasture","Windmill","Ice truck",
            "Treasure","Cuckoo","Arena","Lotus","Cavern"};
    static final String[] PAINTS={"Auto","Ink","Plum","Ocean","Pine","Rust","Clay","Pearl",
            "Cobalt","Rose","Moss","Butter","Lagoon","Grape","Cherry","Graphite"};
    static final int[] TINTS={0xff131b23,0xff070912,0xff523968,0xff235279,0xff19594e,0xff8e4033,0xffbf8770,0xffdedbd1,
            0xff24326a,0xffffb9c4,0xff384f34,0xffffdc88,0xff103d49,0xff37214e,0xff811e49,0xff22212b};
    final int shell, tint, placement, upper, lower, speed;
    final float opacity, shellOpacity;
    final boolean pinned;
    static final int MINIMAL=0, RIPPLE=1, PALS=2, DECK=3, PIXEL=4, COMIC=5, ORBIT=6, TAPE=7, MATERIAL=8;
    static final int VINYL=9, DAISY=10, BOBA=11, KOI=12, PULSE=13, PRISM=14;
    static final int LAUNCH=15, JELLYFISH=16, SABER=17, MUSHROOM=18, PENCIL=19;
    static final int HONEYCOMB=20, LANTERN=21, BALLOON=22, RAMEN=23, ZIPPER=24;
    static final int COMPASS=25, CLOUD=26, PIANO=27, PINBALL=28, CIRCUIT=29;
    static final int RIBBON=30, FLASK=31, SAKURA=32, FILM=33, LAVA_LAMP=34;
    static final int TROMBONE=35, GUITAR=36, DRUMS=37, VIOLIN=38;
    static final int PENGUIN=39, ROADSTER=40, METRO=41, BUTTERFLY=42;
    static final int OWL=43, LATTE=44, SUB=45, GLIDER=46;
    static final int GHOST=47, CAMPFIRE=48, FOX=49, LOLLIPOP=50;
    static final int UFO=51, KITE=52, SUNDAE=53, ANCHOR=54;
    static final int GEAR=55, BASKETBALL=56, FROG=57, CRYSTAL=58;
    static final int CUSTOM=3, MIN_SCALE=75, MAX_SCALE=145;
    static final String[] STYLES={"Minimal","Ripple","Pals","Hi-Fi","Arcade","Comic","Orbit","Cassette","Contour",
            "Vinyl","Daisy","Boba","Koi","Pulse","Prism",
            "Launch","Jellyfish","Saber","Mushroom","Pencil","Honeycomb","Lantern","Balloon","Ramen","Zipper",
            "Compass","Cloud","Piano","Pinball","Circuit","Ribbon","Flask","Sakura","Film","Lava lamp",
            "Trombone","Guitar","Drums","Violin",
            "Penguin","Roadster","Metro","Butterfly","Owl",
            "Latte","Sub","Glider","Ghost","Campfire",
            "Fox","Lollipop","UFO","Kite","Sundae",
            "Anchor","Gear","Basketball","Frog","Crystal"};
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
    // Deep accents on porcelain surfaces keep the hue pairs distinct in daylight.
    static final int[] DAY_VOLUME={
            0xff00796a,0xffb33067,0xff096da5,0xff7451ad,0xff2b7a27,0xff718000,
            0xff006d80,0xffbb3531,0xff547320,0xffa52486,0xff334657,0xff007763,
            0xffb52361,0xffa96603,0xff7843ac,0xff007571,0xff006c99,0xff007448,
            0xffb13256,0xff19658a};
    static final int[] DAY_LIGHT={
            0xffb54e18,0xff985708,0xff13784f,0xffb9492d,0xffa84b04,0xffb4450f,
            0xff5752b0,0xff8d6400,0xffa35320,0xff00728b,0xff667581,0xffba3159,
            0xffb04600,0xff773c32,0xffad4b1a,0xffb7431c,0xffaa2679,0xff995905,
            0xff587321,0xff58569e};
    static final int[] DAY_CASE={
            0xffeef3f8,0xffcbd5e4,0xffe4d6ee,0xffc1ddf1,0xffbde1d4,0xffedc8b9,0xfff3d3bd,0xfffff4df,
            0xffc3d3fd,0xffffd4df,0xffd5e4bc,0xffffe09e,0xffb8e1df,0xffd7cbfa,0xffffc4cb,0xffd5d8dd};
    static final int[] HANDLE={52,72,96};
    private static final int[] WIDTH={48,54,63};
    private static final int[] SPAN={138,171,206};
    final int style, palette, size, length, percent;
    final boolean numbers, audio, display, mute, play, skip;
    final float scale;
    record Design(String name, int style, int palette, int shell, int tint, int track) {
        void apply(SharedPreferences prefs) {
            prefs.edit().putInt(STYLE,style).putInt(PALETTE,palette).putInt(CASE,shell)
                    .putInt(PAINT,tint).putInt(BACK,track).remove(VOLUME_INK).remove(LIGHT_INK).apply();
        }

        boolean matches(Look look) {
            return style==look.style && palette==look.palette && shell==look.shell
                    && tint==look.tint && track==look.back && !look.customPalette();
        }
    }
    static final Design[] DESIGNS={
            new Design("Ice slide",PENGUIN,19,ICEBERG,3,8),
            new Design("Sunset run",ROADSTER,12,SUNSET,13,1),
            new Design("City line",METRO,5,STATION,15,1),
            new Design("Glasshouse",BUTTERFLY,18,ATRIUM,4,10),
            new Design("Night read",OWL,14,LIBRARY,2,1),
            new Design("Coffee break",LATTE,13,BARISTA,5,15),
            new Design("Deep dive",SUB,15,SONAR,12,3),
            new Design("Air mail",GLIDER,2,POSTCARD,8,1),
            new Design("Boo crew",GHOST,3,HAUNTED,13,1),
            new Design("Camp out",CAMPFIRE,7,CAMPSITE,10,4),
            new Design("Fox trail",FOX,17,MAPLE,5,1),
            new Design("Sugar rush",LOLLIPOP,9,CANDY_SHOP,14,13),
            new Design("Cow crossing",UFO,4,PASTURE,8,1),
            new Design("Tailwind",KITE,11,WINDMILL,3,12),
            new Design("Soft serve",SUNDAE,1,ICE_TRUCK,14,13),
            new Design("Gold rush",ANCHOR,13,TREASURE,12,3),
            new Design("Clockwork",GEAR,0,CUCKOO,15,1),
            new Design("Tip off",BASKETBALL,7,ARENA,8,15),
            new Design("Frog pond",FROG,8,LOTUS,4,12),
            new Design("Gem hunt",CRYSTAL,16,CAVERN,2,1),
            new Design("Mixtape",TAPE,12,REWIND,7,1),
            new Design("Stargazer",ORBIT,16,COSMOS,8,1),
            new Design("Panda pals",PALS,8,PANDA,7,4),
            new Design("High tide",RIPPLE,15,LAGOON,12,3),
            new Design("Kapow",COMIC,5,POP,2,8),
            new Design("Summit",MATERIAL,17,ATLAS,4,1),
            new Design("Quiet",MINIMAL,10,CLASSIC,15,1),
            new Design("FM stereo",DECK,4,RADIO,15,1),
            new Design("Extra life",PIXEL,9,POCKET,8,1),
            new Design("Brass band",TROMBONE,13,BRASS,3,1),
            new Design("Unplugged",GUITAR,7,AMP,5,15),
            new Design("Drum solo",DRUMS,16,KIT,13,1),
            new Design("Serenade",VIOLIN,14,ORCHESTRA,14,1),
            new Design("Lift off",LAUNCH,5,MISSION,8,1),
            new Design("Moon jelly",JELLYFISH,16,AQUARIUM,12,8),
            new Design("Star knight",SABER,4,FORGE,15,1),
            new Design("Woodland",MUSHROOM,7,COTTAGE,10,1),
            new Design("Sketchbook",PENCIL,13,NOTEBOOK,7,15),
            new Design("Honeybee",HONEYCOMB,13,HIVE,5,1),
            new Design("Night fair",LANTERN,12,PAGODA,14,1),
            new Design("Up & away",BALLOON,1,AIRSHIP,3,8),
            new Design("Lunchbox",RAMEN,7,BENTO,7,5),
            new Design("Blue jeans",ZIPPER,19,DENIM,8,3),
            new Design("True north",COMPASS,17,MARINER,12,1),
            new Design("Rain check",CLOUD,2,WINDOW,7,3),
            new Design("Recital",PIANO,12,CONCERT,1,15),
            new Design("High score",PINBALL,9,MACHINE,13,1),
            new Design("Mainframe",CIRCUIT,4,TERMINAL,10,1),
            new Design("Unwrap",RIBBON,18,GIFT,14,13),
            new Design("Alchemy",FLASK,11,LAB,8,1),
            new Design("Hanami",SAKURA,1,FAN,13,15),
            new Design("Matinee",FILM,19,CAMERA,15,1),
            new Design("Lounge",LAVA_LAMP,6,JUKEBOX,2,1),
            new Design("Side A",VINYL,12,STUDIO,5,15),
            new Design("Wildflower",DAISY,13,BOT,11,10),
            new Design("Milk tea",BOBA,14,KITTY,9,13),
            new Design("Tide pool",KOI,15,DIVER,12,1),
            new Design("After hours",PULSE,16,CABINET,13,1),
            new Design("Grand hotel",PRISM,17,DECO,1,12)
    };
    Look(SharedPreferences prefs,boolean day) { this(prefs,day,prefs.getInt(STYLE,RIPPLE)); }
    Look(SharedPreferences prefs,boolean day,int style) {
        this(prefs,day,style,null);
    }
    Look(SharedPreferences prefs,boolean day,Design design) {
        this(prefs,day,design.style,design);
    }
    private Look(SharedPreferences prefs,boolean day,int style,Design design) {
        this.style=style;
        this.day=day;
        back=design==null?prefs.getInt(BACK,0):design.track;
        key=prefs.getInt(KEY,0);
        button=prefs.getInt(BUTTON,0);
        keyPercent=Math.max(MIN_BUTTON,Math.min(MAX_BUTTON,prefs.getInt(KEY_SCALE,100)));
        haptics=prefs.getBoolean(HAPTICS,false);
        transfer=prefs.getBoolean(TRANSFER,true);
        palette=design==null?prefs.getInt(PALETTE,0):design.palette;
        volumeInk=design==null?prefs.getInt(VOLUME_INK,0):0;
        lightInk=design==null?prefs.getInt(LIGHT_INK,0):0;
        sliderOpacity=prefs.getInt(RAIL_ALPHA,100)/100f;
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
    boolean customPalette() { return volumeInk!=0 || lightInk!=0; }
    int color(boolean light) {
        int custom=light?lightInk:volumeInk;
        return custom!=0?custom:paletteColor(palette,light);
    }
    int paletteColor(int index,boolean light) {
        return day?(light?DAY_LIGHT:DAY_VOLUME)[index]:(light?LIGHT:VOLUME)[index];
    }
    int panelHeight() { return Math.round(((size==CUSTOM?171:SPAN[size])+21+(numbers?30:0))*scale); }
    int railWidth() { return size==CUSTOM?Math.round(54*scale):WIDTH[size]; }
    int handleHeight() { return HANDLE[length]; }
    boolean angular() { return style==DECK||style==PIXEL||style==TAPE; }
    boolean dual() { return audio&&display; }
    // Built-in paints use small indices. Opaque ARGB values are negative and portable across devices.
    int paintColor(int paint) { return paint<0?paint:(day?DAY_CASE:TINTS)[paint]; }
    int paintSample(String setting,int index) {
        if(index<0 || !day || KEY.equals(setting)) return index<0?index:TINTS[index];
        return BACK.equals(setting)?dayTrack(index):DAY_CASE[index];
    }
    private static int dayTrack(int paint) {
        return androidx.core.graphics.ColorUtils.blendARGB(DAY_CASE[paint],0xffffffff,.73f);
    }
    int caseColor() { return tint!=0?paintColor(tint):day?0xffeef2f5:style==DECK?0xff1a2233:TINTS[0]; }
    int track(int fallback) {
        if(back!=0) return paintSample(BACK,back);
        return day?dayTrack(0):fallback;
    }
    int keyColor() {
        if(key!=0) return key<0?key:TINTS[key];
        if(day) return 0xfff9fbff;
        return android.graphics.Color.luminance(caseColor())>.36?0xffc6d1dc:0xff303e4c;
    }
    static int contrast(int color) { return android.graphics.Color.luminance(color)>.36?Art.INK:Art.WHITE; }
    static int readable(int ink,int surface) {
        float fg=android.graphics.Color.luminance(ink)+.05f;
        float bg=android.graphics.Color.luminance(surface)+.05f;
        if(Math.max(fg,bg)>=Math.min(fg,bg)*3.5f) return ink;
        return bg>.25f?Art.INK:Art.WHITE;
    }
    boolean device() { return shell>=3; }
    static String axis(boolean landscape,boolean horizontal) {
        return (landscape?"wide":"tall")+(horizontal?"PanelX":"PanelY");
    }
    int buttons() { return (mute?1:0)+(play?1:0)+(skip?2:0); }
}
