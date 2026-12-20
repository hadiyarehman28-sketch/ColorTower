package com.example.colortower;

import android.os.Bundle;
import android.widget.TextView;

public class MainMenuActivity extends BaseActivity {

    private TextView bestScore;

    @Override
    public void onCreate(Bundle b) {

        super.onCreate(b);

        setContentView(R.layout.activity_main_menu);

        bestScore = findViewById(R.id.txtBestScore);

        findViewById(R.id.btnPlay)
                .setOnClickListener(v ->
                        go(GameActivity.class));

        findViewById(R.id.btnSettings)
                .setOnClickListener(v ->
                        go(SettingsActivity.class));

        findViewById(R.id.btnSkins)
                .setOnClickListener(v ->
                        go(SkinsActivity.class));

        findViewById(R.id.btnExit)
                .setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (bestScore != null) {

            bestScore.setText(
                    "★ BEST SCORE: " + best());
        }
    }
}