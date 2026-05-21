package com.example.myapplication;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class final_third_game extends AppCompatActivity {

    private TextView tvTargetLetter;
    private FrameLayout[] bubbles = new FrameLayout[6];
    private TextView[] bubbleTexts = new TextView[6];


    private String[] banglaLetters = {
            "অ", "আ", "ই", "ঈ", "উ", "ঊ", "ঋ", "এ", "ঐ", "ও", "ঔ",
            "ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ",
            "ট", "ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন",
            "প", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ",
            "স", "হ","ক্ষ", "ড়", "ঢ়", "য়", "ৎ", "ং", "ঃ", "ঁ"
    };

    private MediaPlayer mediaPlayer;
    private String correctLetter;

    ImageButton btn_repeat,btn_share;


    // বর্তমান ক্লাসের ভ্যারিয়েবলগুলোর সাথে এগুলো যোগ করুন
    private String[] currentDataList; // এটি বর্তমানে কোন লিস্ট ব্যবহার হচ্ছে তা রাখবে
    private String gameMode;

    private String[] englishLetters = {"A", "B", "C", "D", "E", "F",
            "G", "H", "I", "J", "K", "L", "M", "N", "O",
            "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"};

    private String[] arabicLetters = {"ا", "ب", "ت", "ث", "ج", "ح", "خ",
            "د", "ذ", "ر", "ز", "س", "ش", "ص", "ض", "ط", "ظ", "ع", "غ",
            "ف", "ق", "ك", "ل", "م", "ن", "ه", "و", "ي"};



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_final_third_game);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btn_share=findViewById(R.id.btn_share);
        btn_repeat=findViewById(R.id.btn_repeat);




        List<String> numbers = new ArrayList<>();

// ১ থেকে ১০০ পর্যন্ত বাংলা সংখ্যা যোগ করা
        String[] banglaDigits = {"০", "১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯"};
        for (int i = 1; i <= 100; i++) {
            StringBuilder bnNumber = new StringBuilder();
            String s = String.valueOf(i);
            for (char ch : s.toCharArray()) {
                bnNumber.append(banglaDigits[Character.getNumericValue(ch)]);
            }
            numbers.add(bnNumber.toString());
        }

// 1 থেকে 100 পর্যন্ত ইংরেজি সংখ্যা যোগ করা
        for (int i = 1; i <= 100; i++) {
            numbers.add(String.valueOf(i));
        }

// লিস্টটিকে অ্যারেতে রূপান্তর করা
        String[] numbersList = numbers.toArray(new String[0]);
        btn_share.setOnClickListener(v -> {
            // ১. অ্যানিমেশন শুরু: স্বাভাবিক থেকে ছোট (০.৮ গুণ) এবং লাল রঙ হওয়া
            v.animate()
                    .scaleX(0.8f)
                    .scaleY(0.8f)
                    .setDuration(150)
                    .withStartAction(() -> {
                        // ছোট হওয়ার সময় লাল রঙ সেট করা
                        if (v.getBackground() != null) {
                            v.getBackground().setColorFilter(android.graphics.Color.RED, android.graphics.PorterDuff.Mode.SRC_IN);
                        }
                    })
                    .withEndAction(() -> {
                        // ২. ছোট হওয়া শেষ হলে আবার বড় (স্বাভাবিক সাইজ) হওয়া
                        v.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(150)
                                .withEndAction(() -> {
                                    // ৩. বড় হওয়া শেষ হলে রঙ স্বাভাবিক করা
                                    if (v.getBackground() != null) {
                                        v.getBackground().clearColorFilter();
                                    }

                                    // আপনার আগের মেথড যা দিয়ে নতুন রাউন্ড শুরু হয়
                                    setupGame();
                                })
                                .start();
                    })
                    .start();
        });

        btn_repeat.setOnClickListener(v -> {
            if (correctLetter != null) {
                // ১. বর্তমানে নির্ধারিত ব্যঞ্জনবর্ণটি আবার প্লে করা
                playLetterSound(correctLetter);

                // ২. অ্যানিমেশন শুরু (ছোট হওয়া এবং লাল রঙ হওয়া)
                v.animate()
                        .scaleX(0.8f) // স্বাভাবিক থেকে ২০% ছোট হবে
                        .scaleY(0.8f)
                        .setDuration(150)
                        .withStartAction(() -> {
                            // ছোট হওয়ার সময় লাল রঙ সেট করা
                            // এটি বাটনের ব্যাকগ্রাউন্ড ড্রয়েবলকে লাল রঙে ফিল্টার করবে
                            v.getBackground().setColorFilter(android.graphics.Color.RED, android.graphics.PorterDuff.Mode.SRC_IN);
                        })
                        .withEndAction(() -> {
                            // ৩. ছোট হওয়ার কাজ শেষ হলে আবার আগের অবস্থায় ফিরে আসা
                            v.animate()
                                    .scaleX(1.0f) // স্বাভাবিক সাইজে ফিরে আসবে
                                    .scaleY(1.0f)
                                    .setDuration(150)
                                    .withEndAction(() -> {
                                        // আগের অবস্থায় ফিরে আসলে লাল রঙ সরিয়ে ফেলা
                                        v.getBackground().clearColorFilter();
                                    })
                                    .start();
                        })
                        .start();
            }
        });
        tvTargetLetter = findViewById(R.id.tvTargetLetter);

        // ১. বাবল এবং টেক্সটভিউ আইডিগুলো সঠিকভাবে লিঙ্ক করা
        int[] bubbleIds = {R.id.bubble_red_container, R.id.bubble_blue_container, R.id.bubble_green_container,
                R.id.bubble_yellow_container, R.id.bubble_orange_container, R.id.bubble_purple_container};

        // ধরে নিচ্ছি আপনার XML-এ TextView গুলোর আইডি txt_red, txt_blue ইত্যাদি
        int[] textIds = {R.id.txt_1, R.id.txt_2, R.id.txt_3, R.id.txt_4, R.id.txt_5, R.id.txt_6};

        for (int i = 0; i < 6; i++) {
            bubbles[i] = findViewById(bubbleIds[i]);
            bubbleTexts[i] = findViewById(textIds[i]);
        }

        gameMode = getIntent().getStringExtra("GAME_MODE");
        if (gameMode == null) gameMode = "BANGLA"; // ডিফল্ট

        // মোড অনুযায়ী লিস্ট সেট করা
        switch (gameMode) {
            case "ENGLISH": currentDataList = englishLetters; break;
            case "NUMBERS": currentDataList = numbersList; break;
            case "ARABIC": currentDataList = arabicLetters; break;
            default: currentDataList = banglaLetters; break;
        }

        setupGame();
    }

    private void setupGame() {

        correctLetter = currentDataList[new Random().nextInt(currentDataList.length)];
        tvTargetLetter.setText(correctLetter);
        playLetterSound(correctLetter);

        Animation writeAnim = AnimationUtils.loadAnimation(this, R.anim.fade_in_write);

        tvTargetLetter.startAnimation(writeAnim);

        // ৩. বাবলগুলো রিসেট এবং ছোট থেকে বড় হওয়ার অ্যানিমেশন
        for (int i = 0; i < bubbles.length; i++) {
            bubbles[i].setVisibility(View.VISIBLE);
            bubbles[i].setScaleX(0f); // শুরুতে একদম ছোট
            bubbles[i].setScaleY(0f);
            bubbles[i].setAlpha(0f);

            // ছোট থেকে বড় হয়ে ফিরে আসার অ্যানিমেশন
            bubbles[i].animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(600)
                    .setStartDelay(i * 100) // একটির পর একটি বাবল আসবে (সুন্দর দেখাবে)
                    .start();
        }

        // ৪. বাবলগুলোতে নতুন অক্ষর সেট করা (আপনার আগের লজিক)
        List<String> displayLetters = new ArrayList<>();
        displayLetters.add(correctLetter);
        while (displayLetters.size() < 6) {
            String randomLetter = currentDataList[new Random().nextInt(currentDataList.length)];
            if (!displayLetters.contains(randomLetter)) {
                displayLetters.add(randomLetter);
            }
        }
        Collections.shuffle(displayLetters);

        for (int i = 0; i < 6; i++) {
            final String currentText = displayLetters.get(i);
            bubbleTexts[i].setText(currentText);

            bubbles[i].setOnClickListener(v -> {
                if (currentText.equals(correctLetter)) {
                    onCorrectAnswer();
                } else {
                    onWrongAnswer(v);
                }
            });
        }
    }

    private void onCorrectAnswer() {
        for (int i = 0; i < bubbles.length; i++) {
            final int index = i;
            bubbles[i].animate()
                    .scaleX(0f)
                    .scaleY(0f)
                    .alpha(0f) // ধীরে ধীরে স্বচ্ছ হয়ে যাবে
                    .setDuration(500)
                    .withEndAction(() -> {
                        bubbles[index].setVisibility(View.INVISIBLE);
                        // সব বাবল অ্যানিমেশন শেষ হলে নতুন গেম সেটআপ হবে
                        if (index == bubbles.length - 1) {
                            setupGame();
                        }
                    }).start();
        }
    }

    private void onWrongAnswer(View v) {
        // ১. শেক অ্যানিমেশন চালানো
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
        v.startAnimation(shake);

        // ২. মিডিয়া প্লেয়ার তৈরি করা
        MediaPlayer mp = MediaPlayer.create(this, R.raw.oh_no);

        // ৩. অডিওর গতি কমানো (Playback Speed)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            try {
                // ০.৫f মানে স্বাভাবিক গতির অর্ধেক (খুব ধীর)
                // ০.৮f মানে কিছুটা ধীর। আপনি আপনার পছন্দমতো মান সেট করুন।
                float speed = 2.0f;
                mp.setPlaybackParams(mp.getPlaybackParams().setSpeed(speed));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        mp.setOnCompletionListener(MediaPlayer::release);
        mp.start();
    }
    private void playLetterSound(String letter) {
        int indexInArray = -1;
        for (int i = 0; i < currentDataList.length; i++) {
            if (currentDataList[i].equals(letter)) {
                indexInArray = i;
                break;
            }
        }
        String folder = "";
        String fileName = "";

        // মোড অনুযায়ী ফোল্ডার ঠিক করা
        if (gameMode.equals("BANGLA")) {
            if (indexInArray < 11) { folder = "vowels/"; fileName = String.format("%02d.mp3", indexInArray + 1); }
            else { folder = "consonants/"; fileName = String.format("%02d.mp3", (indexInArray - 11) + 1); }


        }
        else if (gameMode.equals("ENGLISH")) {
            // আপনার নতুন রিকোয়েস্ট অনুযায়ী ফোল্ডার এবং ফাইল ফরম্যাট
            folder = "english_letter/";
            // %02d ব্যবহার করলে 1 হয়ে যাবে 01, ফলে নাম হবে sound_01.mp3
            fileName = "sound_" + String.format("%02d.mp3", indexInArray + 1);
        }
        else if (gameMode.equals("NUMBERS")) {
            if (indexInArray < 100) { folder = "numbers/num_"; fileName = String.format("%d.mp3", indexInArray + 1); }
            else { folder = "english_number/num_"; fileName = String.format("%03d.mp3", (indexInArray - 100) + 1); }




        }
        else if (gameMode.equals("ARABIC")) {
            folder = "arabic/ar_"; // assets/arabic/ ফোল্ডার লাগবে
            fileName = String.format("%d.mp3", indexInArray + 1);
        }


        try {
            if (mediaPlayer != null) {
                mediaPlayer.release(); // stop() করার চেয়ে সরাসরি release করা নিরাপদ
            }
            mediaPlayer = new MediaPlayer();
            android.content.res.AssetFileDescriptor descriptor = getAssets().openFd(folder + fileName);
            mediaPlayer.setDataSource(descriptor.getFileDescriptor(), descriptor.getStartOffset(), descriptor.getLength());
            descriptor.close();
            mediaPlayer.prepare();
            mediaPlayer.start();

            // মেমোরি লিক কমাতে completion listener যোগ করুন
            mediaPlayer.setOnCompletionListener(MediaPlayer::release);

        } catch (Exception e) {
            e.printStackTrace();
            // ফাইল না পাওয়া গেলে লগ চেক করুন
        }
    }


}