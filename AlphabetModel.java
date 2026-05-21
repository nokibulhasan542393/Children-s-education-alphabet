package com.example.myapplication;

public class AlphabetModel {
    String letter, word, sentence;
    int imageRes, soundRes;

    public AlphabetModel(String letter, String word, String sentence, int imageRes, int soundRes) {
        this.letter = letter;
        this.word = word;
        this.sentence = sentence;
        this.imageRes = imageRes;
        this.soundRes = soundRes;
    }


    public AlphabetModel(String letter, String word, String sentence, int imageRes) {
        this(letter, word, sentence, imageRes, 0);
    }
}