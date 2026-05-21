package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class learn_math_letter extends AppCompatActivity {
    LinearLayout linearLayout;
    MediaPlayer backgroundPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_learn_math_letter);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // বাটনগুলো আইডি দিয়ে খুঁজে বের করা
        LinearLayout btnAdd = findViewById(R.id.btnAddition);
        LinearLayout btnSub = findViewById(R.id.btnSubtraction);
        LinearLayout btnMul = findViewById(R.id.btnMultiplication);
        LinearLayout btnDivision=findViewById(R.id.btnDivision);

        backgroundPlayer=MediaPlayer.create(this,R.raw.background_music);

        if (backgroundPlayer != null) {
            backgroundPlayer.setLooping(true); // এটি মিউজিকটিকে বারবার বাজাবে
            backgroundPlayer.setVolume(0.05f, 0.05f); // ভলিউম একটু কমিয়ে রাখা ভালো যাতে গেমের সাউন্ড শোনা যায়
            backgroundPlayer.start();
        }


// এনিমেশন লোড করা
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pluse);

// বাটনগুলোতে এনিমেশন শুরু করা
        btnAdd.startAnimation(pulse);
        btnSub.startAnimation(pulse);
        btnMul.startAnimation(pulse);
        btnDivision.setAnimation(pulse);


        // যোগ বাটনের জন্য
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(learn_math_letter.this, FirstGameActivity.class);
            intent.putExtra("mode", "add");
            startActivity(intent);
        });

// বিয়োগ বাটনের জন্য
        btnSub.setOnClickListener(v -> {
            Intent intent = new Intent(learn_math_letter.this, FirstGameActivity.class);
            intent.putExtra("mode", "sub");
            startActivity(intent);
        });

// গুণ বাটনের জন্য
        btnMul.setOnClickListener(v -> {
            Intent intent = new Intent(learn_math_letter.this, FirstGameActivity.class);
            intent.putExtra("mode", "mul");
            startActivity(intent);
        });

// ভাগ বাটনের জন্য
        btnDivision.setOnClickListener(v -> {
            Intent intent = new Intent(learn_math_letter.this, FirstGameActivity.class);
            intent.putExtra("mode", "div");
            startActivity(intent);
        });

// যোগ বাটন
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
        if (backgroundPlayer != null) {
            backgroundPlayer.stop();
            backgroundPlayer.release();
            backgroundPlayer = null;
        }
    }
}