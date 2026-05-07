package com.example.escapethelabgroupproject;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Stage4Fragment extends Fragment {

    // UI Components
    private ImageView micButton;
    private Button completionButton;
    private TextView statusText, patternText;
    private ProgressBar recordingProgress;

    // Game state
    private boolean isRecording = false;
    private boolean isUnlocked = false;
    private UserManager userManager;
    private Handler handler = new Handler(Looper.getMainLooper());

    // Rhythm pattern tracking
    private List<Long> targetPattern; // The pattern player needs to match
    private List<Long> userPattern = new ArrayList<>(); // User's input pattern
    private long startTime; // To track press timing
    private int attemptCount = 0;
    private static final int MAX_ATTEMPTS = 3;

    public Stage4Fragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stage4, container, false);

        // Initialize UI components
        micButton = view.findViewById(R.id.micButton);
        completionButton = view.findViewById(R.id.completionButton);
        statusText = view.findViewById(R.id.statusText);
        patternText = view.findViewById(R.id.patternText);
        recordingProgress = view.findViewById(R.id.recordingProgress);

        userManager = new UserManager(requireContext());

        // Set target rhythm pattern (in milliseconds)
        // This represents a dot-dash-dot-dash pattern (Morse code style)
        // Dot: 500ms (below 1000ms threshold)
        // Dash: 1500ms (above 1000ms threshold)
        targetPattern = Arrays.asList(500L, 1500L, 500L, 1500L);

        // Display pattern hint to the player using morse code symbols
        patternText.setText("Voice Lock Pattern: • — • —");

        // Initially hide the completion button
        completionButton.setVisibility(View.INVISIBLE);
        recordingProgress.setVisibility(View.INVISIBLE);

        // Set up microphone button behavior
        setupMicButtonListener();

        // Define behavior for the completion button
        completionButton.setOnClickListener(v -> {
            userManager.updateUserProgress(4);
            statusText.setText("Stage 4 Completed! Stage 5 Unlocked!");

            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        return view;
    }

    private void setupMicButtonListener() {
        micButton.setOnTouchListener((view, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    // Start recording when button is pressed
                    if (!isUnlocked && userPattern.size() < targetPattern.size()) {
                        handleMicPress();
                    }
                    break;

                case MotionEvent.ACTION_UP:
                    // Stop recording when button is released
                    if (isRecording && !isUnlocked) {
                        handleMicRelease();
                    }
                    break;
            }
            return true;
        });
    }

    private void handleMicPress() {
        isRecording = true;
        startTime = System.currentTimeMillis();

        // Show visual feedback
        micButton.setScaleX(1.2f);
        micButton.setScaleY(1.2f);

        // Show progress bar for visual feedback
        recordingProgress.setVisibility(View.VISIBLE);
        recordingProgress.setProgress(0);

        // Animate progress bar to show recording duration
        startProgressAnimation();

        // Vibrate for haptic feedback
        Vibrator vibrator = (Vibrator) requireActivity().getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(100);
        }

        statusText.setText("Recording voice pattern...");
    }

    private void handleMicRelease() {
        isRecording = false;

        // Reset visual feedback
        micButton.setScaleX(1.0f);
        micButton.setScaleY(1.0f);
        recordingProgress.setVisibility(View.INVISIBLE);
        handler.removeCallbacksAndMessages(null); // Stop progress animation

        // Calculate how long the button was held
        long pressDuration = System.currentTimeMillis() - startTime;
        userPattern.add(pressDuration);

        // Determine if this was a dot or dash
        boolean isDot = pressDuration < 1000;
        String pressType = isDot ? "dot (•)" : "dash (—)";

        // Show visual feedback about the recorded segment
        String feedback = "Recorded: " + pressType + " (" + userPattern.size() + " of " + targetPattern.size() + ")";
        statusText.setText(feedback);

        // If user has completed the pattern, check if it matches
        if (userPattern.size() == targetPattern.size()) {
            checkPattern();
        }
    }

    private void startProgressAnimation() {
        final int MAX_PROGRESS = 100;
        final int ANIMATION_DURATION_MS = 3000; // 3 seconds max recording time
        final int UPDATE_INTERVAL_MS = 30;
        final int DOT_THRESHOLD_PROGRESS = (1000 * MAX_PROGRESS) / ANIMATION_DURATION_MS; // Progress value at 1000ms

        Runnable progressUpdater = new Runnable() {
            int progress = 0;
            boolean dotThresholdPassed = false;

            @Override
            public void run() {
                progress += (UPDATE_INTERVAL_MS * MAX_PROGRESS) / ANIMATION_DURATION_MS;

                // Check if we just crossed the dot/dash threshold
                if (!dotThresholdPassed && progress >= DOT_THRESHOLD_PROGRESS) {
                    dotThresholdPassed = true;
                    // Change progress bar color to indicate "dash" territory
                    recordingProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFFC62828)); // Deep red

                    // Provide a quick vibration to indicate threshold passing
                    Vibrator vibrator = (Vibrator) requireActivity().getSystemService(Context.VIBRATOR_SERVICE);
                    if (vibrator != null && vibrator.hasVibrator()) {
                        vibrator.vibrate(50); // Short vibration
                    }
                }

                if (progress <= MAX_PROGRESS && isRecording) {
                    recordingProgress.setProgress(progress);
                    handler.postDelayed(this, UPDATE_INTERVAL_MS);
                } else if (progress > MAX_PROGRESS && isRecording) {
                    // Force release if held too long
                    handleMicRelease();
                }
            }
        };

        // Set initial progress bar color to blue (for "dot" press)
        recordingProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF3F51B5)); // Blue

        handler.post(progressUpdater);
    }

    private void checkPattern() {
        boolean isMatch = true;

        // Define threshold for dot/dash classification
        final long DOT_THRESHOLD = 1000; // Anything under 1000ms is a DOT

        // Check if user pattern matches the expected dot-dash-dot-dash pattern
        for (int i = 0; i < targetPattern.size(); i++) {
            long userPress = userPattern.get(i);
            boolean expectedDot = targetPattern.get(i) < DOT_THRESHOLD;
            boolean userPressDot = userPress < DOT_THRESHOLD;

            // If expected dot but got dash, or expected dash but got dot
            if (expectedDot != userPressDot) {
                isMatch = false;
                break;
            }
        }

        attemptCount++;

        if (isMatch) {
            unlockSystem();
        } else {
            // Reset and let the user try again
            userPattern.clear();

            if (attemptCount >= MAX_ATTEMPTS) {
                statusText.setText("Too many failed attempts. Pattern reset. Here's a hint...");
                patternText.setText("Try: Dot-Dash-Dot-Dash (• — • —)");
                attemptCount = 0;
            } else {
                statusText.setText("Pattern incorrect. Try again! Attempt " + attemptCount + "/" + MAX_ATTEMPTS);
            }

            // Provide haptic feedback for incorrect pattern
            Vibrator vibrator = (Vibrator) requireActivity().getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(new long[]{0, 100, 100, 100}, -1);
            }
        }
    }

    private void unlockSystem() {
        isUnlocked = true;

        // Update status text
        statusText.setText("Voice pattern recognized! Access granted.");
        statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

        // Play the success sound effect
        MediaPlayer mediaPlayer = MediaPlayer.create(requireContext(), R.raw.success_stage4); // Replace success_stage4.mp3 with success_stage4.wav
        mediaPlayer.start();
        mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release()); // Release MediaPlayer after sound finishes

        // Update UI components
        micButton.setVisibility(View.INVISIBLE);
        completionButton.setVisibility(View.VISIBLE);
        patternText.setVisibility(View.INVISIBLE);

        // Provide haptic feedback
        Vibrator vibrator = (Vibrator) requireActivity().getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(500);
        }
    }
}

