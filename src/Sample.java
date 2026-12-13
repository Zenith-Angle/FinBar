package local.ui.linefit;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowInsetsController;
import android.widget.TextView;

/** Plain edge-to-edge reference surface. All indicator pixels belong to SystemUI. */
public final class Sample extends Activity {
    private boolean dark;
    private TextView page;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setDecorFitsSystemWindows(false);
        page = new TextView(this);
        page.setGravity(Gravity.CENTER);
        page.setTextSize(17);
        page.setLineSpacing(0, 1.5f);
        page.setText("轻触切换深浅背景\n停留片刻，观察底部线条淡出\n从底边轻扫，试试跟手反馈");
        page.setOnClickListener(v -> show(!dark));
        setContentView(page);
        show(saved != null && saved.getBoolean("dark"));
    }
    private void show(boolean night) {
        dark = night;
        page.setBackgroundColor(night ? 0xff121316 : 0xfffafafa);
        page.setTextColor(night ? 0xffeeeef0 : 0xff222326);
        int light = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                  | WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
        getWindow().getInsetsController().setSystemBarsAppearance(night ? 0 : light, light);
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        out.putBoolean("dark", dark);
        super.onSaveInstanceState(out);
    }
}
