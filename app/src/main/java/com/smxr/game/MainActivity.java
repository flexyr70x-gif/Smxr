package com.smxr.game;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;

import java.util.Random;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        setContentView(new TapRushView());
    }

    private final class TapRushView extends View {
        private static final long ROUND_LENGTH_MS = 30_000L;
        private static final int BACKGROUND = 0xFF10131F;
        private static final int ACCENT = 0xFF70F0C0;

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Random random = new Random();
        private final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                if (running) {
                    if (System.currentTimeMillis() >= endTime) {
                        running = false;
                    } else {
                        handler.postDelayed(this, 100L);
                    }
                    invalidate();
                }
            }
        };

        private final RectF target = new RectF();
        private int score;
        private int best;
        private boolean running;
        private long endTime;

        TapRushView() {
            super(MainActivity.this);
            best = getPreferences(MODE_PRIVATE).getInt("best", 0);
            setFocusable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            canvas.drawColor(BACKGROUND);

            paint.setColor(0xFF858BA3);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(width * 0.045f);
            canvas.drawText("SMXR  /  TAP RUSH", width / 2f, height * 0.12f, paint);

            if (!running && score == 0) {
                drawCentered(canvas, "TAP THE TARGET", height * 0.36f, width * 0.085f, ACCENT);
                drawCentered(canvas, "Score as many hits as you can in 30 seconds",
                        height * 0.42f, width * 0.038f, 0xFFB7BCD0);
                drawButton(canvas, width / 2f, height * 0.57f, "START");
            } else {
                long remaining = running
                        ? Math.max(0L, (endTime - System.currentTimeMillis() + 999L) / 1000L)
                        : 0L;
                drawCentered(canvas, String.valueOf(score), height * 0.26f,
                        width * 0.17f, 0xFFFFFFFF);
                drawCentered(canvas, running ? remaining + " SECONDS" : "TIME'S UP",
                        height * 0.32f, width * 0.045f, ACCENT);
                drawCentered(canvas, "BEST  " + best, height * 0.38f,
                        width * 0.04f, 0xFF858BA3);

                if (running) {
                    float radius = Math.min(width, height) * 0.105f;
                    paint.setColor(0x3370F0C0);
                    canvas.drawCircle(target.centerX(), target.centerY(), radius * 1.24f, paint);
                    paint.setColor(ACCENT);
                    canvas.drawCircle(target.centerX(), target.centerY(), radius, paint);
                    paint.setColor(BACKGROUND);
                    canvas.drawCircle(target.centerX(), target.centerY(), radius * 0.37f, paint);
                } else {
                    drawButton(canvas, width / 2f, height * 0.58f, "PLAY AGAIN");
                }
            }
        }

        private void drawCentered(Canvas canvas, String text, float y, float size, int color) {
            paint.setColor(color);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(size);
            canvas.drawText(text, getWidth() / 2f, y, paint);
        }

        private void drawButton(Canvas canvas, float centerX, float centerY, String label) {
            float buttonWidth = getWidth() * 0.62f;
            float buttonHeight = getHeight() * 0.09f;
            paint.setColor(ACCENT);
            canvas.drawRoundRect(centerX - buttonWidth / 2f, centerY - buttonHeight / 2f,
                    centerX + buttonWidth / 2f, centerY + buttonHeight / 2f,
                    buttonHeight / 2f, buttonHeight / 2f, paint);
            paint.setColor(BACKGROUND);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(getWidth() * 0.05f);
            canvas.drawText(label, centerX, centerY + getWidth() * 0.017f, paint);
        }

        private void startRound() {
            score = 0;
            running = true;
            endTime = System.currentTimeMillis() + ROUND_LENGTH_MS;
            moveTarget();
            handler.removeCallbacks(ticker);
            handler.post(ticker);
            invalidate();
        }

        private void moveTarget() {
            float radius = Math.min(getWidth(), getHeight()) * 0.105f;
            float minX = radius + 12f;
            float maxX = Math.max(minX, getWidth() - radius - 12f);
            float minY = getHeight() * 0.44f + radius;
            float maxY = Math.max(minY, getHeight() * 0.83f - radius);
            float x = minX + random.nextFloat() * (maxX - minX);
            float y = minY + random.nextFloat() * (maxY - minY);
            target.set(x - radius, y - radius, x + radius, y + radius);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() != MotionEvent.ACTION_DOWN) {
                return true;
            }
            if (!running) {
                startRound();
            } else if (target.contains(event.getX(), event.getY())) {
                score++;
                if (score > best) {
                    best = score;
                    getPreferences(MODE_PRIVATE).edit().putInt("best", best).apply();
                }
                moveTarget();
                invalidate();
            }
            return true;
        }

        @Override
        protected void onDetachedFromWindow() {
            handler.removeCallbacks(ticker);
            super.onDetachedFromWindow();
        }
    }
}
