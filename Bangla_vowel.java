package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Bangla_vowel extends AppCompatActivity {
    private TextView tvLargeLetter,tvWord,tvSentence;
    private ImageView ivAnimal;

    private MediaPlayer mediaPlayer;
    private List<AlphabetModel> alphabetList;
    private LinearLayout llButtonsContainer;
    private List<Button> allButtons = new ArrayList<>();



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bangla_vowel);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        String  type = getIntent().getStringExtra("type");
        tvLargeLetter=findViewById(R.id.tvLargeLetter);
        tvWord=findViewById(R.id.tvWord);
        tvSentence=findViewById(R.id.tvSentence);
        ivAnimal=findViewById(R.id.ivAnimal);
        llButtonsContainer=findViewById(R.id.llButtonsContainer);


        prepareData(type);
        createAlphabetButtons();

     updateContent(alphabetList.get(0));


    }
    private void prepareData(String type) {
        alphabetList = new ArrayList<>();

        if(type !=null && type.contains("consonant")){
            // ক থেকে ঞ (০১ - ১০)
            alphabetList.add(new AlphabetModel("ক", "কাঠবিড়ালি", "কাঠবিড়ালি পেয়ারা খায়", R.drawable.constraint_01,R.raw.sound_01));
            alphabetList.add(new AlphabetModel("খ", "খরগোশ", "খরগোশ ছানা দৌড়ে বেড়ায়", R.drawable.constraint_02,R.raw.sound_02));
            alphabetList.add(new AlphabetModel("গ", "গরু", "গরু খায় সবুজ ঘাস", R.drawable.constraint_03,R.raw.sound_03));
            alphabetList.add(new AlphabetModel("ঘ", "ঘোড়া", "ঘোড়া অনেক দ্রুত দৌড়ায়", R.drawable.constraint_04,R.raw.sound_04));
            alphabetList.add(new AlphabetModel("ঙ", "ব্যাঙ", "ব্যাঙ ডাকে বর্ষাকালে", R.drawable.constraint_05,R.raw.sound_05));

            alphabetList.add(new AlphabetModel("চ", "চাঁদ", "চাঁদ উঠেছে ওই আকাশে", R.drawable.constraint_06,R.raw.sound_06));
            alphabetList.add(new AlphabetModel("ছ", "ছাগল", "ছাগল ছানা লেজ নাড়ে", R.drawable.constraint_07,R.raw.sound_07));
            alphabetList.add(new AlphabetModel("জ", "জাল", "জাল দিয়ে মাছ ধরি", R.drawable.constraint_08,R.raw.sound_08));
            alphabetList.add(new AlphabetModel("ঝ", "ঝিনুক", "ঝিনুক থেকে মুক্তা মিলে", R.drawable.constraint_09,R.raw.sound_09));
            alphabetList.add(new AlphabetModel("ঞ", "মিঞ", "মিঞ শব্দে বিড়াল ডাকে", R.drawable.constraint_10,R.raw.sound_10));

            alphabetList.add(new AlphabetModel("ট", "টিয়া", "টিয়া পাখির লম্বা লেজ", R.drawable.constraint_11,R.raw.sound_11));
            alphabetList.add(new AlphabetModel("ঠ", "ঠেলাগাড়ি", "শ্রমিক চালায় ঠেলাগাড়ি", R.drawable.constraint_12,R.raw.sound_12));
            alphabetList.add(new AlphabetModel("ড", "ডাব", "ডাবের পানি অতি মিষ্টি", R.drawable.constraint_13,R.raw.sound_13));
            alphabetList.add(new AlphabetModel("ঢ", "ঢোল", "ঢোল বাজাই নাচের তালে", R.drawable.constraint_14,R.raw.sound_14));
            alphabetList.add(new AlphabetModel("ণ", "হরিণ", "হরিণ থাকে বনের তীরে", R.drawable.constraint_15,R.raw.sound_15));

            alphabetList.add(new AlphabetModel("ত", "তরমুজ", "তরমুজ খেতে ভারি মজা", R.drawable.constraint_16,R.raw.sound_16));
            alphabetList.add(new AlphabetModel("থ", "থালা", "থালায় আমরা খাবার খাই", R.drawable.constraint_17,R.raw.sound_17));
            alphabetList.add(new AlphabetModel("দ", "দোয়েল", "দোয়েল আমাদের জাতীয় পাখি", R.drawable.constraint_18,R.raw.sound_18));
            alphabetList.add(new AlphabetModel("ধ", "ধনেশ", "ধনেশ পাখির লম্বা ঠোঁট", R.drawable.constraint_19,R.raw.sound_19));
            alphabetList.add(new AlphabetModel("ন", "নৌকা", "নৌকা চলে পাল তুলে", R.drawable.constraint_20,R.raw.sound_20));

            alphabetList.add(new AlphabetModel("প", "পুতুল", "পুতুল নিয়ে খেলা করি", R.drawable.constraint_21,R.raw.sound_21));
            alphabetList.add(new AlphabetModel("ফ", "ফড়িং", "ফড়িং নাচে তিড়িং বিড়িং", R.drawable.constraint_22,R.raw.sound_22));
            alphabetList.add(new AlphabetModel("ব", "বাঘ", "বাঘ থাকে গভীর বনে", R.drawable.constraint_23,R.raw.sound_23));
            alphabetList.add(new AlphabetModel("ভ", "ভাল্লুক", "মধু খেয়ে ভাল্লুক খুশি", R.drawable.constraint_24,R.raw.sound_24));
            alphabetList.add(new AlphabetModel("ম", "মই", "মই দিয়ে উপরে উঠি", R.drawable.constraint_25,R.raw.sound_25));

            alphabetList.add(new AlphabetModel("য", "যাঁতা", "যাঁতা ঘুরালে আটা হয়", R.drawable.constraint_26,R.raw.sound_26));
            alphabetList.add(new AlphabetModel("র", "রানী", "রানী দেখতে অনেক সুন্দর", R.drawable.constraint_27,R.raw.sound_27));
            alphabetList.add(new AlphabetModel("ল", "লাটিম", "লাটিম ঘোরে বনবন", R.drawable.constraint_28,R.raw.sound_28));
            alphabetList.add(new AlphabetModel("শ", "শাপলা", "শাপলা ফুল পানিতে ভাসে", R.drawable.constraint_29,R.raw.sound_29));
            alphabetList.add(new AlphabetModel("ষ", "ষাঁড়", "ষাঁড় দেখে ভয় হয়", R.drawable.constraint_30,R.raw.sound_30));
            alphabetList.add(new AlphabetModel("স", "সিংহ", "সিংহ হলো বনের রাজা", R.drawable.constraint_31,R.raw.sound_31));
            alphabetList.add(new AlphabetModel("হ", "হাঁস", "হাঁস ডাকে প্যাক প্যাক", R.drawable.constraint_32,R.raw.sound_32));

            alphabetList.add(new AlphabetModel("ড়", "ঘুড়ি", "রঙিন ঘুড়ি আকাশে উড়ে", R.drawable.constraint_33,R.raw.sound_33));
            alphabetList.add(new AlphabetModel("ঢ়", "আষাঢ়", "আষাঢ় মাসে বাদল নামে", R.drawable.constraint_34,R.raw.sound_34));
            alphabetList.add(new AlphabetModel("য়", "আয়না", "আয়নায় আমরা নিজেকে দেখি", R.drawable.constraint_35,R.raw.sound_35));

            alphabetList.add(new AlphabetModel("ৎ", "কাৎলা", "কাৎলা মাছ খেতে মজা", R.drawable.constraint_36,R.raw.sound_36));
            alphabetList.add(new AlphabetModel("ং", "রং", "রং দিয়ে ছবি আঁকি", R.drawable.constraint_37,R.raw.sound_37));
            alphabetList.add(new AlphabetModel("ঃ", "দুঃখ", "দুঃখ দেবোনা কারো মনে", R.drawable.constraint_38,R.raw.sound_38));
            alphabetList.add(new AlphabetModel("ঁ", "চাঁদ", "পূর্ণিমার চাঁদ অনেক সুন্দর", R.drawable.constraint_39,R.raw.sound_39));
        }
        else {
            alphabetList.add(new AlphabetModel("অ", "অজগর", "অজগরটি আসছে তেড়ে", R.drawable.vowel_01,R.raw.vowel_01));
            alphabetList.add(new AlphabetModel("আ", "আতা ফল", "আতা ফল খেতে খুব মজা", R.drawable.vowel_02,R.raw.vowel_02));
            alphabetList.add(new AlphabetModel("ই", "ইঁদুর", "ইঁদুরটি রুটি খেয়ে পালালো", R.drawable.vowel_03,R.raw.vowel_03));
            alphabetList.add(new AlphabetModel("ঈ", "ঈগল", "ঈগল পাখি আকাশে ওড়ে", R.drawable.vowel_04,R.raw.vowel_04));
            alphabetList.add(new AlphabetModel("উ", "উট", "উট চলে মরুভূমিতে", R.drawable.vowel_05,R.raw.vowel_05));
            alphabetList.add(new AlphabetModel("ঊ", "ঊষা", "ঊষাকালে সূর্য ওঠে", R.drawable.vowel_06,R.raw.vowel_06));
            alphabetList.add(new AlphabetModel("ঋ", "ঋতু", "বাংলাদেশে ছয়টি ঋতু", R.drawable.vowel_07,R.raw.vowel_07));
            alphabetList.add(new AlphabetModel("এ", "একতারা", "বাউল মনের সুখে একতারা বাজায়", R.drawable.vowel_08,R.raw.vowel_08));
            alphabetList.add(new AlphabetModel("ঐ", "ঐক্য", "ঐক্যবদ্ধ হয়ে কাজ করলে সাফল্য আসে", R.drawable.vowel_09,R.raw.vowel_09));
            alphabetList.add(new AlphabetModel("ও", "ওলকপি", "ওলকপি একটি সবজি", R.drawable.vowel_10,R.raw.vowel_10));
            alphabetList.add(new AlphabetModel("ঔ", "ঔষধ", "অসুখ হলে ঔষধ খাই", R.drawable.vowel_11,R.raw.vowel_11));


        }

    }
    private void createAlphabetButtons() {
        allButtons.clear(); // লিস্টটি পরিষ্কার করে নিন

        for (final AlphabetModel item : alphabetList) {
            final Button btn = new Button(this);

            // বাটনের সাইজ এবং মার্জিন (আপনি যেমনটি দিয়েছেন)
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(200, 200);
            params.setMargins(10, 5, 10, 0);
            btn.setLayoutParams(params);

            btn.setText(item.letter);
            btn.setTextSize(25);
            btn.setAllCaps(false);

            // শুরুতে সব বাটন ডিফল্ট ব্যাকগ্রাউন্ডে থাকবে
            btn.setBackgroundResource(R.drawable.button_background); // সাধারণ অফ-হোয়াইট
            btn.setTextColor(Color.BLACK);


            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // ১. প্রথমে সব বাটনের কালার আগের অবস্থায় ফিরিয়ে নিন
                    for (Button b : allButtons) {
                        b.setBackgroundResource(R.drawable.button_background);
                        b.setTextColor(Color.BLACK);
                    }

                    // ২. এখন শুধুমাত্র ক্লিক করা বাটনটির কালার পরিবর্তন করুন (আপনার নির্দিষ্ট কালার)
                    btn.setBackgroundResource(R.drawable.selected_button_bg); // নির্দিষ্ট গাঢ় কালার
                    btn.setTextColor(Color.WHITE); // লেখা সাদা করলে দেখতে ভালো লাগবে

                    // কন্টেন্ট আপডেট এবং সাউন্ড প্লে
                    updateContent(item);
                    animateImageView(ivAnimal);
                    playSound(item.soundRes);

                }
            });

            // বাটনটি কন্টেইনারে যোগ করা এবং ট্র্যাকিং লিস্টে রাখা
            llButtonsContainer.addView(btn);
            allButtons.add(btn);
        }

    }

    private void animateImageView(View view) {
        // ০.৫ (অর্ধেক) সাইজ থেকে ১.০ (পূর্ণ) সাইজে বড় হবে
        android.view.animation.ScaleAnimation scaleAnimation = new android.view.animation.ScaleAnimation(
                0.5f, 1.0f, // X অক্ষ বরাবর (শুরু এবং শেষ)
                0.5f, 1.0f, // Y অক্ষ বরাবর (শুরু এবং শেষ)
                android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f, // মাঝখান থেকে বড় হবে (Pivot X)
                android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f  // মাঝখান থেকে বড় হবে (Pivot Y)
        );

        scaleAnimation.setDuration(500); // এনিমেশন ৫০০ মিলিসেকেন্ড চলবে
        view.startAnimation(scaleAnimation);
    }

    private void updateContent(AlphabetModel model) {
        tvLargeLetter.setText(model.letter);
        tvWord.setText(model.word);
        tvSentence.setText(model.sentence);
        ivAnimal.setImageResource(model.imageRes);
    }
    private void playSound(int soundResId) {
        if (soundResId == 0) return; // যদি সাউন্ড ফাইল না থাকে

        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(this, soundResId);
        mediaPlayer.start();
    }



    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }


}