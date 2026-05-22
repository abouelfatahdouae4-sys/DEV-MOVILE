package com.example.myapplication;

public class Question {
    private String text;
    private String[] options;

    public Question(String text, String[] options) {
        this.text = text;
        this.options = options;
    }

    public String getText() { return text; }
    public String[] getOptions() { return options; }
}
