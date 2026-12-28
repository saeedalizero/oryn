package com.saeedalizero.oryn;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

public final class MainActivity extends Activity {
    private ClockView clockView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        clockView = new ClockView(this);
        setContentView(clockView);
        hideSystemUi();
    }

    private void hideSystemUi() {
        if (clockView == null) {
            return;
        }

        // FLAG_FULLSCREEN above hides the status bar on every supported API.
        // HIDE_NAVIGATION and LOW_PROFILE are available on API 14+.
        int flags = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LOW_PROFILE;

        // SYSTEM_UI_FLAG_FULLSCREEN was added in API 16.
        if (Build.VERSION.SDK_INT >= 16) {
            flags |= View.SYSTEM_UI_FLAG_FULLSCREEN;
        }

        // Sticky immersive mode exists only on Android 4.4 and newer.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            flags |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        }
        clockView.setSystemUiVisibility(flags);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUi();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUi();
        if (clockView != null) {
            clockView.refreshTimeAndSchedule();
        }
    }
}
