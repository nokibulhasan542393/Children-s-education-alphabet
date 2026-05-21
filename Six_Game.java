package com.example.myapplication;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.CycleInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Six_Game extends AppCompatActivity {

    enum Level {
        EASY,
        MEDIUM,
        HARD
    }

    private Level currentLevel = Level.EASY;
    private ProgressBar progressBar;

    private final List<FrameLayout> balloonLayouts = new ArrayList<>();
    private final List<TextView> balloonTexts = new ArrayList<>();
    private final List<Animator> animatorList = new ArrayList<>();
    private final Random random = new Random();

    private int maxNumber = 0;
    private int currentQuestion = 1;
    private final int totalQuestion = 10;
    private boolean isDestroyed = false;

    private final Handler handler = new Handler(Looper.getMainLooper());

    // TTS রিপিট করার জন্য নতুন Handler এবং Runnable
    private final Handler ttsHandler = new Handler(Looper.getMainLooper());
    private Runnable ttsRunnable;

    private ConstraintLayout rootLayout;
    private MediaPlayer popPlayer;
    private MediaPlayer wrongPlayer;
    private MediaPlayer bgmPlayer; // ⭐ ব্যাকগ্রাউন্ড মিউজিকের জন্য নতুন প্লেয়ার

    private TextToSpeech textToSpeech;
    private boolean isTtsInitialized = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_six_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rootLayout = findViewById(R.id.main);
        progressBar = findViewById(R.id.gameProgressBar);

        balloonLayouts.add(findViewById(R.id.layoutBalloon1));
        balloonLayouts.add(findViewById(R.id.layoutBalloon2));
        balloonLayouts.add(findViewById(R.id.layoutBalloon3));
        balloonLayouts.add(findViewById(R.id.layoutBalloon4));
        balloonLayouts.add(findViewById(R.id.layoutBalloon5));
        balloonLayouts.add(findViewById(R.id.layoutBalloon6));

        balloonTexts.add(findViewById(R.id.tvBalloon1Text));
        balloonTexts.add(findViewById(R.id.tvBalloon2Text));
        balloonTexts.add(findViewById(R.id.tvBalloon3Text));
        balloonTexts.add(findViewById(R.id.tvBalloon4Text));
        balloonTexts.add(findViewById(R.id.tvBalloon5Text));
        balloonTexts.add(findViewById(R.id.tvBalloon6Text));

        popPlayer = MediaPlayer.create(this, R.raw.four_sound_two);
        wrongPlayer = MediaPlayer.create(this, R.raw.oh_no);

        // ⭐ ব্যাকগ্রাউন্ড মিউজিক ইনিশিয়েলাইজেশন (res/raw/bg_music.mp3 ফাইলটি থাকতে হবে)
        bgmPlayer = MediaPlayer.create(this, R.raw.background_song_two);
        if (bgmPlayer != null) {
            bgmPlayer.setLooping(true); // মিউজিকটি বারবার বাজানোর জন্য লুপ অন করা হলো
            bgmPlayer.setVolume(0.10f, 0.10f); // শব্দের তীব্রতা কমানো হলো (২৫% ভলিউম) যাতে শিশুরা বিরক্ত না হয়
        }

        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(new Locale("bn", "BD"));
                if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                    isTtsInitialized = true;
                    if (currentQuestion == 1) {
                        startTtsLoop();
                    }
                }
            }
        });

        startNewGame();
    }

    // ⭐ অন-রিজিউম মেথড: ইউজার অ্যাপে ফিরে আসলে বা গেম স্ক্রিনে থাকলে মিউজিক চালু হবে
    @Override
    protected void onResume() {
        super.onResume();
        if (bgmPlayer != null && !bgmPlayer.isPlaying()) {
            bgmPlayer.start();
        }
    }

    // ⭐ অন-পজ মেথড: হোম বাটন চাপলে বা অন্য স্ক্রিনে গেলে মিউজিক সাময়িক বন্ধ হবে
    @Override
    protected void onPause() {
        super.onPause();
        if (bgmPlayer != null && bgmPlayer.isPlaying()) {
            bgmPlayer.pause();
        }
    }

    private void startNewGame() {
        currentQuestion = 1;
        progressBar.setProgress(100);
        generateQuestion();
    }

    private void generateQuestion() {
        if (isDestroyed) return;
        cancelAllAnimations();

        List<Integer> numbers = new ArrayList<>();
        while (numbers.size() < 6) {
            int number;
            switch (currentLevel) {
                case EASY:
                    number = random.nextInt(10) + 1;
                    break;
                case MEDIUM:
                    number = random.nextInt(50) + 1;
                    break;
                default:
                    number = random.nextInt(21) + 80;
                    break;
            }
            if (!numbers.contains(number)) {
                numbers.add(number);
            }
        }

        maxNumber = Collections.max(numbers);

        for (int i = 0; i < balloonLayouts.size(); i++) {
            FrameLayout layout = balloonLayouts.get(i);
            TextView textView = balloonTexts.get(i);
            int currentNumber = numbers.get(i);

            layout.setEnabled(true);
            layout.setVisibility(View.VISIBLE);

            layout.setScaleX(0f);
            layout.setScaleY(0f);
            layout.setAlpha(0f);
            layout.setTranslationX(0f);
            layout.setTranslationY(0f);

            textView.setText(convertToBanglaNumber(currentNumber));
            animateBalloonIn(layout);

            layout.setOnClickListener(v -> checkAnswer(currentNumber, layout));
        }

        if (currentQuestion == 1 && isTtsInitialized) {
            startTtsLoop();
        }
    }

    private void startTtsLoop() {
        stopTtsLoop();

        ttsRunnable = new Runnable() {
            @Override
            public void run() {
                speakInstruction();
                ttsHandler.postDelayed(this, 5000);
            }
        };
        ttsHandler.post(ttsRunnable);
    }

    private void stopTtsLoop() {
        if (ttsRunnable != null) {
            ttsHandler.removeCallbacks(ttsRunnable);
        }
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
    }

    private void speakInstruction() {
        if (textToSpeech != null && isTtsInitialized) {
            String instruction = "সবচেয়ে বড় সংখ্যাটি খুঁজে বের করো";

            textToSpeech.setPitch(1.1f);
            textToSpeech.setSpeechRate(0.85f);

            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f);

            textToSpeech.speak(instruction, TextToSpeech.QUEUE_FLUSH, params, "InstructionID");
        }
    }

    private void animateBalloonIn(View view) {
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(400)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .withEndAction(() -> startFloatingAnimation(view))
                .start();
    }

    private void startFloatingAnimation(View view) {
        ObjectAnimator moveX = ObjectAnimator.ofFloat(view, "translationX", -30f, 30f);
        moveX.setDuration(800);
        moveX.setRepeatCount(ValueAnimator.INFINITE);
        moveX.setRepeatMode(ValueAnimator.REVERSE);
        moveX.setInterpolator(new LinearInterpolator());
        animatorList.add(moveX);
        moveX.start();
    }

    private void checkAnswer(int number, FrameLayout layout) {
        if (number == maxNumber) {
            stopTtsLoop();

            for (FrameLayout frameLayout : balloonLayouts) {
                frameLayout.setEnabled(false);
            }
            playPopSound();

            layout.post(() -> triggerConfetti(layout));
            showPointAnimation(layout);
            animatePop(layout);

            currentQuestion++;
            int nextProgress = 100 - ((currentQuestion - 1) * 10);
            ObjectAnimator progressAnimator = ObjectAnimator.ofInt(progressBar, "progress", progressBar.getProgress(), nextProgress);
            progressAnimator.setDuration(300);
            progressAnimator.start();

            if (currentQuestion > totalQuestion) {
                handler.postDelayed(this::animateAllBalloonsOut, 500);
                handler.postDelayed(this::showLevelDialog, 1000);
            } else {
                handler.postDelayed(this::animateAllBalloonsOut, 800);
                handler.postDelayed(this::generateQuestion, 1400);
            }
        } else {
            shakeAnimation(layout);
            playWrongSound();
        }
    }

    private void animateAllBalloonsOut() {
        for (FrameLayout layout : balloonLayouts) {
            if (layout.getVisibility() == View.VISIBLE && layout.getScaleX() > 0f) {
                layout.animate()
                        .scaleX(0f)
                        .scaleY(0f)
                        .alpha(0f)
                        .setDuration(300)
                        .withEndAction(() -> layout.setVisibility(View.INVISIBLE))
                        .start();
            }
        }
    }

    private void playPopSound() {
        if (popPlayer != null) {
            if (popPlayer.isPlaying()) {
                popPlayer.stop();
                try {
                    popPlayer.prepare();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            popPlayer.start();
        }
    }

    private void playWrongSound() {
        if (wrongPlayer != null) {
            if (wrongPlayer.isPlaying()) {
                wrongPlayer.stop();
                try {
                    wrongPlayer.prepare();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                try {
                    android.media.PlaybackParams params = new android.media.PlaybackParams();
                    params.setSpeed(1.5f);
                    wrongPlayer.setPlaybackParams(params);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            wrongPlayer.start();
        }
    }

    private void animatePop(View view) {
        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat("scaleX", 1f, 0f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat("scaleY", 1f, 0f);
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat("alpha", 1f, 0f);

        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY, alpha);
        animator.setDuration(250);
        animator.start();
    }

    private void shakeAnimation(View view) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationX", 0f, 20f);
        animator.setDuration(400);
        animator.setInterpolator(new CycleInterpolator(3));
        animator.start();
    }

    @SuppressLint("SetTextI18n")
    private void showPointAnimation(View anchor) {
        TextView textView = new TextView(this);
        textView.setText("+৫");
        textView.setTextSize(26);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(Color.GREEN);

        float startX = anchor.getX() + (anchor.getWidth() / 2f) - 30f;
        float startY = anchor.getY() + (anchor.getHeight() / 2f);

        textView.setX(startX);
        textView.setY(startY);

        rootLayout.addView(textView);

        float targetY = progressBar.getY() + progressBar.getHeight() + 20f;

        PropertyValuesHolder moveY = PropertyValuesHolder.ofFloat("y", startY, targetY);
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat("alpha", 1f, 0f);
        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat("scaleX", 1f, 1.3f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat("scaleY", 1f, 1.3f);

        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(textView, moveY, alpha, scaleX, scaleY);
        animator.setDuration(1200);
        animator.setInterpolator(new DecelerateInterpolator());

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                rootLayout.removeView(textView);
            }
        });
        animator.start();
    }

    private void cancelAllAnimations() {
        for (Animator animator : animatorList) {
            if (animator != null) {
                animator.cancel();
            }
        }
        animatorList.clear();
    }

    private void showLevelDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_level_selection, null);
        builder.setView(view);
        builder.setCancelable(false);

        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().getAttributes().windowAnimations = android.R.style.Animation_Dialog;
        }

        View btnEasy = view.findViewById(R.id.btnEasy);
        View btnMedium = view.findViewById(R.id.btnMedium);
        View btnHard = view.findViewById(R.id.btnHard);

        btnEasy.setOnClickListener(v -> {
            currentLevel = Level.EASY;
            dialog.dismiss();
            startNewGame();
        });

        btnMedium.setOnClickListener(v -> {
            currentLevel = Level.MEDIUM;
            dialog.dismiss();
            startNewGame();
        });

        btnHard.setOnClickListener(v -> {
            currentLevel = Level.HARD;
            dialog.dismiss();
            startNewGame();
        });

        dialog.show();
    }

    @Override
    protected void onDestroy() {
        isDestroyed = true;
        handler.removeCallbacksAndMessages(null);
        stopTtsLoop();
        cancelAllAnimations();

        if (popPlayer != null) {
            popPlayer.release();
            popPlayer = null;
        }

        if (wrongPlayer != null) {
            wrongPlayer.release();
            wrongPlayer = null;
        }

        // ⭐ bgmPlayer রিলিজ করা হলো মেমরি লিক এড়াতে
        if (bgmPlayer != null) {
            bgmPlayer.release();
            bgmPlayer = null;
        }

        if (textToSpeech != null) {
            textToSpeech.shutdown();
        }

        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (textToSpeech != null) {
            textToSpeech.shutdown();
        }
    }

    private String convertToBanglaNumber(int number) {
        String englishNumber = String.valueOf(number);
        StringBuilder banglaNumber = new StringBuilder();
        for (int i = 0; i < englishNumber.length(); i++) {
            char ch = englishNumber.charAt(i);
            if (ch >= '0' && ch <= '9') {
                banglaNumber.append((char) (ch + 2486));
            } else {
                banglaNumber.append(ch);
            }
        }
        return banglaNumber.toString();
    }

    private void triggerConfetti(View anchor) {
        int confettiCount = 40;
        int[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.MAGENTA, Color.CYAN};
        Random random = new Random();

        float[] pos = new float[2];
        anchor.getLocationInWindow(new int[]{(int) pos[0], (int) pos[1]});
        int[] loc = new int[2];
        rootLayout.getLocationOnScreen(loc);

        float centerX = anchor.getX() + anchor.getWidth() / 2f;
        float centerY = anchor.getY() + anchor.getHeight() / 2f;

        for (int i = 0; i < confettiCount; i++) {
            View confetti = new View(this);
            int size = random.nextInt(16) + 10;
            ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(size, size);
            confetti.setLayoutParams(params);
            confetti.setBackgroundColor(colors[random.nextInt(colors.length)]);
            rootLayout.addView(confetti);

            confetti.setX(centerX);
            confetti.setY(centerY);

            double angle = random.nextDouble() * 2 * Math.PI;
            float distance = random.nextInt(250) + 100;
            float dx = (float) (Math.cos(angle) * distance);
            float dy = (float) (Math.sin(angle) * distance);

            confetti.animate()
                    .translationX(dx)
                    .translationY(dy)
                    .alpha(0f)
                    .scaleX(0.2f)
                    .scaleY(0.2f)
                    .rotation(random.nextInt(720))
                    .setDuration(800)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .withEndAction(() -> rootLayout.removeView(confetti))
                    .start();
        }
    }
}