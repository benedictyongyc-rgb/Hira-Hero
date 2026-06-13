package com.example.splashactivity;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;

public class EndingActivity extends AppCompatActivity {
    private MediaPlayer bgMusicPlayer;
    private MediaPlayer ttsPlayer;
    private NestedScrollView scrollView;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ObjectAnimator scrollAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ending);

        scrollView = findViewById(R.id.EndingScreen);

        // Background Music: sad_indie_piano_film.mp3
        bgMusicPlayer = MediaPlayer.create(this, R.raw.sad_indie_piano_film);
        if (bgMusicPlayer != null) {
            bgMusicPlayer.setLooping(true);
            bgMusicPlayer.start();
        }

        // Ending Voice Over: ending_tts.mp3
        ttsPlayer = MediaPlayer.create(this, R.raw.ending_tts);
        if (ttsPlayer != null) {
            ttsPlayer.setLooping(false);
            ttsPlayer.start();
        }

        // Start Auto-Scroll after delay
        handler.postDelayed(this::startAutoScroll, 2000);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            vibrate();
            playSound(R.raw.clean_button);
            navigateToMain();
            return true;
        }
        return super.dispatchTouchEvent(ev);
    }

    private void startAutoScroll() {
        if (scrollView == null) return;

        int totalScrollRange = scrollView.getChildAt(0).getHeight() - scrollView.getHeight();
        if (totalScrollRange <= 0) {
            handler.postDelayed(this::navigateToMain, 10000);
            return;
        }

        // Duration: Match the length of the TTS audio if available, otherwise default to 75s
        int duration = 75000;
        if (ttsPlayer != null) {
            int audioDuration = ttsPlayer.getDuration();
            if (audioDuration > 2000) {
                duration = audioDuration - 2000; // Account for the 2s delay
            }
        }

        scrollAnimator = ObjectAnimator.ofInt(scrollView, "scrollY", totalScrollRange);
        scrollAnimator.setDuration(duration);
        scrollAnimator.setInterpolator(new LinearInterpolator());
        
        scrollAnimator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                handler.postDelayed(EndingActivity.this::navigateToMain, 2000);
            }
        });

        scrollAnimator.start();
    }

    private void navigateToMain() {
        if (isFinishing()) return;

        if (scrollAnimator != null) {
            scrollAnimator.cancel();
        }

        stopAllAudio();

        Intent intent = new Intent(EndingActivity.this, ModeSelectActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void stopAllAudio() {
        if (bgMusicPlayer != null) {
            if (bgMusicPlayer.isPlaying()) {
                bgMusicPlayer.stop();
            }
            bgMusicPlayer.release();
            bgMusicPlayer = null;
        }
        if (ttsPlayer != null) {
            if (ttsPlayer.isPlaying()) {
                ttsPlayer.stop();
            }
            ttsPlayer.release();
            ttsPlayer = null;
        }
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
        if (bgMusicPlayer != null && bgMusicPlayer.isPlaying()) {
            bgMusicPlayer.pause();
        }
        if (ttsPlayer != null && ttsPlayer.isPlaying()) {
            ttsPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bgMusicPlayer != null && !bgMusicPlayer.isPlaying()) {
            bgMusicPlayer.start();
        }
        if (ttsPlayer != null && !ttsPlayer.isPlaying()) {
            ttsPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (scrollAnimator != null) {
            scrollAnimator.cancel();
        }
        stopAllAudio();
    }
}
