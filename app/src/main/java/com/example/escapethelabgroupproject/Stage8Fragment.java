package com.example.escapethelabgroupproject;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class Stage8Fragment extends Fragment {
    private UserManager userManager; // UserManager for tracking progress
    private Vibrator vibrator; // For vibration feedback
    private View correctButton;
    private Button[] buttons = new Button[1];
    private TextView resultText;
    private float initialX, initialY;
    private MediaPlayer mediaPlayer; // For success sound
    private boolean isOverlapping; // Track if the draggable object is overlapping the target

    public Stage8Fragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize Vibrator
        vibrator = (Vibrator) requireActivity().getSystemService(Activity.VIBRATOR_SERVICE);
        if (vibrator == null) {
            Log.e("Stage8Fragment", "Vibrator service is null");
        } else if (!vibrator.hasVibrator()) {
            Log.e("Stage8Fragment", "Device does not have a vibrator");
        } else {
            Log.d("Stage8Fragment", "Vibrator service initialized successfully");
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        userManager = new UserManager(requireContext()); // Initialize UserManager
        View view = inflater.inflate(R.layout.fragment_stage8, container, false);
        FrameLayout targetLayout = view.findViewById(R.id.target_frame);
        LinearLayout buttonLayout = view.findViewById(R.id.button_layout);
        resultText = view.findViewById(R.id.result_text);
        Button backButton = view.findViewById(R.id.back_button);

        backButton.setVisibility(View.INVISIBLE);
        isOverlapping = false; // Initialize overlapping state

        // Initialize buttons
        buttons[0] = new Button(requireContext());
        buttons[0].setText("Drag me");

        int sizeInDp = 75; // Set the size to 75dp for both width and height (smaller size)
        float scale = getResources().getDisplayMetrics().density;
        int sizeInPx = (int) (sizeInDp * scale + 0.5f); // Convert dp to pixels

        for (Button button : buttons) {
            button.setLayoutParams(new LinearLayout.LayoutParams(
                    sizeInPx, // Width in pixels
                    sizeInPx  // Height in pixels
            ));
            buttonLayout.addView(button);
            button.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        initialX = v.getX();
                        initialY = v.getY();
                        ScaleAnimation scaleAnimation = new ScaleAnimation(
                                1f, 1.2f,
                                1f, 1.2f,
                                Animation.RELATIVE_TO_SELF, 0.5f,
                                Animation.RELATIVE_TO_SELF, 0.5f
                        );
                        scaleAnimation.setDuration(200);
                        scaleAnimation.setFillAfter(true);
                        v.startAnimation(scaleAnimation);

                        ClipData data = ClipData.newPlainText("", "");
                        View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);
                        v.startDragAndDrop(data, shadowBuilder, v, 0);
                        return true;
                    }
                    return false;
                }
            });
        }

        correctButton = new View(requireContext());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(sizeInPx, sizeInPx);
        correctButton.setLayoutParams(params);
        // Remove the background to make the correctButton invisible
        correctButton.setBackground(null);
        targetLayout.addView(correctButton);

        // Set a specific position for the correctButton within the targetLayout
        targetLayout.post(() -> {
            float targetX = 100; // Set X position to 100 pixels from the left of targetLayout
            float targetY = 50;  // Set Y position to 50 pixels from the top of targetLayout
            correctButton.setX(targetX);
            correctButton.setY(targetY);
            Log.d("Stage8Fragment", "Target Layout Width: " + targetLayout.getWidth() +
                    ", Height: " + targetLayout.getHeight() +
                    ", Correct Button Position X: " + targetX +
                    ", Y: " + targetY);
        });

        targetLayout.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {
                View draggedView = (View) event.getLocalState();
                switch (event.getAction()) {
                    case DragEvent.ACTION_DRAG_LOCATION:
                        // Track the position of the draggable object during drag
                        float x = event.getX() - (draggedView.getWidth() / 2);
                        float y = event.getY() - (draggedView.getHeight() / 2);

                        float distance = (float) Math.sqrt(
                                Math.pow(x - correctButton.getX(), 2) +
                                        Math.pow(y - correctButton.getY(), 2)
                        );

                        Log.d("Stage8Fragment", "ACTION_DRAG_LOCATION - Distance: " + distance +
                                ", x: " + x + ", y: " + y +
                                ", correctButton X: " + correctButton.getX() +
                                ", correctButton Y: " + correctButton.getY());

                        // Check if the draggable object is overlapping the target
                        if (distance < 100) { // Adjust threshold for overlap detection
                            if (!isOverlapping) {
                                Log.d("Stage8Fragment", "Overlapping - Vibrating for 100ms");
                                vibrateDevice(100); // Vibrate to indicate overlap
                                isOverlapping = true;
                            }
                        } else {
                            isOverlapping = false;
                        }
                        break;

                    case DragEvent.ACTION_DROP:
                        x = event.getX() - (draggedView.getWidth() / 2);
                        y = event.getY() - (draggedView.getHeight() / 2);

                        distance = (float) Math.sqrt(
                                Math.pow(x - correctButton.getX(), 2) +
                                        Math.pow(y - correctButton.getY(), 2)
                        );

                        Log.d("Stage8Fragment", "ACTION_DROP - Distance: " + distance +
                                ", x: " + x + ", y: " + y +
                                ", correctButton X: " + correctButton.getX() +
                                ", correctButton Y: " + correctButton.getY());

                        // Complete the stage if the object is overlapping the target
                        if (isOverlapping) { // Check overlapping state instead of distance
                            AlphaAnimation fadeOut = new AlphaAnimation(1f, 0f);
                            fadeOut.setDuration(500);
                            fadeOut.setFillAfter(true);
                            draggedView.startAnimation(fadeOut);
                            resultText.setText("Correct!");

                            // Play success sound effect
                            mediaPlayer = MediaPlayer.create(requireContext(), R.raw.success_stage4);
                            mediaPlayer.start();
                            mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release());

                            backButton.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    userManager.updateUserProgress(8);
                                    if (getActivity() != null) {
                                        getActivity().finish(); // End the current activity to return to the previous screen
                                    }
                                }
                            });

                            backButton.setVisibility(View.VISIBLE);
                        } else {
                            ((Button) draggedView).setX(initialX);
                            ((Button) draggedView).setY(initialY);
                            resultText.setText("Incorrect, try again.");
                        }
                        break;

                    case DragEvent.ACTION_DRAG_ENDED:
                        ScaleAnimation scaleAnimation = new ScaleAnimation(
                                1.2f, 1f,
                                1.2f, 1f,
                                Animation.RELATIVE_TO_SELF, 0.5f,
                                Animation.RELATIVE_TO_SELF, 0.5f
                        );
                        scaleAnimation.setDuration(200);
                        scaleAnimation.setFillAfter(true);
                        draggedView.startAnimation(scaleAnimation);
                        // Reset overlapping state
                        isOverlapping = false;
                        new android.os.Handler().postDelayed(() -> {
                            if (vibrator != null) {
                                vibrator.cancel();
                            }
                        }, 200); // Delay cancellation to ensure vibration completes
                        break;
                }
                return true;
            }
        });
        return view;
    }

    private void vibrateDevice(long duration) {
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Modern API (API 26+)
                VibrationEffect effect = VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE);
                vibrator.vibrate(effect);
                Log.d("Stage8Fragment", "Using VibrationEffect API");
            } else {
                // Legacy API
                long[] pattern = {0, duration};
                vibrator.vibrate(pattern, -1);
                Log.d("Stage8Fragment", "Using legacy vibration API");
            }
        } else {
            // Log if vibration isn’t available
            Log.e("Stage8Fragment", "Vibration not available on this device");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (vibrator != null) {
            vibrator.cancel();
        }
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}