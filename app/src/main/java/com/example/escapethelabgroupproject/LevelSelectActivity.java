package com.example.escapethelabgroupproject;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class LevelSelectActivity extends AppCompatActivity {
    private UserManager userManager;
    private Button[] levelButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_select_layout); // Updated layout name

        userManager = new UserManager(this);

        int[] buttonIds = {
                R.id.level1_button, R.id.level2_button, R.id.level3_button,
                R.id.level4_button, R.id.level5_button, R.id.level6_button,
                R.id.level7_button, R.id.level8_button, R.id.level9_button,
                R.id.level10_button, R.id.level11_button, R.id.level12_button
        };

        levelButtons = new Button[buttonIds.length];

        for (int i = 0; i < buttonIds.length; i++) {
            final int levelNumber = i + 1;
            Button button = findViewById(buttonIds[i]);
            levelButtons[i] = button;
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startGameLevel(levelNumber);
                }
            });
        }

        // Update level buttons (enable/disable) based on user progress
        updateLevelButtons();

        Button exitButton = findViewById(R.id.exit_button);
        exitButton.setOnClickListener(v -> {
            // Navigate back to the main page
            finish(); // Ends the current activity and returns to the main page
        });

        Button scoreboardButton = findViewById(R.id.scoreboard_button);
        scoreboardButton.setOnClickListener(v -> {
            startActivity(new Intent(this, ScoreboardActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateLevelButtons(); // Force refresh when returning
    }

    private void updateLevelButtons() {
        int highestCompletedStage = userManager.getUserHighestCompletedStage();
        Log.d("LevelSelect", "Highest completed stage: " + highestCompletedStage);

        // Enable all completed stages + the next one
        for (int i = 0; i < levelButtons.length; i++) {
            int stageNumber = i + 1; // Convert to 1-based index
            boolean isEnabled = stageNumber <= (highestCompletedStage + 1);
            levelButtons[i].setEnabled(isEnabled);

            // Visual feedback
            levelButtons[i].setAlpha(isEnabled ? 1.0f : 0.5f);

            // Debug logging
            Log.d("LevelSelect", "Stage " + stageNumber +
                    " enabled: " + isEnabled +
                    " (highest: " + highestCompletedStage + ")");
        }
    }

    private void startGameLevel(int level) {
        Intent intent = new Intent(LevelSelectActivity.this, GameActivity.class);
        intent.putExtra("LEVEL_NUMBER", level);
        startActivity(intent);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
    }
}