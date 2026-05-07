package com.example.escapethelabgroupproject;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class UserManager {

    private static final String PREF_NAME = "user_prefs";
    private static final String KEY_USERS = "users";
    private static final String KEY_CURRENT_USER = "current_user";
    private SharedPreferences preferences;
    private Gson gson;
    private int totalStages = 12;

    public UserManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public boolean registerUser(User user) {
        List<User> users = getAllUsers();

        // Check if username already exists
        for (User existingUser : users) {
            if (existingUser.getUsername().equals(user.getUsername())) {
                return false;
            }
        }

        // Add new user
        users.add(user);
        saveUsers(users);
        return true;
    }

    public User loginUser(String username, String password) {
        List<User> users = getAllUsers();

        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                // Save current user
                saveCurrentUser(user);
                return user;
            }
        }

        return null;
    }

    public User getCurrentUser() {
        String userJson = preferences.getString(KEY_CURRENT_USER, null);
        if (userJson != null) {
            return gson.fromJson(userJson, User.class);
        }
        return null;
    }

    public void logout() {
        preferences.edit().remove(KEY_CURRENT_USER).apply();
    }

    private List<User> getAllUsers() {
        String usersJson = preferences.getString(KEY_USERS, null);
        if (usersJson != null) {
            Type type = new TypeToken<ArrayList<User>>() {
            }.getType();
            return gson.fromJson(usersJson, type);
        }
        return new ArrayList<>();
    }

    private void saveUsers(List<User> users) {
        String usersJson = gson.toJson(users);
        preferences.edit().putString(KEY_USERS, usersJson).apply();
    }

    private void saveCurrentUser(User user) {
        String userJson = gson.toJson(user);
        preferences.edit().putString(KEY_CURRENT_USER, userJson).apply();
    }

    // Method to update the current user's progress
    public void updateUserProgress(int stageNumber) {
        User currentUser = getCurrentUser();
        if (currentUser != null) {
            // Award 100 points for completing a stage
            currentUser.completeStage(stageNumber, 100);

            // Check for Lab Master achievement
            currentUser.checkLabMasterAchievement(totalStages); // Ensure this checks the current state

            saveCurrentUser(currentUser);

            // Update user in the list of all users
            List<User> allUsers = getAllUsers();
            for (int i = 0; i < allUsers.size(); i++) {
                if (allUsers.get(i).getUsername().equals(currentUser.getUsername())) {
                    allUsers.set(i, currentUser);
                    break;
                }
            }
            saveUsers(allUsers);
        }
    }
    public List<User> getAllUsersSortedByScore() {
        List<User> allUsers = getAllUsers();
        allUsers.sort((u1, u2) -> Integer.compare(u2.getTotalScore(), u1.getTotalScore()));
        return allUsers;
    }
    // Get the highest stage the current user has completed
    public int getUserHighestCompletedStage() {
        User currentUser = getCurrentUser();
        if (currentUser != null) {
            return currentUser.getHighestCompletedStage();
        }
        return 0; // No stages completed or no user logged in
    }

}
