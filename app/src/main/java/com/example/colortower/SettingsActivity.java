package com.example.colortower;

import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Switch;

public class SettingsActivity extends BaseActivity {

    @Override
    public void onCreate(Bundle b) {

        super.onCreate(b);

        setContentView(R.layout.activity_settings);

        RadioGroup difficultyGroup =
                findViewById(R.id.difficultyGroup);

        Switch soundSwitch =
                findViewById(R.id.switchSound);

        Switch vibrationSwitch =
                findViewById(R.id.switchVibration);

        String difficulty =
                prefs.getString(
                        "difficulty", "Normal");

        if ("Easy".equals(difficulty)) {

            difficultyGroup.check(R.id.radioEasy);

        } else if ("Hard".equals(difficulty)) {

            difficultyGroup.check(R.id.radioHard);

        } else {

            difficultyGroup.check(R.id.radioNormal);
        }

        difficultyGroup.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    String level = "Normal";

                    if (checkedId == R.id.radioEasy) {

                        level = "Easy";

                    } else if (
                            checkedId == R.id.radioHard) {

                        level = "Hard";
                    }

                    prefs.edit()
                            .putString("difficulty", level)
                            .apply();
                });

        soundSwitch.setChecked(
                prefs.getBoolean("Sound", true));

        vibrationSwitch.setChecked(
                prefs.getBoolean("Vibration", true));

        soundSwitch.setOnCheckedChangeListener(
                (button, checked) -> {

                    prefs.edit()
                            .putBoolean("Sound", checked)
                            .apply();
                });

        vibrationSwitch.setOnCheckedChangeListener(
                (button, checked) -> {

                    prefs.edit()
                            .putBoolean("Vibration", checked)
                            .apply();
                });

        findViewById(R.id.btnBack)
                .setOnClickListener(v -> finish());
    }
}