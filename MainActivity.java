package com.example.myapplication;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    MaterialCardView vowel_sentence,bangla_constraint;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        vowel_sentence=findViewById(R.id.bangla_vowel);
        bangla_constraint=findViewById(R.id.bangla_constraint);

   //===========aribag===
        View  cardArabic = findViewById(R.id.cardArabic);

        cardArabic.setOnClickListener(v -> {
           Intent intent=new Intent(MainActivity.this,Arabic_letter.class);
           intent.putExtra("type","arabic");
           startActivity(intent);
        });
        ImageView cardimage =cardArabic.findViewById(R.id.cardMainImage);
        TextView titletext=cardArabic.findViewById(R.id.cardTitleText);


        cardimage.setImageResource(R.drawable.aribag);
        titletext.setText("আরবি বর্ণমালা");

        //=============

        View cardVowels=findViewById(R.id.cardVowels);
        cardVowels.setOnClickListener(v -> {

            Intent intent=new Intent(MainActivity.this,Arabic_letter.class);
            intent.putExtra("type","vowel");
            startActivity(intent);
        });
        ImageView cardVowelsimage=cardVowels.findViewById(R.id.cardMainImage);
        TextView cardVowelstitle=cardVowels.findViewById(R.id.cardTitleText);

        cardVowelsimage.setImageResource(R.drawable.bangla_vowel);
        cardVowelstitle.setText("বাংলা স্বরবর্ণ");


        //================English letter ===

        View cardenglishletter=findViewById(R.id.cardenglishletter);
        cardenglishletter.setOnClickListener(v -> {
            Intent intent=new Intent(MainActivity.this,Arabic_letter.class);
            intent.putExtra("type","Englishletter");
            startActivity(intent);
        });
        ImageView englishletterimage=cardenglishletter.findViewById(R.id.cardMainImage);
        TextView englishlettertext=cardenglishletter.findViewById(R.id.cardTitleText);
        englishletterimage.setImageResource(R.drawable.bangla_number);
        englishlettertext.setText("ইংরেজি বর্ণমালা");

        //=============English Number==================

        View cardenglishnumber=findViewById(R.id.cardenglishnumber);
        cardenglishnumber.setOnClickListener(v -> {
            Intent intent=new Intent(MainActivity.this,Arabic_letter.class);
            intent.putExtra("type","Englishnumber");
            startActivity(intent);
        });

        ImageView englishnumber=cardenglishnumber.findViewById(R.id.cardMainImage);
        TextView englishnumbertext=cardenglishnumber.findViewById(R.id.cardTitleText);
        englishnumber.setImageResource(R.drawable.bangla_vowel);
        englishnumbertext.setText("ইংরেজি সংখ্যা");

        //=======================
        View cardConsonants=findViewById(R.id.cardConsonants);
        cardConsonants.setOnClickListener(v -> {
            Intent intent=new Intent(MainActivity.this,Arabic_letter.class);
            intent.putExtra("type","constraint");
            startActivity(intent);
        });
        ImageView cardConsonantsimage=cardConsonants.findViewById(R.id.cardMainImage);
        TextView cardConsonantstextview=cardConsonants.findViewById(R.id.cardTitleText);
        cardConsonantsimage.setImageResource(R.drawable.bangla_constraint);
        cardConsonantstextview.setText("বাংলা ব্যঞ্জনবর্ণ");

        //===================================
        View cardNumbers=findViewById(R.id.cardNumbers);

        cardNumbers.setOnClickListener(v -> {
            Intent intent=new Intent(MainActivity.this,Arabic_letter.class);
            intent.putExtra("type","number");
            startActivity(intent);
        });
        ImageView cardNumbersimage=cardNumbers.findViewById(R.id.cardMainImage);
        TextView cardNumberstextview=cardNumbers.findViewById(R.id.cardTitleText);
        cardNumbersimage.setImageResource(R.drawable.bangla_number);
        cardNumberstextview.setText("বাংলা সংখ্যা");

        //===============খেলার মাধ্যেমে যোগ বিয়োগ গুন ভাগে শিখে =====
        View cardgamemath=findViewById(R.id.cardgamemath);
        cardgamemath.setOnClickListener(v -> {
          Intent intent=new Intent(MainActivity.this,learn_math_letter.class);
          startActivity(intent);
        });
        ImageView gamenumberimage=cardgamemath.findViewById(R.id.cardMainImage);
        TextView gemenumbertext=cardgamemath.findViewById(R.id.cardTitleText);
        gamenumberimage.setImageResource(R.drawable.game_learn_logo);
        gemenumbertext.setText("খেলার মাধ্যমে শিখি");


        //==============চলো বণমালা খুজি==================
        View cradgameletter=findViewById(R.id.cradgameletter);
        cradgameletter.setOnClickListener(v -> {
            Intent intent=new Intent(MainActivity.this,Third_game.class);
            startActivity(intent);
        });

        ImageView gameletterimage=cradgameletter.findViewById(R.id.cardMainImage);
        TextView gamelettertext=cradgameletter.findViewById(R.id.cardTitleText);
        gameletterimage.setImageResource(R.drawable.bangla_number);
        gamelettertext.setText("চলো বর্ণমালায় খুজি");


//========================চলো বর্ণমালায় সাজাও
    View cardgamenumber=findViewById(R.id.cardgamenumber);
    cardgamenumber.setOnClickListener(v -> {
        Intent intent=new Intent(MainActivity.this,Four_Game.class);
        startActivity(intent);
    });

        ImageView cardgamenumberimage=cardgamenumber.findViewById(R.id.cardMainImage);
        TextView cardgametitle=cardgamenumber.findViewById(R.id.cardTitleText);
        cardgamenumberimage.setImageResource(R.drawable.four_game_icon);
        cardgametitle.setText("বর্ণমালায় সাজাও");


        //====================চলো number সাজাও

        View fivegamecard=findViewById(R.id.five_game);
        fivegamecard.setOnClickListener(v -> {
            Intent intent=new Intent(MainActivity.this,Five_game.class);
            startActivity(intent);
        });

        ImageView fivegameimage=fivegamecard.findViewById(R.id.cardMainImage);
        TextView fivegametext=fivegamecard.findViewById(R.id.cardTitleText);
        fivegameimage.setImageResource(R.drawable.five_image_icon);
        fivegametext.setText("সংখ্যা সাজাও");

//=====================চলো বড় সংখ্যা খুজি ======================

        View sixgame=findViewById(R.id.six_game);
        sixgame.setOnClickListener(v -> {
            Intent intent=new Intent(MainActivity.this,Six_Game.class);
            startActivity(intent);
        });

        ImageView sixgameimage=sixgame.findViewById(R.id.cardMainImage);
        TextView sixgametext=sixgame.findViewById(R.id.cardTitleText);
        sixgameimage.setImageResource(R.drawable.five_image_icon);
        sixgametext.setText("বড় সংখ্যা খুজি");

        //=================চলো যোগ ত্রবং বিয়োগ শিখে ============


        View sevengame=findViewById(R.id.seven_game);
        sevengame.setOnClickListener(v -> {
            Intent intent=new Intent(MainActivity.this,Seven_Game.class);
            startActivity(intent);
        });

        ImageView sevengameimage=sevengame.findViewById(R.id.cardMainImage);
        TextView seventextview=sevengame.findViewById(R.id.cardTitleText);
        sevengameimage.setImageResource(R.drawable.five_image_icon);
        seventextview.setText("যোগ বিয়োগ শিখি");


//==============================স্বরবন যুক্ত বণ
        vowel_sentence.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Bangla_vowel.class);
            intent.putExtra("type", "vowel");
            startActivity(intent);
        });
        //==============================ব্যঞ্জনবর্ণ যুক্ত বণ
        bangla_constraint.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Bangla_vowel.class);
            intent.putExtra("type", "consonant");
            startActivity(intent);


        });
    }


}