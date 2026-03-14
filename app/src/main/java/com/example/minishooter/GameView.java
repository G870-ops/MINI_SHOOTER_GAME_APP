package com.example.minishooter;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.MediaPlayer;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Random;

public class GameView extends View {

    private Paint playerPaint, enemyPaint, bulletPaint, textPaint;
    private float playerX;
    private int score = 0, highScore = 0, lives = 3;
    boolean isGameOver = false;
    private boolean isPaused = false;
    private int enemySpeed = 8;
    private Activity activity;
    private Random random = new Random();

    private ArrayList<Float> enemyX = new ArrayList<>();
    private ArrayList<Float> enemyY = new ArrayList<>();
    private ArrayList<Float> bulletX = new ArrayList<>();
    private ArrayList<Float> bulletY = new ArrayList<>();

    private Bitmap background;
    private MediaPlayer shootSound;

    public GameView(Context context) {
        super(context);
        init(context);
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        if (context instanceof Activity) activity = (Activity) context;

        playerPaint = new Paint();
        playerPaint.setColor(Color.CYAN);

        enemyPaint = new Paint();
        enemyPaint.setColor(Color.RED);

        bulletPaint = new Paint();
        bulletPaint.setColor(Color.YELLOW);

        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(60);

        // Load high score
        SharedPreferences sp = context.getSharedPreferences("game", Context.MODE_PRIVATE);
        highScore = sp.getInt("highscore", 0);

        // Initialize enemies
        for (int i = 0; i < 5; i++) {
            enemyX.add(0f);
            enemyY.add(0f);
        }

        // Load background image
        background = BitmapFactory.decodeResource(getResources(), R.drawable.background);

        // Load shooting sound
        shootSound = MediaPlayer.create(context, R.raw.shoott);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        for (int i = 0; i < enemyX.size(); i++) {
            enemyX.set(i, (float) random.nextInt(w));
            enemyY.set(i, (float) random.nextInt(h / 2));
        }
        playerX = w / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {

        // Draw background
        if (background != null) canvas.drawBitmap(background, 0, 0, null);
        else canvas.drawColor(Color.BLACK);

        // Pause screen
        if (isPaused) {
            textPaint.setTextSize(80);
            canvas.drawText("PAUSED", getWidth() / 3f, getHeight() / 2f, textPaint);
            return;
        }

        // Game over screen
        if (isGameOver) {
            textPaint.setTextSize(80);
            canvas.drawText("GAME OVER", getWidth() / 4f, getHeight() / 2f, textPaint);
            textPaint.setTextSize(50);
            canvas.drawText("Tap To Restart", getWidth() / 4f, getHeight() / 2f + 100, textPaint);
            canvas.drawText("Score: " + score, getWidth() / 4f, getHeight() / 2f + 180, textPaint);
            canvas.drawText("High: " + highScore, getWidth() / 4f, getHeight() / 2f + 260, textPaint);
            return;
        }

        // Player speed scaling
        if (score % 10 == 0 && score != 0) enemySpeed = 8 + score / 10;

        // Draw player
        canvas.drawRect(playerX - 100, getHeight() - 200, playerX + 100, getHeight() - 100, playerPaint);

        // Draw enemies
        for (int i = 0; i < enemyX.size(); i++) {
            canvas.drawCircle(enemyX.get(i), enemyY.get(i), 50, enemyPaint);
            enemyY.set(i, enemyY.get(i) + enemySpeed);

            if (enemyY.get(i) > getHeight()) {
                enemyY.set(i, 0f);
                enemyX.set(i, (float) random.nextInt(getWidth()));
                lives--;
                if (lives <= 0) {
                    isGameOver = true;
                    saveHighScore();
                }
            }
        }

        // Draw bullets
        for (int i = 0; i < bulletX.size(); i++) {
            canvas.drawCircle(bulletX.get(i), bulletY.get(i), 20, bulletPaint);
            bulletY.set(i, bulletY.get(i) - 25);

            if (bulletY.get(i) < 0) {
                bulletX.remove(i);
                bulletY.remove(i);
                i--;
                continue;
            }

            // Collision with enemies
            for (int j = 0; j < enemyX.size(); j++) {
                if (Math.abs(bulletX.get(i) - enemyX.get(j)) < 50 &&
                        Math.abs(bulletY.get(i) - enemyY.get(j)) < 50) {
                    score++;
                    enemyY.set(j, 0f);
                    enemyX.set(j, (float) random.nextInt(getWidth()));

                    bulletX.remove(i);
                    bulletY.remove(i);
                    i--;
                    break;
                }
            }
        }

        // Draw scores
        textPaint.setTextSize(50);
        canvas.drawText("Score: " + score, 50, 100, textPaint);
        canvas.drawText("Lives: " + lives, 50, 180, textPaint);
        canvas.drawText("High: " + highScore, 50, 260, textPaint);

        invalidate();
    }

    private void saveHighScore() {
        if (activity == null) return;
        if (score > highScore) {
            highScore = score;
            SharedPreferences sp = activity.getSharedPreferences("game", Context.MODE_PRIVATE);
            sp.edit().putInt("highscore", highScore).apply();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (isGameOver) {
                restartGame();
                return true;
            }
            bulletX.add(playerX);
            bulletY.add((float) getHeight() - 200);

            if (shootSound != null) shootSound.start();
        }

        if (event.getAction() == MotionEvent.ACTION_MOVE)
            playerX = event.getX();

        return true;
    }

    void restartGame() {
        score = 0;
        lives = 10;
        enemySpeed = 7;
        isGameOver = false;
        bulletX.clear();
        bulletY.clear();
        invalidate();
    }

    public void togglePause() {
        isPaused = !isPaused;
    }

    public boolean isGameOver() {
        return false;
    }
}
