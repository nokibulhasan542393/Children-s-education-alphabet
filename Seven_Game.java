package com.example.myapplication;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.pm.ActivityInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Point;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import android.view.DragEvent;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.OvershootInterpolator;
import android.view.animation.ScaleAnimation;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.Random;

public class Seven_Game extends AppCompatActivity {
    private TextView txtFirstNumber, txtSecondNumber, txtAnswerDropZone;
    private GridLayout containerFirstBalls, containerSecondBalls, containerCorrectBalls;
    private TextView btnOption1, btnOption2, btnOption3, btnOption4;
    private LinearLayout optionsContainer;
    private ImageView imgOperator, imgBottomOperator,imgEquals,imgBottomEquals;
    private View mainGameLayout;

    MediaPlayer bgMediaPlayer;

    private android.media.SoundPool soundPool;
    private int ohNoSoundId;

    private ImageView btnAudioReport;
    private int currentFirstNum = 0;
    private int currentSecondNum = 0;

    private int realCorrectAnswer = 0;
    private MediaPlayer mediaPlayer;
    private TextToSpeech textToSpeech;
    private boolean isGameSolved = false;
    private Random random = new Random();
    private Handler handler = new Handler(Looper.getMainLooper());

    private boolean isAdditionMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_seven_game);

        mainGameLayout = findViewById(R.id.main);
        imgEquals=findViewById(R.id.imgEquals);
        imgBottomEquals=findViewById(R.id.imgBottomEquals);

        ViewCompat.setOnApplyWindowInsetsListener(mainGameLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ✨ [নতুন]: SoundPool বিল্ড এবং অডিও ফাইল লোড করা
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            android.media.AudioAttributes audioAttributes = new android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_GAME)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            soundPool = new android.media.SoundPool.Builder()
                    .setMaxStreams(2)
                    .setAudioAttributes(audioAttributes)
                    .build();
        } else {
            // পুরোনো অ্যান্ড্রয়েড ভার্সনের জন্য ব্যাকআপ ব্যাকএন্ড
            soundPool = new android.media.SoundPool(2, android.media.AudioManager.STREAM_MUSIC, 0);
        }

        // আপনার raw ফোল্ডারের ভুল উত্তরের ফাইলের নাম এখানে দিন (যেমন: R.raw.oh_no)
        ohNoSoundId = soundPool.load(this, R.raw.oh_no, 1);

        initViews();
        initTextToSpeech();
        setupDragAndDrop();
        initBackgroundMusic();
    }

    private void initViews() {
        txtFirstNumber = findViewById(R.id.txtFirstNumber);
        txtSecondNumber = findViewById(R.id.txtSecondNumber);
        txtAnswerDropZone = findViewById(R.id.txtAnswerDropZone);

        containerFirstBalls = findViewById(R.id.containerFirstBalls);
        containerSecondBalls = findViewById(R.id.containerSecondBalls);
        containerCorrectBalls = findViewById(R.id.containerCorrectBalls);

        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);
        btnOption4 = findViewById(R.id.btnOption4);
        optionsContainer = findViewById(R.id.optionsContainer);

        imgOperator = findViewById(R.id.imgOperator);
        imgBottomOperator = findViewById(R.id.imgBottomOperator);
    }

    private void initTextToSpeech() {
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                Locale banglaLocale = new Locale("bn", "BD");
                int result = textToSpeech.setLanguage(banglaLocale);

                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    banglaLocale = new Locale("bn", "IN");
                    textToSpeech.setLanguage(banglaLocale);
                }

                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    try {
                        android.speech.tts.Voice optimalVoice = null;
                        for (android.speech.tts.Voice voice : textToSpeech.getVoices()) {
                            String voiceName = voice.getName().toLowerCase();
                            if (voice.getLocale().getLanguage().equals("bn")) {
                                if (voiceName.contains("female") ||
                                        voiceName.contains("bdf") ||
                                        voiceName.contains("inf") ||
                                        voiceName.contains("network")) {
                                    optimalVoice = voice;
                                    break;
                                }
                                if (optimalVoice == null) {
                                    optimalVoice = voice;
                                }
                            }
                        }
                        if (optimalVoice != null) {
                            textToSpeech.setVoice(optimalVoice);
                        }
                    } catch (Exception e) {
                        Log.e("TTS", "Voice filter error: " + e.getMessage());
                    }
                }

                textToSpeech.setPitch(1.30f);
                textToSpeech.setSpeechRate(0.75f);

                textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override
                    public void onStart(String utteranceId) {
                        handler.post(() -> {
                            if ("first_num".equals(utteranceId)) {
                                animateView(txtFirstNumber);
                            } else if ("operator".equals(utteranceId)) {
                                animateView(imgOperator);
                            } else if ("second_num".equals(utteranceId)) {
                                animateView(txtSecondNumber);
                            } else if ("equal".equals(utteranceId)) {
                                animateView(imgEquals);
                            } else if ("final_answer_done".equals(utteranceId)) {
                                animateView(txtAnswerDropZone);
                            }
                        });
                    }

                    @Override
                    public void onDone(String utteranceId) {
                        if ("final_answer_done".equals(utteranceId)) {
                            handler.post(() -> {
                                AlphaAnimation fadeOut = new AlphaAnimation(1.0f, 0.0f);
                                fadeOut.setDuration(400);
                                fadeOut.setFillAfter(true);

                                findViewById(R.id.equationContainer).startAnimation(fadeOut);
                                findViewById(R.id.interactionArea).startAnimation(fadeOut);
                                optionsContainer.startAnimation(fadeOut);

                                handler.postDelayed(() -> generateNewQuestion(), 450);
                            });
                        }
                    }

                    @Override
                    public void onError(String utteranceId) {}
                });

                // ✨ [সংশোধন]: গেমের শুরুতে প্রথম প্রশ্নটি তৈরি করার আগে ২৫০ms ডিলে দেওয়া হলো
                // যাতে ইঞ্জিন রেডি হয়েই প্রথম প্রশ্ন এবং তার সাউন্ড একসাথে প্লে করতে পারে।
                handler.postDelayed(() -> {
                    if (!isFinishing()) {
                        generateNewQuestion();
                    }
                }, 250);

            } else {
                Log.e("TTS", "TextToSpeech Initialization Failed!");
                generateNewQuestion();
            }
        });
    }
    private void generateNewQuestion() {
        if (isAdditionMode) {
            currentFirstNum = random.nextInt(5) + 1;
            currentSecondNum = random.nextInt(4) + 1;
            realCorrectAnswer = currentFirstNum + currentSecondNum;

            imgOperator.setImageResource(R.drawable.ic_plus);
            imgBottomOperator.setImageResource(R.drawable.ic_plus);
        } else {
            currentFirstNum = random.nextInt(5) + 5;
            currentSecondNum = random.nextInt(currentFirstNum) + 1;
            realCorrectAnswer = currentFirstNum - currentSecondNum;

            imgOperator.setImageResource(R.drawable.ic_minus);
            imgBottomOperator.setImageResource(R.drawable.ic_minus);
        }

        isGameSolved = false;

        txtFirstNumber.setText(convertToBanglaNumber(currentFirstNum));
        txtSecondNumber.setText(convertToBanglaNumber(currentSecondNum));

        containerFirstBalls.removeAllViews();
        containerSecondBalls.removeAllViews();
        containerCorrectBalls.removeAllViews();

        generateBallsInGrid(containerFirstBalls, currentFirstNum);
        generateBallsInGrid(containerSecondBalls, currentSecondNum);

        ArrayList<Integer> optionsList = new ArrayList<>();
        optionsList.add(realCorrectAnswer);

        while (optionsList.size() < 4) {
            int wrongAnswer = random.nextInt(10);
            if (!optionsList.contains(wrongAnswer)) {
                optionsList.add(wrongAnswer);
            }
        }

        Collections.shuffle(optionsList);

        btnOption1.setText(convertToBanglaNumber(optionsList.get(0)));
        btnOption2.setText(convertToBanglaNumber(optionsList.get(1)));
        btnOption3.setText(convertToBanglaNumber(optionsList.get(2)));
        btnOption4.setText(convertToBanglaNumber(optionsList.get(3)));

        TextView[] options = {btnOption1, btnOption2, btnOption3, btnOption4};
        for (TextView option : options) {
            option.setVisibility(View.VISIBLE);
            option.setAlpha(1.0f);
        }

        if (btnAudioReport != null) {
            optionsContainer.removeView(btnAudioReport);
        }

        btnAudioReport = new ImageView(this);
        btnAudioReport.setImageResource(android.R.drawable.ic_btn_speak_now);
        btnAudioReport.setColorFilter(Color.WHITE);
        btnAudioReport.setElevation(convertDpToPixel(6));

        btnAudioReport.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int padding = convertDpToPixel(14);
        btnAudioReport.setPadding(padding, padding, padding, padding);

        android.graphics.drawable.GradientDrawable normalCircle = new android.graphics.drawable.GradientDrawable();
        normalCircle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        normalCircle.setColor(Color.parseColor("#4FC3F7"));

        android.graphics.drawable.GradientDrawable pressedCircle = new android.graphics.drawable.GradientDrawable();
        pressedCircle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        pressedCircle.setColor(Color.parseColor("#0288D1"));

        android.graphics.drawable.StateListDrawable resBackground = new android.graphics.drawable.StateListDrawable();
        resBackground.addState(new int[]{android.R.attr.state_pressed}, pressedCircle);
        resBackground.addState(new int[]{}, normalCircle);

        btnAudioReport.setBackground(resBackground);

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                convertDpToPixel(70),
                convertDpToPixel(70)
        );
        layoutParams.setMargins(convertDpToPixel(40), 0, 0, 0);
        btnAudioReport.setLayoutParams(layoutParams);
        btnAudioReport.setVisibility(View.VISIBLE);

        btnAudioReport.setOnClickListener(v -> playVoiceHint(currentFirstNum, currentSecondNum));

        optionsContainer.addView(btnAudioReport);

        txtAnswerDropZone.setText("?");
        txtAnswerDropZone.setBackgroundColor(android.graphics.Color.parseColor("#E0F7FA"));

        if (mainGameLayout != null) {
            mainGameLayout.setBackgroundResource(R.drawable.seven_game_background);
        }

        // নতুন প্রশ্ন আসার পর উপাদানগুলোকে সুন্দরভাবে ফিরিয়ে আনা
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(400);
        fadeIn.setFillAfter(true);

        // ✨ [সংশোধন]: অ্যানিমেশন কমপ্লিট হওয়ার পর ভয়েস প্লে করার জন্য একটি Listener যুক্ত করা হলো
        fadeIn.setAnimationListener(new android.view.animation.Animation.AnimationListener() {
            @Override
            public void onAnimationStart(android.view.animation.Animation animation) {}

            @Override
            public void onAnimationEnd(android.view.animation.Animation animation) {
                // প্রশ্ন স্ক্রিনে সম্পূর্ণ পরিষ্কার দেখা যাওয়ার পর ভয়েস হিন্ট শুরু হবে
                playVoiceHint(currentFirstNum, currentSecondNum);
            }

            @Override
            public void onAnimationRepeat(android.view.animation.Animation animation) {}
        });

        findViewById(R.id.equationContainer).startAnimation(fadeIn);
        findViewById(R.id.interactionArea).startAnimation(fadeIn);
        optionsContainer.startAnimation(fadeIn);
    }
    private void animateView(View view) {
        if (view == null) return;

        ScaleAnimation scaleAnimation = new ScaleAnimation(
                1.0f, 1.4f,
                1.0f, 1.4f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        );
        scaleAnimation.setDuration(400);
        scaleAnimation.setRepeatCount(1);
        scaleAnimation.setRepeatMode(ScaleAnimation.REVERSE);
        scaleAnimation.setInterpolator(new OvershootInterpolator(1.2f));

        view.startAnimation(scaleAnimation);
    }

    private void playVoiceHint(int first, int second) {
        if (textToSpeech != null && !isGameSolved) {
            String operatorText = isAdditionMode ? "যোগ" : "বিয়োগ";

            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f);

            textToSpeech.speak(String.valueOf(first), TextToSpeech.QUEUE_FLUSH, params, "first_num");

            textToSpeech.playSilentUtterance(250, TextToSpeech.QUEUE_ADD, null);
            textToSpeech.speak(operatorText, TextToSpeech.QUEUE_ADD, params, "operator");

            textToSpeech.playSilentUtterance(250, TextToSpeech.QUEUE_ADD, null);
            textToSpeech.speak(String.valueOf(second), TextToSpeech.QUEUE_ADD, params, "second_num");

            textToSpeech.playSilentUtterance(250, TextToSpeech.QUEUE_ADD, null);
            textToSpeech.speak("সমান কত হবে", TextToSpeech.QUEUE_ADD, params, "equal");
        }
    }

    // ✨ [সংশোধন]: সঠিক অপারেটর ধরে রাখার জন্য 'wasAddition' প্যারামিটার যোগ করা হয়েছে
    private void playSuccessVoiceHint(int first, int second, int answer, boolean wasAddition) {
        if (textToSpeech != null) {
            String operatorText = wasAddition ? "যোগ" : "বিয়োগ";

            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f);

            textToSpeech.speak(String.valueOf(first), TextToSpeech.QUEUE_FLUSH, params, "first_num");

            textToSpeech.playSilentUtterance(250, TextToSpeech.QUEUE_ADD, null);
            textToSpeech.speak(operatorText, TextToSpeech.QUEUE_ADD, params, "operator");

            textToSpeech.playSilentUtterance(250, TextToSpeech.QUEUE_ADD, null);
            textToSpeech.speak(String.valueOf(second), TextToSpeech.QUEUE_ADD, params, "second_num");

            textToSpeech.playSilentUtterance(250, TextToSpeech.QUEUE_ADD, null);
            textToSpeech.speak("সমান", TextToSpeech.QUEUE_ADD, params, "equal");

            textToSpeech.playSilentUtterance(250, TextToSpeech.QUEUE_ADD, null);
            // শেষ আইডি-টি 'final_answer_done' করা হয়েছে যাতে এটি শেষ হওয়া মাত্র গেমটি নতুন প্রশ্ন জেনারেট করে
            textToSpeech.speak(String.valueOf(answer), TextToSpeech.QUEUE_ADD, params, "final_answer_done");
        }
    }

    private void setupDragAndDrop() {
        View.OnLongClickListener longClickListener = view -> {
            if (isGameSolved) return false;

            TextView textView = (TextView) view;
            ClipData.Item item = new ClipData.Item(textView.getText().toString());
            ClipData dragData = new ClipData(
                    textView.getText(),
                    new String[]{ClipDescription.MIMETYPE_TEXT_PLAIN},
                    item
            );

            View.DragShadowBuilder myShadow = new View.DragShadowBuilder(view) {
                @Override
                public void onProvideShadowMetrics(Point shadowSize, Point shadowTouchPoint) {
                    int width = (int) (view.getWidth() * 1.3);
                    int height = (int) (view.getHeight() * 1.3);
                    shadowSize.set(width, height);
                    shadowTouchPoint.set(width / 2, height / 2);
                }

                @Override
                public void onDrawShadow(Canvas canvas) {
                    canvas.scale(1.3f, 1.3f);
                    super.onDrawShadow(canvas);
                }
            };

            view.startDragAndDrop(dragData, myShadow, view, 0);
            view.setAlpha(0.3f);
            return true;
        };

        btnOption1.setOnLongClickListener(longClickListener);
        btnOption2.setOnLongClickListener(longClickListener);
        btnOption3.setOnLongClickListener(longClickListener);
        btnOption4.setOnLongClickListener(longClickListener);

        txtAnswerDropZone.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {
                View draggedView = (View) event.getLocalState();

                switch (event.getAction()) {
                    case DragEvent.ACTION_DRAG_STARTED:
                        return event.getClipDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN);

                    case DragEvent.ACTION_DRAG_ENTERED:
                        txtAnswerDropZone.setBackgroundColor(android.graphics.Color.parseColor("#B3E5FC"));
                        return true;

                    case DragEvent.ACTION_DRAG_EXITED:
                        txtAnswerDropZone.setBackgroundColor(android.graphics.Color.parseColor("#D1EAF5"));
                        return true;

                    case DragEvent.ACTION_DROP:
                        ClipData.Item item = event.getClipData().getItemAt(0);
                        String draggedText = item.getText().toString();
                        String correctBanglaStr = convertToBanglaNumber(realCorrectAnswer);

                        if (draggedText.equals(correctBanglaStr)) {
                            isGameSolved = true;

                            if (textToSpeech != null) {
                                textToSpeech.stop();
                            }

                            txtAnswerDropZone.setText(draggedText);
                            txtAnswerDropZone.setBackgroundColor(android.graphics.Color.parseColor("#81C784"));

                            btnOption1.setVisibility(View.INVISIBLE);
                            btnOption2.setVisibility(View.INVISIBLE);
                            btnOption3.setVisibility(View.INVISIBLE);
                            btnOption4.setVisibility(View.INVISIBLE);
                            if (btnAudioReport != null) {
                                btnAudioReport.setVisibility(View.GONE);
                            }

                            showTotalCorrectBallsWithAnimation();

                            // ✨ [সংশোধন]: মোড পরিবর্তন করার আগেই বর্তমান মোডটি সেভ করে রাখছি সঠিক উচ্চারণের জন্য
                            boolean currentModeSnapshot = isAdditionMode;

                            // সফলতার বাক্য বলা শুরু করো
                            playSuccessVoiceHint(currentFirstNum, currentSecondNum, realCorrectAnswer, currentModeSnapshot);

                            // এখন মোড পরিবর্তন করলে আর কোনো সমস্যা নেই
                            isAdditionMode = !isAdditionMode;

                            // 🚨 [সংশোধন]: এখানে থাকা পুরাতন handler-এর ৩.৫ সেকেন্ডের টাইমারটি সম্পূর্ণ মুছে দেওয়া হয়েছে।
                            // পরবর্তী প্রশ্ন জেনারেট করার লজিকটি এখন সরাসরি উপরে 'initTextToSpeech()' এর 'onDone()' মেথডে পাঠিয়ে দেওয়া হয়েছে।

                        } else {
                            playOhNoSound();
                            txtAnswerDropZone.setBackgroundColor(android.graphics.Color.parseColor("#D1EAF5"));

                            if (draggedView != null) {
                                draggedView.setAlpha(1.0f);
                            }
                        }
                        return true;

                    case DragEvent.ACTION_DRAG_ENDED:
                        txtAnswerDropZone.setBackgroundColor(android.graphics.Color.parseColor("#D1EAF5"));

                        if (draggedView != null && !isGameSolved) {
                            draggedView.setAlpha(1.0f);
                        }
                        return true;
                }
                return false;
            }
        });
    }

    private void showTotalCorrectBallsWithAnimation() {
        containerCorrectBalls.removeAllViews();
        generateBallsInGrid(containerCorrectBalls, realCorrectAnswer);

        ScaleAnimation scaleAnimation = new ScaleAnimation(
                0.0f, 1.0f,
                0.0f, 1.0f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        );

        scaleAnimation.setDuration(600);
        scaleAnimation.setInterpolator(new OvershootInterpolator(1.4f));
        containerCorrectBalls.startAnimation(scaleAnimation);
    }

    private void playOhNoSound() {
        if (soundPool != null && ohNoSoundId != 0) {
            // play(soundID, leftVolume, rightVolume, priority, loop, rate)
            // rate = 1.0f (স্বাভাবিক গতি), ১.৩f দিলে স্পিড ৩০% বেড়ে যাবে।
            float speedRate = 1.5f;

            soundPool.play(ohNoSoundId, 1.0f, 1.0f, 1, 0, speedRate);
        }
    }

    private void generateBallsInGrid(GridLayout gridLayout, int count) {
        for (int i = 0; i < count; i++) {
            android.widget.FrameLayout ballContainer = new android.widget.FrameLayout(this);
            int sizeInDp = convertDpToPixel(35);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = sizeInDp;
            params.height = sizeInDp;
            int marginInDp = convertDpToPixel(4);
            params.setMargins(marginInDp, marginInDp, marginInDp, marginInDp);
            ballContainer.setLayoutParams(params);

            ImageView ballImage = new ImageView(this);
            android.widget.FrameLayout.LayoutParams imageParams = new android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT
            );
            ballImage.setLayoutParams(imageParams);
            ballImage.setImageResource(R.drawable.ic_ball);
            ballContainer.addView(ballImage);

            TextView ballNumber = new TextView(this);
            android.widget.FrameLayout.LayoutParams textParams = new android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT
            );
            ballNumber.setLayoutParams(textParams);
            ballNumber.setGravity(android.view.Gravity.CENTER);

            ballNumber.setText(convertToBanglaNumber(i + 1));

            ballNumber.setTextColor(Color.WHITE);
            ballNumber.setTextSize(25);
            ballNumber.setTypeface(null, android.graphics.Typeface.BOLD);

            ballContainer.addView(ballNumber);

            gridLayout.addView(ballContainer);
        }
    }

    private int convertDpToPixel(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    private String convertToBanglaNumber(int number) {
        String numStr = String.valueOf(number);
        StringBuilder banglaNum = new StringBuilder();
        for (int i = 0; i < numStr.length(); i++) {
            char ch = numStr.charAt(i);
            switch (ch) {
                case '0': banglaNum.append('০'); break;
                case '1': banglaNum.append('১'); break;
                case '2': banglaNum.append('২'); break;
                case '3': banglaNum.append('৩'); break;
                case '4': banglaNum.append('৪'); break;
                case '5': banglaNum.append('৫'); break;
                case '6': banglaNum.append('৬'); break;
                case '7': banglaNum.append('৭'); break;
                case '8': banglaNum.append('৮'); break;
                case '9': banglaNum.append('৯'); break;
                default: banglaNum.append(ch); break;
            }
        }
        return banglaNum.toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);

        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (bgMediaPlayer != null) {
            bgMediaPlayer.stop();
            bgMediaPlayer.release();
            bgMediaPlayer = null;
        }
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // ইউজার গেম মিনিমাইজ করলে বা অন্য স্ক্রিনে গেলে মিউজিক সাময়িক থামবে
        if (bgMediaPlayer != null && bgMediaPlayer.isPlaying()) {
            bgMediaPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // ইউজার আবার গেমে ফিরে আসলে মিউজিক যেখান থেকে থেমেছিল সেখান থেকে চালু হবে
        if (bgMediaPlayer != null && !bgMediaPlayer.isPlaying()) {
            bgMediaPlayer.start();
        }
    }


    private void initBackgroundMusic() {
        // bg_music এর জায়গায় আপনার raw ফোল্ডারের ফাইলের নাম দিন
          bgMediaPlayer = MediaPlayer.create(this, R.raw.background_song_two);
        if (bgMediaPlayer != null) {
            bgMediaPlayer.setLooping(true); // মিউজিকটি বারবার লুপ হতে থাকবে

            // 🔊 সাউন্ড কম রাখার লজিক (বাম এবং ডান চ্যানেলের জন্য ০.০ থেকে ১.০ পর্যন্ত সেট করা যায়)
            // এখানে ০.১৫f দেওয়া হয়েছে যা মিউজিকটিকে ব্যাকগ্রাউন্ডে খুব মৃদু করে রাখবে
            bgMediaPlayer.setVolume(0.05f, 0.05f);
            bgMediaPlayer.start();
        }
    }
}