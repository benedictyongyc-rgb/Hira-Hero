package com.example.splashactivity;

import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.common.MlKitException;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier;

@SuppressLint({"CustomSplashActivity", "CustomSplashScreen"})
public class SplashActivity extends AppCompatActivity {

    private int progress = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private View mainLayout;
    private ProgressBar progressBar;
    private TextView txtPercent;
    private View bgView;
    private View flashView;
    private View imgFlashHero;
    private boolean isTransitioning = false;

    // --- ML Kit & Multi-Music Additions ---
    private RemoteModelManager modelManager;
    private DigitalInkRecognitionModel jaModel;
    private Runnable progressRunnable;
    private MediaPlayer sadPianoPlayer;

    @SuppressLint({"SetTextI18n", "DefaultLocale"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize views once
        mainLayout = findViewById(R.id.main_layout);
        progressBar = findViewById(R.id.progressBar);
        txtPercent = findViewById(R.id.txtPercent);
        bgView = findViewById(R.id.bgView);
        flashView = findViewById(R.id.flashView);
        imgFlashHero = findViewById(R.id.imgFlashHero);

        // --- VISIBILITY STATES ---
        if (flashView != null) {
            flashView.setAlpha(1f);
        }
        if (imgFlashHero != null) {
            imgFlashHero.setAlpha(0f);
        }
        if (bgView != null) {
            bgView.setAlpha(1f);
        }
        if (mainLayout != null) {
            mainLayout.setBackgroundColor(Color.BLACK);
        }

        // Initialize Google ML Kit package model managers
        modelManager = RemoteModelManager.getInstance();
        try {
            DigitalInkRecognitionModelIdentifier identifier = DigitalInkRecognitionModelIdentifier.fromLanguageTag("ja-JP");
            if (identifier != null) {
                jaModel = DigitalInkRecognitionModel.builder(identifier).build();
            }
        } catch (MlKitException e) {
            e.printStackTrace();
        }

        // Check if writing pack resources are downloaded
        checkJapaneseResourceStatus();
    }

    // Network Connectivity Verification Utility
    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR));
        }
        return false;
    }

    private void showNetworkErrorDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Network Required")
                .setMessage("Internet access is required to parse and process canvas assets on first-time launch.")
                .setCancelable(false)
                .setPositiveButton("Retry", (dialog, which) -> {
                    if (isNetworkAvailable()) {
                        checkJapaneseResourceStatus();
                    } else {
                        showNetworkErrorDialog();
                    }
                })
                .setNegativeButton("Exit App", (dialog, which) -> finish())
                .show();
    }

    private void checkJapaneseResourceStatus() {
        if (jaModel == null) {
            startOriginalSplashSequence(); // Fallback safety
            return;
        }

        modelManager.isModelDownloaded(jaModel)
                .addOnSuccessListener(isDownloaded -> {
                    if (isDownloaded) {
                        // Pack exists! Proceed directly to your original custom splash screen
                        startOriginalSplashSequence();
                    } else {
                        // New user installation detected. Start resource download sequence.
                        if (isNetworkAvailable()) {
                            beginWritingPackDownload();
                        } else {
                            showNetworkErrorDialog();
                        }
                    }
                })
                .addOnFailureListener(e -> startOriginalSplashSequence());
    }

    private void beginWritingPackDownload() {
        // Play the looping sad emotional piano audio
        try {
            sadPianoPlayer = MediaPlayer.create(this, R.raw.sad_emotional_piano_cue);
            if (sadPianoPlayer != null) {
                sadPianoPlayer.setLooping(true);
                sadPianoPlayer.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Trigger background ML Kit pipeline system download task
        DownloadConditions conditions = new DownloadConditions.Builder().build();
        modelManager.download(jaModel, conditions)
                .addOnSuccessListener(aVoid -> stopWritingPackDownloadAndContinue())
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Asset download failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    stopWritingPackDownloadAndContinue();
                });

        // Run download percentage tracking updates on the progress bar
        trackDownloadProgress();
    }

    private void trackDownloadProgress() {
        final DownloadManager downloadManager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);

        progressRunnable = new Runnable() {
            @SuppressLint("DefaultLocale")
            @Override
            public void run() {
                DownloadManager.Query query = new DownloadManager.Query();
                query.setFilterByStatus(DownloadManager.STATUS_RUNNING | DownloadManager.STATUS_PENDING);
                Cursor cursor = downloadManager.query(query);

                if (cursor != null && cursor.moveToFirst()) {
                    int bytesDownloadedIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR);
                    int bytesTotalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES);

                    if (bytesDownloadedIdx != -1 && bytesTotalIdx != -1) {
                        long bytesDownloaded = cursor.getLong(bytesDownloadedIdx);
                        long bytesTotal = cursor.getLong(bytesTotalIdx);

                        if (bytesTotal > 0) {
                            final int downloadProgress = (int) ((bytesDownloaded * 100L) / bytesTotal);
                            runOnUiThread(() -> {
                                if (progressBar != null) progressBar.setProgress(downloadProgress);
                                if (txtPercent != null) txtPercent.setText(String.format("%d %%", downloadProgress));
                            });
                        }
                    }
                    cursor.close();
                }
                handler.postDelayed(this, 300); // Poll status every 300ms
            }
        };
        handler.postDelayed(progressRunnable, 300);
    }

    private void stopWritingPackDownloadAndContinue() {
        // Kill the download UI loops and tracking timers
        handler.removeCallbacks(progressRunnable);

        // Turn off and release the sad music player
        if (sadPianoPlayer != null) {
            if (sadPianoPlayer.isPlaying()) {
                sadPianoPlayer.stop();
            }
            sadPianoPlayer.release();
            sadPianoPlayer = null;
        }

        // Reset tracking states to fresh zeros so your original sequence loops properly
        progress = 0;
        runOnUiThread(() -> {
            if (progressBar != null) progressBar.setProgress(0);
            if (txtPercent != null) txtPercent.setText("0 %");
            if (flashView != null) flashView.setAlpha(1f);
            if (mainLayout != null) mainLayout.setBackgroundColor(Color.BLACK);
        });

        // Hand off control down to your creative animation framework
        startOriginalSplashSequence();
    }

    private void startOriginalSplashSequence() {
        // --- YOUR ORIGINAL PROGRESS THREAD AND MUSIC GENERATOR ---
        new Thread(() -> {
            playSound(R.raw.magic_loading);

            while (progress < 100) {
                progress += 1;
                final int currentProgress = progress;
                handler.post(() -> updateProgress(currentProgress));
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void playSound(int resId) {
        MediaPlayer mp = MediaPlayer.create(this, resId);
        if (mp != null) {
            mp.start();
            mp.setOnCompletionListener(MediaPlayer::release);
        }
    }

    @SuppressLint("DefaultLocale")
    private void updateProgress(int currentProgress) {
        if (progressBar != null) {
            progressBar.setProgress(currentProgress);
        }
        if (txtPercent != null) {
            txtPercent.setText(String.format("%d %%", currentProgress));
        }

        int colorValue = (int) (currentProgress * 2.55);
        if (mainLayout != null) {
            mainLayout.setBackgroundColor(Color.rgb(colorValue, colorValue, colorValue));
        }
        if (flashView != null) {
            float flashAlpha = 1.0f - (currentProgress / 100f);
            flashView.setAlpha(flashAlpha);
        }
        if (currentProgress == 5 && bgView != null) {
            bgView.animate().alpha(0f).setDuration(300).start();
        }
        if (currentProgress == 100 && !isTransitioning) {
            isTransitioning = true;
            triggerFinalSequence();
        }
    }

    private void triggerFinalSequence() {
        if (imgFlashHero != null) {
            imgFlashHero.animate().alpha(0.05f).setDuration(150).start();
        }
        MediaPlayer mp = MediaPlayer.create(SplashActivity.this, R.raw.reverb_ahh_meme);
        if (mp != null) {
            mp.start();
            mp.setOnCompletionListener(MediaPlayer::release);
        }
        handler.postDelayed(this::navigateToAuth, 800);
    }

    private void navigateToAuth() {
        startActivity(new Intent(SplashActivity.this, AuthActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(progressRunnable);
        if (sadPianoPlayer != null) {
            sadPianoPlayer.release();
        }
    }
}