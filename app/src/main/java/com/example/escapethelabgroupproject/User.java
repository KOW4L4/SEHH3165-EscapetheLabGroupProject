package com.example.escapethelabgroupproject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class User {
    private String username;
    private String password;
    private String email;
    private Set<Integer> completedStages;
    private int totalScore;
    private Map<Integer, Integer> stageScores; // stageNumber -> score
    private boolean isLabMaster; // New field to track Lab Master achievement

    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.completedStages = new HashSet<>();
        this.totalScore = 0;
        this.stageScores = new HashMap<>();
        this.isLabMaster = false; // Initialize as false
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<Integer> getCompletedStages() {
        return completedStages;
    }

    public void setCompletedStages(Set<Integer> completedStages) {
        this.completedStages = completedStages;
    }

    public void completeStage(int stageNumber, int score) {
        if (completedStages == null) {
            completedStages = new HashSet<>();
        }
        completedStages.add(stageNumber);

        // Add score for this stage
        stageScores.put(stageNumber, score);

        // Update total score
        totalScore += score;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public Map<Integer, Integer> getStageScores() {
        return stageScores;
    }

    public int getStageScore(int stageNumber) {
        return stageScores.getOrDefault(stageNumber, 0);
    }


    public boolean isStageCompleted(int stageNumber) {
        return completedStages != null && completedStages.contains(stageNumber);
    }

    public int getHighestCompletedStage() {
        if (completedStages == null || completedStages.isEmpty()) {
            return 0;
        }
        return completedStages.stream().max(Integer::compareTo).orElse(0);
    }

    public void checkLabMasterAchievement(int totalStages) {
        if (completedStages.size() == totalStages) {
            isLabMaster = true; // Set as Lab Master if all stages are completed
        } else {
            isLabMaster = false; // Set as not Lab Master if not all stages are completed
        }
    }

    public boolean isLabMaster() {
        return isLabMaster; // Method to check if user is Lab Master
    }
} 