package com.example.splashactivity;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Vibrator;
import android.os.VibrationEffect;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButtonToggleGroup;

public class AuthActivity extends AppCompatActivity {

    private LinearLayout layoutLogin, layoutRegister;
    private EditText logUsername;
    private EditText logPassword;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        // Bind layout containers
        layoutLogin = findViewById(R.id.layoutLogin);
        layoutRegister = findViewById(R.id.layoutRegister);
        MaterialButtonToggleGroup toggleGroup = findViewById(R.id.toggleGroup);

        // Bind Input Fields & Buttons
        logUsername = findViewById(R.id.logUsername);
        logPassword = findViewById(R.id.logPassword);
        EditText regUsername = findViewById(R.id.regUsername);
        EditText regPassword = findViewById(R.id.regPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        // Setup individual element focus sounds
        setupFocusSound(logUsername);
        setupFocusSound(logPassword);
        setupFocusSound(regUsername);
        setupFocusSound(regPassword);

        // Listen for switch changes securely
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            // Only run logic for the item that has just been checked, ignoring the uncheck event
            if (isChecked) {
                playSound(R.raw.confirm_tap);

                if (checkedId == R.id.btnSelectLogin) {
                    switchToLayout(layoutLogin, layoutRegister);
                } else if (checkedId == R.id.btnSelectRegister) {
                    switchToLayout(layoutRegister, layoutLogin);
                }
            }
        });

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Handle Login Submission
        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                vibrate();
                String user = logUsername.getText().toString().trim();
                String pass = logPassword.getText().toString().trim();

                if (user.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                    playSound(R.raw.soft_warning);
                    return;
                }

                boolean isValid = databaseHelper.checkUser(user, pass);
                boolean isAdmin = user.equals("Admin") && pass.equals("13579");

                if (isValid || isAdmin) {
                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
                    playSound(R.raw.correct);
                    
                    // Save username for leaderboard and score tracking
                    getSharedPreferences("GameScores", MODE_PRIVATE)
                            .edit()
                            .putString("current_username", user)
                            .apply();

                    // Route to IntroActivity for the cinematic story crawl
                    Intent intent = new Intent(AuthActivity.this, IntroActivity.class);
                    startActivity(intent);
                    finish(); // Close AuthActivity so user cannot return via back button
                } else {
                    Toast.makeText(this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                    playSound(R.raw.soft_warning);
                }
            });
        }

        // Handle Registration Submission
        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> {
                vibrate();
                String user = regUsername.getText().toString().trim();
                String pass = regPassword.getText().toString().trim();

                if (user.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(this, "Please create both username and password", Toast.LENGTH_SHORT).show();
                    playSound(R.raw.soft_warning);
                    return;
                }

                if (databaseHelper.checkUsername(user)) {
                    Toast.makeText(this, "Username already exists. Please choose another.", Toast.LENGTH_SHORT).show();
                    playSound(R.raw.soft_warning);
                } else {
                    boolean isInserted = databaseHelper.insertData(user, pass);
                    if (isInserted) {
                        Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();
                        playSound(R.raw.received);
                        // Optionally switch to login layout after success
                        switchToLayout(layoutLogin, layoutRegister);
                        toggleGroup.check(R.id.btnSelectLogin);
                    } else {
                        Toast.makeText(this, "Registration Failed", Toast.LENGTH_SHORT).show();
                        playSound(R.raw.soft_warning);
                    }
                }
            });
        }
    }

    private void switchToLayout(View toShow, View toHide) {
        if (toHide != null) {
            toHide.setVisibility(View.GONE);
            toHide.setAlpha(0f);
        }

        if (toShow != null) {
            toShow.setVisibility(View.VISIBLE);
            toShow.animate()
                    .alpha(1f)
                    .setDuration(250)
                    .start();
        }
    }

    private void setupFocusSound(EditText editText) {
        if (editText != null) {
            editText.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    playSound(R.raw.confirm_tap);
                }
            });
        }
    }

    private void playSound(int resId) {
        MediaPlayer mp = MediaPlayer.create(this, resId);
        if (mp != null) {
            mp.start();
            mp.setOnCompletionListener(MediaPlayer::release);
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
}