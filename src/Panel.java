package local.ui.linefit;

import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import static local.ui.linefit.Tuning.*;
import static android.view.ViewGroup.LayoutParams.*;

public final class Panel extends Activity {
    private static final String[] LABEL={"宽度","厚度","底部距离","圆角","不透明度","左右跟随",
            "上滑高度","按压收缩","回弹力度","停留时间","淡出时长","静置可见度","显现时长"};
    private static final String[] TABS={"外观","手感","显隐","配色"};
    private static final int[][] GROUPS={{WIDTH,HEIGHT,GAP,ROUND,OPACITY},{X,Y,PRESS,SPRING},
            {HOLD,FADE,IDLE,REVEAL},{}};
    private int bg,ink,muted,card,blue,soft;
    private Tuning t;
    private SharedPreferences prefs;
    private LinearLayout content,edit;
    private TextView status,hint;
    private final TextView[] styles=new TextView[4],tabs=new TextView[4];
    private int page,seq,tries;
    private boolean night;
    private Pond pond;
    private final Handler h=new Handler(Looper.getMainLooper());

    int dp(float n){ return Math.round(n*getResources().getDisplayMetrics().density); }
    LinearLayout group(boolean row) {
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(row?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        if(row) l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    GradientDrawable box(int color,int r) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(r)); return d;
    }
    TextView text(String s,int size,int color,boolean bold) {
        TextView v=new TextView(this);
        v.setText(s); v.setTextSize(size); v.setTextColor(color);
        v.setGravity(Gravity.CENTER_VERTICAL);
        if(bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }
    TextView button(String s,View.OnClickListener action) {
        TextView b=text(s,14,blue,true); b.setMinHeight(dp(48)); b.setGravity(Gravity.CENTER);
        b.setOnClickListener(action); b.setFocusable(true); b.setPadding(dp(4),0,dp(4),0);
        b.setForeground(new RippleDrawable(ColorStateList.valueOf(0x20234dea),null,box(-1,16)));
        return b;
    }
    void rowItem(LinearLayout row,View v) {
        row.addView(v,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
    }
    void place(LinearLayout parent,View v,int gap) {
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT);
        lp.topMargin=dp(gap); parent.addView(v,lp);
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs=Palette.prefs(this);
        t=Tuning.decode(prefs.getString(Palette.CURRENT,""));
        night=(getResources().getConfiguration().uiMode&48)==32;
        if(state!=null) { page=state.getInt("page"); night=state.getBoolean("night"); }
        layout();
    }
    @Override protected void onSaveInstanceState(Bundle b){
        b.putInt("page",page); b.putBoolean("night",night); super.onSaveInstanceState(b);
    }
    void layout() {
        bg=night?0xff0d1426:0xfff2f5fb;
        ink=night?0xfff2f5ff:0xff111d38;
        muted=night?0xffaabbd9:0xff566680;
        card=night?0xff19253d:0xffffffff;
        blue=night?0xff94bbff:0xff214fd8;
        soft=night?0xff253d6b:0xffe4edff;
        int flags=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS |
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        getWindow().getDecorView().getWindowInsetsController().setSystemBarsAppearance(night?0:flags,flags);
        ScrollView scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false); scroll.setBackgroundColor(bg);
        content=group(false); scroll.addView(content);
        scroll.setOnApplyWindowInsetsListener((v,i)->{
            Insets pad=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            int margin=Math.max(dp(18),(getResources().getDisplayMetrics().widthPixels-dp(520))/2);
            content.setPadding(margin+pad.left,pad.top+dp(8),margin+pad.right,pad.bottom+dp(30));
            return i;
        });
        LinearLayout head=group(true);
        ImageView icon=new ImageView(this); icon.setImageResource(R.mipmap.fin);
        head.addView(icon,dp(42),dp(42));
        LinearLayout title=group(false); title.setPadding(dp(10),0,0,0);
        title.addView(text("摸鱼条",23,ink,true));
        status=text("FinBar  ·  正在连接",12,muted,false); title.addView(status);
        rowItem(head,title);
        TextView theme=button(night?"日间":"夜间",v->{night=!night; layout(); check();});
        theme.setMinWidth(dp(56)); head.addView(theme);
        TextView help=button("帮助",v->help()); help.setMinWidth(dp(52)); head.addView(help);
        place(content,head,0);
        FrameLayout hero=new FrameLayout(this);
        hero.setBackground(box(soft,26)); hero.setClipToOutline(true);
        ImageView waves=new ImageView(this);
        waves.setScaleType(ImageView.ScaleType.CENTER_CROP);
        waves.setImageResource(night?R.drawable.moon:R.drawable.surf);
        hero.addView(waves,MATCH_PARENT,dp(168));
        pond=new Pond(this); hero.addView(pond,MATCH_PARENT,dp(168));
        TextView guide=text("拖动试手感  ·  轻点看淡出",12,0xfff1f6ff,false);
        guide.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams gl=new FrameLayout.LayoutParams(MATCH_PARENT,dp(28),Gravity.BOTTOM);
        gl.bottomMargin=dp(25); hero.addView(guide,gl);
        place(content,hero,16);
        LinearLayout choices=group(true); choices.setBackground(box(card,18));
        choices.setPadding(dp(4),dp(4),dp(4),dp(4));
        for(int i=0;i<4;i++) {
            int j=i;
            styles[i]=button(NAMES[i],v->replace(new Tuning(PRESETS[j])));
            rowItem(choices,styles[i]);
        }
        place(content,choices,14);
        hint=text("",13,muted,false); hint.setGravity(Gravity.CENTER); place(content,hint,9);
        LinearLayout bar=group(true);
        for(int i=0;i<4;i++) {
            int j=i; tabs[i]=button(TABS[i],v->{page=j; controls();});
            rowItem(bar,tabs[i]);
        }
        place(content,bar,10);
        edit=group(false); edit.setPadding(dp(18),dp(14),dp(18),dp(8));
        edit.setBackground(box(card,24)); place(content,edit,9);
        TextView sample=button("进入全屏试色   ↗",v->startActivity(new Intent(this,Sample.class)));
        sample.setTextColor(0xffffffff); sample.setBackground(box(0xff2753df,18));
        place(content,sample,16);
        LinearLayout tools=group(true);
        rowItem(tools,button("保存方案",v->slots(true)));
        rowItem(tools,button("我的方案",v->slots(false)));
        rowItem(tools,button("撤销",v->{
            if(!prefs.contains("previous")) toast("还没有上一步");
            else replace(Tuning.decode(prefs.getString("previous","")));
        }));
        place(content,tools,8);
        TextView foot=text("FinBar   /   1.1.0      ·      选择「经典」恢复默认",12,muted,false);
        foot.setGravity(Gravity.CENTER); place(content,foot,10);
        setContentView(scroll); controls(); refresh();
    }
    void toast(String message){ Toast.makeText(this,message,Toast.LENGTH_SHORT).show(); }
    void help(){
        new AlertDialog.Builder(this).setTitle("摸鱼条   /   FinBar 1.1.0")
            .setMessage("支持小米 14（houji）· Android 16。其他设备可在海面预览。\n\n首次使用请在 LSPosed 仅勾选系统界面，打开系统手势提示线，然后重启。\n\n面板会自动保存。系统已同步表示系统界面已接收参数。实际宽度、位移和底距受导航区域限制。\n\n轻点海面播放显隐，按住拖动可试回弹。日间和夜间只改变面板。要恢复出厂手势线，停用模块后重启。")
            .setPositiveButton("知道了",null).show();
    }
    void slots(boolean save){
        String[] names=new String[5];
        for(int i=0;i<5;i++) {
            String key="slot"+i;
            names[i]="方案 "+(i+1)+"    "+(prefs.contains(key)?prefs.getString(key+"name","已保存"):"空");
        }
        new AlertDialog.Builder(this).setTitle(save?"保存到本机":"载入方案").setItems(names,(d,i)->{
            String key="slot"+i;
            if(!save) {
                if(prefs.contains(key)) replace(Tuning.decode(prefs.getString(key,"")));
                else toast("这里还没有方案");
                return;
            }
            EditText label=new EditText(this);
            label.setSingleLine(true); label.setHint("给手感起个名字");
            label.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(20)});
            new AlertDialog.Builder(this).setTitle(prefs.contains(key)?"覆盖 "+names[i]+"？":"方案 "+(i+1))
                .setView(label).setNegativeButton("取消",null).setPositiveButton("保存",(a,b)->{
                    String n=label.getText().toString().trim();
                    prefs.edit().putString(key,t.encode()).putString(key+"name",n.isEmpty()?"已保存":n).apply();
                    toast("已保存到方案 "+(i+1));
                }).show();
        }).show();
    }
    void mark(TextView b,boolean selected,boolean filled) {
        b.setSelected(selected);
        b.setBackground(box(selected?(filled?0xff2856e0:soft):Color.TRANSPARENT,14));
        b.setTextColor(selected?(filled?Color.WHITE:blue):muted);
    }
    void refresh() {
        int n=t.preset();
        for(int i=0;i<4;i++) mark(styles[i],i==n,true);
        String[] notes={"均衡回弹，闲时隐去","轻轻回弹，仅从底边唤醒","跟随更远，留下淡淡的蓝","安静纤细，仅从底边唤醒"};
        hint.setText(n<0?"自定义   ·   "+t.a[WIDTH]+" × "+value(HEIGHT)+"   ·   "+COLORS[t.a[TINT]]:notes[n]);
        pond.showBar();
    }
    void remember(){prefs.edit().putString("previous",t.encode()).apply();}
    void replace(Tuning next) {
        if(!next.encode().equals(t.encode())) remember();
        t=next; controls(); change();
    }
    void change() {
        refresh();
        h.removeCallbacks(write);
        h.postDelayed(write,65);
    }
    private final Runnable write=this::commit;
    void commit() {
        h.removeCallbacks(write);
        seq=(int)SystemClock.elapsedRealtime();
        prefs.edit().putString(Palette.CURRENT,t.encode()).putInt("seq",seq).apply();
        check();
    }
    void check() {
        tries=0; h.removeCallbacks(poll);
        Palette.notifyPanel(this);
        h.postDelayed(poll,160);
    }
    private final Runnable poll=new Runnable() {
        public void run() {
            if(seq!=0 && Palette.received==seq) status.setText("FinBar  ·  系统已同步");
            else if(++tries<8) h.postDelayed(this,200);
            else status.setText("FinBar  ·  仅本机预览");
        }
    };
    @Override protected void onResume(){ super.onResume(); commit(); }
    @Override protected void onPause(){ if(h.hasCallbacks(write)) commit(); h.removeCallbacks(poll); super.onPause(); }
    String value(int id) {
        int n=t.a[id];
        if(id==HEIGHT) return n/10+"."+n%10+" dp";
        if(id==WIDTH||id==GAP||id==X||id==Y) return n+" dp";
        if(id==HOLD||id==FADE||id==REVEAL) return n+" ms";
        return n+"%";
    }
    void controls() {
        edit.removeAllViews();
        for(int i=0;i<4;i++) mark(tabs[i],i==page,false);
        if(page==2) {
            LinearLayout wake=group(true);
            for(int i=0;i<2;i++) {
                int j=i;
                TextView b=button(i==0?"触屏唤醒":"仅底边唤醒",v->select(WAKE,j));
                mark(b,t.a[WAKE]==i,false); rowItem(wake,b);
            }
            place(edit,wake,0);
        }
        for(int id:GROUPS[page]) slider(id);
        if(page==3) {
            for(int i=0;i<COLORS.length;i++) {
                int j=i;
                LinearLayout row=group(true);
                TextView label=button(COLORS[i]+(t.a[TINT]==i?"    ✓":""),v->select(TINT,j));
                label.setGravity(Gravity.CENTER_VERTICAL); rowItem(row,label);
                Tuning sample=new Tuning(t.a); sample.a[TINT]=i;
                for(boolean dark:new boolean[]{false,true}){
                    FrameLayout chip=new FrameLayout(this); chip.setBackground(box(dark?0xff13213c:0xffe7edfa,12));
                    View line=new View(this); line.setBackground(box(sample.color(dark),4));
                    chip.addView(line,new FrameLayout.LayoutParams(dp(46),dp(5),Gravity.CENTER));
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(70),dp(32));
                    lp.leftMargin=dp(5); row.addView(chip,lp);
                }
                row.setOnClickListener(v->select(TINT,j)); place(edit,row,0);
            }
        }
        String[] info={"数值以 dp 为单位，超出系统空间时自动收窄。","横条跟随手指，系统手势判定保持原样。","静置可见度设为 100% 可常显，设为 0% 可完全隐去。","左边为浅底，右边为深底。纯黑和纯白固定颜色，部分背景下可能看不清。"};
        TextView tip=text(info[page],12,muted,false); tip.setPadding(0,0,0,dp(9)); place(edit,tip,5);
    }
    void select(int id,int n){ Tuning next=new Tuning(t.a); next.a[id]=n; replace(next); }
    void slider(int id) {
        LinearLayout head=group(true); rowItem(head,text(LABEL[id],15,ink,true));
        TextView number=text(value(id),14,blue,true); head.addView(number);
        place(edit,head,6);
        SeekBar slider=new SeekBar(this);
        slider.setMin(MIN[id]); slider.setMax(MAX[id]); slider.setProgress(t.a[id]);
        slider.setContentDescription(LABEL[id]); slider.setStateDescription(value(id));
        slider.setThumbTintList(ColorStateList.valueOf(blue));
        slider.setProgressTintList(ColorStateList.valueOf(blue));
        slider.setProgressBackgroundTintList(ColorStateList.valueOf(night?0xff415275:0xffd4dff5));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar s){remember();}
            public void onStopTrackingTouch(SeekBar s){commit();}
            public void onProgressChanged(SeekBar s,int n,boolean user){
                if(!user) return;
                t.a[id]=n; number.setText(value(id)); slider.setStateDescription(value(id)); change();
            }
        });
        edit.addView(slider,MATCH_PARENT,dp(48));
    }

    private final class Pond extends View {
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float x0,y0,dx,dy;
        long start,end;
        boolean down;
        Pond(Context context){
            super(context); setContentDescription("手势线预览，按住可拖动");
            setFocusable(true); setClickable(true);
        }
        void showBar(){ down=false; dx=dy=0; end=SystemClock.uptimeMillis(); invalidate(); }
        @Override public boolean performClick(){ super.performClick(); showBar(); return true; }
        @Override public boolean onTouchEvent(MotionEvent e){
            switch(e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    getParent().requestDisallowInterceptTouchEvent(true);
                    x0=e.getX(); y0=e.getY(); down=true; dx=dy=0; start=SystemClock.uptimeMillis(); break;
                case MotionEvent.ACTION_MOVE:
                    dx=(float)Math.tanh((e.getX()-x0)/dp(65));
                    dy=(float)Math.tanh(Math.max(0,y0-e.getY())/dp(42));break;
                default:
                    down=false; end=SystemClock.uptimeMillis();
                    getParent().requestDisallowInterceptTouchEvent(false);
            }
            invalidate(); return true;
        }
        @Override protected void onDraw(Canvas canvas){
            int[] a=t.a;
            long now=SystemClock.uptimeMillis(), ms=now-end;
            boolean motion=android.animation.ValueAnimator.areAnimatorsEnabled();
            float k=!motion?0:down?Math.min(1,(now-start)/90f):t.spring(ms/1000f);
            float factor=1;
            if(!down && ms>a[HOLD]) factor=1-(1-a[IDLE]*.01f)*(motion?Math.min(1,(ms-a[HOLD])/(float)a[FADE]):1);
            float w=dp(a[WIDTH])*(1-k*a[PRESS]*.01f);
            float ht=dp(a[HEIGHT]*.1f+k*.09f*a[PRESS]);
            float cx=getWidth()/2f+dx*dp(a[Tuning.X])*k;
            float bottom=getHeight()-dp(a[GAP]+3+dy*a[Tuning.Y]*k);
            float r=ht*a[ROUND]*.005f;
            p.setColor(t.color(true)); p.setAlpha(Math.round(2.55f*a[OPACITY]*factor));
            canvas.drawRoundRect(cx-w/2,bottom-ht,cx+w/2,bottom,r,r,p);
            if(down){ if(motion && now-start<90) postInvalidateOnAnimation(); }
            else if(ms<560 && motion) postInvalidateOnAnimation();
            else if(ms<a[HOLD]) postInvalidateDelayed(a[HOLD]-ms+1);
            else if(ms<a[HOLD]+a[FADE] && motion) postInvalidateOnAnimation();
        }
    }
}
