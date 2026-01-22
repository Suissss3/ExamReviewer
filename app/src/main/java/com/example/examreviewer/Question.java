package com.example.examreviewer;

import java.io.Serializable;
import java.util.Map;

public class Question implements Serializable {

    public String id;  // <--- REQUIRED for Leaderboard

    public String question;
    public String type; // mcq, tf, id
    public String answer;
    public String difficulty;
    public Map<String, String> options; // for MCQ

    // Empty constructor needed for Firebase
    public Question() {}

    public Question(String question, String type, String answer, String difficulty, Map<String, String> options) {
        this.question = question;
        this.type = type;
        this.answer = answer;
        this.difficulty = difficulty;
        this.options = options;
    }
}
