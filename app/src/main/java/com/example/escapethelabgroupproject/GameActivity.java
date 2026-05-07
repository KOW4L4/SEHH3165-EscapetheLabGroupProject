package com.example.escapethelabgroupproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class GameActivity extends AppCompatActivity {
    private UserManager userManager;
    private int currentLevel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        userManager = new UserManager(this);
        currentLevel = getIntent().getIntExtra("LEVEL_NUMBER", 1);
        Fragment stageFragment = getStageFragment(currentLevel);

        if (stageFragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, stageFragment)
                    .commit();
        }
    }

    private Fragment getStageFragment(int level) {
        switch (level) {
            case 1: return new Stage1Fragment();
            case 2: return new Stage2Fragment();
            case 3: return new Stage3Fragment();
            case 4: return new Stage4Fragment();
            case 5: return new Stage5Fragment();
            case 6: return new Stage6Fragment();
            case 7: return new Stage7Fragment();
            case 8: return new Stage8Fragment();
            case 9: return new Stage9Fragment();
            case 10: return new Stage10Fragment();
            case 11: return new Stage11Fragment();
            case 12: return new Stage12Fragment();
            default: return null;
        }
    }

   
    public void onStageCompleted(int stageNumber) {
        // Update user progress
        userManager.updateUserProgress(stageNumber);
        
        // Show a congratulatory message
        Toast.makeText(this, "Stage " + stageNumber + " completed!", Toast.LENGTH_SHORT).show();
        
        // If the current level is completed, navigate to the next level or back to level select
        if (stageNumber == currentLevel) {
            int nextLevel = currentLevel + 1;
            
            // Check if there are more levels
            if (nextLevel <= 12) {
                // Go to next level
                Intent intent = new Intent(this, GameActivity.class);
                intent.putExtra("LEVEL_NUMBER", nextLevel);
                startActivity(intent);
            } else {
                // No more levels, go back to level select
                Intent intent = new Intent(this, LevelSelectActivity.class);
                startActivity(intent);
            }
            
            finish(); // Close the current activity
        }
    }
}