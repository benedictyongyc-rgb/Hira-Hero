package com.example.splashactivity;

import android.os.CountDownTimer;
import android.widget.TextView;

public class GameTimer {
    private CountDownTimer countDownTimer;
    private long millisRemaining;
    private final TextView timerTextView;
    private final Runnable onFinishCallback;

    public GameTimer(long millisInFuture, TextView textView, Runnable onFinish) {
        this.millisRemaining = millisInFuture;
        this.timerTextView = textView;
        this.onFinishCallback = onFinish;
    }

    public void start() {
        countDownTimer = new CountDownTimer(millisRemaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                millisRemaining = millisUntilFinished;
                updateUI();
            }

            @Override
            public void onFinish() {
                millisRemaining = 0;
                updateUI();
                if (onFinishCallback != null) {
                    onFinishCallback.run();
                }
            }
        }.start();
    }

    public void cancel() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    public void pause() {
        cancel();
    }

    public void resume() {
        start();
    }

    private void updateUI() {
        if (timerTextView != null) {
            int seconds = (int) (millisRemaining / 1000);
            timerTextView.setText(String.valueOf(seconds));
        }
    }
}
