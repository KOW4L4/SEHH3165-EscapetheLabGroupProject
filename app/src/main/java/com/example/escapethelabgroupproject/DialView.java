package com.example.escapethelabgroupproject;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class DialView extends View {

    private Paint dialPaint;
    private Paint indicatorPaint;
    private Paint tickPaint;
    private float dialRadius;
    private float currentAngle = 0f; // Current angle of the dial in degrees
    private float previousAngle = 0f; // Previous angle for calculating rotation
    private int pointerId1 = -1, pointerId2 = -1; // Track two fingers
    private float pointer1X, pointer1Y, pointer2X, pointer2Y; // Coordinates of two fingers
    private OnAngleChangeListener angleChangeListener;

    public DialView(Context context) {
        super(context);
        init();
    }

    public DialView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Paint for the dial (circle)
        dialPaint = new Paint();
        dialPaint.setColor(Color.DKGRAY);
        dialPaint.setStyle(Paint.Style.FILL);
        dialPaint.setAntiAlias(true);

        // Paint for the angle indicator (line)
        indicatorPaint = new Paint();
        indicatorPaint.setColor(Color.YELLOW);
        indicatorPaint.setStrokeWidth(15f);
        indicatorPaint.setAntiAlias(true);
        indicatorPaint.setStrokeCap(Paint.Cap.ROUND);

        // Paint for tick marks
        tickPaint = new Paint();
        tickPaint.setColor(Color.WHITE);
        tickPaint.setStrokeWidth(5f);
        tickPaint.setAntiAlias(true);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // Calculate the radius based on the view size
        dialRadius = Math.min(w, h) / 2f - 30f; // Adjusted for larger size and padding
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Draw the dial (circle)
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        canvas.drawCircle(centerX, centerY, dialRadius, dialPaint);

        // Draw tick marks every 10 degrees
        for (int angle = 0; angle < 360; angle += 10) {
            float tickLength = (angle % 90 == 0) ? 20f : 10f; // Longer ticks at 0°, 90°, 180°, 270°
            float startX = centerX + (dialRadius - tickLength) * (float) Math.cos(Math.toRadians(angle));
            float startY = centerY + (dialRadius - tickLength) * (float) Math.sin(Math.toRadians(angle));
            float endX = centerX + dialRadius * (float) Math.cos(Math.toRadians(angle));
            float endY = centerY + dialRadius * (float) Math.sin(Math.toRadians(angle));
            canvas.drawLine(startX, startY, endX, endY, tickPaint);
        }

        // Draw the angle indicator (line)
        float indicatorX = centerX + (dialRadius - 20f) * (float) Math.cos(Math.toRadians(currentAngle));
        float indicatorY = centerY + (dialRadius - 20f) * (float) Math.sin(Math.toRadians(currentAngle));
        canvas.drawLine(centerX, centerY, indicatorX, indicatorY, indicatorPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int pointerCount = event.getPointerCount();
        int action = event.getActionMasked();
        int actionIndex = event.getActionIndex();

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                // Track up to two fingers
                if (pointerCount == 1 && pointerId1 == -1) {
                    pointerId1 = event.getPointerId(actionIndex);
                    pointer1X = event.getX(actionIndex);
                    pointer1Y = event.getY(actionIndex);
                } else if (pointerCount == 2 && pointerId2 == -1) {
                    pointerId2 = event.getPointerId(actionIndex);
                    pointer2X = event.getX(actionIndex);
                    pointer2Y = event.getY(actionIndex);
                    // Calculate the initial angle between the two fingers
                    previousAngle = (float) Math.toDegrees(Math.atan2(pointer2Y - pointer1Y, pointer2X - pointer1X));
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (pointerCount >= 2 && pointerId1 != -1 && pointerId2 != -1) {
                    // Find the current positions of the two fingers
                    int index1 = event.findPointerIndex(pointerId1);
                    int index2 = event.findPointerIndex(pointerId2);
                    if (index1 != -1 && index2 != -1) {
                        pointer1X = event.getX(index1);
                        pointer1Y = event.getY(index1);
                        pointer2X = event.getX(index2);
                        pointer2Y = event.getY(index2);

                        // Calculate the new angle between the two fingers
                        float newAngle = (float) Math.toDegrees(Math.atan2(pointer2Y - pointer1Y, pointer2X - pointer1X));
                        // Calculate the rotation delta
                        float deltaAngle = newAngle - previousAngle;
                        previousAngle = newAngle;

                        // Update the dial's angle
                        currentAngle += deltaAngle;
                        // Normalize the angle to stay within 0-360 degrees
                        currentAngle = (currentAngle + 360) % 360;

                        // Notify the listener of the angle change
                        if (angleChangeListener != null) {
                            angleChangeListener.onAngleChanged(currentAngle);
                        }

                        // Redraw the dial
                        invalidate();
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL:
                // Release the finger that was lifted
                int pointerId = event.getPointerId(actionIndex);
                if (pointerId == pointerId1) {
                    pointerId1 = -1;
                } else if (pointerId == pointerId2) {
                    pointerId2 = -1;
                }
                break;
        }
        return true;
    }

    // Get the current angle of the dial
    public float getCurrentAngle() {
        return currentAngle;
    }

    // Set a listener to be notified of angle changes
    public void setOnAngleChangeListener(OnAngleChangeListener listener) {
        this.angleChangeListener = listener;
    }

    // Interface for angle change listener
    public interface OnAngleChangeListener {
        void onAngleChanged(float angle);
    }
}