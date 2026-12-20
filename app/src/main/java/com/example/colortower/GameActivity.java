package com.example.colortower;

// Import classes required for game activity, dialogs, sound, and vibration
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Vibrator;
import android.os.VibrationEffect;
import android.os.Build;
import android.widget.FrameLayout;

// GameActivity handles the main game screen and game controls
public class GameActivity extends BaseActivity {

    // Object used to manage and display the game
    GameView game;

    // Object used to generate sound effects
    ToneGenerator sound;

    // Tracks whether the game has ended
    private boolean ended = false;

    // Stores the pause dialog displayed during the game
    private AlertDialog pauseDialog;

    // Called when the game activity is created
    @Override
    public void onCreate(Bundle b) {
        // Call the parent activity's onCreate method
        super.onCreate(b);

        // Try to initialize the sound generator
        try {
            sound = new ToneGenerator(
                    AudioManager.STREAM_MUSIC, 50);

            // Handle any error during sound initialization
        } catch (Exception e) {
            sound = null;
        }

        // Start a new game
        startGame();
    }

    // Initializes and starts the game
    private void startGame() {

        // Mark the game as not ended
        ended = false;

        // Pause the previous game instance if it exists
        if (game != null) {
            game.paused = true;
        }

        // Set the game screen layout
        setContentView(R.layout.activity_game);

        // Find the FrameLayout container where the game will be displayed
        FrameLayout container =
                findViewById(R.id.gameContainer);

        // Create a new GameView instance
        game = new GameView(this);

        // Add the game view inside the container
        // -1 means match_parent for width and height
        container.addView(
                game,
                new FrameLayout.LayoutParams(-1, -1));
    }

    // Plays a sound effect when called
    void playSound() {

        // Check whether sound is enabled and the sound generator exists
        if (prefs.getBoolean("Sound", true)
                && sound != null) {

            // Play a short beep sound
            sound.startTone(
                    ToneGenerator.TONE_PROP_BEEP, 80);
        }
    }

    // Pauses the game and displays the pause dialog
    void pauseGame() {

        // Stop if the game has ended, activity is closing, or game is missing
        if (ended || isFinishing() || game == null) {
            return;
        }

        // Prevent showing multiple pause dialogs at the same time
        if (pauseDialog != null
                && pauseDialog.isShowing()) {
            return;
        }

        // Pause the game
        game.paused = true;

        // Create the pause dialog with game control buttons
        pauseDialog = new AlertDialog.Builder(this)

                // Set the dialog title
                .setTitle("Game Paused")

                // Set the dialog message
                .setMessage("Ready to jump again?")

                // Resume the game when RESUME is pressed
                .setPositiveButton(
                        "RESUME",
                        (dialog, which) -> resumeGame())

                // Restart the game when RESTART is pressed
                .setNeutralButton(
                        "RESTART",
                        (dialog, which) -> startGame())

                // Return to the main menu when MAIN MENU is pressed
                .setNegativeButton(
                        "MAIN MENU",
                        (dialog, which) -> finish())

                // Prevent the dialog from closing by tapping outside
                .setCancelable(false)

                // Create the dialog object
                .create();

        // Display the pause dialog on the screen
        pauseDialog.show();
    }

    // Resumes the game after it has been paused
    private void resumeGame() {

        // Resume only if the game exists and has not ended
        if (game != null && !ended) {

            // Set the game state to running
            game.paused = false;

            // Reset the previous frame time for smooth game movement
            game.lastTime = 0;

            // Request the game view to redraw itself
            game.invalidate();
        }
    }

    // Called when the game finishes and provides the final score
    void finishGame(int score) {

        // Stop if the game has already ended or activity is closing
        if (ended || isFinishing()) return;

        // Mark the game as ended
        ended = true;

        // Pause the game view
        if (game != null) {
            game.paused = true;
        }

        // Check whether the current score is greater than the saved best score
        if (score > best()) {

            // Save the new best score in SharedPreferences
            prefs.edit()
                    .putInt("best", score)
                    .apply();
        }

        // Check whether vibration is enabled in settings
        if (prefs.getBoolean("Vibration", true)) {

            // Get the device vibrator service
            Vibrator vibrator =
                    (Vibrator) getSystemService(
                            Context.VIBRATOR_SERVICE);

            // Check whether the vibrator exists and is supported
            if (vibrator != null
                    && vibrator.hasVibrator()) {

                // Use the modern vibration method on Android 8.0 and above
                if (Build.VERSION.SDK_INT >= 26) {

                    // Vibrate for 150 milliseconds with default intensity
                    vibrator.vibrate(
                            VibrationEffect.createOneShot(
                                    150,
                                    VibrationEffect.DEFAULT_AMPLITUDE));

                    // Use the older vibration method on previous Android versions
                } else {

                    // Vibrate the device for 150 milliseconds
                    vibrator.vibrate(150);
                }
            }
        }

        // Create an intent to open the GameOverActivity
        Intent intent =
                new Intent(this, GameOverActivity.class);

        // Send the final score to the game over screen
        intent.putExtra("score", score);

        // Start the game over activity
        startActivity(intent);

        // Close the current game activity
        finish();
    }

    // Called when the activity moves into the paused state
    @Override
    protected void onPause() {

        // Call the parent activity's onPause method
        super.onPause();

        // Pause the game when the activity is not in the foreground
        if (game != null) {
            game.paused = true;
        }
    }

    // Called when the activity becomes active again
    @Override
    protected void onResume() {

        // Call the parent activity's onResume method
        super.onResume();

        // Resume the game if it exists, has not ended, and no pause dialog is showing
        if (game != null && !ended
                && (pauseDialog == null
                || !pauseDialog.isShowing())) {

            // Resume the game
            resumeGame();
        }
    }

    // Called when the user presses the device back button
    @Override
    public void onBackPressed() {

        // Pause the game instead of directly closing the activity
        pauseGame();
    }

    // Called when the activity is about to be destroyed
    @Override
    protected void onDestroy() {

        // Pause the game before destroying the activity
        if (game != null) {
            game.paused = true;
        }

        // Close the pause dialog if it exists
        if (pauseDialog != null) {
            pauseDialog.dismiss();
        }

        // Release sound resources to prevent memory leaks
        if (sound != null) {

            // Release the ToneGenerator resources
            sound.release();

            // Clear the sound object reference
            sound = null;
        }

        // Call the parent activity's onDestroy method
        super.onDestroy();
    }
}