package local.ui.linefit;

import android.content.*;
import android.database.ContentObserver;
import android.os.*;
import java.util.function.Consumer;

/** No disk or provider calls on the compositor / main thread. */
final class Sync {
    private final Handler main=new Handler(Looper.getMainLooper());
    private final Handler io;
    private final ContentResolver resolver;
    private final Consumer<Tuning> apply;
    private final Runnable refresh=this::read;
    private int retries;
    Sync(Context context,Consumer<Tuning> apply) {
        this.apply=apply;
        resolver=context.getApplicationContext().getContentResolver();
        HandlerThread worker=new HandlerThread("FinBar",android.os.Process.THREAD_PRIORITY_BACKGROUND);
        worker.start();
        io=new Handler(worker.getLooper());
        io.post(this::connect);
    }
    private void connect() {
        try {
            resolver.registerContentObserver(Palette.URI,false,new ContentObserver(io) {
                @Override public void onChange(boolean self) {
                    io.removeCallbacks(refresh);
                    retries=0;
                    io.postDelayed(refresh,32);
                }
            });
            read();
        } catch(RuntimeException unavailable) {
            if(++retries<4) io.postDelayed(this::connect,5000);
        }
    }
    private Bundle request(String op,Bundle args) throws RemoteException {
        try(ContentProviderClient client=resolver.acquireUnstableContentProviderClient(Palette.URI)) {
            if(client==null) throw new RemoteException();
            return client.call(op,null,args);
        }
    }
    private void read() {
        try {
            Bundle result=request("read",null);
            Tuning profile=Tuning.decode(result.getString(Palette.CURRENT,""));
            retries=0;
            main.post(() -> {
                apply.accept(profile);
                io.post(() -> {
                    try { request("ack",result); }
                    catch(Exception unavailable) { /* the next edit will request a fresh ack */ }
                });
            });
        } catch(Exception unavailable) {
            if(++retries<4) io.postDelayed(refresh,5000);
        }
    }
}
