package com.example.escapethelabgroupproject;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ScoreboardAdapter extends RecyclerView.Adapter<ScoreboardAdapter.ViewHolder> {
    private List<User> users;
    private String currentUsername;
    private Context context;

    public ScoreboardAdapter(List<User> users, String currentUsername) {
        this.users = users;
        this.currentUsername = currentUsername;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scoreboard, parent, false);
        this.context = parent.getContext();
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);

        // Set rank badge or placeholder
        if (position == 0) {
            holder.rankBadge.setImageResource(R.drawable.rank_gold);
            holder.rankBadge.setVisibility(View.VISIBLE);
            holder.rankPlaceholder.setVisibility(View.GONE);
        } else if (position == 1) {
            holder.rankBadge.setImageResource(R.drawable.rank_silver);
            holder.rankBadge.setVisibility(View.VISIBLE);
            holder.rankPlaceholder.setVisibility(View.GONE);
        } else if (position == 2) {
            holder.rankBadge.setImageResource(R.drawable.rank_bronze);
            holder.rankBadge.setVisibility(View.VISIBLE);
            holder.rankPlaceholder.setVisibility(View.GONE);
        } else {
            holder.rankBadge.setVisibility(View.GONE);
            holder.rankPlaceholder.setVisibility(View.VISIBLE);
        }

        // Highlight current user
        if (user.getUsername() != null && user.getUsername().equals(currentUsername)) {
            holder.itemView.setBackgroundResource(R.drawable.current_user_background);

        } else {
            holder.itemView.setBackgroundResource(R.drawable.leaderboard_item_background);
        }

        // Set data
        holder.rankText.setText(String.valueOf(position + 1));
        holder.usernameText.setText(user.getUsername());
        holder.scoreText.setText(String.valueOf(user.getTotalScore()));

        // Show completed stages as "X/12" without prefix
        int completedStagesCount = 0;
        for (int i = 1; i <= 12; i++) {
            if (user.isStageCompleted(i)) {
                completedStagesCount++;
            }
        }
        String stagesText = completedStagesCount > 0 ? completedStagesCount + "/12" : context.getString(R.string.none);
        holder.stagesText.setText(stagesText); // Set directly without prefix

        // Check if user is Lab Master and display title
        if (user.isLabMaster()) {
            holder.usernameText.append(" - Lab Master"); // Append title to username
            holder.usernameText.setTextColor(Color.parseColor("#FFD700")); // Set the color for the title
        }

        // Add fade-in animation for items
        Animation fadeIn = AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.fade_in);
        holder.itemView.startAnimation(fadeIn);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView rankBadge;
        View rankPlaceholder;
        TextView usernameText, scoreText, rankText, stagesText;

        public ViewHolder(View itemView) {
            super(itemView);
            rankBadge = itemView.findViewById(R.id.rank_badge);
            rankPlaceholder = itemView.findViewById(R.id.rank_placeholder);
            usernameText = itemView.findViewById(R.id.username_text);
            scoreText = itemView.findViewById(R.id.score_text);
            rankText = itemView.findViewById(R.id.rank_text);
            stagesText = itemView.findViewById(R.id.stages_text);
        }
    }
}