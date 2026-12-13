package local.ui.linefit;

import static local.ui.linefit.Tuning.*;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.CompositionSamplingListener;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.view.InputEvent;
import android.view.MotionEvent;
import android.view.View;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class LineFit implements IXposedHookLoadPackage {
    private static final String TARGET = "com.android.systemui";
    private static final String HANDLE = TARGET + ".navigationbar.gestural.NavigationHandle";
    private static final String RECEIVER = "com.android.wm.shell.multitasking.miuimultiwinswitch."
            + "miuiwindowdecor.MulWinSwitchEventController$EventReceiver";
    private Field ink;
    private Motion motion;
    private volatile boolean failed;

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (!TARGET.equals(p.packageName) || !TARGET.equals(p.processName)
                || Process.myUid() != 1000 || Build.VERSION.SDK_INT != 36
                || !"houji".equals(Build.DEVICE)) return;
        try {
            Class<?> type = p.classLoader.loadClass(HANDLE);
            ink = type.getDeclaredField("mPaint");
            if (ink.getType() != Paint.class) return;
            ink.setAccessible(true);
            motion = new Motion();
            XposedHelpers.findAndHookMethod(RECEIVER, p.classLoader, "onInputEvent", InputEvent.class,
                    new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam event) {
                    if (failed || !(event.args[0] instanceof MotionEvent)) return;
                    try { motion.observe((MotionEvent) event.args[0]); }
                    catch (Throwable ex) { failed = true; motion.restore(); }
                }
            });
            XposedHelpers.findAndHookMethod(type, "onDraw", Canvas.class, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam draw) {
                    if (failed || draw.thisObject.getClass() != type
                            || Looper.myLooper() != Looper.getMainLooper()) return;
                    try {
                        if (motion.render((View) draw.thisObject, (Canvas) draw.args[0],
                                (Paint) ink.get(draw.thisObject))) draw.setResult(null);
                    } catch (Throwable ex) { failed = true; }
                }
            });
        } catch (Throwable unsupported) { failed = true; }
    }

    private static final class Motion {
        private final Handler main = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private WeakReference<View> current = new WeakReference<>(null);
        private final int[] location = new int[2];
        private volatile boolean dragging;
        private boolean responsive;
        private float startX, startY, offset, lift, force, alpha = 1;
        private float fromX, fromY, fromForce, fromAlpha;
        private long change, release, reveal, fadeAt;
        private Tuning profile=new Tuning(null);
        private Sync sync;
        private void apply(Tuning settings) {
            profile=settings;
            long now=SystemClock.uptimeMillis();
            finish(now);
            offset=lift=force=0;
            release=0;
            responsive=true;
            fromAlpha=alpha=1;
            reveal=now;
            schedule(now);
            fade.run();
        }
        private Tone tone;
        private boolean unsupported;

        // SurfaceFlinger returns one luminance value, never the application buffer.
        private final class Tone extends CompositionSamplingListener {
            final Rect area = new Rect();
            boolean active;
            int color;
            Tone() { super(main::post); }
            @Override public void onSampleCollected(float luma) {
                if (!active || !Float.isFinite(luma)) return;
                int shade = luma < .42f ? 0xfffafafa : luma > .56f ? 0xff111111
                        : color != 0 ? color : luma < .49f ? 0xfffafafa : 0xff111111;
                if (color != shade) {
                    color = shade;
                    fade.run();
                }
            }
            void start(int x, int y, int width, int height) {
                if (active && area.left == x && area.top == y && area.width() == width) return;
                stop();
                area.set(x,y,x+width,y+height);
                register(this,0,null,area);
                active = true;
            }
            void stop() {
                if (active) {
                    active = false;
                    unregister(this);
                }
            }
        }
        private final Runnable pauseTone = () -> {
            try { if (tone != null) tone.stop(); } catch (Throwable ex) { unsupported = true; }
        };

        private int contrast(float d, int w, int h, Paint fallback) {
            if (!unsupported) {
                try {
                    if (tone == null) tone = new Tone();
                    int half = Math.round(54*d);
                    tone.start(location[0]+w/2-half,location[1]+h-Math.round(16*d),
                            half*2, Math.max(1,Math.round(4*d)));
                    if (tone.color != 0) return tone.color;
                } catch (Throwable ex) { unsupported = true; }
            }
            return (fallback.getColor() & 255) < 128 ? 0xff111111 : 0xfffafafa;
        }

        void restore() {
            main.post(() -> { View v = current.get(); if (v != null) v.invalidate(); });
        }

        // Use the existing shell callback. Do not consume, retain or forward events.
        void observe(MotionEvent e) {
            if (!e.isFromSource(android.view.InputDevice.SOURCE_TOUCHSCREEN)) return;
            int action = e.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && !dragging) return;
            float x = e.getRawX(), y = e.getRawY();
            if (Looper.myLooper() == main.getLooper()) update(action,x,y);
            else main.post(() -> update(action,x,y));
        }

        private final Runnable timeout = () -> finish(SystemClock.uptimeMillis());
        private final Runnable fade = () -> {
            View v = current.get();
            if (v != null && v.isAttachedToWindow()) v.invalidate();
        };
        private void schedule(long now) {
            main.removeCallbacks(fade);
            fadeAt = now + profile.a[HOLD];
            main.postAtTime(fade, fadeAt);
            main.removeCallbacks(pauseTone);
            if (profile.a[IDLE]==0) main.postAtTime(pauseTone, fadeAt+profile.a[FADE]+80);
        }
        private void finish(long now) {
            if (!dragging) return;
            dragging = false;
            main.removeCallbacks(timeout);
            fromX = offset;
            fromY = lift;
            fromForce = force;
            release = now;
            schedule(now);
            fade.run();
        }
        private void update(int action, float x, float y) {
            View v = current.get();
            if (v == null || !v.isAttachedToWindow()) return;
            long now = SystemClock.uptimeMillis();
            float d = v.getResources().getDisplayMetrics().density;
            if (action == MotionEvent.ACTION_DOWN) {
                if(profile.a[WAKE]==1 && y < location[1]-12*d) return;
                finish(now);
                responsive = true;
                fromAlpha = alpha;
                reveal = now;
                schedule(now);
                if (y >= location[1] - 12*d && y <= location[1]+v.getHeight()+d) {
                    dragging = true;
                    startX = x;
                    startY = y;
                    change = now;
                    main.removeCallbacks(fade);
                    main.removeCallbacks(pauseTone);
                    main.postDelayed(timeout, 2600);
                }
            } else if (dragging && action == MotionEvent.ACTION_MOVE) {
                offset = profile.a[X] * (float)Math.tanh((x-startX)/(65*d));
                lift = profile.a[Y] * (float)Math.tanh(Math.max(0,startY-y)/(42*d));
            } else if (action != MotionEvent.ACTION_MOVE) finish(now);
            v.invalidate();
        }

        private static float ease(long t, int duration) {
            float p = Math.max(0, Math.min(1, (float)t/duration));
            return p*p*(3-2*p);
        }
        boolean render(View v, Canvas c, Paint original) {
            float d = v.getResources().getDisplayMetrics().density;
            int w = v.getWidth(), h = v.getHeight();
            if (original == null || w < 90*d || h < 10*d || w <= h
                    || v.getDisplay() == null || v.getDisplay().getDisplayId() != 0) return false;
            long now = SystemClock.uptimeMillis();
            if (current.get() != v) {
                current = new WeakReference<>(v);
                main.removeCallbacks(timeout);
                dragging = false;
                release = reveal = 0;
                offset = lift = force = 0;
                alpha = 1;
                if (responsive) schedule(now);
                v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    public void onViewAttachedToWindow(View view) {}
                    public void onViewDetachedFromWindow(View view) {
                        view.removeOnAttachStateChangeListener(this);
                        if(current.get()==view) {
                            current.clear();
                            main.removeCallbacks(timeout);
                            dragging=false;
                            pauseTone.run();
                        }
                    }
                });
            }
            if(sync==null) sync=new Sync(v.getContext(), this::apply);
            v.getLocationOnScreen(location);
            boolean animate = ValueAnimator.areAnimatorsEnabled();
            boolean next = false;
            if (dragging) {
                force = ease(now-change, 90);
                next = force < 1;
            } else if (release != 0) {
                float t = (now-release)/1000f;
                float scale = profile.spring(t);
                offset = fromX*scale;
                lift = fromY*scale;
                force = fromForce*scale;
                if (scale == 0) release = 0;
                else next = true;
            }
            if (responsive) {
                if (!dragging && now >= fadeAt) {
                    float floor=profile.a[IDLE]*.01f;
                    alpha=animate ? 1-(1-floor)*ease(now-fadeAt,profile.a[FADE]) : floor;
                    next |= floor<1 && now-fadeAt<profile.a[FADE];
                } else {
                    alpha = animate ? fromAlpha+(1-fromAlpha)*ease(now-reveal,profile.a[REVEAL]) : 1;
                    next |= now-reveal<profile.a[REVEAL];
                }
            }
            if (next && animate) v.postInvalidateOnAnimation();
            if (alpha <= .0001f && !next) {
                pauseTone.run();
                return true;
            }
            float press = animate ? force : 0;
            int[] a=profile.a;
            float width=Math.min(w,a[WIDTH]*d)*(1-.01f*a[PRESS]*press);
            float height=Math.min(h,(a[HEIGHT]*.1f+.09f*a[PRESS]*press)*d);
            float dx=Math.max(0,(w-width)/2);
            float mid=w*.5f+(animate ? Math.min(dx,Math.max(-dx,offset*d)) : 0);
            float bottom=Math.max(height,h-(a[GAP]+(animate ? lift : 0))*d);
            int color=responsive ? contrast(d,w,h,original) : original.getColor();
            paint.setColor(profile.color((color&255)>127));
            paint.setAlpha(Math.round(2.55f*a[OPACITY]*alpha));
            float r=height*a[ROUND]*.005f;
            c.drawRoundRect(mid-width/2,bottom-height,mid+width/2,bottom,r,r,paint);
            return true;
        }
    }
}
