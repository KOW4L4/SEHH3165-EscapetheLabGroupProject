package com.example.escapethelabgroupproject;

import android.content.res.Resources;
import android.graphics.Rect;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

public class Stage9Fragment extends Fragment {

    private UserManager userManager;
    private GridLayout mazeGrid;
    private FlashlightView flashlightView;
    private TextView instructionsText;
    private Button backButton;
    private View[][] mazeBlocks; // 10x10 grid of blocks
    private List<View> currentPath; // Track the current path
    private boolean isTouching; // Track if the player is holding the touch
    private boolean isCompleted; // Track if the stage is successfully completed
    private int startRow = 8; // Starting point (bottom-left)
    private int startCol = 1;
    private int endRow = 4; // Endpoint (top-right)
    private int endCol = 5;
    private float blockSizePx; // Store block size for touch calculation
    private float startX, startY; // Store the starting point's coordinates for the flashlight
    private MediaPlayer stepSound; // Sound for each step
    private MediaPlayer resetSound; // Sound for failing (resetting to start)
    private MediaPlayer completeMazeSound; // Sound for successfully reaching the end


    // Maze pattern: 0 = path, 1 = wall
    private int[][] mazePattern = {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, // Row 0
            {1, 0, 0, 0, 0, 0, 0, 0, 1, 1},
            {1, 0, 1, 0, 1, 0, 1, 0, 0, 1},
            {1, 0, 1, 1, 1, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 1, 0, 0, 1}, // Row 4 (E at 5,4)
            {1, 0, 1, 0, 1, 1, 1, 0, 1, 1},
            {1, 1, 0, 1, 0, 0, 0, 0, 0, 1},
            {1, 1, 0, 1, 0, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 1, 0, 1}, // Row 8 (S at 1,8)
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1}  // Row 9
    };

    public Stage9Fragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stage9, container, false);

        // Initialize views
        userManager = new UserManager(requireContext());
        mazeGrid = view.findViewById(R.id.maze_grid);
        flashlightView = view.findViewById(R.id.flashlight_view);
        instructionsText = view.findViewById(R.id.instructions_text);
        backButton = view.findViewById(R.id.back_button);

        // Initialize sound effects
        stepSound = MediaPlayer.create(getContext(), R.raw.step);
        resetSound = MediaPlayer.create(getContext(), R.raw.reset);
        completeMazeSound = MediaPlayer.create(getContext(), R.raw.completemaze);

        stepSound.setVolume(0.4f, 0.4f); // 40% volume
        resetSound.setVolume(0.5f, 0.5f); // 50% volume
        completeMazeSound.setVolume(0.5f, 0.5f); // 50% volume

        // Initialize the maze
        mazeBlocks = new View[10][10];
        currentPath = new ArrayList<>();
        isTouching = false;
        isCompleted = false; // Initialize completion state

        // Calculate block size (e.g., 30dp converted to pixels)
        Resources resources = getResources();
        float blockSizeDp = 30f; // 30dp block size
        blockSizePx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                blockSizeDp,
                resources.getDisplayMetrics()
        );

        // Create the maze grid
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {
                View block = new View(getContext());
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = (int) blockSizePx; // Fixed size in pixels
                params.height = (int) blockSizePx; // Fixed size in pixels
                params.rowSpec = GridLayout.spec(row, 1, 1f);
                params.columnSpec = GridLayout.spec(col, 1, 1f);
                params.setMargins(1, 1, 1, 1); // Small margin for visual separation
                block.setLayoutParams(params);

                // Set the block's background drawable based on the maze pattern
                if (row == startRow && col == startCol) {
                    block.setBackgroundResource(R.drawable.start_block); // Blue for start
                } else if (row == endRow && col == endCol) {
                    block.setBackgroundResource(R.drawable.end_block); // Yellow for end
                } else if (mazePattern[row][col] == 1) {
                    block.setBackgroundResource(R.drawable.wall_block); // Black for walls
                } else {
                    block.setBackgroundResource(R.drawable.path_block); // White for paths
                }

                // Store the block in the grid
                mazeBlocks[row][col] = block;
                mazeGrid.addView(block);
            }
        }

        // Set the initial flashlight position to the starting point
        mazeGrid.post(() -> {
            View startBlock = mazeBlocks[startRow][startCol];
            Rect startRect = new Rect();
            startBlock.getGlobalVisibleRect(startRect);

            // Adjust for the GridLayout's position
            int[] gridLocation = new int[2];
            mazeGrid.getLocationOnScreen(gridLocation);
            startRect.offset(-gridLocation[0], -gridLocation[1]);

            // Set the flashlight position to the center of the starting block
            startX = startRect.centerX();
            startY = startRect.centerY();
            android.util.Log.d("Stage9", "Initial flashlight position: x=" + startX + ", y=" + startY);
            flashlightView.setFlashlightPosition(startX, startY);
        });

        // Update the instruction text to reflect the new endpoint color
        instructionsText.setText("Hold and drag from the start (blue) to the end (yellow) without lifting your finger!");
        // Add fade-in animation for initial instructions
        AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(500);
        instructionsText.startAnimation(fadeIn);

        // Set up touch listener for the maze grid
        mazeGrid.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                float x = event.getX();
                float y = event.getY();

                // Find the block at the touch coordinates
                int touchedRow = -1, touchedCol = -1;
                for (int row = 0; row < 10; row++) {
                    for (int col = 0; col < 10; col++) {
                        View block = mazeBlocks[row][col];
                        Rect blockRect = new Rect();
                        block.getGlobalVisibleRect(blockRect);

                        // Adjust for the GridLayout's position
                        int[] gridLocation = new int[2];
                        mazeGrid.getLocationOnScreen(gridLocation);
                        blockRect.offset(-gridLocation[0], -gridLocation[1]);

                        if (blockRect.contains((int) x, (int) y)) {
                            touchedRow = row;
                            touchedCol = col;
                            break;
                        }
                    }
                    if (touchedRow != -1) break;
                }

                // Log the touch coordinates and calculated row/col for debugging
                android.util.Log.d("Stage9", "Touch event: x=" + x + ", y=" + y + ", row=" + touchedRow + ", col=" + touchedCol);

                // If no block was found, return
                if (touchedRow == -1 || touchedCol == -1) {
                    return true;
                }

                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        // Start touch at the starting point
                        if (touchedRow == startRow && touchedCol == startCol) {
                            isTouching = true;
                            currentPath.clear();
                            currentPath.add(mazeBlocks[touchedRow][touchedCol]);
                            instructionsText.setText("Keep holding and drag to the end! " + "\n" +
                                    "Cannot go back after you made a step!");
                            // Add fade-in animation for feedback
                            AlphaAnimation fadeInAction = new AlphaAnimation(0f, 1f);
                            fadeInAction.setDuration(500);
                            instructionsText.startAnimation(fadeInAction);
                            android.util.Log.d("Stage9", "Touch started at start point: row=" + touchedRow + ", col=" + touchedCol);
                        } else {
                            android.util.Log.d("Stage9", "Touch started at invalid point: row=" + touchedRow + ", col=" + touchedCol);
                        }
                        break;

                    case MotionEvent.ACTION_MOVE:
                        if (isTouching) {
                            // Check if the new position is a valid move
                            if (isValidMove(touchedRow, touchedCol)) {
                                View block = mazeBlocks[touchedRow][touchedCol];
                                if (!currentPath.contains(block)) {
                                    // Add the new block to the path
                                    currentPath.add(block);
                                    // Update colors for the trail and current position
                                    updatePathColors();
                                    // Add scale animation to the current block
                                    ScaleAnimation scaleAnimation = new ScaleAnimation(
                                            1f, 1.2f, // Start and end scale X
                                            1f, 1.2f, // Start and end scale Y
                                            Animation.RELATIVE_TO_SELF, 0.5f, // Pivot X
                                            Animation.RELATIVE_TO_SELF, 0.5f  // Pivot Y
                                    );
                                    scaleAnimation.setDuration(200);
                                    scaleAnimation.setFillAfter(true);
                                    block.startAnimation(scaleAnimation);
                                    // Update flashlight position to the current position (last block in path)
                                    View currentBlock = currentPath.get(currentPath.size() - 1);
                                    Rect currentRect = new Rect();
                                    currentBlock.getGlobalVisibleRect(currentRect);
                                    int[] gridLocation = new int[2];
                                    mazeGrid.getLocationOnScreen(gridLocation);
                                    currentRect.offset(-gridLocation[0], -gridLocation[1]);
                                    float currentX = currentRect.centerX();
                                    float currentY = currentRect.centerY();
                                    flashlightView.setFlashlightPosition(currentX, currentY);
                                    // Play step sound for each move, restarting if already playing
                                    if (stepSound != null) {
                                        if (stepSound.isPlaying()) {
                                            stepSound.stop();
                                            try {
                                                stepSound.prepare(); // Prepare for the next play
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        }
                                        stepSound.start();
                                    }
                                    android.util.Log.d("Stage9", "Moved to: row=" + touchedRow + ", col=" + touchedCol + ", flashlight at x=" + currentX + ", y=" + currentY);
                                }

                                // Check if the player reached the endpoint
                                if (touchedRow == endRow && touchedCol == endCol) {
                                    isTouching = false;
                                    isCompleted = true; // Mark the stage as completed
                                    updatePathColors(); // Update colors to show the entire trail as green
                                    instructionsText.setText("Success! You escaped the maze!");
                                    // Add fade-in animation for feedback
                                    AlphaAnimation fadeInSuccess = new AlphaAnimation(0f, 1f);
                                    fadeInSuccess.setDuration(500);
                                    instructionsText.startAnimation(fadeInSuccess);
                                    backButton.setVisibility(View.VISIBLE);
                                    // Disable the dark overlay to reveal the entire maze
                                    flashlightView.setDarkOverlayEnabled(false);
                                    // Play complete_maze sound
                                    if (completeMazeSound != null) {
                                        completeMazeSound.start();
                                    }
                                    // Disable further touch events
                                    mazeGrid.setOnTouchListener(null);
                                    android.util.Log.d("Stage9", "Reached endpoint: row=" + touchedRow + ", col=" + touchedCol);
                                }
                            }
                        }
                        break;

                    case MotionEvent.ACTION_UP:
                        if (isTouching) {
                            // Reset the path if the player lifts their finger
                            isTouching = false;
                            resetPath();
                            instructionsText.setText("Hold and drag from the start (blue) to the end (yellow) without lifting your finger!");
                            // Add fade-in animation for feedback
                            AlphaAnimation fadeInReset = new AlphaAnimation(0f, 1f);
                            fadeInReset.setDuration(500);
                            instructionsText.startAnimation(fadeInReset);
                            // Play reset sound
                            if (resetSound != null) {
                                resetSound.start();
                            }
                            android.util.Log.d("Stage9", "Touch released, path reset");
                        }
                        break;
                }
                return true;
            }
        });

        // Set up the back button click listener

        return view;
    }

    // Update the colors of the path: trail (red) and current position (green), or entire trail (green) if completed
    private void updatePathColors() {
        for (int i = 0; i < currentPath.size(); i++) {
            View block = currentPath.get(i);
            int row = -1, col = -1;
            for (int r = 0; r < 10; r++) {
                for (int c = 0; c < 10; c++) {
                    if (mazeBlocks[r][c] == block) {
                        row = r;
                        col = c;
                        break;
                    }
                }
            }

            if (isCompleted) {
                // If the stage is completed, turn the entire trail green
                block.setBackgroundResource(R.drawable.current_block); // Green for the entire trail
                backButton.setOnClickListener(v -> {
                    userManager.updateUserProgress(9); // Mark Stage 8 as completed
                    if (getActivity() != null) {
                        getActivity().finish(); // End the current activity to return to the previous screen
                    }
                });
            } else {
                // Normal case: trail is red, current position is green
                if (row == startRow && col == startCol) {
                    block.setBackgroundResource(R.drawable.start_block); // Blue for start
                } else if (row == endRow && col == endCol) {
                    block.setBackgroundResource(R.drawable.end_block); // Yellow for end
                } else if (i == currentPath.size() - 1) {
                    block.setBackgroundResource(R.drawable.current_block); // Green for current position
                } else {
                    block.setBackgroundResource(R.drawable.trail_block); // Red for trail
                }
            }
        }
    }

    // Check if the move to (row, col) is valid
    private boolean isValidMove(int row, int col) {
        // Check if the position is within bounds
        if (row < 0 || row >= 10 || col < 0 || col >= 10) {
            return false;
        }

        // Check if the position is a wall
        if (mazePattern[row][col] == 1) {
            return false;
        }

        // Check if the position is adjacent to the last position in the path
        if (currentPath.isEmpty()) {
            return false;
        }

        View lastBlock = currentPath.get(currentPath.size() - 1);
        int lastRow = -1, lastCol = -1;
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                if (mazeBlocks[r][c] == lastBlock) {
                    lastRow = r;
                    lastCol = c;
                    break;
                }
            }
        }

        // Check if the new position is adjacent (up, down, left, right)
        return (Math.abs(row - lastRow) == 1 && col == lastCol) || (Math.abs(col - lastCol) == 1 && row == lastRow);
    }

    // Reset the path and colors
    private void resetPath() {
        isCompleted = false; // Reset completion state
        for (View block : currentPath) {
            int row = -1, col = -1;
            for (int r = 0; r < 10; r++) {
                for (int c = 0; c < 10; c++) {
                    if (mazeBlocks[r][c] == block) {
                        row = r;
                        col = c;
                        break;
                    }
                }
            }
            if (row == startRow && col == startCol) {
                block.setBackgroundResource(R.drawable.start_block); // Blue for start
            } else if (row == endRow && col == endCol) {
                block.setBackgroundResource(R.drawable.end_block); // Yellow for end
            } else {
                block.setBackgroundResource(R.drawable.path_block); // White for paths
            }
            // Reset any scale animations
            ScaleAnimation scaleAnimation = new ScaleAnimation(
                    1.2f, 1f, // Start and end scale X
                    1.2f, 1f, // Start and end scale Y
                    Animation.RELATIVE_TO_SELF, 0.5f, // Pivot X
                    Animation.RELATIVE_TO_SELF, 0.5f  // Pivot Y
            );
            scaleAnimation.setDuration(200);
            scaleAnimation.setFillAfter(true);
            block.startAnimation(scaleAnimation);
        }
        currentPath.clear();
        // Reset the flashlight position to the starting point
        flashlightView.setFlashlightPosition(startX, startY);
        // Re-enable the dark overlay if the stage is reset
        flashlightView.setDarkOverlayEnabled(true);
        android.util.Log.d("Stage9", "Reset flashlight position to x=" + startX + ", y=" + startY);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Release MediaPlayer resources
        if (stepSound != null) {
            stepSound.release();
            stepSound = null;
        }
        if (resetSound != null) {
            resetSound.release();
            resetSound = null;
        }
        if (completeMazeSound != null) {
            completeMazeSound.release();
            completeMazeSound = null;
        }
    }
}