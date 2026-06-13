package com.example.splashactivity;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.*;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import android.os.Vibrator;
import android.os.VibrationEffect;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.core.graphics.PathParser;
import com.google.mlkit.vision.digitalink.recognition.Ink;

import java.util.ArrayList;
import java.util.List;

public class DrawingView extends View {
    private Paint drawPaint, guidePaint;
    private Path drawPath, guidePath;

    private OnDrawCompleteListener listener;

    // ML Kit Processing Variables
    private Ink.Builder inkBuilder;
    private List<Ink.Point> currentStrokePoints;

    // Multi-Stroke Delay Engine
    private final Handler strokeDelayHandler = new Handler(Looper.getMainLooper());
    private Runnable recognitionRunnable;
    private static final long DRAWING_TIMEOUT_MS = 600; // 0.6 seconds stroke window

    // Ink Fade Animation Engine
    private ValueAnimator fadeAnimator;
    private int initialInkAlpha = 255;

    private Vibrator vibrator;

    private void vibrate() {
        if (vibrator == null) {
            vibrator = (Vibrator) getContext().getSystemService(Context.VIBRATOR_SERVICE);
        }
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(50);
            }
        }
    }

    public interface OnDrawCompleteListener {
        void onDrawComplete(boolean success);
    }

    public DrawingView(Context context) {
        super(context);
        setupDrawing();
    }

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setupDrawing();
    }

    private void setupDrawing() {
        drawPath = new Path();
        guidePath = new Path();

        // Your Custom White Ink Brush
        drawPaint = new Paint();
        drawPaint.setColor(Color.WHITE);
        drawPaint.setAntiAlias(true);
        drawPaint.setStrokeWidth(20);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);
        initialInkAlpha = drawPaint.getAlpha();

        // Light Gray Dashed Guide Template Paint (50% Opacity)
        guidePaint = new Paint();
        guidePaint.setColor(Color.LTGRAY);
        guidePaint.setAlpha(128);
        guidePaint.setStyle(Paint.Style.STROKE);
        guidePaint.setStrokeWidth(12f);
        guidePaint.setStrokeCap(Paint.Cap.ROUND);
        guidePaint.setPathEffect(new DashPathEffect(new float[]{15, 15}, 0));

        // Initialize Vector Builders
        inkBuilder = Ink.builder();
        currentStrokePoints = new ArrayList<>();

        // Multi-stroke trigger: Runs when user has finished writing all lines
        recognitionRunnable = () -> {
            if (listener != null) {
                // Notifies MainActivity to evaluate the strokes inside inkBuilder
                listener.onDrawComplete(true);
            }
        };

        // 600ms Alpha Fade configuration
        fadeAnimator = ValueAnimator.ofInt(initialInkAlpha, 30);
        fadeAnimator.setDuration(DRAWING_TIMEOUT_MS);
        fadeAnimator.addUpdateListener(animation -> {
            int animatedAlpha = (int) animation.getAnimatedValue();
            drawPaint.setAlpha(animatedAlpha);
            invalidate(); // Smoothly redraw the fading path lines
        });
    }

    // 🌟 FULLY DYNAMIC: Pass the character name AND its KanjiVG string data directly from your MainActivity database
    public void setTargetChar(String svgPathData) {
        // Target and Listener references

        // Convert the string dynamically into an Android Path object
        if (svgPathData != null && !svgPathData.isEmpty()) {
            this.guidePath = PathParser.createPathFromPathData(svgPathData);
        }

        clearCanvas();
    }

    public void setOnDrawCompleteListener(OnDrawCompleteListener listener) {
        this.listener = listener;
    }

    public void clearCanvas() {
        strokeDelayHandler.removeCallbacks(recognitionRunnable);
        if (fadeAnimator.isRunning()) {
            fadeAnimator.cancel();
        }
        drawPaint.setAlpha(initialInkAlpha); // Reset ink visibility
        drawPath.reset();                    // Wipe graphic drawing
        inkBuilder = Ink.builder();          // Clear structural ML data vectors
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        // Render Guideline: Auto scales the 100x100 grid system of KanjiVG to fit your view bounding box
        if (guidePath != null && !guidePath.isEmpty()) {
            canvas.save();
            canvas.scale(getWidth() / 100f, getHeight() / 100f);
            canvas.drawPath(guidePath, guidePaint);
            canvas.restore();
        }

        // Render User Finger Drawing
        canvas.drawPath(drawPath, drawPaint);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();
        long timestamp = event.getEventTime();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                vibrate();
                // Interrupt timeouts and restore opacity instantly for multi-stroke strings (like 'あ')
                strokeDelayHandler.removeCallbacks(recognitionRunnable);
                if (fadeAnimator.isRunning()) {
                    fadeAnimator.cancel();
                }
                drawPaint.setAlpha(initialInkAlpha);

                drawPath.moveTo(touchX, touchY);
                currentStrokePoints.clear();
                currentStrokePoints.add(Ink.Point.create(touchX, touchY, timestamp));
                break;

            case MotionEvent.ACTION_MOVE:
                drawPath.lineTo(touchX, touchY);
                currentStrokePoints.add(Ink.Point.create(touchX, touchY, timestamp));
                break;

            case MotionEvent.ACTION_UP:
                drawPath.lineTo(touchX, touchY);
                currentStrokePoints.add(Ink.Point.create(touchX, touchY, timestamp));

                // Process the tracked stroke data array directly into structural formats
                Ink.Stroke.Builder strokeBuilder = Ink.Stroke.builder();
                for (Ink.Point p : currentStrokePoints) {
                    strokeBuilder.addPoint(p);
                }
                inkBuilder.addStroke(strokeBuilder.build());

                // Trigger animations and wait for upcoming strokes
                strokeDelayHandler.postDelayed(recognitionRunnable, DRAWING_TIMEOUT_MS);
                fadeAnimator.start();
                break;

            default:
                return false;
        }
        invalidate();
        return true;
    }

    // Extractor helper to feed raw metrics down to ML Kit's recognizer client
    public Ink getInkData() {
        return inkBuilder.build();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        strokeDelayHandler.removeCallbacks(recognitionRunnable);
    }
}
