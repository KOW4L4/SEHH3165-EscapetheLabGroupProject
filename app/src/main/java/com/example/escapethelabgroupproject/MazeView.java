package com.example.escapethelabgroupproject;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class MazeView extends View {
    private Paint ballPaint;
    private Paint wallPaint;
    private Paint exitPaint;

    private float ballX = 100;
    private float ballY = 100;
    private float ballRadius = 30;

    private boolean isMazeCompleted = false;

    private RectF[] walls;
    private RectF exit;

    public MazeView(Context context) {
        super(context);
        init();
    }

    public MazeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public MazeView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        ballPaint = new Paint();
        ballPaint.setColor(Color.RED);
        ballPaint.setAntiAlias(true);

        wallPaint = new Paint();
        wallPaint.setColor(Color.BLACK);

        exitPaint = new Paint();
        exitPaint.setColor(Color.GREEN);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        float wallThickness = 40;
        walls = new RectF[] {
                new RectF(0, 0, w, wallThickness),
                new RectF(0, 0, wallThickness, h),
                new RectF(w - wallThickness, 0, w, h),
                new RectF(0, h - wallThickness, w, h),
                new RectF(0, h * 0.2f, w * 0.55f, h * 0.2f + wallThickness),
                new RectF(w * 0.35f, h * 0.4f, w, h * 0.4f + wallThickness),
                new RectF(0, h * 0.6f, w * 0.65f, h * 0.6f + wallThickness),
                new RectF(0, h * 0.85f, w * 0.8f, h * 0.85f + wallThickness),
                new RectF(w * 0.6f, h * 0.6f, w * 0.6f + wallThickness, h * 0.74f),
                new RectF(w * 0.4f, h * 0.7f, w * 0.4f + wallThickness, h)
        };

        exit = new RectF(w - wallThickness * 3, h - wallThickness * 3, w - wallThickness, h - wallThickness);

        ballX = wallThickness * 2;
        ballY = wallThickness * 2;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (RectF wall : walls) {
            canvas.drawRect(wall, wallPaint);
        }
        canvas.drawRect(exit, exitPaint);
        canvas.drawCircle(ballX, ballY, ballRadius, ballPaint);
    }

    public void updateBallPosition(float xAccel, float yAccel) {
        if (isMazeCompleted) return;

        ballX += xAccel * -2;
        ballY += yAccel * 2;

        for (RectF wall : walls) {
            if (checkCollision(wall)) {
                if (ballX - ballRadius < wall.right && ballX + ballRadius > wall.left) {
                    if (ballY < wall.top) ballY = wall.top - ballRadius;
                    else if (ballY > wall.bottom) ballY = wall.bottom + ballRadius;
                }
                if (ballY - ballRadius < wall.bottom && ballY + ballRadius > wall.top) {
                    if (ballX < wall.left) ballX = wall.left - ballRadius;
                    else if (ballX > wall.right) ballX = wall.right + ballRadius;
                }
            }
        }

        if (ballX >= exit.left && ballX <= exit.right &&
                ballY >= exit.top && ballY <= exit.bottom) {
            isMazeCompleted = true;
            if (onMazeCompletedListener != null) {
                onMazeCompletedListener.onMazeCompleted();
            }
        }

        int width = getWidth();
        int height = getHeight();

        if (ballX - ballRadius < 0) ballX = ballRadius;
        if (ballX + ballRadius > width) ballX = width - ballRadius;
        if (ballY - ballRadius < 0) ballY = ballRadius;
        if (ballY + ballRadius > height) ballY = height - ballRadius;

        invalidate();
    }

    private boolean checkCollision(RectF wall) {
        return (ballX + ballRadius >= wall.left &&
                ballX - ballRadius <= wall.right &&
                ballY + ballRadius >= wall.top &&
                ballY - ballRadius <= wall.bottom);
    }

    public boolean isMazeCompleted() {
        return isMazeCompleted;
    }

    public interface OnMazeCompletedListener {
        void onMazeCompleted();
    }

    private OnMazeCompletedListener onMazeCompletedListener;

    public void setOnMazeCompletedListener(OnMazeCompletedListener listener) {
        this.onMazeCompletedListener = listener;
    }
}
