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
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View rootLayout = findViewById(R.id.main);
        ImageView imgHero = findViewById(R.id.imgHero);
        Button startBtn = findViewById(R.id.startBtn);

        // Load Animations
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        Animation popIn = AnimationUtils.loadAnimation(this, R.anim.pop_in);
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);

        // Start Hero Animation
        imgHero.setVisibility(View.VISIBLE);
        imgHero.startAnimation(slideUp);

        // Staggered Button Entry
        startBtn.postDelayed(() -> {
            startBtn.setVisibility(View.VISIBLE);
            startBtn.startAnimation(popIn);
            
            popIn.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationRepeat(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    startBtn.startAnimation(pulse);
                }
            });
        }, 500);

        // Background Music Loop
        mediaPlayer = MediaPlayer.create(this, R.raw.play_screen_long);
        if (mediaPlayer != null) {
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        }

        // Tap Anywhere Logic
        rootLayout.setOnClickListener(v -> {
            vibrate();
            playSound(R.raw.sword_cut);
            
            // Visual feedback on tap
            startBtn.animate().scaleX(1.5f).scaleY(1.5f).alpha(0f).setDuration(300).start();
            imgHero.animate().translationY(500f).alpha(0f).setDuration(300).start();
            
            // Stop music and release
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
            }
            
            // Navigate to ModeSelectActivity
            Intent intent = new Intent(MainActivity.this, ModeSelectActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }

    private void playSound(int resId) {
        try {
            MediaPlayer mp = MediaPlayer.create(this, resId);
            if (mp != null) {
                mp.start();
                mp.setOnCompletionListener(MediaPlayer::release);
            }
        } catch (Exception e) {
            e.printStackTrace();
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

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mediaPlayer != null) {
            mediaPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
