package com.example.escapethelabgroupproject;

import android.content.ClipData;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class Stage10Fragment extends Fragment {

    private UserManager userManager;
    private View shapeCircle, shapeSquare, shapeRectangle;
    private View shadowCircle, shadowSquare, shadowRectangle;
    private TextView resultText;
    private Button backButton;
    private ProgressBar progressBar;
    private LinearLayout shapeSelectionLayout; // Reference to the LinearLayout holding the shapes
    private float initialCircleX, initialCircleY; // Initial positions for circle
    private float initialSquareX, initialSquareY; // Initial positions for square
    private float initialRectangleX, initialRectangleY; // Initial positions for rectangle
    private MediaPlayer dragSoundPlayer; // For drag start sound
    private MediaPlayer failSoundPlayer; // For unsuccessful overlap sound
    private MediaPlayer successSoundPlayer; // For successful overlap sound
    private int correctMatches; // Track the number of correct matches

    public Stage10Fragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stage10, container, false);
        userManager = new UserManager(requireContext()); // Initialize UserManager
        // Initialize views
        shapeCircle = view.findViewById(R.id.shape_circle);
        shapeSquare = view.findViewById(R.id.shape_square);
        shapeRectangle = view.findViewById(R.id.shape_rectangle);
        shadowCircle = view.findViewById(R.id.shadow_circle);
        shadowSquare = view.findViewById(R.id.shadow_square);
        shadowRectangle = view.findViewById(R.id.shadow_rectangle);
        resultText = view.findViewById(R.id.result_text);
        backButton = view.findViewById(R.id.back_button);
        progressBar = view.findViewById(R.id.progress_bar);
        shapeSelectionLayout = (LinearLayout) shapeCircle.getParent(); // Get the LinearLayout holding the shapes

        // Store the initial positions of the shapes
        shapeCircle.post(() -> {
            initialCircleX = shapeCircle.getX();
            initialCircleY = shapeCircle.getY();
            android.util.Log.d("Stage10", "Initial Circle Position: (" + initialCircleX + ", " + initialCircleY + ")");
        });
        shapeSquare.post(() -> {
            initialSquareX = shapeSquare.getX();
            initialSquareY = shapeSquare.getY();
            android.util.Log.d("Stage10", "Initial Square Position: (" + initialSquareX + ", " + initialSquareY + ")");
        });
        shapeRectangle.post(() -> {
            initialRectangleX = shapeRectangle.getX();
            initialRectangleY = shapeRectangle.getY();
            android.util.Log.d("Stage10", "Initial Rectangle Position: (" + initialRectangleX + ", " + initialRectangleY + ")");
        });

        // Initialize sound players
        dragSoundPlayer = MediaPlayer.create(getContext(), R.raw.drag_start);
        failSoundPlayer = MediaPlayer.create(getContext(), R.raw.fail);
        successSoundPlayer = MediaPlayer.create(getContext(), R.raw.success);

        // Adjust volume levels
        if (dragSoundPlayer != null) {
            dragSoundPlayer.setVolume(0.8f, 0.8f); // 80% volume
        }
        if (failSoundPlayer != null) {
            failSoundPlayer.setVolume(0.3f, 0.3f); // 30% volume
        }
        if (successSoundPlayer != null) {
            successSoundPlayer.setVolume(0.5f, 0.5f); // 50% volume
        }

        // Initialize correct matches counter
        correctMatches = 0;

        // Set up drag listeners for the shapes
        View.OnTouchListener dragListener = new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    // Play drag start sound
                    if (dragSoundPlayer != null) {
                        dragSoundPlayer.start();
                    }
                    // Scale animation for drag start
                    ScaleAnimation scaleAnimation = new ScaleAnimation(
                            1f, 1.2f, // Start and end scale X
                            1f, 1.2f, // Start and end scale Y
                            Animation.RELATIVE_TO_SELF, 0.5f, // Pivot X
                            Animation.RELATIVE_TO_SELF, 0.5f  // Pivot Y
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
        };
        shapeCircle.setOnTouchListener(dragListener);
        shapeSquare.setOnTouchListener(dragListener);
        shapeRectangle.setOnTouchListener(dragListener);

        // Set up drop listeners for the shadows
        View.OnDragListener dropListener = new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {
                View draggedView = (View) event.getLocalState();

                switch (event.getAction()) {
                    case DragEvent.ACTION_DROP:
                        // Ensure the shape is visible during the drag
                        draggedView.setVisibility(View.VISIBLE);

                        float x = v.getX() + event.getX() - (draggedView.getWidth() / 2);
                        float y = v.getY() + event.getY() - (draggedView.getHeight() / 2);

                        // Calculate the distance between the drop position and the shadow's position
                        float distance = (float) Math.sqrt(
                                Math.pow(x - v.getX(), 2) +
                                        Math.pow(y - v.getY(), 2)
                        );

                        android.util.Log.d("Stage10", "Drop Position: (" + x + ", " + y + ")");
                        android.util.Log.d("Stage10", "Shadow Position: (" + v.getX() + ", " + v.getY() + ")");
                        android.util.Log.d("Stage10", "Distance: " + distance);

                        if (distance < 10) {
                            // Check if the shape matches the shadow
                            String shapeTag = (String) draggedView.getTag();
                            String shadowTag = (String) v.getTag();
                            if (shapeTag.equals(shadowTag)) {
                                // Correct match
                                // Fade animation for correct placement
                                AlphaAnimation fadeOut = new AlphaAnimation(1f, 0f);
                                fadeOut.setDuration(500);
                                fadeOut.setFillAfter(true);
                                draggedView.startAnimation(fadeOut);

                                // Remove the shape from the selection layout
                                shapeSelectionLayout.removeView(draggedView);

                                // Set the appropriate green drawable based on the shadow's tag
                                switch (shadowTag) {
                                    case "circle":
                                        v.setBackgroundResource(R.drawable.circle_shadow_green);
                                        break;
                                    case "square":
                                        v.setBackgroundResource(R.drawable.square_shadow_green);
                                        break;
                                    case "rectangle":
                                        v.setBackgroundResource(R.drawable.rectangle_shadow_green);
                                        break;
                                }
                                draggedView.setOnTouchListener(null); // Disable further dragging
                                correctMatches++;
                                resultText.setText("Correct match! " + (3 - correctMatches) + " shapes left.");
                                // Add fade-in animation for feedback
                                AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
                                fadeIn.setDuration(500);
                                resultText.startAnimation(fadeIn);
                                progressBar.setProgress(correctMatches); // Update ProgressBar

                                // Play success sound for each successful match
                                if (successSoundPlayer != null) {
                                    successSoundPlayer.start();
                                }

                                android.util.Log.d("Stage10", "Shadow " + shadowTag + " Position After Match: (" + v.getX() + ", " + v.getY() + ")");
                                android.util.Log.d("Stage10", "Shape " + shapeTag + " Removed from Selection Layout");

                                // Check if all shapes are correctly matched
                                if (correctMatches == 3) {
                                    // All shapes matched
                                    resultText.setText("Success! All shapes match their shadows!");
                                    // Add fade-in animation for feedback
                                    AlphaAnimation successFadeIn = new AlphaAnimation(0f, 1f);
                                    successFadeIn.setDuration(500);
                                    resultText.startAnimation(successFadeIn);
                                    backButton.setVisibility(View.VISIBLE);
                                }
                            } else {
                                // Incorrect shadow
                                resetShapePosition(draggedView);
                                resultText.setText("Wrong shadow! Try again.");
                                // Add fade-in animation for feedback
                                AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
                                fadeIn.setDuration(500);
                                resultText.startAnimation(fadeIn);
                                if (failSoundPlayer != null) {
                                    failSoundPlayer.start();
                                }
                            }
                        } else {
                            // Too far from the shadow
                            resetShapePosition(draggedView);
                            resultText.setText("Try Again! Not quite there.");
                            // Add fade-in animation for feedback
                            AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
                            fadeIn.setDuration(500);
                            resultText.startAnimation(fadeIn);
                            if (failSoundPlayer != null) {
                                failSoundPlayer.start();
                            }
                        }
                        break;

                    case DragEvent.ACTION_DRAG_ENDED:
                        if (!event.getResult()) {
                            // Reset to the initial position if the drop wasn't handled
                            resetShapePosition(draggedView);
                            resultText.setText("Drag each shape to its matching shadow!");
                            // Add fade-in animation for feedback
                            AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
                            fadeIn.setDuration(500);
                            resultText.startAnimation(fadeIn);
                            if (failSoundPlayer != null) {
                                failSoundPlayer.start();
                            }
                        }
                        // Reset scale animation
                        ScaleAnimation scaleAnimation = new ScaleAnimation(
                                1.2f, 1f, // Start and end scale X
                                1.2f, 1f, // Start and end scale Y
                                Animation.RELATIVE_TO_SELF, 0.5f, // Pivot X
                                Animation.RELATIVE_TO_SELF, 0.5f  // Pivot Y
                        );
                        scaleAnimation.setDuration(200);
                        scaleAnimation.setFillAfter(true);
                        draggedView.startAnimation(scaleAnimation);
                        break;
                }
                return true;
            }
        };
        shadowCircle.setOnDragListener(dropListener);
        shadowSquare.setOnDragListener(dropListener);
        shadowRectangle.setOnDragListener(dropListener);

        // Set up the back button click listener
        backButton.setOnClickListener(v -> {
            userManager.updateUserProgress(10); // Mark Stage 8 as completed
            if (getActivity() != null) {
                getActivity().finish(); // End the current activity to return to the previous screen
            }
        });

        return view;
    }

    // Helper method to reset a shape to its initial position
    private void resetShapePosition(View shape) {
        if (shape == shapeCircle) {
            shape.setX(initialCircleX);
            shape.setY(initialCircleY);
        } else if (shape == shapeSquare) {
            shape.setX(initialSquareX);
            shape.setY(initialSquareY);
        } else if (shape == shapeRectangle) {
            shape.setX(initialRectangleX);
            shape.setY(initialRectangleY);
        }
        shape.setVisibility(View.VISIBLE); // Ensure the shape is visible
        android.util.Log.d("Stage10", "Reset Position for " + shape.getTag() + ": (" + shape.getX() + ", " + shape.getY() + ")");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Release MediaPlayer resources
        if (dragSoundPlayer != null) {
            dragSoundPlayer.release();
            dragSoundPlayer = null;
        }
        if (failSoundPlayer != null) {
            failSoundPlayer.release();
            failSoundPlayer = null;
        }
        if (successSoundPlayer != null) {
            successSoundPlayer.release();
            successSoundPlayer = null;
        }
    }
}