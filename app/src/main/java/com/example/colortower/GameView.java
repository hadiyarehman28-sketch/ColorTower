package com.example.colortower;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;

import java.util.Random;
import java.util.ArrayList;

// Custom View responsible for drawing and controlling the Color Tower game.
public class GameView extends View {

    // Reference to the activity for game actions, sound, and navigation.
    private final GameActivity activity;

    // Paint object reused to draw game graphics efficiently.
    private final Paint paint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    // Generates random colors and particle movement.
    private final Random random = new Random();

    // Drawable used as the game background.
    private final Drawable background;

    private final int INK = 0xFF29253D;

    // Shared color palette used by the rings and the ball.
    private final int[] colors = BaseActivity.COLORS;

    // Stores the visual particles created when a ring is passed.
    private final ArrayList<Particle> particles =
            new ArrayList<>();

    // Indicates whether the game is currently paused.
    boolean paused = false;

    // Stores the previous frame time to calculate frame delta.
    long lastTime = 0;

    // Becomes true after the player taps to begin jumping.
    private boolean started = false;

    // Prevents updates after the player loses.
    private boolean dead = false;

    // Ball position and movement values in game-world coordinates.
    private float ballY = 25;

    private float velocity = 0;

    private float camera = 0;

    private float rotation = 0;

    // Physics and ring movement settings; adjusted by difficulty.
    private float gravity = 600;

    private float speed = 65;

    private float spacing = 240;

    private final float radius = 65;

    private final float ballRadius = 10;

    // Current ball color, used to match ring segments.
    private int ballColor = 2;

    // Number of rings successfully passed by the player.
    private int score = 0;

    // Selected visual style for the ball.
    private int skin = 0;

    private int currentRing = 0;

    private boolean insideRing = false;

    private float scale = 1;

    private float worldHeight = 700;

    // Initializes the game view, preferences, background, and difficulty settings.
    public GameView(GameActivity context) {

        super(context);

        activity = context;

        background = context.getDrawable(
                R.drawable.retro_background);

        setFocusable(true);

        skin = activity.prefs.getInt("skin", 0);

        String difficulty =
                activity.prefs.getString(
                        "difficulty", "Normal");

        // Apply the physics and ring spacing for Easy difficulty.
        if ("Easy".equals(difficulty)) {

            gravity = 480;

            speed = 40;

            spacing = 220;

            // Apply more challenging settings for Hard difficulty.
        } else if ("Hard".equals(difficulty)) {

            gravity = 750;

            speed = 100;

            spacing = 280;
        }

        // Choose a random starting color for the ball.
        ballColor = random.nextInt(4);
    }

    // Recalculates scaling and background bounds when the view size changes.
    @Override
    protected void onSizeChanged(
            int w, int h, int oldw, int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        // Scale the game to fit the device width.
        scale = Math.max(0.01f, w / 360f);

        // Calculate the height of the game world.
        worldHeight = h / scale;

        // Set the background to cover the complete view.
        if (background != null) {

            background.setBounds(0, 0, w, h);
        }
    }

    // Converts a world vertical position into a screen position using the camera.
    private float screenY(float y) {

        return worldHeight - 100 - y + camera;
    }

    // Calculates the vertical center of a ring based on its index and spacing.
    private float ringCenter(int index) {

        return 160 + index * spacing;
    }

    // Returns the rotation angle for a ring, alternating rotation direction.
    private float ringRotation(int index) {

        return index * 43f +
                (index % 2 == 0
                        ? rotation : -rotation);
    }

    // Finds which of the four colored segments lies at a given angle.
    private int segmentAt(float angle, int index) {

        // Adjust the angle according to the ring's rotation.
        float a = angle - ringRotation(index);

        // Keep the angle within the range of 0 to 359 degrees.
        a = ((a % 360) + 360) % 360;

        // Each ring segment covers 90 degrees.
        return (int) (a / 90f);
    }

    // Main drawing loop: updates game state and renders all visible elements.
    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        // Get the current time to calculate the time between frames.
        long now = System.nanoTime();

        // Calculate frame time and limit large time differences.
        float dt = lastTime == 0
                ? 0
                : Math.min(
                (now - lastTime) / 1000000000f,
                0.025f);

        lastTime = now;

        // Update the game only when it is active.
        if (!paused && !dead) {

            update(dt);
        }

        // Draw the background image or a default background color.
        if (background != null) {

            background.draw(canvas);

        } else {

            canvas.drawColor(0xFFFFF5DF);
        }

        // Save the canvas state before applying game scaling.
        canvas.save();

        // Scale all game objects according to the screen size.
        canvas.scale(scale, scale);

        // Draw the rings, particles, ball, and game information.
        drawRings(canvas);

        drawParticles(canvas);

        drawBall(canvas);

        drawHud(canvas);

        // Show the start instruction before the player begins.
        if (!started) {

            drawText(
                    canvas,
                    "TAP TO JUMP!",
                    180,
                    worldHeight - 35,
                    18,
                    INK);
        }

        // Restore the original canvas settings.
        canvas.restore();

        // Request another frame while the game is running.
        if (!paused && !dead) {

            postInvalidateOnAnimation();
        }
    }

    // Updates rotation, ball physics, ring collisions, score, camera, and particles.
    private void update(float dt) {

        // Rotate the rings according to the selected game speed.
        rotation = (rotation + speed * dt) % 360;

        // Do not move the ball until the player starts the game.
        if (!started) return;

        // Store the previous ball position for collision checking.
        float previousY = ballY;

        // Apply gravity to the ball's vertical velocity.
        velocity -= gravity * dt;

        // Update the ball's vertical position.
        ballY += velocity * dt;

        // Calculate the current ring's center and boundaries.
        float center = ringCenter(currentRing);

        float bottom = center - radius;

        float top = center + radius;

        // Check when the ball crosses the lower boundary while moving upward.
        if (previousY < bottom
                && ballY >= bottom) {

            // The ball must match the color of the ring segment.
            if (segmentAt(90, currentRing)
                    != ballColor) {

                // End the game if the colors do not match.
                die();

                return;
            }

            // Mark that the ball has entered the ring.
            insideRing = true;
        }

        // Check when the ball crosses the upper boundary while moving upward.
        if (previousY < top
                && ballY >= top) {

            // Check the color at the upper boundary.
            if (segmentAt(270, currentRing)
                    != ballColor) {

                die();

                return;
            }
        }

        // Check when the ball crosses the upper boundary while moving downward.
        if (previousY > top
                && ballY <= top) {

            // Check the color at the upper boundary.
            if (segmentAt(270, currentRing)
                    != ballColor) {

                die();

                return;
            }
        }

        // Check when the ball exits the ring through its lower boundary.
        if (insideRing
                && previousY > bottom
                && ballY <= bottom) {

            // The ball must still match the lower segment color.
            if (segmentAt(90, currentRing)
                    != ballColor) {

                die();

                return;
            }

            // Mark that the ball has left the ring.
            insideRing = false;
        }

        // Increase the score when the ball successfully passes the ring.
        if (ballY > top + 22 && insideRing) {

            score++;

            // Move the game to the next ring.
            currentRing++;

            insideRing = false;

            // Create a particle effect to celebrate passing the ring.
            createParticles(180, ballY);

            // Change the ball color randomly for the next ring.
            ballColor =
                    (ballColor + 1 +
                            random.nextInt(3)) % 4;

            // Play the game sound after scoring.
            activity.playSound();
        }

        // Calculate the camera position to keep the ball visible.
        float targetCamera =
                Math.max(
                        0,
                        ballY - worldHeight * 0.45f);

        // Move the camera smoothly upward when the ball climbs.
        if (targetCamera > camera) {

            camera +=
                    (targetCamera - camera) *
                            Math.min(1, dt * 5);
        }

        // End the game if the ball falls too far below the camera.
        if (ballY < camera - 120) {

            die();

            return;
        }

        // Update all active particles and remove expired ones.
        for (int i = particles.size() - 1;
             i >= 0; i--) {

            Particle p = particles.get(i);

            // Move the particle horizontally.
            p.x += p.vx * dt;

            // Move the particle vertically.
            p.y += p.vy * dt;

            // Apply gravity to the particle.
            p.vy -= 100 * dt;

            // Reduce the particle's remaining lifetime.
            p.life -= dt;

            // Remove particles that have finished their animation.
            if (p.life <= 0) {

                particles.remove(i);
            }
        }
    }

    // Draws the visible rings and their four colored arc segments.
    private void drawRings(Canvas canvas) {

        // Start from the previous ring to keep it visible near the player.
        int first = Math.max(
                0, currentRing - 1);

        // Draw the current ring and several upcoming rings.
        for (int i = first;
             i < currentRing + 6; i++) {

            // Convert the ring's world position to its screen position.
            float y = screenY(ringCenter(i));

            // Skip rings that are outside the visible screen area.
            if (y < -100
                    || y > worldHeight + 100) {

                continue;
            }

            // Create the rectangular area used to draw the ring arcs.
            RectF rect = new RectF(
                    180 - radius,
                    y - radius,
                    180 + radius,
                    y + radius);

            // Draw the ring shadow.
            paint.setStyle(Paint.Style.STROKE);

            paint.setStrokeWidth(24);

            paint.setColor(0x3329253D);

            canvas.drawCircle(
                    183, y + 5, radius, paint);

            // Draw the dark outer border of the ring.
            paint.setColor(INK);

            paint.setStrokeWidth(22);

            canvas.drawCircle(
                    180, y, radius, paint);

            // Draw four colored segments around the ring.
            paint.setStrokeWidth(16);

            for (int j = 0; j < 4; j++) {

                paint.setColor(colors[j]);

                canvas.drawArc(
                        rect,
                        ringRotation(i) + j * 90,
                        90,
                        false,
                        paint);
            }

            // Reset the paint style for other drawing operations.
            paint.setStyle(Paint.Style.FILL);
        }
    }

    // Draws the ball, its trail, highlight, and selected skin effect.
    private void drawBall(Canvas canvas) {

        // Convert the ball's world position into a screen position.
        float y = screenY(ballY);

        paint.setStyle(Paint.Style.FILL);

        // Draw the ball trail after the game has started.
        if (started) {

            for (int i = 3; i >= 1; i--) {

                paint.setColor(colors[ballColor]);

                // Use transparency to create a fading trail.
                paint.setAlpha(35 + (3 - i) * 20);

                canvas.drawCircle(
                        180,
                        y + i * 12,
                        8 - i,
                        paint);
            }
        }

        // Reset transparency and draw the dark outer circle.
        paint.setAlpha(255);

        paint.setColor(INK);

        canvas.drawCircle(
                180, y, ballRadius + 2, paint);

        // Draw the main ball using its current color.
        paint.setColor(colors[ballColor]);

        canvas.drawCircle(
                180, y, ballRadius, paint);

        // Draw a small white highlight on the ball.
        paint.setColor(Color.WHITE);

        canvas.drawCircle(
                177, y - 4, 3, paint);

        // Draw the oval skin if it is selected.
        if (skin == 1) {

            paint.setStyle(Paint.Style.STROKE);

            paint.setStrokeWidth(2);

            canvas.drawOval(
                    165, y - 5,
                    195, y + 5, paint);

            paint.setStyle(Paint.Style.FILL);

            // Draw the star skin if it is selected.
        } else if (skin == 2) {

            drawStar(
                    canvas, 180, y, 7,
                    Color.WHITE);

            // Draw the diamond skin if it is selected.
        } else if (skin == 3) {

            Path diamond = new Path();

            // Define the four corners of the diamond.
            diamond.moveTo(180, y - 7);

            diamond.lineTo(187, y);

            diamond.lineTo(180, y + 7);

            diamond.lineTo(173, y);

            diamond.close();

            paint.setColor(Color.WHITE);

            canvas.drawPath(diamond, paint);
        }
    }

    // Draws the score panel and pause button on the game screen.
    private void drawHud(Canvas canvas) {

        // Draw the score card.
        drawCard(
                canvas,
                15, 15, 135, 73,
                0xFFFFC83D);

        // Display the score label.
        drawText(
                canvas,
                "SCORE",
                75, 35, 12, INK);

        // Display the current score.
        drawText(
                canvas,
                String.valueOf(score),
                75, 61, 25, INK);

        // Draw the pause button background.
        drawCard(
                canvas,
                295, 15, 345, 65,
                0xFFC7B8FF);

        // Draw the two pause button bars.
        paint.setColor(INK);

        canvas.drawRoundRect(
                309, 29, 315, 50,
                2, 2, paint);

        canvas.drawRoundRect(
                324, 29, 330, 50,
                2, 2, paint);
    }

    // Draws a rounded card with a shadow and an outline.
    private void drawCard(
            Canvas canvas,
            float left,
            float top,
            float right,
            float bottom,
            int color) {

        // Set the paint style to fill the card.
        paint.setStyle(Paint.Style.FILL);

        // Draw the card shadow slightly below the card.
        paint.setColor(INK);

        canvas.drawRoundRect(
                left, top + 5,
                right, bottom + 5,
                13, 13, paint);

        // Draw the main card background.
        paint.setColor(color);

        canvas.drawRoundRect(
                left, top,
                right, bottom,
                13, 13, paint);

        // Draw a dark outline around the card.
        paint.setStyle(Paint.Style.STROKE);

        paint.setStrokeWidth(2);

        paint.setColor(INK);

        canvas.drawRoundRect(
                left, top,
                right, bottom,
                13, 13, paint);

        // Reset the paint style to fill.
        paint.setStyle(Paint.Style.FILL);
    }

    // Draws centered bold text using the shared Paint object.
    private void drawText(
            Canvas canvas,
            String text,
            float x,
            float y,
            float size,
            int color) {

        // Set the text drawing style and color.
        paint.setStyle(Paint.Style.FILL);

        paint.setColor(color);

        // Set the font size and horizontal alignment.
        paint.setTextSize(size);

        paint.setTextAlign(Paint.Align.CENTER);

        // Use a bold sans-serif font for the game text.
        paint.setTypeface(
                Typeface.create(
                        "sans-serif-black",
                        Typeface.BOLD));

        // Draw the text on the canvas.
        canvas.drawText(text, x, y, paint);
    }

    // Creates and draws a five-point star shape using a Path.
    private void drawStar(
            Canvas canvas,
            float x,
            float y,
            float r,
            int color) {

        // Path stores the points that form the star.
        Path path = new Path();

        // Use ten points to create five outer and five inner corners.
        for (int i = 0; i < 10; i++) {

            // Calculate the angle of each point around the center.
            double angle =
                    Math.PI * i / 5 - Math.PI / 2;

            // Alternate between long and short points.
            float length =
                    i % 2 == 0 ? r : r * 0.45f;

            // Calculate the horizontal and vertical coordinates.
            float px = x +
                    (float) Math.cos(angle) * length;

            float py = y +
                    (float) Math.sin(angle) * length;

            // Move to the first point of the star.
            if (i == 0) {

                path.moveTo(px, py);

                // Connect the remaining points with lines.
            } else {

                path.lineTo(px, py);
            }
        }

        // Close the path to complete the star shape.
        path.close();

        // Set the star color and fill style.
        paint.setStyle(Paint.Style.FILL);

        paint.setColor(color);

        // Draw the star on the canvas.
        canvas.drawPath(path, paint);
    }

    // Creates colorful particles at the given position after passing a ring.
    private void createParticles(float x, float y) {

        // Create eighteen particles for the ring-passing effect.
        for (int i = 0; i < 18; i++) {

            // Create a new particle object.
            Particle p = new Particle();

            // Set the particle's starting position.
            p.x = x;

            p.y = y;

            // Give each particle a random horizontal velocity.
            p.vx = random.nextFloat() * 240 - 120;

            // Give each particle a random upward velocity.
            p.vy = random.nextFloat() * 150;

            // Choose a random color from the game palette.
            p.color = colors[random.nextInt(4)];

            // Set how long the particle remains visible.
            p.life = 0.8f;

            // Add the particle to the active particle list.
            particles.add(p);
        }
    }

    // Renders all currently active particles on the screen.
    private void drawParticles(Canvas canvas) {

        // Draw each particle as a small colored star.
        for (Particle p : particles) {

            drawStar(
                    canvas,
                    p.x,
                    screenY(p.y),
                    5,
                    p.color);
        }
    }

    // Stops the game and asks the activity to show the game-over screen.
    private void die() {

        // Prevent the game-over action from running more than once.
        if (dead) return;

        // Mark the game as dead and paused.
        dead = true;

        paused = true;

        // Send the final score to the activity on the UI thread.
        post(() -> activity.finishGame(score));
    }

    // Handles screen taps for pausing the game or making the ball jump.
    @Override
    public boolean onTouchEvent(MotionEvent event) {

        // Perform game actions when the user touches the screen.
        if (event.getActionMasked()
                == MotionEvent.ACTION_DOWN) {

            // Convert touch coordinates to game-world coordinates.
            float x = event.getX() / scale;

            float y = event.getY() / scale;

            // Check whether the user tapped the pause button area.
            if (x >= 290 && y <= 80) {

                activity.pauseGame();

                return true;
            }

            // Allow jumping only while the game is active.
            if (!paused && !dead) {

                // Start the game and give the ball upward velocity.
                started = true;

                velocity = 310;

                // Play the jump sound.
                activity.playSound();

                // Redraw the view after the touch.
                invalidate();
            }

            return true;
        }

        // Call performClick when the touch is released.
        if (event.getActionMasked()
                == MotionEvent.ACTION_UP) {

            performClick();
        }

        return true;
    }

    // Provides accessibility support for click handling.
    @Override
    public boolean performClick() {

        super.performClick();

        return true;
    }

    // Holds position, velocity, lifetime, and color for one visual particle.
    private static class Particle {

        // Horizontal position of the particle.
        float x;

        // Vertical position of the particle.
        float y;

        // Horizontal movement speed.
        float vx;

        // Vertical movement speed.
        float vy;

        // Remaining time before the particle disappears.
        float life;

        // Color used to draw the particle.
        int color;
    }
}