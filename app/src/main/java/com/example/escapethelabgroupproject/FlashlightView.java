package com.example.escapethelabgroupproject;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

public class FlashlightView extends View {

    private Paint darkPaint;
    private Paint clearPaint;
    private float flashlightX;
    private float flashlightY;
    private float flashlightRadius;
    private Bitmap darkOverlayBitmap;
    private Canvas darkOverlayCanvas;
    private boolean isDarkOverlayEnabled; // Flag to toggle the dark overlay

    public FlashlightView(Context context) {
        super(context);
        init();
    }

    public FlashlightView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Dark overlay paint (fully opaque)
        darkPaint = new Paint();
        darkPaint.setColor(Color.BLACK);
        darkPaint.setAlpha(255); // Fully opaque black to completely hide the maze

        // Flashlight (clear circle) paint
        clearPaint = new Paint();
        clearPaint.setColor(Color.TRANSPARENT);
        clearPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        clearPaint.setAntiAlias(true);

        // Initial flashlight position (will be set later)
        flashlightX = 0;
        flashlightY = 0;
        flashlightRadius = 180f; // Radius for visibility

        // Enable the dark overlay by default
        isDarkOverlayEnabled = true;

        Log.d("FlashlightView", "Initialized with radius: " + flashlightRadius);
    }

    // Set the flashlight position
    public void setFlashlightPosition(float x, float y) {
        this.flashlightX = x;
        this.flashlightY = y;
        Log.d("FlashlightView", "Set position to x=" + x + ", y=" + y);
        invalidate(); // Redraw the view
    }

    // Toggle the dark overlay
    public void setDarkOverlayEnabled(boolean enabled) {
        this.isDarkOverlayEnabled = enabled;
        Log.d("FlashlightView", "Dark overlay enabled: " + enabled);
        invalidate(); // Redraw the view
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // Create a bitmap for the dark overlay
        if (w > 0 && h > 0) {
            darkOverlayBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            darkOverlayCanvas = new Canvas(darkOverlayBitmap);
            Log.d("FlashlightView", "Created dark overlay bitmap: width=" + w + ", height=" + h);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Ensure the bitmap and canvas are initialized
        if (darkOverlayBitmap == null || darkOverlayCanvas == null) {
            Log.d("FlashlightView", "Bitmap or canvas not initialized");
            return;
        }

        if (isDarkOverlayEnabled) {
            // Draw the dark overlay onto the bitmap
            darkOverlayCanvas.drawColor(Color.BLACK, PorterDuff.Mode.SRC);
            Log.d("FlashlightView", "Drawing dark overlay on bitmap: width=" + getWidth() + ", height=" + getHeight());

            // Draw the flashlight (clear circle) on the bitmap to create a transparent hole
            darkOverlayCanvas.drawCircle(flashlightX, flashlightY, flashlightRadius, clearPaint);
            Log.d("FlashlightView", "Drawing flashlight on bitmap at x=" + flashlightX + ", y=" + flashlightY + ", radius=" + flashlightRadius);

            // Draw the bitmap onto the main canvas
            canvas.drawBitmap(darkOverlayBitmap, 0, 0, null);
        } else {
            // If the dark overlay is disabled, draw nothing (fully transparent)
            Log.d("FlashlightView", "Dark overlay disabled, drawing nothing");
        }
    }
}