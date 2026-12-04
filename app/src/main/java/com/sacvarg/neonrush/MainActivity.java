package com.sacvarg.neonrush;
import android.app.Activity;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
public class MainActivity extends Activity {
    private NeonGameView gameView;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        gameView = new NeonGameView(this);
        setContentView(gameView);
    }
    @Override protected void onPause() { if (gameView != null) gameView.pauseForLifecycle(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (gameView != null) gameView.resumeFromLifecycle(); }
    @Override public void onBackPressed() { if (gameView != null && gameView.handleBack()) return; super.onBackPressed(); }
}