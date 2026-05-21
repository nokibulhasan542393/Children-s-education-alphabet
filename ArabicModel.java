package com.example.myapplication;

public class ArabicModel {
    String letter ,pronunciation;
    int color;
    String audioPath;

    public ArabicModel(String letter, String pronunciation, int color, String audioPath){
        this.letter=letter;
        this.pronunciation=pronunciation;
        this.color=color;
        this.audioPath=audioPath;

    }

    public String getLetter() {
        return letter;
    }

    public String getPronunciation() {
        return pronunciation;
    }

    public int getColor() {
        return color;
    }

    public String getAudioPath(){return  audioPath;}
}
