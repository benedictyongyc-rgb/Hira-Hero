package com.example.splashactivity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Vibrator;
import android.os.VibrationEffect;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameResultActivity extends AppCompatActivity {

    private MediaPlayer resultMusic;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_result);

        ImageView imgBackground = findViewById(R.id.imgGameOver);
        TextView txtTitle = findViewById(R.id.txtResultTitle);
        TextView txtScore = findViewById(R.id.txtFinalScore);
        TextView txtCategory = findViewById(R.id.txtCategoryReached);
        Button btnRetry = findViewById(R.id.btnRetry);
        Button btnNext = findViewById(R.id.btnNext);
        Button btnHome = findViewById(R.id.btnHome);

        boolean isVictory = getIntent().getBooleanExtra("isVictory", false);
        int score = getIntent().getIntExtra("score", 0);
        String categoryExtra = getIntent().getStringExtra("category");
        final String category = (categoryExtra == null || categoryExtra.trim().isEmpty()) ? "UNKNOWN" : categoryExtra;

        // Dynamically get the display name for the category (e.g., "A-CLASS" instead of just "A")
        @SuppressLint("DiscouragedApi") int categoryResId = getResources().getIdentifier("btn" + category, "string", getPackageName());
        String displayCategory = (categoryResId != 0) ? getString(categoryResId) : category + " CHALLENGE";

        txtScore.setText(getString(R.string.txtFinalScore, score));
        txtCategory.setText(getString(R.string.txtCategoryReached, displayCategory.toUpperCase()));

        if (isVictory) {
            txtTitle.setText("VICTORY!\n勝利");
            txtTitle.setTextColor(0xFF4CAF50); // Green
            imgBackground.setImageResource(R.drawable.victory_screen);
            btnNext.setVisibility(View.VISIBLE);
            vibrate();
            playSound(R.raw.emotional_cinematic_piano_cue);
        } else {
            txtTitle.setText("GAME OVER\n失敗");
            txtTitle.setTextColor(0xFFF44336); // Red
            imgBackground.setImageResource(R.drawable.game_over_screen);
            btnNext.setVisibility(View.GONE);
            vibrate();
            playSound(R.raw.defeat_long);
        }

        btnRetry.setOnClickListener(v -> {
            vibrate();
            restartChallenge(category);
        });

        btnHome.setOnClickListener(v -> {
            vibrate();
            Intent intent = new Intent(this, ModeSelectActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnNext.setOnClickListener(v -> {
            vibrate();
            ScoreManager scoreManager = new ScoreManager(this);
            String nextCategory = scoreManager.getNextCategory(category);
            
            if (nextCategory != null) {
                try {
                    String className = "com.example.splashactivity." + nextCategory + "Challenge";
                    Class<?> activityClass = Class.forName(className);
                    Intent intent = new Intent(this, activityClass);
                    intent.putExtra("category", nextCategory);
                    startActivity(intent);
                    finish();
                } catch (ClassNotFoundException e) {
                    // Fallback to mode select if class not found
                    Intent intent = new Intent(this, ModeSelectActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                }
            } else {
                Intent intent = new Intent(this, ModeSelectActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopResultMusic();
    }

    private void stopResultMusic() {
        if (resultMusic != null) {
            if (resultMusic.isPlaying()) {
                resultMusic.stop();
            }
            resultMusic.release();
            resultMusic = null;
        }
    }

    private void vibrate() {
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (v != null && v.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                v.vibrate(50);
            }
        }
    }

    private void restartChallenge(String category) {
        try {
            String className = "com.example.splashactivity." + category + "Challenge";
            Class<?> activityClass = Class.forName(className);
            Intent intent = new Intent(this, activityClass);
            intent.putExtra("category", category);
            startActivity(intent);
            finish();
        } catch (ClassNotFoundException e) {
            Intent intent = new Intent(this, ModeSelectActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        }
    }
    private void playSound(int resId) {
        stopResultMusic();
        resultMusic = MediaPlayer.create(this, resId);
        if (resultMusic != null) {
            resultMusic.setOnCompletionListener(MediaPlayer::release);
            resultMusic.start();
        }
    }
}
