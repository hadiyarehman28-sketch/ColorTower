package com.example.colortower;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class SkinsActivity extends BaseActivity {

    private Button[] buttons;

    private final int[] requiredScores = {
            0, 5, 10, 20
    };

    private final String[] skinNames = {
            "Classic",
            "Halo",
            "Star",
            "Diamond"
    };

    @Override
    public void onCreate(Bundle b) {

        super.onCreate(b);

        setContentView(R.layout.activity_skins);

        buttons = new Button[] {

                findViewById(R.id.btnClassic),

                findViewById(R.id.btnHalo),

                findViewById(R.id.btnStar),

                findViewById(R.id.btnDiamond)
        };

        TextView skinScore =
                findViewById(R.id.txtSkinScore);

        skinScore.setText(
                "★ BEST SCORE: " + best());

        for (int i = 0; i < buttons.length; i++) {

            final int index = i;

            buttons[i].setOnClickListener(v -> {

                if (best() >= requiredScores[index]) {

                    prefs.edit()
                            .putInt("skin", index)
                            .apply();

                    Toast.makeText(
                            this,
                            skinNames[index] + " selected!",
                            Toast.LENGTH_SHORT
                    ).show();

                    updateButtons();

                } else {

                    Toast.makeText(
                            this,
                            "Reach " +
                                    requiredScores[index] +
                                    " points to unlock!",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }

        findViewById(R.id.btnBack)
                .setOnClickListener(v -> finish());

        updateButtons();
    }

    private void updateButtons() {

        int selected =
                prefs.getInt("skin", 0);

        for (int i = 0; i < buttons.length; i++) {

            if (best() < requiredScores[i]) {

                buttons[i].setText(
                        "🔒 " + requiredScores[i] + " PTS");

            } else if (selected == i) {

                buttons[i].setText("✓ SELECTED");

            } else {

                buttons[i].setText("SELECT");
            }
        }
    }
}