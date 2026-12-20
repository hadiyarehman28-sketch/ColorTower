package com.example.colortower;

// Import required Android classes
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.view.MotionEvent;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CompoundButton;

// BaseActivity provides common features for other activities
public class BaseActivity extends Activity {

    // Define background, white, and purple colors
    static final int BG = 0xFFFFF5DF;
    static final int WHITE = 0xFFFFFFFF;
    static final int PURPLE = 0xFF8775ED;

    // Store the colors used in the game
    static final int[] COLORS = {
            0xFFFF4060,
            0xFF008BFF,
            0xFF00D69A,
            0xFFB500E8
    };

    // SharedPreferences stores small data permanently
    SharedPreferences prefs;

    // Stores the delay between button animations
    private int delay = 0;

    // Called when the activity is created
    @Override
    public void onCreate(Bundle b) {

        // Call the parent Activity's onCreate method
        super.onCreate(b);

        // Open private SharedPreferences named tower
        prefs = getSharedPreferences(
                "tower", MODE_PRIVATE);

        // Set the status bar and navigation bar background colors
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        // Enable light status bar icons and text
        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;

        // Enable light navigation bar icons on Android 8.0 and above
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }

        // Apply the system UI appearance settings
        getWindow().getDecorView()
                .setSystemUiVisibility(flags);
    }

    // Called whenever an activity layout is set
    @Override
    public void setContentView(int layoutResID) {

        // Set the activity layout on the screen
        super.setContentView(layoutResID);

        // Reset the animation delay for the new screen
        delay = 0;

        // Animate buttons on all screens except the game screen
        if (layoutResID != R.layout.activity_game) {

            // Find the root content view and animate its buttons
            animateButtons(
                    findViewById(android.R.id.content));
        }

        // Find the game logo view
        View logo = findViewById(R.id.gameLogo);

        // Start the rotation animation if the logo exists
        if (logo != null) {

            logo.startAnimation(
                    AnimationUtils.loadAnimation(
                            this, R.anim.rotate_logo));
        }

        // Find the jumping ball view
        View ball = findViewById(R.id.jumpBall);

        // Start the floating animation if the ball exists
        if (ball != null) {

            ball.startAnimation(
                    AnimationUtils.loadAnimation(
                            this, R.anim.float_logo));
        }

        // Apply bounce animations on the game over screen
        if (layoutResID == R.layout.activity_game_over) {

            // Animate the result star with a bounce effect
            animateBounce(R.id.resultStar);

            // Animate the final score with a bounce effect
            animateBounce(R.id.txtFinalScore);
        }
    }

    // Applies a bounce animation to a view using its ID
    private void animateBounce(int id) {

        // Find the view by its resource ID
        View view = findViewById(id);

        // Check whether the view exists
        if (view != null) {

            // Load and start the bounce animation
            view.startAnimation(
                    AnimationUtils.loadAnimation(
                            this, R.anim.bounce));
        }
    }

    // Finds and animates all buttons inside a view hierarchy
    private void animateButtons(View view) {

        // Stop if the view is null
        if (view == null) return;

        // Check if the view is a normal Button, not a CompoundButton
        if (view instanceof Button
                && !(view instanceof CompoundButton)) {

            // Load the slide-up animation for the button
            Animation animation =
                    AnimationUtils.loadAnimation(
                            this, R.anim.slide_up);

            // Set a delay to create a sequential animation effect
            animation.setStartOffset(delay);

            // Start the button animation
            view.startAnimation(animation);

            // Increase the delay for the next button
            delay += 100;

            // Handle touch events on the button
            view.setOnTouchListener((v, event) -> {

                // When the user presses the button
                if (event.getActionMasked()
                        == MotionEvent.ACTION_DOWN) {

                    // Slightly shrink the button and move it downward
                    v.animate()
                            .scaleX(0.95f)
                            .scaleY(0.95f)
                            .translationY(dp(4))
                            .setDuration(100)
                            .start();

                    // When the user releases or cancels the touch
                } else if (
                        event.getActionMasked()
                                == MotionEvent.ACTION_UP
                                ||
                                event.getActionMasked()
                                        == MotionEvent.ACTION_CANCEL) {

                    // Restore the button to its original size and position
                    v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .translationY(0f)
                            .setDuration(180)
                            .start();
                }

                // Allow the normal button click event to continue
                return false;
            });
        }

        // Check if the view is a ViewGroup containing child views
        if (view instanceof ViewGroup) {

            // Convert the view into a ViewGroup
            ViewGroup group = (ViewGroup) view;

            // Loop through all child views inside the group
            for (int i = 0;
                 i < group.getChildCount(); i++) {

                // Recursively animate buttons inside each child view
                animateButtons(group.getChildAt(i));
            }
        }
    }

    // Opens another activity and applies a transition animation
    void go(Class<?> activity) {

        // Create and start an intent for the target activity
        startActivity(new Intent(this, activity));

        // Apply fade-in and fade-out animations during navigation
        overridePendingTransition(
                R.anim.fade_in,
                R.anim.fade_out);
    }

    // Called when the activity is finished
    @Override
    public void finish() {

        // Finish the current activity
        super.finish();

        // Apply transition animations when closing the activity
        overridePendingTransition(
                R.anim.fade_in,
                R.anim.fade_out);
    }

    // Returns the saved best score from SharedPreferences
    int best() {

        // Read the best score, returning 0 if no score exists
        return prefs.getInt("best", 0);
    }

    // Converts density-independent pixels (dp) into actual pixels
    int dp(float x) {

        // Multiply dp by screen density and round the result
        return (int) (x *
                getResources()
                        .getDisplayMetrics()
                        .density + 0.5f);
    }
}