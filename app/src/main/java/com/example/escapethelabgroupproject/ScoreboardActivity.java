package com.example.escapethelabgroupproject;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ScoreboardActivity extends AppCompatActivity {
    private RecyclerView scoreboardRecyclerView;
    private UserManager userManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scoreboard);

        userManager = new UserManager(this);
        scoreboardRecyclerView = findViewById(R.id.scoreboard_recycler_view);

        // Update current user header
        TextView currentUserName = findViewById(R.id.current_user_name);
        TextView currentUserScore = findViewById(R.id.current_user_score);
        TextView currentUserStages = findViewById(R.id.current_user_stages);
        User currentUser = userManager.getCurrentUser();
        if (currentUser != null) {
            currentUserName.setText(getString(R.string.username_label, currentUser.getUsername()));
            currentUserScore.setText(getString(R.string.total_score_label, currentUser.getTotalScore()));
            // Count the number of completed stages
            int completedStagesCount = 0;
            for (int i = 1; i <= 12; i++) {
                if (currentUser.isStageCompleted(i)) {
                    completedStagesCount++;
                }
            }
            // Format as "X/12"
            String stagesText = completedStagesCount > 0 ? completedStagesCount + "/12" : getString(R.string.none);
            currentUserStages.setText(getString(R.string.completed_stages_label, stagesText));
        } else {
            currentUserName.setText(getString(R.string.username_label, getString(R.string.not_logged_in)));
            currentUserScore.setText(getString(R.string.total_score_label, 0));
            currentUserStages.setText(getString(R.string.completed_stages_label, getString(R.string.none)));
        }

        setupScoreboard();

        Button backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());
    }

    private void setupScoreboard() {
        List<User> users = userManager.getAllUsersSortedByScore();
        // Extract current username with explicit null check
        User currentUser = userManager.getCurrentUser();
        String currentUsername = currentUser != null ? currentUser.getUsername() : "";
        ScoreboardAdapter adapter = new ScoreboardAdapter(users, currentUsername);
        scoreboardRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        scoreboardRecyclerView.setAdapter(adapter);
    }
}