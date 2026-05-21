package com.example.myapplication;

import android.content.pm.ActivityInfo;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.media3.common.PlaybackParameters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;


import nl.dionsegijn.konfetti.core.Party;
import nl.dionsegijn.konfetti.core.PartyFactory;
import nl.dionsegijn.konfetti.core.emitter.Emitter;
import nl.dionsegijn.konfetti.core.emitter.EmitterConfig;
import nl.dionsegijn.konfetti.core.models.Size;
import nl.dionsegijn.konfetti.xml.KonfettiView;
import java.util.concurrent.TimeUnit;
import nl.dionsegijn.konfetti.core.models.Shape;


public class FirstGameActivity extends AppCompatActivity {
    private TextView textViewEquation;
    private FrameLayout[] balloons = new FrameLayout[4];
    private TextView[] balloonTexts = new TextView[4];
    private int correctAnswer;
    private Random random = new Random();

    private KonfettiView konfettiView;

    private String currentMode = "add";
    MediaPlayer correctPlayer, wrongPlayer, backgroundPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_first_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        FrameLayout balloon1 = findViewById(R.id.balloon1);
        FrameLayout balloon2 = findViewById(R.id.balloon2);
        FrameLayout balloon3 = findViewById(R.id.balloon3);
        FrameLayout balloon4 = findViewById(R.id.balloon4);


        correctPlayer = MediaPlayer.create(this, R.raw.success_happy);
        wrongPlayer = MediaPlayer.create(this, R.raw.oh_no);
        backgroundPlayer = MediaPlayer.create(this, R.raw.background_music);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            android.media.PlaybackParams params = new android.media.PlaybackParams();
            params.setSpeed(2.0f); // ২ গুণ গতি সেট করা হচ্ছে

            // params সেট করলে প্লেয়ার অটো স্টার্ট হতে পারে, তাই তৎক্ষণাৎ পজ করুন
            wrongPlayer.setPlaybackParams(params);
            if (wrongPlayer.isPlaying()) {
                wrongPlayer.pause();
                wrongPlayer.seekTo(0);
            }
        }

        if (backgroundPlayer != null) {
            backgroundPlayer.setLooping(true); // এটি মিউজিকটিকে বারবার বাজাবে
            backgroundPlayer.setVolume(0.05f, 0.05f); // ভলিউম একটু কমিয়ে রাখা ভালো যাতে গেমের সাউন্ড শোনা যায়
            backgroundPlayer.start();
        }

        konfettiView = findViewById(R.id.konfettiView);

        textViewEquation = findViewById(R.id.textView_equation);


        Animation sway = AnimationUtils.loadAnimation(this, R.anim.sway_animation);

// প্রতিটি বেলুনকে আলাদা সময়ে শুরু করার জন্য Delay সেট করুন
// এতে বেলুনগুলো একে অপরের সাথে লেগে যাবে না
        balloon1.startAnimation(sway);

        Animation sway2 = AnimationUtils.loadAnimation(this, R.anim.sway_animation);
        sway2.setStartOffset(500); // ৫০০ মিলিসেকেন্ড পর শুরু হবে
        balloon2.startAnimation(sway2);

        Animation sway3 = AnimationUtils.loadAnimation(this, R.anim.sway_animation);
        sway3.setStartOffset(1000); // ১ সেকেন্ড পর শুরু হবে
        balloon3.startAnimation(sway3);

        Animation sway4 = AnimationUtils.loadAnimation(this, R.anim.sway_animation);
        sway4.setStartOffset(1500); // ১.৫ সেকেন্ড পর শুরু হবে
        balloon4.startAnimation(sway4);

        int[] resIds = {R.id.balloon1, R.id.balloon2, R.id.balloon3, R.id.balloon4};
        for (int i = 0; i < 4; i++) {
            balloons[i] = findViewById(resIds[i]);
            balloonTexts[i] = (TextView) balloons[i].getChildAt(1);

            final int index = i;
            balloons[i].setOnClickListener(v -> {
                // বাংলা টেক্সটকে আবার ইংরেজিতে নিয়ে এসে চেক করা হচ্ছে
                int selected = Integer.parseInt(convertBanglaToEnglish(balloonTexts[index].getText().toString()));
                checkAnswer(selected, balloons[index]);
            });
        }
        if (getIntent().hasExtra("mode")) {
            currentMode = getIntent().getStringExtra("mode");
        }

        generateQuestion();
        startSwayAnimations();

    }

    private String convertEnglishToBangla(String input) {
        char[] banglaDigits = {'০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'};
        StringBuilder builder = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (Character.isDigit(c)) {
                builder.append(banglaDigits[c - '0']);
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    private String convertBanglaToEnglish(String input) {
        char[] englishDigits = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
        char[] banglaDigits = {'০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'};
        StringBuilder builder = new StringBuilder();
        for (char c : input.toCharArray()) {
            boolean found = false;
            for (int i = 0; i < 10; i++) {
                if (c == banglaDigits[i]) {
                    builder.append(englishDigits[i]);
                    found = true;
                    break;
                }
            }
            if (!found) builder.append(c);
        }
        return builder.toString();
    }
    private void generateQuestion() {
        int num1 = random.nextInt(10) + 1;
        int num2 = random.nextInt(10) + 1;
        String equation = "";

        // মোড অনুযায়ী ক্যালকুলেশন এবং চিহ্ন সেট করা
        switch (currentMode) {
            case "add":
                correctAnswer = num1 + num2;
                equation = num1 + " + " + num2 + " = ?";
                break;
            case "sub":
                // বিয়োগে যেন রেজাল্ট নেগেটিভ না আসে
                if (num1 < num2) { int temp = num1; num1 = num2; num2 = temp; }
                correctAnswer = num1 - num2;
                equation = num1 + " - " + num2 + " = ?";
                break;
            case "mul":
                correctAnswer = num1 * num2;
                equation = num1 + " × " + num2 + " = ?";
                break;
            case "div":
                // ভাগ যেন মিলে যায় এমন সংখ্যা জেনারেট করা
                correctAnswer = num1;
                num1 = num1 * num2; // এবার num1 কে num2 দিয়ে ভাগ করলে পূর্ণসংখ্যা আসবে
                equation = num1 + " ÷ " + num2 + " = ?";
                break;
        }

        textViewEquation.setText(convertEnglishToBangla(equation));

        // অপশন জেনারেশন (রেঞ্জ বাড়িয়ে ২০ থেকে ৩০ করা হয়েছে গুণের কথা চিন্তা করে)
        ArrayList<Integer> options = new ArrayList<>();
        options.add(correctAnswer);
        while (options.size() < 4) {
            int wrong = random.nextInt(correctAnswer + 10) + 1;
            if (!options.contains(wrong)) options.add(wrong);
        }
        Collections.shuffle(options);

        // --- এন্টার অ্যানিমেশন কোড (আপনার কোডটি হুবহু এখানে থাকবে) ---
        float screenHeight = getResources().getDisplayMetrics().heightPixels;
        textViewEquation.setTranslationY(screenHeight);
        textViewEquation.animate().translationY(0).setDuration(600).start();

        for (int i = 0; i < 4; i++) {
            // টেক্সট সেট করা
            balloonTexts[i].setText(convertEnglishToBangla(String.valueOf(options.get(i))));

            balloons[i].setVisibility(View.VISIBLE);

            // শুরুতে স্ক্রিনের বাইরে পাঠিয়ে দেওয়া
            balloons[i].setTranslationY(screenHeight);

            // কিউট ভাবে লাফিয়ে উপরে ওঠার অ্যানিমেশন
            balloons[i].animate()
                    .translationY(0)
                    .setDuration(800) // অ্যানিমেশন সময় ৮০০ মিলিসেকেন্ড
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.5f)) // কিউট বাউন্স এফেক্ট
                    .setStartDelay(i * 150) // একটির পর একটি আসবে (Staggered effect)
                    .start();
        }
    }

    private void checkAnswer(int selected, View balloonView) {
        if (selected == correctAnswer) {
            // ১. আতশবাজি দেখানো
            showExplosion(balloonView);

            // ২. সঠিক সাউন্ড
            if (correctPlayer != null) {
                correctPlayer.seekTo(0);
                correctPlayer.start();
            }

            // ৩. সঠিক বেলুনটি একটু পালস (Pulse) করবে, তারপর সব নিচে নেমে যাবে
            balloonView.animate().scaleX(0.5f).scaleY(0.5f).setDuration(150).withEndAction(() -> {
                balloonView.animate().scaleX(1f).scaleY(1f).setDuration(200).withEndAction(() -> {

                    // ৪. সব বেলুন এবং টেক্সটভিউ নিচে নেমে উধাও হবে
                    long duration = 500;
                    float screenHeight = getResources().getDisplayMetrics().heightPixels;

                    textViewEquation.animate().translationY(screenHeight).setDuration(duration).start();
                    for (FrameLayout balloon : balloons) {
                        balloon.animate().translationY(screenHeight).setDuration(duration).start();
                    }

                    // ৫. অ্যানিমেশন শেষ হলে নতুন প্রশ্ন আসবে
                    new Handler().postDelayed(this::generateQuestion, duration + 200);
                }).start();
            }).start();

        } else {
            // ভুল উত্তরের জন্য শেক
            if (wrongPlayer != null) {
                if (wrongPlayer.isPlaying()) {
                    wrongPlayer.pause();
                }
                wrongPlayer.seekTo(0); // একদম শুরু থেকে বাজবে
                wrongPlayer.start();
            }
            Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake_animation);
            balloonView.startAnimation(shake);
            //Toast.makeText(this, "আবার চেষ্টা করো!", Toast.LENGTH_SHORT).show();
        }
    }

    private void startSwayAnimations() {
        for (int i = 0; i < 4; i++) {
            Animation sway = AnimationUtils.loadAnimation(this, R.anim.sway_animation);
            sway.setStartOffset(i * 500);
            balloons[i].startAnimation(sway);
        }
    }

    //==============konfettiView for create =====
    private void showExplosion(View balloonView) {
        // বেলুনের বর্তমান পজিশন নেওয়া (অ্যানিমেশন চলাকালীন)
        int[] location = new int[2];
        balloonView.getLocationInWindow(location);

        // KonfettiView এর পজিশন নেওয়া
        int[] konfettiLoc = new int[2];
        konfettiView.getLocationInWindow(konfettiLoc);

        // ক্যালকুলেশন: স্ক্রিনের সাপেক্ষে বেলুনের কেন্দ্র বের করা
        float centerX = (location[0] - konfettiLoc[0]) + (balloonView.getWidth() / 2f);
        float centerY = (location[1] - konfettiLoc[1]) + (balloonView.getHeight() / 2f);

        // Emitter কনফিগারেশন
        EmitterConfig emitterConfig = new Emitter(100L, TimeUnit.MILLISECONDS).max(50);

        // .position() মেথডে সরাসরি centerX এবং centerY ব্যবহার করুন (Percent নয়)
        konfettiView.start(
                new PartyFactory(emitterConfig)
                        .spread(360)
                        .colors(java.util.Arrays.asList(0xFFEB3B, 0xFFFF5722, 0xFF00BCD4, 0xFF8BC34A))
                        .setSpeedBetween(5f, 15f)
                        .position(centerX, centerY) // এখানে শুধু পিক্সেল ভ্যালু দিন
                        .sizes(new nl.dionsegijn.konfetti.core.models.Size(12, 5f, 0.2f))
                        .build()
        );
    }

    private void playCorrectSound() {
        if (correctPlayer != null) {
            // যদি আগে থেকেই সাউন্ড বাজতে থাকে, তবে তা থামিয়ে শুরু থেকে বাজাবে
            if (correctPlayer.isPlaying()) {
                correctPlayer.pause();
                correctPlayer.seekTo(0);
            }
            correctPlayer.start();
        }
    }



    @Override
    protected void onPause() {
        super.onPause();
        if (backgroundPlayer != null && backgroundPlayer.isPlaying()) {
            backgroundPlayer.pause(); // অ্যাপ মিনিমাইজ করলে মিউজিক পজ হবে
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (backgroundPlayer != null) {
            backgroundPlayer.start(); // অ্যাপে ফিরে আসলে আবার শুরু হবে
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (correctPlayer != null) {
            correctPlayer.release();
            correctPlayer = null;
        }
        if (wrongPlayer != null) {
            wrongPlayer.release();
            wrongPlayer = null;
        }
        // ব্যাকগ্রাউন্ড প্লেয়ার রিলিজ করা
        if (backgroundPlayer != null) {
            backgroundPlayer.stop();
            backgroundPlayer.release();
            backgroundPlayer = null;
        }
    }
}