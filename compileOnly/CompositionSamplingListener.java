package android.view;

import android.graphics.Rect;
import java.util.concurrent.Executor;

/** Android 16 framework signatures for compilation only. Never package this class. */
public abstract class CompositionSamplingListener {
    public CompositionSamplingListener(Executor executor) {}
    public abstract void onSampleCollected(float luma);
    public static native void register(CompositionSamplingListener listener, int display,
                                       SurfaceControl stopLayer, Rect bounds);
    public static native void unregister(CompositionSamplingListener listener);
}
