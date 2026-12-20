package com.example.colortower;

import android.os.Bundle;
import android.widget.TextView;

public class GameOverActivity extends BaseActivity {

    @Override
    public void onCreate(Bundle b) {

        // Call the parent Activity's onCreate method
        super.onCreate(b);

        // Set the Game Over screen layout
        setContentView(R.layout.activity_game_over);

        // Get the final score from the Intent
        // If no score is found, use 0 as the default value
        int score =
                getIntent().getIntExtra("score", 0);

        // Find the TextView that displays the final score
        TextView finalScore =
                findViewById(R.id.txtFinalScore);

        // Find the TextView that displays the best score
        TextView bestScore =
                findViewById(R.id.txtBestScore);

        // Display the final score as a String
        finalScore.setText(
                String.valueOf(score));

        // Display the personal best score
        bestScore.setText(
                "★ PERSONAL BEST: " + best());

        // Set the Retry button click listener
        findViewById(R.id.btnRetry)
                .setOnClickListener(v -> {

                    // Open the GameActivity again
                    go(GameActivity.class);

                    // Close the Game Over screen
                    finish();
                });

        // Set the Menu button click listener
        findViewById(R.id.btnMenu)
                .setOnClickListener(v -> finish());
        // Close the Game Over screen and return to the previous screen
    }
}