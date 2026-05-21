package com.example.myapplication;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class Arabic_letter extends AppCompatActivity {

    ImageView btnBack,btnPlay;
    RecyclerView rvArabicLetters;
    List<ArabicModel> data;
    TextView textView;
    MediaPlayer mediaPlayer;

    int selectedPosition = -1;
    boolean isPlayingAll = false;
    int currentPlayIndex = 0;
    ArabicAdapter adapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_arabic_letter);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rvArabicLetters=findViewById(R.id.rvArabicLetters);
        btnBack=findViewById(R.id.btnBack);
        textView=findViewById(R.id.textviewid);
        btnPlay=findViewById(R.id.btnPlay);


        //==============onback press ===


        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                if (mediaPlayer != null) {
                    if (mediaPlayer.isPlaying()) {
                        mediaPlayer.stop();
                    }
                    mediaPlayer.release();
                    mediaPlayer = null;
                }

                finish();
            }
        });


        btnPlay.setOnClickListener(v -> {

            if (!isPlayingAll) {

                isPlayingAll = true;
                currentPlayIndex = 0;

                btnPlay.setImageResource(R.drawable.ic_pause); // pause icon

                playNext();

            } else {
                isPlayingAll = false;

                btnPlay.setImageResource(R.drawable.ic_media_player);

                if (mediaPlayer != null) {
                    mediaPlayer.release();
                    mediaPlayer = null;
                }

                // 👉 Highlight remove when manually stopped
                int previous = selectedPosition;
                selectedPosition = -1;

                if (adapter != null) {
                    adapter.notifyItemChanged(previous);
                }
            }
        });

        btnBack.setOnClickListener(v -> {
            releasePlayer();
            finish();

            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
            }


            v.animate()
                    .translationY(-20f)
                    .scaleX(1.2f)
                    .setDuration(150)
                    .withEndAction(() -> {
                        v.animate()
                                .translationY(0f)
                                .scaleX(1.0f)
                                .setDuration(100)
                                .withEndAction(this::finish)
                                .start();
                    }).start();
        });


        rvArabicLetters.setLayoutManager(new GridLayoutManager(this, 3));



  //===============araic // vowel========
        String type=getIntent().getStringExtra("type");
        if("arabic".equals(type)){
            textView.setText("আরবি হরফ");
            btnPlay.setVisibility(View.INVISIBLE);
            arabicletter();
        } else if ("vowel".equals(type)) {
            textView.setText("বাংলা স্বরবর্ণ");
            banglavowel();

        } else if ("constraint".equals(type)) {
            textView.setText("বাংলা ব্যঞ্জনবর্ণ");
            banglaconstraint();

        } else if ("number".equals(type)) {
            textView.setText("বাংলা সংখ্যা");
            banglanumber();

        } else if ("Englishletter".equals(type)) {
            textView.setText("ইংরেজি বর্ণমালা");
            EnglishLetter();

        } else if ("Englishnumber".equals(type)) {
            textView.setText("ইংরেজি সংখ্যা");
            englishNumber();

        }


    }

    //===================bangla vowel voice===

    private void playNext() {

        if (!isPlayingAll || currentPlayIndex >= data.size()) {
            // শেষ হয়ে গেছে
            isPlayingAll = false;
            btnPlay.setImageResource(R.drawable.ic_media_player);
            int previous = selectedPosition;
            selectedPosition = -1;

            if (adapter != null) {
                adapter.notifyItemChanged(previous);
            }
            return;
        }

        // 👉 Highlight current item
        int previous = selectedPosition;
        selectedPosition = currentPlayIndex;

        if (adapter != null) {
            adapter.notifyItemChanged(previous);
            adapter.notifyItemChanged(selectedPosition);
        }
        rvArabicLetters.smoothScrollToPosition(currentPlayIndex);

        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }

            ArabicModel model = data.get(currentPlayIndex);

            AssetFileDescriptor afd = getAssets().openFd(model.getAudioPath());

            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(
                    afd.getFileDescriptor(),
                    afd.getStartOffset(),
                    afd.getLength()
            );

            mediaPlayer.prepare();
            mediaPlayer.start();

            // 👉 When one audio ends → play next
            mediaPlayer.setOnCompletionListener(mp -> {
                currentPlayIndex++;
                playNext();
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


//===========new text


    //===new text ====
//=======================textTospech


    //====================================
    //===============bangla number =================


    public void banglanumber(){
        data=new ArrayList<>();

        String[] bnNumbers = {
                "১","২","৩","৪","৫","৬","৭","৮","৯","১০",
                "১১","১২","১৩","১৪","১৫","১৬","১৭","১৮","১৯","২০",
                "২১","২২","২৩","২৪","২৫","২৬","২৭","২৮","২৯","৩০",
                "৩১","৩২","৩৩","৩৪","৩৫","৩৬","৩৭","৩৮","৩৯","৪০",
                "৪১","৪২","৪৩","৪৪","৪৫","৪৬","৪৭","৪৮","৪৯","৫০",
                "৫১","৫২","৫৩","৫৪","৫৫","৫৬","৫৭","৫৮","৫৯","৬০",
                "৬১","৬২","৬৩","৬৪","৬৫","৬৬","৬৭","৬৮","৬৯","৭০",
                "৭১","৭২","৭৩","৭৪","৭৫","৭৬","৭৭","৭৮","৭৯","৮০",
                "৮১","৮২","৮৩","৮৪","৮৫","৮৬","৮৭","৮৮","৮৯","৯০",
                "৯১","৯২","৯৩","৯৪","৯৫","৯৬","৯৭","৯৮","৯৯","১০০"
        };

        String[] bnNames = {
                "এক","দুই","তিন","চার","পাঁচ","ছয়","সাত","আট","নয়","দশ",
                "এগারো","বারো","তেরো","চৌদ্দ","পনেরো","ষোলো","সতেরো","আঠারো","উনিশ","বিশ",

                "একুশ","বাইশ","তেইশ","চব্বিশ","পঁচিশ","ছাব্বিশ","সাতাশ","আটাশ","ঊনত্রিশ","ত্রিশ",

                "একত্রিশ","বত্রিশ","তেত্রিশ","চৌত্রিশ","পঁয়ত্রিশ","ছত্রিশ","সাঁইত্রিশ","আটত্রিশ","ঊনচল্লিশ","চল্লিশ",

                "একচল্লিশ","বিয়াল্লিশ","তেতাল্লিশ","চুয়াল্লিশ","পঁয়তাল্লিশ","ছেচল্লিশ","সাতচল্লিশ","আটচল্লিশ","ঊনপঞ্চাশ","পঞ্চাশ",

                "একান্ন","বায়ান্ন","তিপ্পান্ন","চুয়ান্ন","পঞ্চান্ন","ছাপ্পান্ন","সাতান্ন","আটান্ন","ঊনষাট","ষাট",

                "একষট্টি","বাষট্টি","তেষট্টি","চৌষট্টি","পঁয়ষট্টি","ছেষট্টি","সাতষট্টি","আটষট্টি","ঊনসত্তর","সত্তর",

                "একাত্তর","বাহাত্তর","তিয়াত্তর","চুয়াত্তর","পঁচাত্তর","ছিয়াত্তর","সাতাত্তর","আটাত্তর","ঊনআশি","আশি",

                "একাশি","বিরাশি","তিরাশি","চুরাশি","পঁচাশি","ছিয়াশি","সাতাশি","আটাশি","ঊননব্বই","নব্বই",

                "একানব্বই","বিরানব্বই","তিরানব্বই","চুরানব্বই","পঁচানব্বই","ছিয়ানব্বই","সাতানব্বই","আটানব্বই","নিরানব্বই","একশত"
        };
        String[] colors = {
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#99CC00","#FFCC00","#FF9900","#FF6600","#666699","#969696","#003366","#339966","#003300","#333300",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
        };
        for(int i=0;i<bnNumbers.length;i++){
            String audioPath = "numbers/num_" + (i+1) + ".mp3";
            data.add(new ArabicModel(
                    bnNumbers[i],
                    bnNames[i],
                    Color.parseColor(colors[i % colors.length]),
                    audioPath
                    ));
        }
        String type = getIntent().getStringExtra("type");
       // rvArabicLetters.setAdapter(new ArabicAdapter(this,data, type));
        adapter = new ArabicAdapter(this, data, type);
        rvArabicLetters.setAdapter(adapter);
    }
    //===========================English Number===
    public void englishNumber(){
        data = new ArrayList<>();

        // ইংরেজি সংখ্যা (1, 2, 3...)
        String[] enNumbers = {
                "1","2","3","4","5","6","7","8","9","10",
                "11","12","13","14","15","16","17","18","19","20",
                "21","22","23","24","25","26","27","28","29","30",
                "31","32","33","34","35","36","37","38","39","40",
                "41","42","43","44","45","46","47","48","49","50",
                "51","52","53","54","55","56","57","58","59","60",
                "61","62","63","64","65","66","67","68","69","70",
                "71","72","73","74","75","76","77","78","79","80",
                "81","82","83","84","85","86","87","88","89","90",
                "91","92","93","94","95","96","97","98","99","100"
        };

        // ইংরেজি সংখ্যাগুলোর নাম (One, Two, Three...)
        String[] enNames = {
                "One","Two","Three","Four","Five","Six","Seven","Eight","Nine","Ten",
                "Eleven","Twelve","Thirteen","Fourteen","Fifteen","Sixteen","Seventeen","Eighteen","Nineteen","Twenty",
                "Twenty One","Twenty Two","Twenty Three","Twenty Four","Twenty Five","Twenty Six","Twenty Seven","Twenty Eight","Twenty Nine","Thirty",
                "Thirty One","Thirty Two","Thirty Three","Thirty Four","Thirty Five","Thirty Six","Thirty Seven","Thirty Eight","Thirty Nine","Forty",
                "Forty One","Forty Two","Forty Three","Forty Four","Forty Five","Forty Six","Forty Seven","Forty Eight","Forty Nine","Fifty",
                "Fifty One","Fifty Two","Fifty Three","Fifty Four","Fifty Five","Fifty Six","Fifty Seven","Fifty Eight","Fifty Nine","Sixty",
                "Sixty One","Sixty Two","Sixty Three","Sixty Four","Sixty Five","Sixty Six","Sixty Seven","Sixty Eight","Sixty Nine","Seventy",
                "Seventy One","Seventy Two","Seventy Three","Seventy Four","Seventy Five","Seventy Six","Seventy Seven","Seventy Eight","Seventy Nine","Eighty",
                "Eighty One","Eighty Two","Eighty Three","Eighty Four","Eighty Five","Eighty Six","Eighty Seven","Eighty Eight","Eighty Nine","Ninety",
                "Ninety One","Ninety Two","Ninety Three","Ninety Four","Ninety Five","Ninety Six","Ninety Seven","Ninety Eight","Ninety Nine","One Hundred"
        };

        String[] colors = {
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#99CC00","#FFCC00","#FF9900","#FF6600","#666699","#969696","#003366","#339966","#003300","#333300",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
                "#CC0000","#00CC00","#0000CC","#CCCC00","#CC00CC","#00CCCC","#990000","#009900","#000099","#999900",
        };
        for(int i = 0; i < enNumbers.length; i++){

            String audioPath = "english_number/num_" + String.format("%03d", i + 1) + ".mp3";

            data.add(new ArabicModel(
                    enNumbers[i],
                    enNames[i],
                    Color.parseColor(colors[i % colors.length]),
                    audioPath
            ));
        }
        String type = getIntent().getStringExtra("type");
        // rvArabicLetters.setAdapter(new ArabicAdapter(this,data, type));
        adapter = new ArabicAdapter(this, data, type);
        rvArabicLetters.setAdapter(adapter);
    }


    //==============bangla constraint =================

    public void banglaconstraint(){
        data=new ArrayList<>();
        data.add(new ArabicModel("ক", "", Color.parseColor("#5D2E17"),"consonants/01.mp3"));
        data.add(new ArabicModel("খ", "", Color.parseColor("#0000FF"),"consonants/02.mp3"));
        data.add(new ArabicModel("গ", "", Color.parseColor("#FF0000"),"consonants/03.mp3"));
        data.add(new ArabicModel("ঘ", "", Color.parseColor("#992266"),"consonants/04.mp3"));
        data.add(new ArabicModel("ঙ", "", Color.parseColor("#FF9800"),"consonants/05.mp3"));

        data.add(new ArabicModel("চ", "", Color.parseColor("#3F51B5"),"consonants/06.mp3"));
        data.add(new ArabicModel("ছ", "", Color.parseColor("#E91E63"),"consonants/07.mp3"));
        data.add(new ArabicModel("জ", "", Color.parseColor("#009688"),"consonants/08.mp3"));
        data.add(new ArabicModel("ঝ", "", Color.parseColor("#795548"),"consonants/09.mp3"));
        data.add(new ArabicModel("ঞ", "", Color.parseColor("#607D8B"),"consonants/10.mp3"));

        data.add(new ArabicModel("ট", "", Color.parseColor("#F44336"),"consonants/11.mp3"));
        data.add(new ArabicModel("ঠ", "", Color.parseColor("#8BC34A"),"consonants/12.mp3"));
        data.add(new ArabicModel("ড", "", Color.parseColor("#03A9F4"),"consonants/13.mp3"));
        data.add(new ArabicModel("ঢ", "", Color.parseColor("#673AB7"),"consonants/14.mp3"));
        data.add(new ArabicModel("ণ", "", Color.parseColor("#CDDC39"),"consonants/15.mp3"));

        data.add(new ArabicModel("ত", "", Color.parseColor("#FF5722"),"consonants/16.mp3"));
        data.add(new ArabicModel("থ", "", Color.parseColor("#4CAF50"),"consonants/17.mp3"));
        data.add(new ArabicModel("দ", "", Color.parseColor("#2196F3"),"consonants/18.mp3"));
        data.add(new ArabicModel("ধ", "", Color.parseColor("#9C27B0"),"consonants/19.mp3"));
        data.add(new ArabicModel("ন", "", Color.parseColor("#FF9800"),"consonants/20.mp3"));

        data.add(new ArabicModel("প", "", Color.parseColor("#3F51B5"),"consonants/21.mp3"));
        data.add(new ArabicModel("ফ", "", Color.parseColor("#E91E63"),"consonants/22.mp3"));
        data.add(new ArabicModel("ব", "", Color.parseColor("#009688"),"consonants/23.mp3"));
        data.add(new ArabicModel("ভ", "", Color.parseColor("#795548"),"consonants/24.mp3"));
        data.add(new ArabicModel("ম", "", Color.parseColor("#607D8B"),"consonants/25.mp3"));

        data.add(new ArabicModel("য", "", Color.parseColor("#F44336"),"consonants/26.mp3"));
        data.add(new ArabicModel("র", "", Color.parseColor("#8BC34A"),"consonants/27.mp3"));
        data.add(new ArabicModel("ল", "", Color.parseColor("#03A9F4"),"consonants/28.mp3"));
        data.add(new ArabicModel("শ", "", Color.parseColor("#673AB7"),"consonants/29.mp3"));
        data.add(new ArabicModel("ষ", "", Color.parseColor("#CDDC39"),"consonants/30.mp3"));

        data.add(new ArabicModel("স", "", Color.parseColor("#FF5722"),"consonants/31.mp3"));
        data.add(new ArabicModel("হ", "", Color.parseColor("#4CAF50"),"consonants/32.mp3"));

        data.add(new ArabicModel("ক্ষ", "", Color.parseColor("#FF6F00"),"consonants/33.mp3"));

        data.add(new ArabicModel("ড়", "", Color.parseColor("#2196F3"),"consonants/34.mp3"));
        data.add(new ArabicModel("ঢ়", "", Color.parseColor("#9C27B0"),"consonants/35.mp3"));
        data.add(new ArabicModel("য়", "", Color.parseColor("#FF9800"),"consonants/36.mp3"));

        data.add(new ArabicModel("ৎ", "", Color.parseColor("#FF6F00"),"consonants/37.mp3")); // Khanda Ta
        data.add(new ArabicModel("ং", "", Color.parseColor("#6A1B9A"),"consonants/38.mp3")); // Anusvara
        data.add(new ArabicModel("ঃ", "", Color.parseColor("#283593"),"consonants/39.mp3")); // Bisarga
        data.add(new ArabicModel("ঁ", "", Color.parseColor("#00897B"),"consonants/40.mp3")); // Chandrabindu

        String type = getIntent().getStringExtra("type");
        //rvArabicLetters.setAdapter(new ArabicAdapter(this,data, type));
        adapter = new ArabicAdapter(this, data, type);
        rvArabicLetters.setAdapter(adapter);
    }


    //=================English Letter===========

    public void EnglishLetter(){
        data=new ArrayList<>();
        data.add(new ArabicModel("A", "", Color.parseColor("#5D2E17"),"english_letter/sound_01.mp3"));
        data.add(new ArabicModel("B", "", Color.parseColor("#0000FF"),"english_letter/sound_02.mp3"));
        data.add(new ArabicModel("C", "", Color.parseColor("#FF0000"),"english_letter/sound_03.mp3"));
        data.add(new ArabicModel("D", "", Color.parseColor("#992266"),"english_letter/sound_04.mp3"));
        data.add(new ArabicModel("E", "", Color.parseColor("#FF9800"),"english_letter/sound_05.mp3"));

        data.add(new ArabicModel("F", "", Color.parseColor("#3F51B5"),"english_letter/sound_06.mp3"));
        data.add(new ArabicModel("G", "", Color.parseColor("#E91E63"),"english_letter/sound_07.mp3"));
        data.add(new ArabicModel("H", "", Color.parseColor("#009688"),"english_letter/sound_08.mp3"));
        data.add(new ArabicModel("I", "", Color.parseColor("#795548"),"english_letter/sound_09.mp3"));
        data.add(new ArabicModel("J", "", Color.parseColor("#607D8B"),"english_letter/sound_10.mp3"));

        data.add(new ArabicModel("K", "", Color.parseColor("#F44336"),"english_letter/sound_11.mp3"));
        data.add(new ArabicModel("L", "", Color.parseColor("#8BC34A"),"english_letter/sound_12.mp3"));
        data.add(new ArabicModel("M", "", Color.parseColor("#03A9F4"),"english_letter/sound_13.mp3"));
        data.add(new ArabicModel("N", "", Color.parseColor("#673AB7"),"english_letter/sound_14.mp3"));
        data.add(new ArabicModel("O", "", Color.parseColor("#CDDC39"),"english_letter/sound_15.mp3"));

        data.add(new ArabicModel("P", "", Color.parseColor("#FF5722"),"english_letter/sound_16.mp3"));
        data.add(new ArabicModel("Q", "", Color.parseColor("#4CAF50"),"english_letter/sound_17.mp3"));
        data.add(new ArabicModel("R", "", Color.parseColor("#2196F3"),"english_letter/sound_18.mp3"));
        data.add(new ArabicModel("S", "", Color.parseColor("#9C27B0"),"english_letter/sound_19.mp3"));
        data.add(new ArabicModel("T", "", Color.parseColor("#FF9800"),"english_letter/sound_20.mp3"));

        data.add(new ArabicModel("U", "", Color.parseColor("#3F51B5"),"english_letter/sound_21.mp3"));
        data.add(new ArabicModel("V", "", Color.parseColor("#E91E63"),"english_letter/sound_22.mp3"));
        data.add(new ArabicModel("W", "", Color.parseColor("#009688"),"english_letter/sound_23.mp3"));
        data.add(new ArabicModel("X", "", Color.parseColor("#795548"),"english_letter/sound_24.mp3"));
        data.add(new ArabicModel("Y", "", Color.parseColor("#607D8B"),"english_letter/sound_25.mp3"));

        data.add(new ArabicModel("Z", "", Color.parseColor("#F44336"),"english_letter/sound_26.mp3"));

        String type = getIntent().getStringExtra("type");
        //rvArabicLetters.setAdapter(new ArabicAdapter(this,data, type));
        adapter = new ArabicAdapter(this, data, type);
        rvArabicLetters.setAdapter(adapter);

    }

    //================ArabicLetter==============
    public void arabicletter(){
        data=new ArrayList<>();
        data.add(new ArabicModel("ت", "তা", Color.parseColor("#FF0000"),"arabic/ar_3.mp3"));    // Ta
        data.add(new ArabicModel("ب", "বা", Color.parseColor("#0000FF"),"arabic/ar_2.mp3"));    // Ba
        data.add(new ArabicModel("ا", "আলিফ", Color.parseColor("#5D2E17"),"arabic/ar_1.mp3")); // Alif


// Row 2
        data.add(new ArabicModel("ح", "হা", Color.parseColor("#992266"),"arabic/ar_6.mp3"));    // Ha
        data.add(new ArabicModel("ج", "জিম", Color.parseColor("#556B2F"),"arabic/ar_5.mp3"));   // Jim

        data.add(new ArabicModel("ث", "ছা", Color.parseColor("#FFB300"),"arabic/ar_4.mp3"));    // Tha


// Row 3
        data.add(new ArabicModel("ذ", "যাল", Color.parseColor("#008B8B"),"arabic/ar_9.mp3"));   // Thal
        data.add(new ArabicModel("د", "দাল", Color.parseColor("#006400"),"arabic/ar_8.mp3"));
        data.add(new ArabicModel("خ", "খা", Color.parseColor("#2E0854"),"arabic/ar_7.mp3"));    // Kha

// Row 4
        data.add(new ArabicModel("س", "সীন", Color.parseColor("#801515"),"arabic/ar_12.mp3"));
        data.add(new ArabicModel("ز", "যা", Color.parseColor("#FF2400"),"arabic/ar_11.mp3"));    // Zay

        data.add(new ArabicModel("ر", "রা", Color.parseColor("#0000CD"),"arabic/ar_10.mp3"));    // Ra


// Row 5
        data.add(new ArabicModel("ض", "দ্বোয়াদ", Color.parseColor("#5D2E17"),"arabic/ar_15.mp3")); // Dad
        data.add(new ArabicModel("ص", "ছোয়াদ", Color.parseColor("#992266"),"arabic/ar_14.mp3")); // Sad

        data.add(new ArabicModel("ش", "শীন", Color.parseColor("#556B2F"),"arabic/ar_13.mp3"));
// Row 6
        data.add(new ArabicModel("ع", "আইন", Color.parseColor("#FF0000"),"arabic/ar_18.mp3"));    // Ain
        data.add(new ArabicModel("ظ", "যোয়া", Color.parseColor("#0000FF"),"arabic/ar_17.mp3"));   // Za

        data.add(new ArabicModel("ط", "তোয়া", Color.parseColor("#FFB300"),"arabic/ar_16.mp3"));   // Ta

// Row 7
        data.add(new ArabicModel("ق", "ক্বফ", Color.parseColor("#008B8B"),"arabic/ar_21.mp3"));   // Qaf
        data.add(new ArabicModel("ف", "ফা", Color.parseColor("#006400"),"arabic/ar_20.mp3"));    // Fa

        data.add(new ArabicModel("غ", "গাইন", Color.parseColor("#2E0854"),"arabic/ar_19.mp3"));   // Ghain

// Row 8
        data.add(new ArabicModel("م", "মীম", Color.parseColor("#801515"),"arabic/ar_24.mp3"));    // Mim
        data.add(new ArabicModel("ل", "লাম", Color.parseColor("#FF2400"),"arabic/ar_23.mp3"));    // Lam

        data.add(new ArabicModel("ك", "কাফ", Color.parseColor("#0000CD"),"arabic/ar_22.mp3"));    // Kaf

// Row 9
        data.add(new ArabicModel("ه", "হা", Color.parseColor("#5D2E17"),"arabic/ar_27.mp3"));     // Ha (Small)
        data.add(new ArabicModel("و", "ওয়াও", Color.parseColor("#992266"),"arabic/ar_26.mp3"));   // Waw

        data.add(new ArabicModel("ن", "নুন", Color.parseColor("#556B2F"),"arabic/ar_25.mp3"));    // Nun

// Row 10
        data.add(new ArabicModel("ي", "ইয়া", Color.parseColor("#0000FF"),"arabic/ar_29.mp3"));    // Ya
        data.add(new ArabicModel("ء", "হামযাহ", Color.parseColor("#FFB300"),"arabic/ar_28.mp3")); // Hamza

        String type = getIntent().getStringExtra("type");
        //rvArabicLetters.setAdapter(new ArabicAdapter(this,data, type));
        adapter = new ArabicAdapter(this, data, type);
        rvArabicLetters.setAdapter(adapter);
    }


    //==========================bangla vowel==========
    public void banglavowel(){
        data=new ArrayList<>();

        data.add(new ArabicModel("অ", "",Color.parseColor("#FF1A1A"),"vowels/01.mp3"));
        data.add(new ArabicModel("আ", "",Color.parseColor("#1A33CC"),"vowels/02.mp3"));
        data.add(new ArabicModel("ই", "",Color.parseColor("#7A1F1F"),"vowels/03.mp3"));
        data.add(new ArabicModel("ঈ", "",Color.parseColor("#8E2A6E"),"vowels/04.mp3"));
        data.add(new ArabicModel("উ", "",Color.parseColor("#5A5F1A"),"vowels/05.mp3"));
        data.add(new ArabicModel("ঊ","", Color.parseColor("#F4B400"),"vowels/06.mp3"));
        data.add(new ArabicModel("ঋ", "",Color.parseColor("#1A5F8E"),"vowels/07.mp3"));
        data.add(new ArabicModel("এ", "",Color.parseColor("#0B5D2A"),"vowels/08.mp3"));
        data.add(new ArabicModel("ঐ", "",Color.parseColor("#5A001A"),"vowels/09.mp3"));
        data.add(new ArabicModel("ও", "",Color.parseColor("#7A1F3D"),"vowels/10.mp3"));
        data.add(new ArabicModel("ঔ", "",Color.parseColor("#FF1A1A"),"vowels/11.mp3"));
        String type = getIntent().getStringExtra("type");
        //rvArabicLetters.setAdapter(new ArabicAdapter(this,data, type));
        adapter = new ArabicAdapter(this, data, type);
        rvArabicLetters.setAdapter(adapter);
    }




    //==============ArabicAdapter create ===============

    public class ArabicAdapter extends RecyclerView.Adapter<ArabicAdapter.ArabicViewHolder>{

      private   List<ArabicModel> list;

        private String type;
        Context context;

        public ArabicAdapter(Context context,List<ArabicModel> list, String type){
            this.context=context;
            this.list = list;
            this.type = type;
        }

        public class ArabicViewHolder extends RecyclerView.ViewHolder{
              LinearLayout parentLayout;
              TextView tvArabicLetter,tvBengaliPronunciation;
            public ArabicViewHolder(@NonNull View itemView) {
                super(itemView);
                parentLayout=itemView.findViewById(R.id.parentLayout);
                tvArabicLetter=itemView.findViewById(R.id.tvArabicLetter);
                tvBengaliPronunciation=itemView.findViewById(R.id.tvBengaliPronunciation);
            }
        }

        @NonNull
        @Override
        public ArabicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater=getLayoutInflater();
            View myview=layoutInflater.inflate(R.layout.item_arabic_letter,parent,false);

            return new ArabicViewHolder(myview);
        }

        @Override
        public void onBindViewHolder(@NonNull ArabicViewHolder holder, int position) {
               ArabicModel model=list.get(position);
               holder.tvArabicLetter.setText(model.getLetter());
               if(model.getPronunciation()!=null){
                   holder.tvBengaliPronunciation.setText(model.getPronunciation());
               }
               else {
                   holder.tvBengaliPronunciation.setText("");
               }



             //  holder.parentLayout.setBackgroundColor(model.getColor());
            if (position == selectedPosition) {
                holder.parentLayout.setBackgroundResource(R.drawable.img); // custom design
                holder.tvArabicLetter.setTextColor(Color.BLACK);
                holder.tvBengaliPronunciation.setTextColor(Color.BLACK);
                //holder.tvBengaliPronunciation.setTypeface(null,Typeface.BOLD);

            } else {
                holder.parentLayout.setBackgroundColor(model.getColor());
                holder.tvArabicLetter.setTextColor(Color.WHITE);
                holder.tvBengaliPronunciation.setTextColor(Color.WHITE);
            }


            holder.parentLayout.setOnClickListener(v -> {
                int clickedPosition = holder.getAdapterPosition();


                if (isPlayingAll) {

                    currentPlayIndex = clickedPosition;


                    if (mediaPlayer != null) {
                        mediaPlayer.release();
                        mediaPlayer = null;
                    }


                    playNext();

                    return;
                }



                int previousPosition = selectedPosition;
                int currentPosition = holder.getAdapterPosition();

                v.animate()
                        .scaleX(0.85f)
                        .scaleY(0.85f)
                        .setDuration(120)
                        .withEndAction(() -> {

                            v.animate()
                                    .scaleX(1f)
                                    .scaleY(1f)
                                    .setDuration(180)
                                    .start();


                            v.postDelayed(() -> {
                                selectedPosition = currentPosition;

                                notifyItemChanged(previousPosition);
                                notifyItemChanged(selectedPosition);
                            }, 80);


                            v.postDelayed(() -> {
                                try {
                                    if (mediaPlayer != null) {
                                        mediaPlayer.release();
                                    }

                                    AssetFileDescriptor afd = context.getAssets().openFd(model.getAudioPath());

                                    mediaPlayer = new MediaPlayer();
                                    mediaPlayer.setDataSource(
                                            afd.getFileDescriptor(),
                                            afd.getStartOffset(),
                                            afd.getLength()
                                    );

                                    mediaPlayer.prepare();
                                    mediaPlayer.start();

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }, 120);

                        }).start();
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }



    }

    //=======================onDestory====
    @Override
    protected void onDestroy() {
        super.onDestroy();
        releasePlayer();

        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        releasePlayer();
    }
    @Override
    protected void onStop() {
        super.onStop();
        releasePlayer();
    }
    private void releasePlayer() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}