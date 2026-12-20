package com.example.colortower;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends BaseActivity {

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    @Override
    public void onCreate(Bundle b) {

        super.onCreate(b);

        setContentView(R.layout.activity_splash);

        handler.postDelayed(() -> {

            if (!isFinishing() && !isDestroyed()) {

                go(MainMenuActivity.class);

                finish();
            }

        }, 3000);
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}