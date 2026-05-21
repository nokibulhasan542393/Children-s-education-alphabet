package com.example.myapplication;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.media.SoundPool;
import android.os.Bundle;
import android.speech.tts.TextToSpeech; // সাউন্ডের জন্য
import android.view.Gravity;
import android.view.View;
import android.view.animation.CycleInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.media.AudioAttributes;

import android.media.MediaPlayer;
import java.util.Locale;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Five_game extends AppCompatActivity {

    private FrameLayout balloonContainer;
    private final List<Rect> occupiedAreas = new ArrayList<>();
    private final String[] englishNumbers = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"};
    private int currentTargetNumber = 1;
    private TextToSpeech tts;

    // সাউন্ডের জন্য ভেরিয়েবল
    private SoundPool soundPool;
    private int popSoundId;
    private int rangeStart = 1; // বর্তমান রেঞ্জের শুরু
    private int rangeEnd = 10;   // বর্তমান রেঞ্জের শেষ

    private final int[] colors = {
            Color.parseColor("#E91E63"), Color.parseColor("#9C27B0"),
            Color.parseColor("#2196F3"), Color.parseColor("#00BCD4"),
            Color.parseColor("#4CAF50"), Color.parseColor("#FFEB3B"),
            Color.parseColor("#FF9800"), Color.parseColor("#FF5722"),
            Color.parseColor("#795548"), Color.parseColor("#607D8B")
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_five_game);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build();

        // raw ফোল্ডার থেকে সাউন্ড লোড করা
        popSoundId = soundPool.load(this, R.raw.four_sound, 1);

        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.ERROR) tts.setLanguage(Locale.US);
        });

        balloonContainer = findViewById(R.id.balloonContainer);
        balloonContainer.post(this::generateBalloons);
    }

    private void generateBalloons() {
        occupiedAreas.clear();
        // বর্তমান রেঞ্জের শুরু অনুযায়ী টার্গেট সেট করা (যেমন: ১১-২০ হলে ১১)
        currentTargetNumber = rangeStart;

        balloonContainer.removeAllViews();

        List<Integer> numberList = new ArrayList<>();
        for (int i = rangeStart; i <= rangeEnd; i++) {
            numberList.add(i);
        }
        Collections.shuffle(numberList);

        for (int i = 0; i < numberList.size(); i++) {
            createNonOverlappingBalloon(String.valueOf(numberList.get(i)), colors[i % colors.length]);
        }
        // প্রথম টার্গেটের জন্য হিন্ট
        balloonContainer.postDelayed(() -> showHint(currentTargetNumber), 1000);
    }
    private void createNonOverlappingBalloon(String number, int color) {
        LinearLayout balloonWrapper = new LinearLayout(this);
        balloonWrapper.setOrientation(LinearLayout.VERTICAL);
        balloonWrapper.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView balloon = new TextView(this);
        balloon.setText(number);
        balloon.setTextSize(32);
        balloon.setTextColor(Color.BLACK);
        balloon.setTypeface(null, android.graphics.Typeface.BOLD);
        balloon.setGravity(Gravity.CENTER);
        balloon.setBackground(createRealisticBalloonDrawable(color));

        int bWidth = 160, bHeight = 210;
        balloon.setLayoutParams(new LinearLayout.LayoutParams(bWidth, bHeight));

        WavyLineView wavyThread = new WavyLineView(this);
        balloonWrapper.addView(balloon);
        balloonWrapper.addView(wavyThread, new LinearLayout.LayoutParams(40, 100));

        setRandomPosition(balloonWrapper, bWidth, bHeight + 100);

        // এটি 'createNonOverlappingBalloon' মেথডের ভেতরে থাকবে
        balloon.setOnClickListener(v -> {
            int clickedValue = Integer.parseInt(number);
            playNumberAudio(clickedValue);

            if (clickedValue == currentTargetNumber) {
                // অ্যানিমেশন wrapper এ সেট করা আছে, তাই v (balloon) থেকে wrapper বের করতে হবে
                View wrapper = (View) v.getParent();

                // অ্যানিমেশন চললে তা বন্ধ করে দেওয়া
                if (wrapper.getTag() instanceof ObjectAnimator) {
                    ((ObjectAnimator) wrapper.getTag()).cancel();
                    wrapper.setScaleX(1f); // স্কেল রিসেট
                    wrapper.setScaleY(1f);
                }

                popBalloonAnimation(balloonWrapper); // এটি আগের মতই থাকবে

                // পরের সংখ্যার জন্য হিন্ট দেখানো (যদি ২ বা ৩ হয়)
                balloonContainer.postDelayed(() -> {
                    showHint(currentTargetNumber);
                }, 500);

            } else {
                playErrorEffect(balloonWrapper);
            }
        });

        balloonContainer.addView(balloonWrapper);
        startFloatingAnimation(balloonWrapper);
    }

    // বেলুন ফাটার বাস্তবসম্মত অ্যানিমেশন মেথড

    private void popBalloonAnimation(View view) {
        float centerX = view.getX() + (view.getWidth() / 2f);
        float centerY = view.getY() + (view.getHeight() / 2f);
        int particleColor = Color.YELLOW;

        createExplosion(centerX, centerY, particleColor);
        soundPool.play(popSoundId, 1, 1, 0, 0, 1);

        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.8f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.8f);
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat(View.ALPHA, 1f, 0f);

        ObjectAnimator popAnimator = ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY, alpha);
        popAnimator.setDuration(150);
        popAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                balloonContainer.removeView(view);

                // যদি বর্তমান রেঞ্জের শেষ সংখ্যাটি ফাটানো হয়
                if (currentTargetNumber == rangeEnd) {
                    showCelebration();
                } else {
                    currentTargetNumber++; // রেঞ্জ শেষ না হলে টার্গেট ১ বাড়বে
                    showHint(currentTargetNumber); // পরের সংখ্যার জন্য হিন্ট
                }
            }
        });
        popAnimator.start();
    }
    private void playErrorEffect(View view) {
        // শেক অ্যানিমেশন
        ObjectAnimator shake = ObjectAnimator.ofFloat(view, "translationX", 0, 15);
        shake.setDuration(400);
        shake.setInterpolator(new CycleInterpolator(3));
        shake.start();

       
    }
    private void showCelebration() {
        final FrameLayout celebOverlay = findViewById(R.id.llCelebration);
        final ImageView ivPrize = findViewById(R.id.ivPrize);

        if (celebOverlay != null) {
            celebOverlay.setVisibility(View.VISIBLE);

            MediaPlayer cheerPlayer = MediaPlayer.create(this, R.raw.success_happy);
            cheerPlayer.start();
            cheerPlayer.setOnCompletionListener(MediaPlayer::release);

            ivPrize.setScaleX(0f);
            ivPrize.setScaleY(0f);
            ivPrize.animate()
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(700)
                    .setInterpolator(new android.view.animation.OvershootInterpolator())
                    .withEndAction(() -> {
                        ivPrize.animate().scaleX(1f).scaleY(1f).setDuration(300).start();

                        // আতশবাজি ইফেক্ট
                        for (int i = 0; i < 12; i++) {
                            celebOverlay.postDelayed(() -> {
                                Random r = new Random();
                                float burstX = r.nextInt(celebOverlay.getWidth());
                                float burstY = r.nextInt(celebOverlay.getHeight() / 2);
                                createAdvancedExplosion(celebOverlay, burstX, burstY);
                                soundPool.play(popSoundId, 0.6f, 0.6f, 0, 0, 1.2f);
                            }, i * 350);
                        }

                        // ৬ সেকেন্ড পর ডিসিশন নেওয়া
                        celebOverlay.postDelayed(() -> {
                            celebOverlay.setVisibility(View.GONE);

                            if (rangeEnd < 100) {
                                // পরবর্তী লেভেলে যাওয়া
                                rangeStart += 10;
                                rangeEnd += 10;
                            } else {
                                // ১০০ শেষ! এখন ১ থেকে শুরু করার জন্য রিসেট করা
                                //Toast.makeText(this, "অভিনন্দন! আবার শুরু করো!", Toast.LENGTH_SHORT).show();
                                rangeStart = 1;
                                rangeEnd = 10;
                            }

                            // নতুন রেঞ্জ অনুযায়ী গেম রিস্টার্ট করা
                            generateBalloons();

                        }, 6000);
                    }).start();
        }
    }
    private void createAdvancedExplosion(FrameLayout layout, float x, float y) {
        int particleCount = 25; // কণার সংখ্যা বাড়ানো হয়েছে
        Random random = new Random();

        // আতশবাজির জন্য একটি উজ্জ্বল রঙ নির্বাচন
        int[] brightColors = {Color.YELLOW, Color.RED, Color.CYAN, Color.MAGENTA, Color.GREEN, Color.WHITE};
        int color = brightColors[random.nextInt(brightColors.length)];

        for (int i = 0; i < particleCount; i++) {
            final View particle = new View(this);

            // কণার সাইজ ভিন্ন ভিন্ন হবে (বাস্তবসম্মত লুকের জন্য)
            int size = 10 + random.nextInt(15);

            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(color);
            // হালকা গ্লো ইফেক্ট
            shape.setStroke(2, Color.WHITE);
            particle.setBackground(shape);

            layout.addView(particle, new FrameLayout.LayoutParams(size, size));

            particle.setX(x);
            particle.setY(y);

            // ছড়িয়ে যাওয়ার ক্যালকুলেশন
            double angle = Math.toRadians(random.nextInt(360));
            float speed = 300 + random.nextInt(400);
            float destX = (float) (x + Math.cos(angle) * speed);
            float destY = (float) (y + Math.sin(angle) * speed);

            // অ্যানিমেশন: ছড়িয়ে যাওয়া + নিচে ঝরে পড়া (Gravity effect)
            particle.animate()
                    .translationX(destX)
                    .translationY(destY + 150) // নিচে পড়ার ইফেক্ট
                    .alpha(0f)
                    .scaleX(0.2f)
                    .scaleY(0.2f)
                    .setDuration(1000 + random.nextInt(500))
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            layout.removeView(particle);
                        }
                    })
                    .start();
        }
    }
    // নতুন মেথড: এটি নির্দিষ্ট লেআউটে কণা তৈরি করবে
    private void createExplosionInLayout(FrameLayout layout, float x, float y, int color) {
        int particleCount = 15;
        for (int i = 0; i < particleCount; i++) {
            final View particle = new View(this);
            int size = 15 + new Random().nextInt(15);
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(color);
            particle.setBackground(shape);

            // কণাটিকে সেলিব্রেশন লেআউটে যোগ করা হচ্ছে
            layout.addView(particle, new FrameLayout.LayoutParams(size, size));

            particle.setX(x);
            particle.setY(y);

            double angle = Math.toRadians(i * (360.0 / particleCount));
            float speed = 250 + new Random().nextInt(250);
            float destX = (float) (x + Math.cos(angle) * speed);
            float destY = (float) (y + Math.sin(angle) * speed);

            particle.animate()
                    .translationX(destX)
                    .translationY(destY)
                    .alpha(0f)
                    .setDuration(800)
                    .setInterpolator(new LinearInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            layout.removeView(particle);
                        }
                    })
                    .start();
        }
    }
    // আপনার আগের পজিশন ক্যালকুলেশন লজিক
    private void setRandomPosition(View view, int w, int h) {
        Random random = new Random();
        int left = 0, top = 0;
        int maxAttempts = 500;
        int attempts = 0;

        int containerWidth = Math.max(1, balloonContainer.getWidth() - w);
        int containerHeight = Math.max(1, balloonContainer.getHeight() - h);

        while (attempts < maxAttempts) {
            left = random.nextInt(containerWidth);
            top = random.nextInt(containerHeight);
            Rect newRect = new Rect(left, top, left + w, top + h);
            boolean overlaps = false;
            for (Rect rect : occupiedAreas) {
                if (Rect.intersects(rect, newRect)) {
                    overlaps = true;
                    break;
                }
            }
            if (!overlaps) {
                occupiedAreas.add(newRect);
                break;
            }
            attempts++;
        }

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(w, h);
        params.leftMargin = left;
        params.topMargin = top;
        view.setLayoutParams(params);
    }

    private GradientDrawable createRealisticBalloonDrawable(int color) {
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] { Color.WHITE, color, color, Color.BLACK });
        gd.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        gd.setGradientRadius(200f);
        gd.setGradientCenter(0.3f, 0.3f);
        gd.setShape(GradientDrawable.OVAL);
        return gd;
    }

    private void startFloatingAnimation(View view) {
        int duration = 2000 + new Random().nextInt(1500);
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", 0f, -20f);
        animator.setDuration(duration);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.start();
    }

    protected void onDestroy() {
        // মেমোরি ক্লিয়ার করা
        if (soundPool != null) {
            soundPool.release();
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }


    private void createExplosion(float x, float y, int color) {
        int particleCount = 12; // কয়টি কণা তৈরি হবে
        for (int i = 0; i < particleCount; i++) {
            final View particle = new View(this);

            // কণার সাইজ এবং শেপ
            int size = 15 + new Random().nextInt(15);
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(color);
            particle.setBackground(shape);

            // কণাটিকে কন্টেইনারে যোগ করা
            balloonContainer.addView(particle, new FrameLayout.LayoutParams(size, size));

            // শুরুর পজিশন (বেলুনের ঠিক মাঝখানে)
            particle.setX(x);
            particle.setY(y);

            // কোন দিকে ছিটকে যাবে তার ক্যালকুলেশন
            double angle = Math.toRadians(i * (360.0 / particleCount));
            float speed = 200 + new Random().nextInt(200);
            float destX = (float) (x + Math.cos(angle) * speed);
            float destY = (float) (y + Math.sin(angle) * speed);

            // অ্যানিমেশন (ছড়িয়ে যাওয়া এবং অদৃশ্য হওয়া)
            particle.animate()
                    .translationX(destX)
                    .translationY(destY)
                    .alpha(0f)
                    .setDuration(600)
                    .setInterpolator(new LinearInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            balloonContainer.removeView(particle); // অ্যানিমেশন শেষে রিমুভ
                        }
                    })
                    .start();
        }
    }


    private void playNumberAudio(int number) {
        // সংখ্যাটিকে ০-প্যাডিং করে ৩ ডিজিটের নাম তৈরি করা (যেমন: 1 -> 001)
        String fileName = String.format(Locale.US, "english_number/num_%03d.mp3", number);

        MediaPlayer mediaPlayer = new MediaPlayer();
        try {
            android.content.res.AssetFileDescriptor afd = getAssets().openFd(fileName);
            mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            mediaPlayer.prepare();
            mediaPlayer.start();

            // প্লে শেষ হলে মেমোরি রিলিজ করা
            mediaPlayer.setOnCompletionListener(mp -> {
                mp.release();
            });

        } catch (Exception e) {
            e.printStackTrace();
            // যদি ফাইল না পায় তবে TTS দিয়ে কাজ চালানো (ব্যাকআপ)
            if (tts != null) {
                tts.speak(String.valueOf(number), TextToSpeech.QUEUE_FLUSH, null, null);
            }
        }
    }

    private void showHint(int target) {
        // শুধুমাত্র ১, ২ এবং ৩ এর জন্য হিন্ট কাজ করবে
        if (target > 3) return;

        for (int i = 0; i < balloonContainer.getChildCount(); i++) {
            View wrapper = balloonContainer.getChildAt(i);
            if (wrapper instanceof LinearLayout) {
                View balloonView = ((LinearLayout) wrapper).getChildAt(0);
                if (balloonView instanceof TextView) {
                    TextView txt = (TextView) balloonView;
                    if (txt.getText().toString().equals(String.valueOf(target))) {

                        // আমরা এখন wrapper (যেখানে বেলুন ও দড়ি দুটোই আছে) কে অ্যানিমেট করব
                        View targetWrapper = wrapper;

                        // ১.০ (স্বাভাবিক) থেকে ০.৮ (ছোট) হবে, তারপর আবার ১.০ (স্বাভাবিক) হবে
                        ObjectAnimator scaleX = ObjectAnimator.ofFloat(targetWrapper, View.SCALE_X, 1f, 0.8f, 1f);
                        ObjectAnimator scaleY = ObjectAnimator.ofFloat(targetWrapper, View.SCALE_Y, 1f, 0.8f, 1f);

                        // অ্যানিমেশনটি যাতে "পিভট পয়েন্ট" থেকে হয় (মাঝখান থেকে ছোট-বড় হয়)
                        // এটি নিশ্চিত করে যে দড়িটি বেলুনের নিচ থেকেই ছোট-বড় হবে।
                        targetWrapper.setPivotX(targetWrapper.getWidth() / 2f);
                        targetWrapper.setPivotY(0); // এটি বেলুনের উপরের অংশ থেকে অ্যানিমেট করবে।
                        // আপনি চাইলে মাঝখান থেকেও করতে পারেন: targetWrapper.getHeight() / 2f;

                        scaleX.setRepeatCount(ValueAnimator.INFINITE);
                        scaleY.setRepeatCount(ValueAnimator.INFINITE);

                        scaleX.setDuration(1000); // ১ সেকেন্ড সময়
                        scaleY.setDuration(1000);

                        // অ্যানিমেশন শুরু
                        scaleX.start();
                        scaleY.start();

                        // ট্যাগ হিসেবে wrapper এ অ্যানিমেশন সেট করে রাখা
                        targetWrapper.setTag(scaleX);
                        break;
                    }
                }
            }
        }
    }
}