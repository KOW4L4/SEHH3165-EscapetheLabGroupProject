package com.example.escapethelabgroupproject;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

import java.util.Random;

public class Stage11Fragment extends Fragment {
    private UserManager userManager; // UserManager for tracking progress
    private TextView angleText;
    private DialView dialView;
    private TextView feedbackText;
    private Button backButton;
    private Button unlockButton; // New Unlock button
    private float targetAngle; // The target angle to match
    private static final float ANGLE_TOLERANCE = 1f; // Tolerance of ±1 degrees

    private MediaPlayer dragStartPlayer; // MediaPlayer for drag start sound
    private MediaPlayer stageClearPlayer; // MediaPlayer for stage clear sound

    private MediaPlayer failedUnlock; // MediaPlayer for failed unlock

    public Stage11Fragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stage11, container, false);
        userManager = new UserManager(requireContext()); // Initialize UserManager
        // Initialize views
        angleText = view.findViewById(R.id.angle_text);
        dialView = view.findViewById(R.id.dial_view);
        feedbackText = view.findViewById(R.id.feedback_text);
        backButton = view.findViewById(R.id.back_button);
        unlockButton = view.findViewById(R.id.unlock_button); // Initialize Unlock button

        // Initialize MediaPlayers for sound effects
        dragStartPlayer = MediaPlayer.create(requireContext(), R.raw.dial_rotate_start);
        stageClearPlayer = MediaPlayer.create(requireContext(), R.raw.stage_clear_stage11);
        failedUnlock = MediaPlayer.create(requireContext(), R.raw.failed_unlock);

        // Generate a random target angle between 0 and 360 degrees
        Random random = new Random();
        targetAngle = random.nextFloat() * 360f; // Random angle between 0 and 360
        updateAngleText();

        // Set up the angle change listener
        dialView.setOnAngleChangeListener(angle -> {
            updateAngleText();
            // Play drag sound for each move, restarting if already playing
            if (dragStartPlayer != null) {
                if (dragStartPlayer.isPlaying()) {
                    dragStartPlayer.stop();
                    try {
                        dragStartPlayer.prepare(); // Prepare for the next play
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                dragStartPlayer.start();
            }

        });

        // Set up the unlock button click listener
        unlockButton.setOnClickListener(v -> {
            checkAngleMatch(); // Check if the angle matches when the Unlock button is pressed
        });

        // Set up the back button click listener
        backButton.setOnClickListener(v -> {
            userManager.updateUserProgress(11); // Mark Stage 11 as completed
            if (getActivity() != null) {
                getActivity().finish(); // End the current activity to return to the previous screen
            }
        });

        return view;
    }

    // Update the angle display text
    private void updateAngleText() {
        float currentAngle = dialView.getCurrentAngle();
        angleText.setText(String.format("Target Angle: %.1f° | Current Angle: %.1f°", targetAngle, currentAngle));
    }

    // Check if the current angle matches the target angle within tolerance
    private void checkAngleMatch() {
        float currentAngle = dialView.getCurrentAngle();
        float angleDifference = Math.abs(currentAngle - targetAngle);
        // Also check the difference across the 360-degree boundary
        float angleDifferenceAcrossBoundary = Math.abs(angleDifference - 360f);
        float minDifference = Math.min(angleDifference, angleDifferenceAcrossBoundary);

        if (minDifference <= ANGLE_TOLERANCE) {
            feedbackText.setText("Correct! Safe Unlocked!");
            feedbackText.setTextColor(0xFF4CAF50); // Green for success

            // Play stage clear sound
            if (stageClearPlayer != null) {
                stageClearPlayer.start();
            }

            // Add fade-in animation
            AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
            fadeIn.setDuration(500); // 500ms fade-in
            feedbackText.startAnimation(fadeIn);
            dialView.setEnabled(false); // Disable further rotation
            backButton.setVisibility(View.VISIBLE); // Show the back button
            unlockButton.setVisibility(View.GONE); // Hide the Unlock button
        } else {
            feedbackText.setText("Incorrect! Try Again!");
            feedbackText.setTextColor(0xFFFF0000); // Red for incorrect

            // Play failed unlock, restarting if already playing
            if (failedUnlock != null) {
                if (failedUnlock.isPlaying()) {
                    failedUnlock.stop();
                    try {
                        failedUnlock.prepare(); // Prepare for the next play
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                failedUnlock.start();
            }
            // Add fade-in animation
            AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
            fadeIn.setDuration(500); // 500ms fade-in
            feedbackText.startAnimation(fadeIn);
            // User can continue rotating the dial; no need to disable it
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Release MediaPlayer resources to prevent memory leaks
        if (dragStartPlayer != null) {
            dragStartPlayer.release();
            dragStartPlayer = null;
        }
        if (stageClearPlayer != null) {
            stageClearPlayer.release();
            stageClearPlayer = null;
        }
        if (failedUnlock != null) {
            failedUnlock.release();
            failedUnlock = null;
        }
    }
}