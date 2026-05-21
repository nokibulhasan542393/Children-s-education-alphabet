package com.example.myapplication;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.flexbox.JustifyContent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import java.io.IOException;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

public class Four_Game extends AppCompatActivity {
    private MediaPlayer mediaPlayer,backgroundMusic;
    private FlexboxLayout gemsContainer; // FlexboxLayout ব্যবহার করা হয়েছে
    private LinearLayout fixedTilesContainer;


    // গ্লোবাল ভেরিয়েবল
    private String[] currentLetters;
    private String currentCategory = "vowels"; // অডিও ফোল্ডার ট্র্যাক করার জন্য
    private final android.os.Handler gameHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    // নতুন ডাটা সেট
    private String[] ssworbarno = {"অ", "আ", "ই", "ঈ", "উ", "ঊ", "ঋ", "এ", "ঐ", "ও", "ঔ"};
    private String[] banjanbarno = {"ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ", "ট",
            "ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন", "প", "ফ", "ব", "ভ", "ম", "য", "র",
            "ল", "শ", "ষ", "স", "হ", "ক্ষ", "ড়", "ঢ়", "য়", "ৎ", "ং", "ঃ", "ঁ"};
    private String[] arabicLetters = {
            "ا", "ب", "ت", "ث", "ج", "ح", "خ",
            "د", "ذ", "ر", "ز", "س", "ش", "ص",
            "ض", "ط", "ظ", "ع", "غ", "ف", "ق",
            "ك", "ل", "م", "ن", "ه", "و", "ي", "ء"
    };
    private String[] banglaNumbers = {"১", "২", "৩", "৪", "৫", "৬",
            "৭", "৮", "৯", "১০", "১১", "১২", "১৩", "১৪", "১৫", "১৬",
            "১৭", "১৮", "১৯", "২০", "২১", "২২", "২৩", "২৪", "২৫",
            "২৬", "২৭", "২৮", "২৯", "৩০"};
    private String[] englishLetters = {"A", "B", "C", "D", "E", "F",
            "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q",
            "R", "S", "T", "U", "V", "W", "X", "Y", "Z"};
    private int correctCount = 0;
    private AnimatorSet hintAnimatorSet;
    private View fingerHint;
    private ImageView back_icon;

    private TextView title_text;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_four_game);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        back_icon = findViewById(R.id.back_icon);

        title_text=findViewById(R.id.title_text);

        back_icon.setOnClickListener(v -> {
            v.animate()
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(150)
                    .withEndAction(() -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(150).start();

                        // এখানে মেথডটি কল করুন
                        stopAllSoundsAndAnimations();

                        Intent intent = new Intent(this, MainActivity.class);
                        startActivity(intent);
                        finish(); // বর্তমান গেম অ্যাক্টিভিটি বন্ধ করে দিন
                    }).start();
        });

        // FrameLayout টিকে খুঁজে বের করা
        FrameLayout btnMenuPopup = findViewById(R.id.btn_menu_popup);

        // ক্লিক লিসেনার সেট করা
        btnMenuPopup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // ক্লিক করলে আপনার মেথডটি কল হবে
                showCompletionDialog();
            }
        });

        fingerHint = findViewById(R.id.finger_hint);
        // XML এ gems_container টি অবশ্যই FlexboxLayout হতে হবে
        gemsContainer = findViewById(R.id.gems_container);
        fixedTilesContainer = findViewById(R.id.fixed_tiles_row);
        currentLetters = ssworbarno;
        currentCategory = "vowels";
        resetGame();
        // শুরুতে ৫টি ঘর

        startBackgroundMusic();

        fingerHint.post(() -> {
            View startTarget = gemsContainer.findViewWithTag("gem_অ");
            View endTarget = fixedTilesContainer.findViewWithTag("target_অ");
            TextView dummyBox = findViewById(R.id.dummy_box);

            if (startTarget != null && endTarget != null) {
                startHintAnimation(fingerHint, dummyBox, startTarget, endTarget);
            }
        });


    }
    private void startBackgroundMusic() {
        if (backgroundMusic == null) {
            // R.raw.bg_music নিশ্চিত করুন আপনার res/raw ফোল্ডারে মিউজিক ফাইলটি আছে
            backgroundMusic = MediaPlayer.create(this, R.raw.background_song_two);
            backgroundMusic.setLooping(true); // বারবার বাজবে

            // ভলিউম সেট করা (0.0f থেকে 1.0f)।
            // এখানে ০.৩ ব্যবহার করা হয়েছে যাতে সাউন্ড কম থাকে।
            backgroundMusic.setVolume(0.1f, 0.1f);
        }

        if (!backgroundMusic.isPlaying()) {
            backgroundMusic.start();
        }
    }



    private void playSound(int index) {
        String fileName = "";
        int fileNum = index + 1; // যেহেতু ইনডেক্স ০ থেকে শুরু, তাই ১ যোগ করছি

        // ক্যাটাগরি অনুযায়ী ফাইলের নাম ফরম্যাট করা
        switch (currentCategory) {
            case "arabic":
                // ফরম্যাট: ar_1.mp3, ar_2.mp3 ... ar_29.mp3
                fileName = "arabic/ar_" + fileNum + ".mp3";
                break;

            case "consonants":
                // ফরম্যাট: 01.mp3, 02.mp3 ... 40.mp3 (প্যাডিং সহ)
                fileName = String.format("consonants/%02d.mp3", fileNum);
                break;

            case "english":
                // ফরম্যাট: sound_01.mp3, sound_02.mp3 ... sound_26.mp3
                fileName = String.format("english_letter/sound_%02d.mp3", fileNum);
                break;

            case "numbers":
                // ফরম্যাট: num_1.mp3, num_2.mp3 ... num_30.mp3
                fileName = "numbers/num_" + fileNum + ".mp3";
                break;

            case "vowels":
                // ফরম্যাট: 01.mp3, 02.mp3 ... 11.mp3
                fileName = String.format("vowels/%02d.mp3", fileNum);
                break;
        }

        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = new MediaPlayer();

        try {
            AssetFileDescriptor descriptor = getAssets().openFd(fileName);
            mediaPlayer.setDataSource(descriptor.getFileDescriptor(), descriptor.getStartOffset(), descriptor.getLength());
            descriptor.close();
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (IOException e) {
            e.printStackTrace();
            // অডিও ফাইল না পাওয়া গেলে টোস্ট মেসেজ (ডেভেলপমেন্টের সুবিধার জন্য)
            // Toast.makeText(this, "ফাইল পাওয়া যায়নি: " + fileName, Toast.LENGTH_SHORT).show();
        }
    }
    //===============popup message

    public void showCompletionDialog() {
        MediaPlayer popPlayer = MediaPlayer.create(this, R.raw.four_sound_two); // নিশ্চিত করুন res/raw তে pop_sound আছে
        popPlayer.setOnCompletionListener(MediaPlayer::release);
        popPlayer.start();

        final Dialog dialog = new Dialog(Four_Game.this); // Context নির্দিষ্ট করে দেওয়া
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_completion);

        if (dialog.getWindow() != null) {
            // ডায়ালগের চারপাশের কালো বর্ডার বা ব্যাকগ্রাউন্ড সরিয়ে ট্রান্সপারেন্ট করবে
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            // এটি পপআপটিকে বাউন্স (Bounce) করে বা ছোট থেকে বড় হয়ে স্ক্রিনে আনবে
            dialog.getWindow().getAttributes().windowAnimations = android.R.style.Animation_Dialog;
        }

        dialog.setOnCancelListener(dialogInterface -> {
            // ইউজার যদি কিছু সিলেক্ট না করে ডায়ালগ বন্ধ করে দেয়
            currentLetters = ssworbarno; // ডিফল্ট স্বরবর্ণ সেট
            currentCategory = "vowels";
            resetGame(); // গেম নতুন করে শুরু
            //Toast.makeText(this, "পুনরায় শুরু হচ্ছে...", Toast.LENGTH_SHORT).show();
        });

        String[] items = {"আরবি হরফ", "বাংলা স্বরবর্ণ", "বাংলা ব্যঞ্জনবর্ণ", "ইংরেজি বর্ণমালা", "বাংলা সংখ্যা"};
        ListView listView = dialog.findViewById(R.id.completion_list_view);

        // Context হিসেবে Four_Game.this ব্যবহার করুন
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(Four_Game.this,
                android.R.layout.simple_list_item_1, items) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = (TextView) view.findViewById(android.R.id.text1);

                tv.setTextColor(Color.BLUE);
                tv.setGravity(Gravity.CENTER);
                // setTextStyle এর বদলে setTypeface ব্যবহার করুন
                tv.setTypeface(null, Typeface.BOLD);
                tv.setTextSize(20);

                view.setBackgroundResource(R.drawable.list_item_bg);

                // মার্জিন সেট করার আগে চেক করে নিন
                ViewGroup.LayoutParams lp = view.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ((ViewGroup.MarginLayoutParams) lp).setMargins(10, 12, 10, 12);
                    view.requestLayout();
                }

                return view;
            }
        };


        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {

            // ডায়ালগের ভেতর এভাবে ব্যবহার করুন
            gameHandler.postDelayed(() -> {
                if (dialog.isShowing()) {
                    showFireworkEffect(0, 0, dialog);
                }
            }, 300);
            stopAllSoundsAndAnimations();
            switch (position) {
                case 0:
                    currentLetters = arabicLetters;
                    currentCategory = "arabic";
                    break;
                case 1:
                    currentLetters = ssworbarno;
                    currentCategory = "vowels";
                    break;
                case 2:
                    currentLetters = banjanbarno;
                    currentCategory = "consonants";
                    break;
                case 3:
                    currentLetters = englishLetters;
                    currentCategory = "english"; // assets এর english_letter ফোল্ডারের জন্য
                    break;
                case 4:
                    currentLetters = banglaNumbers;
                    currentCategory = "numbers";
                    break;

            }
            title_text.setText(items[position]);
            title_text.setScaleX(0.5f);
            title_text.setScaleY(0.5f);
            title_text.animate().scaleX(1f).scaleY(1f).setDuration(300).start();
            startBackgroundMusic();
            resetGame();
            dialog.dismiss();
        });
        dialog.show();
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            if (dialog.isShowing()) {
                // centerX, centerY এর ঝামেলা ছাড়াই ডায়ালগ পাস করুন
                showFireworkEffect(0, 0, dialog);
            }
        }, 300);
    }

    private void resetGame() {
        correctCount = 0;
        gemsContainer.removeAllViews();
        fixedTilesContainer.removeAllViews();
        setupDynamicGems();
        setupFixedTiles(0); // ০ ইনডেক্স থেকে প্রথম ৫টি ঘর
        stopHint();
    }

    //=============আতশবাজি ফুটে উঠবে===
// মেথড প্যারামিটারে ডায়ালগ অবজেক্টটি পাস করুন
    private void showFireworkEffect(int centerX, int centerY, Dialog dialog) {
        // ডায়ালগের উইন্ডো থেকে একদম ওপরের লেআউটটি খুঁজে বের করা
        final ViewGroup dialogRoot = (ViewGroup) dialog.getWindow().getDecorView();

        for (int i = 0; i < 20; i++) {
            final ImageView particle = new ImageView(this);
            particle.setImageResource(R.drawable.ic_star);
            particle.setLayoutParams(new ViewGroup.LayoutParams(dpToPx(24), dpToPx(24)));

            int[] colors = {Color.YELLOW, Color.RED, Color.CYAN, Color.GREEN, Color.MAGENTA, Color.WHITE};
            particle.setColorFilter(colors[i % colors.length]);

            // কণাটিকে ডায়ালগের রুট লেআউটে যোগ করা হচ্ছে
            dialogRoot.addView(particle);
            particle.bringToFront();

            // যেহেতু এটি ডায়ালগের ভেতরে যোগ হচ্ছে, কোঅর্ডিনেট সেট করার সময় ডায়ালগের নিজস্ব কেন্দ্র ব্যবহার করুন
            // ডায়ালগের সাপেক্ষে কেন্দ্রবিন্দু (Center) বের করা
            int relativeCenterX = dialogRoot.getWidth() / 2;
            int relativeCenterY = dialogRoot.getHeight() / 2;

            particle.setX(relativeCenterX - dpToPx(12));
            particle.setY(relativeCenterY - dpToPx(12));

            double angle = Math.toRadians(i * 18);
            float distance = dpToPx(220); // ডায়ালগের সাইজ অনুযায়ী দূরত্ব
            float finalX = (float) (relativeCenterX + Math.cos(angle) * distance);
            float finalY = (float) (relativeCenterY + Math.sin(angle) * distance);

            particle.animate()
                    .translationX(finalX)
                    .translationY(finalY)
                    .alpha(0f)
                    .scaleX(2.8f)
                    .scaleY(2.8f)
                    .rotation(360)
                    .setDuration(1200)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            dialogRoot.removeView(particle);
                        }
                    }).start();
        }
    }

    private void setupFixedTiles(int startIdx) {
        // একবারে কয়টি ঘর দেখাবে (৫টি)
        int count = Math.min(5, currentLetters.length - startIdx);
        if (count <= 0) return;

        LinearLayout newRow = new LinearLayout(this);
        newRow.setOrientation(LinearLayout.HORIZONTAL);
        newRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.setMargins(0, dpToPx(1), 0, dpToPx(1)); // লাইনের মাঝে গ্যাপ
        newRow.setLayoutParams(rowParams);
        fixedTilesContainer.addView(newRow);

        for (int i = 0; i < count; i++) {
            int currentGlobalIdx = startIdx + i;

            View tileView = getLayoutInflater().inflate(R.layout.item_fixed_tile, null);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dpToPx(60), dpToPx(60));
            params.setMargins(dpToPx(5), dpToPx(1), dpToPx(5), dpToPx(1));
            tileView.setLayoutParams(params);

            TextView txt = tileView.findViewById(R.id.fixed_tile_number);
            txt.setText("?");
            tileView.setTag("target_" + currentLetters[currentGlobalIdx]);
            tileView.setOnDragListener(new MyDragListener());
            newRow.addView(tileView);
        }
    }

    private void setupDynamicGems() {
        // ১. একটি রেফারেন্স লিস্ট তৈরি করুন যা শাফেল হবে না (অডিওর ক্রম ঠিক রাখতে)
        final List<String> referenceList = new ArrayList<>();
        for (String s : currentLetters) {
            referenceList.add(s);
        }

        // ২. শাফেল করার জন্য আলাদা লিস্ট নিন
        List<String> charList = new ArrayList<>(referenceList);
        Collections.shuffle(charList);

        gemsContainer.setFlexDirection(FlexDirection.ROW);
        gemsContainer.setFlexWrap(FlexWrap.WRAP);
        gemsContainer.setJustifyContent(JustifyContent.CENTER);

        for (String s : charList) {
            TextView gem = new TextView(this);
            FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(dpToPx(60), dpToPx(60));
            params.setMargins(dpToPx(5), dpToPx(1), dpToPx(5), dpToPx(1));
            gem.setLayoutParams(params);

            gem.setBackgroundResource(R.drawable.gem_blue_one_image);
            gem.setGravity(Gravity.CENTER);
            gem.setText(s);
            gem.setTextColor(android.graphics.Color.BLACK);
            gem.setTextSize(24);
            gem.setTag("gem_" + s);

            // অডিও ইনডেক্স বের করার সঠিক লজিক
            final int soundIndex = referenceList.indexOf(s);

            gem.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    // স্পর্শ করার সাথে সাথে অডিও বাজবে
                    playSound(soundIndex);

                    View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);
                    v.startDragAndDrop(null, shadowBuilder, v, 0);
                    return true;
                }
                return false;
            });

            gemsContainer.addView(gem);
        }
    }

    private class MyDragListener implements View.OnDragListener {
        @Override
        public boolean onDrag(View v, DragEvent event) {
            if (event.getAction() == DragEvent.ACTION_DROP) {
                View draggedView = (View) event.getLocalState();
                String draggedText = ((TextView) draggedView).getText().toString();
                String targetTag = v.getTag().toString();

                if (targetTag.equals("target_" + draggedText)) {
                    TextView targetTextView = v.findViewById(R.id.fixed_tile_number);
                    targetTextView.setText(draggedText);
                    v.setBackgroundResource(R.drawable.gem_blue_one_image);

                    showStarExplosion(v);
                    gemsContainer.removeView(draggedView);
                    correctCount++;
                    stopHint();

                    // লজিক: ৫টি ঘর পূরণ হলে নতুন ৫টি ঘর আসবে
                    if (correctCount % 5 == 0 && correctCount < currentLetters.length) {
                        setupFixedTiles(correctCount);
                    }

                    // গেম শেষ হওয়ার লজিক
                    if (correctCount == currentLetters.length) {
                        handleGameCompletion();
                    }

                } else {
                    playWrongSound();
                    startShakeAnimation(v);
                }
            }
            return true;
        }
    }

    // ১. গেম শেষ হওয়ার লজিক
    private void handleGameCompletion() {
        // আগের কোনো পেন্ডিং কাজ (অ্যানিমেশন বা সাউন্ড) থাকলে তা ক্লিয়ার করুন
        gameHandler.removeCallbacksAndMessages(null);

        // ১ সেকেন্ড পর ফাইনাল রিভিউ শুরু
        gameHandler.postDelayed(() -> {
            playFinalReviewAnimation();

            // রিভিউ শেষ হওয়ার পর হাততালি শুরু হবে
            // প্রতিটি অক্ষরের জন্য ১৭০০ মিলিসেকেন্ড সময় ধরে মোট সময় হিসাব করা হয়েছে
            long totalReviewTime = currentLetters.length * 1700L;

            gameHandler.postDelayed(() -> {
                startGrandFinale();

                // হাততালির ২ সেকেন্ড পর ডায়ালগ দেখানো
                gameHandler.postDelayed(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        showCompletionDialog();
                    }
                }, 2000);

            }, totalReviewTime);

        }, 1000);
    }

    // ২. ভুল উত্তরের সাউন্ড লজিক
    private void playWrongSound() {
        MediaPlayer wrongPlayer = MediaPlayer.create(this, R.raw.oh_no);
        if (wrongPlayer != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                android.media.PlaybackParams params = new android.media.PlaybackParams();
                params.setSpeed(2.0f); // ২ গুণ দ্রুত বাজবে
                wrongPlayer.setPlaybackParams(params);
            }
            wrongPlayer.setOnCompletionListener(MediaPlayer::release);
            wrongPlayer.start();
        }
    }

    // ৩. অভিনন্দন বা হাততালি শুরুর লজিক
    private void startGrandFinale() {
        for (int i = 0; i < 5; i++) {
            // এখানে reviewHandler ছিল, সেটা পরিবর্তন করে gameHandler দিন
            gameHandler.postDelayed(() -> {
                playClappingAnimation();
            }, i * 800L);
        }
    }

    private void startShakeAnimation(View view) {
        ObjectAnimator shake = ObjectAnimator.ofFloat(view, "translationX", 0, 15, -15, 15, -15, 10, -10, 0);
        shake.setDuration(500);
        shake.start();
    }

    private void playClappingAnimation() {
        LinearLayout characterRow = findViewById(R.id.character_row);
        if (characterRow == null || characterRow.getChildCount() == 0) return;

        for (int i = 0; i < characterRow.getChildCount(); i++) {
            View child = characterRow.getChildAt(i);
            if (child instanceof ImageView) {
                ObjectAnimator scaleX = ObjectAnimator.ofFloat(child, "scaleX", 1f, 1.3f, 1f);
                ObjectAnimator scaleY = ObjectAnimator.ofFloat(child, "scaleY", 1f, 1.3f, 1f);
                ObjectAnimator rotate = ObjectAnimator.ofFloat(child, "rotation", 0f, 15f, -15f, 0f);

                AnimatorSet clappingSet = new AnimatorSet();
                clappingSet.playTogether(scaleX, scaleY, rotate);
                clappingSet.setDuration(600);
                clappingSet.setStartDelay(i * 60L);
                clappingSet.start();
            }
        }
    }


    private void stopHint() {
        if (hintAnimatorSet != null) {
            hintAnimatorSet.removeAllListeners();
            hintAnimatorSet.cancel();
            fingerHint.setVisibility(View.GONE);
            if (findViewById(R.id.dummy_box) != null) {
                findViewById(R.id.dummy_box).setVisibility(View.GONE);
            }
        }
    }

    private void playFinalReviewAnimation() {
        long delay = 0;
        for (int i = 0; i < currentLetters.length; i++) {
            final int index = i;
            String charTag = "target_" + currentLetters[i];
            View targetView = fixedTilesContainer.findViewWithTag(charTag);

            if (targetView != null) {
                gameHandler.postDelayed(() -> {
                    ObjectAnimator shake = ObjectAnimator.ofFloat(targetView, "translationX", 0, 10, -10, 10, -10, 5, -5, 0);
                    shake.setDuration(500);
                    shake.start();
                    playSound(index);
                }, delay);
                delay += 1700;
            }
        }
    }


    private void stopAllSoundsAndAnimations() {
        // ১. হ্যান্ডলারের সব পেন্ডিং কাজ (যেমন: পর পর অডিও বাজা) বন্ধ করবে
        gameHandler.removeCallbacksAndMessages(null);

        // ২. গেমের প্রধান অডিও (mediaPlayer) বন্ধ করা
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // ৩. ব্যাকগ্রাউন্ড মিউজিক বন্ধ করা (নতুন অংশ)
        if (backgroundMusic != null) {
            try {
                if (backgroundMusic.isPlaying()) {
                    backgroundMusic.stop();
                }
                backgroundMusic.release();
                backgroundMusic = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // ৪. হিন্ট অ্যানিমেশন চালু থাকলে তাও বন্ধ করবে
        if (hintAnimatorSet != null) {
            hintAnimatorSet.cancel();
        }
    }

    private void startHintAnimation(View finger, View dummyBox, View startView, View endView) {
        finger.setVisibility(View.VISIBLE);
        dummyBox.setVisibility(View.VISIBLE);

        int[] startLoc = new int[2];
        int[] endLoc = new int[2];
        int[] parentLoc = new int[2];

        ((View) finger.getParent()).getLocationInWindow(parentLoc);
        startView.getLocationInWindow(startLoc);
        endView.getLocationInWindow(endLoc);

        float startX = startLoc[0] - parentLoc[0];
        float startY = startLoc[1] - parentLoc[1];
        float endX = endLoc[0] - parentLoc[0];
        float endY = endLoc[1] - parentLoc[1];

        float fingerOffSetX = (dpToPx(60) / 2f) - (finger.getWidth() / 4f);
        float fingerOffSetY = (dpToPx(60) / 2f);

        ObjectAnimator boxX = ObjectAnimator.ofFloat(dummyBox, "translationX", startX, endX);
        ObjectAnimator boxY = ObjectAnimator.ofFloat(dummyBox, "translationY", startY, endY);
        ObjectAnimator fingerX = ObjectAnimator.ofFloat(finger, "translationX", startX + fingerOffSetX, endX + fingerOffSetX);
        ObjectAnimator fingerY = ObjectAnimator.ofFloat(finger, "translationY", startY + fingerOffSetY, endY + fingerOffSetY);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(dummyBox, "alpha", 0f, 1f, 1f, 0f);
        ObjectAnimator alphaFinger = ObjectAnimator.ofFloat(finger, "alpha", 0f, 1f, 1f, 0f);

        hintAnimatorSet = new AnimatorSet();
        hintAnimatorSet.playTogether(boxX, boxY, fingerX, fingerY, alpha, alphaFinger);
        hintAnimatorSet.setDuration(3000);

        hintAnimatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                if (finger.getVisibility() == View.VISIBLE) {
                    hintAnimatorSet.start();
                }
            }
        });

        hintAnimatorSet.start();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private void playSuccessSound() {
        // এখানে 'R.raw.pop_sound' হলো আপনার সাউন্ড ফাইলের নাম
        MediaPlayer successPlayer = MediaPlayer.create(this, R.raw.four_sound);
        successPlayer.setOnCompletionListener(mp -> {
            mp.release(); // সাউন্ড শেষ হলে মেমোরি খালি করে দেবে
        });
        successPlayer.start();
    }

    private void showStarExplosion(View targetView) {


        playSuccessSound();
        // সঠিক ঘরের লোকেশন বের করা
        int[] location = new int[2];
        targetView.getLocationInWindow(location);

        int centerX = location[0] + (targetView.getWidth() / 2);
        int centerY = location[1] + (targetView.getHeight() / 2);

        for (int i = 0; i < 8; i++) { // ৮টি তারা ছিটকে বের হবে
            final ImageView star = new ImageView(this);
            star.setImageResource(android.R.drawable.btn_star_big_on); // এখানে আপনার নিজের স্টার ইমেজ দিতে পারেন
            star.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(20), dpToPx(20)));

            // মেইন লেআউটে অ্যাড করা (যাতে স্ক্রিনের যেকোনো জায়গায় দেখা যায়)
            ((android.widget.FrameLayout)findViewById(android.R.id.content)).addView(star);

            star.setX(centerX - dpToPx(10));
            star.setY(centerY - dpToPx(10));

            // চারদিকে ছড়িয়ে দেওয়ার জন্য র‍্যান্ডম ভ্যালু
            double angle = Math.toRadians(i * 45);
            float distance = dpToPx(100);
            float finalX = (float) (centerX + Math.cos(angle) * distance);
            float finalY = (float) (centerY + Math.sin(angle) * distance);

            // অ্যানিমেশন
            star.animate()
                    .translationX(finalX)
                    .translationY(finalY)
                    .alpha(0f)
                    .scaleX(0.5f)
                    .scaleY(0.5f)
                    .setDuration(800)
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            ((android.widget.FrameLayout)findViewById(android.R.id.content)).removeView(star);
                        }
                    }).start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopAllSoundsAndAnimations();
    }
    @Override
    protected void onResume() {
        super.onResume();
        startBackgroundMusic();
    }
}