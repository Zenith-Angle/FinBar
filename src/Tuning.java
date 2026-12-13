package local.ui.linefit;

import java.util.Arrays;

/** Compact, bounded wire format shared by the panel and SystemUI. */
final class Tuning {
    static final int WIDTH=0, HEIGHT=1, GAP=2, ROUND=3, OPACITY=4, X=5, Y=6,
            PRESS=7, SPRING=8, HOLD=9, FADE=10, IDLE=11, REVEAL=12, TINT=13, WAKE=14;
    static final int[] MIN={64,25,2,0,30,0,0,0,0,300,80,0,30,0,0};
    static final int[] MAX={148,80,10,100,100,18,7,18,100,6000,1200,100,400,6,1};
    static final int[][] PRESETS={
        {134,50,6,100,92,6,3,5,45,1750,340,0,100,0,0},
        {134,50,7,100,96,3,2,3,24,1300,420,0,130,0,1},
        {112,60,5,100,100,16,5,14,88,2200,300,15,80,1,0},
        {96,35,6,100,75,0,0,0,0,900,560,0,180,0,1}
    };
    static final String[] NAMES={"经典","灵动","浪花","极简"};
    static final String[] COLORS={"自动","海盐","落日","鸢尾","薄荷","纯黑","纯白"};
    private static final int[][] PAIRS={
        {0xff111111,0xfffafafa},{0xff005ac2,0xff72dfff},{0xffc63916,0xffff966a},
        {0xff6730c8,0xffc1a7ff},{0xff006854,0xff63f2c0},
        {0xff000000,0xff000000},{0xffffffff,0xffffffff}
    };
    final int[] a;
    Tuning(int[] source) {
        a=(source==null || source.length!=MIN.length ? PRESETS[0] : source).clone();
        for (int i=0;i<a.length;i++) a[i]=Math.min(MAX[i],Math.max(MIN[i],a[i]));
    }
    static Tuning decode(String input) {
        String[] values=input.split(",");
        if(values.length==MIN.length) {
            int[] out=new int[MIN.length];
            try {
                for(int i=0;i<out.length;i++) out[i]=Integer.parseInt(values[i]);
                return new Tuning(out);
            } catch(NumberFormatException bad) { /* fall through to known defaults */ }
        }
        return new Tuning(null);
    }
    String encode() {
        StringBuilder b=new StringBuilder();
        for(int v:a) { if(b.length()>0) b.append(','); b.append(v); }
        return b.toString();
    }
    int preset() {
        for(int i=0;i<PRESETS.length;i++) if(Arrays.equals(a,PRESETS[i])) return i;
        return -1;
    }
    int color(boolean dark) { return PAIRS[a[TINT]][dark?1:0]; }
    float spring(float seconds) {
        if(seconds>=.56f) return 0;
        float k=a[SPRING]*.01f;
        float omega=6+24*k, decay=24-13*k;
        return (float)(Math.exp(-decay*seconds)*(Math.cos(omega*seconds)
                + decay/omega*Math.sin(omega*seconds)));
    }
}
