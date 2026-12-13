package local.ui.linefit;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;

/** Read-only IPC. Settings can only be changed inside the app. */
public final class Palette extends ContentProvider {
    static final Uri URI=Uri.parse("content://local.ui.linefit.palette/current");
    static final String CURRENT="current";
    static volatile int received;
    static SharedPreferences prefs(Context c) {
        return c.createDeviceProtectedStorageContext().getSharedPreferences("fin",0);
    }
    static void notifyPanel(Context c) {
        c.getContentResolver().notifyChange(URI,null,0);
    }
    @Override public boolean onCreate() { return true; }
    @Override public Bundle call(String method,String arg,Bundle in) {
        if(Binder.getCallingUid()!=1000) throw new SecurityException();
        Bundle out=new Bundle();
        if("read".equals(method)) {
            out.putString(CURRENT,prefs(getContext()).getString(CURRENT,""));
            out.putInt("seq",prefs(getContext()).getInt("seq",0));
        } else if("ack".equals(method)) received=in==null ? 0 : in.getInt("seq");
        return out;
    }
    @Override public Cursor query(Uri u,String[] p,String s,String[] args,String sort){return null;}
    @Override public String getType(Uri u){return null;}
    @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    @Override public int delete(Uri u,String s,String[] args){throw new UnsupportedOperationException();}
    @Override public int update(Uri u,ContentValues v,String s,String[] args){throw new UnsupportedOperationException();}
}
