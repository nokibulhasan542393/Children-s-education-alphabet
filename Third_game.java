package com.example.myapplication;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Third_game extends AppCompatActivity {

    MediaPlayer backgroundPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_third_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
// বাটনগুলো আইডি অনুযায়ী নিন
        ImageButton btnBangla = findViewById(R.id.btnBangla);
        ImageButton btnEnglish = findViewById(R.id.btnEnglish);
        ImageButton btnNumbers = findViewById(R.id.btnNumbers);
        ImageButton btnArabic = findViewById(R.id.btnArabic);

        backgroundPlayer = MediaPlayer.create(this, R.raw.background_music);

        if (backgroundPlayer != null) {
            backgroundPlayer.setLooping(true); // এটি মিউজিকটিকে বারবার বাজাবে
            backgroundPlayer.setVolume(1.00f, 1.00f); // ভলিউম একটু কমিয়ে রাখা ভালো যাতে গেমের সাউন্ড শোনা যায়
            backgroundPlayer.start();
        }

// অ্যানিমেশন লোড করুন
        final Animation popUp = AnimationUtils.loadAnimation(this, R.anim.image_zoom_in);

// একটু দেরি করে অ্যানিমেশন শুরু করুন যাতে লেআউট লোড হওয়ার সময় পায়
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // ১ নম্বর বাটন

                Animation popUp = AnimationUtils.loadAnimation(Third_game.this, R.anim.image_zoom_in);
                popUp.setStartOffset(300);
                btnBangla.startAnimation(popUp);


                // ২ নম্বর বাটন (সামান্য দেরি করে আসবে)
                Animation popUp2 = AnimationUtils.loadAnimation(Third_game.this, R.anim.image_zoom_in);
                popUp2.setStartOffset(400);
                btnEnglish.startAnimation(popUp2);

                // ৩ নম্বর বাটন
                Animation popUp3 = AnimationUtils.loadAnimation(Third_game.this, R.anim.image_zoom_in);
                popUp3.setStartOffset(600);
                btnNumbers.startAnimation(popUp3);

                // ৪ নম্বর বাটন
                Animation popUp4 = AnimationUtils.loadAnimation(Third_game.this, R.anim.image_zoom_in);
                popUp4.setStartOffset(800);
                btnArabic.startAnimation(popUp4);
            }
        }, 500); // ৫০০ মিলিসেকেন্ড দেরি করবে



// বাংলা অক্ষরের জন্য
        btnBangla.setOnClickListener(v -> {
            Intent intent = new Intent(Third_game.this, final_third_game.class);
            intent.putExtra("GAME_MODE", "BANGLA");
            startActivity(intent);
        });

// ইংরেজি অক্ষরের জন্য
        btnEnglish.setOnClickListener(v -> {
            Intent intent = new Intent(Third_game.this, final_third_game.class);
            intent.putExtra("GAME_MODE", "ENGLISH");
            startActivity(intent);
        });

// সংখ্যার জন্য (বাংলা ও ইংরেজি মিশ্রিত)
        btnNumbers.setOnClickListener(v -> {
            Intent intent = new Intent(Third_game.this, final_third_game.class);
            intent.putExtra("GAME_MODE", "NUMBERS");
            startActivity(intent);
        });

// আরবি অক্ষরের জন্য
        btnArabic.setOnClickListener(v -> {
            Intent intent = new Intent(Third_game.this, final_third_game.class);
            intent.putExtra("GAME_MODE", "ARABIC");
            startActivity(intent);
        });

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

        // ব্যাকগ্রাউন্ড প্লেয়ার রিলিজ করা
        if (backgroundPlayer != null) {
            backgroundPlayer.stop();
            backgroundPlayer.release();
            backgroundPlayer = null;
        }
    }
}