package com.example.splashactivity;

import android.content.Context;
import android.content.SharedPreferences;

public class ScoreManager {
    private static final String PREFS_NAME = "GameScores";
    private static final String KEY_TOTAL_SCORE = "total_score";
    private static final String KEY_UNLOCKED_PREFIX = "unlocked_";

    private int currentMatchKills = 0;
    private int currentMatchScore = 0;
    private final SharedPreferences prefs;
    private final DatabaseHelper dbHelper;

    public ScoreManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.dbHelper = new DatabaseHelper(context);
    }

    public void addKill() {
        currentMatchKills++;
        currentMatchScore += 50;
    }

    public int getCurrentMatchScore() {
        return currentMatchScore;
    }

    public void saveMatchScore(String category) {
        String username = prefs.getString("current_username", null);

        // Save to SharedPreferences (user-specific total score)
        if (username != null) {
            String userScoreKey = KEY_TOTAL_SCORE + "_" + username;
            int totalScore = prefs.getInt(userScoreKey, 0);
            totalScore += currentMatchScore;
            prefs.edit().putInt(userScoreKey, totalScore).apply();
        }

        // Save to Database (for leaderboard)
        if (username != null) {
            dbHelper.updateScore(username, currentMatchScore, currentMatchKills);
        }

        // Unlock next category
        unlockNext(category);
    }

    private void unlockNext(String category) {
        String username = prefs.getString("current_username", null);
        String nextCategory = getNextCategory(category);
        if (nextCategory != null && username != null) {
            // User-specific unlock key: unlocked_username_category
            String userSpecificKey = KEY_UNLOCKED_PREFIX + username + "_" + nextCategory;
            prefs.edit().putBoolean(userSpecificKey, true).apply();
        }
    }

    public boolean isUnlocked(String category) {
        // Admin bypass
        String username = prefs.getString("current_username", "");
        if ("Admin".equals(username)) return true;

        // 'A' is unlocked by default for everyone
        if (category.equals("A")) return true;

        // Check user-specific unlock status
        String userSpecificKey = KEY_UNLOCKED_PREFIX + username + "_" + category;
        return prefs.getBoolean(userSpecificKey, false);
    }

    public String getNextCategory(String current) {
        String[] categories = {"A", "K", "S", "T", "N", "H", "M", "Y", "R", "WN",
                               "G", "Z", "D", "B", "P",
                               "KY", "GY", "SH", "J", "CH", "NY", "HY", "BY", "MY", "PY", "RY"};
        for (int i = 0; i < categories.length - 1; i++) {
            if (categories[i].equals(current)) {
                return categories[i + 1];
            }
        }
        return null;
    }

    public void clearUserData(String username) {
        SharedPreferences.Editor editor = prefs.edit();
        
        // Remove total score
        editor.remove(KEY_TOTAL_SCORE + "_" + username);
        
        // Remove all unlocked categories
        String[] categories = {"A", "K", "S", "T", "N", "H", "M", "Y", "R", "WN",
                               "G", "Z", "D", "B", "P",
                               "KY", "GY", "SH", "J", "CH", "NY", "HY", "BY", "MY", "PY", "RY"};
        for (String cat : categories) {
            editor.remove(KEY_UNLOCKED_PREFIX + username + "_" + cat);
        }
        
        editor.apply();
    }
}
