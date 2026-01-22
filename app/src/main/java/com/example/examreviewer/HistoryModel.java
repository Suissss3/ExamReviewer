package com.example.examreviewer;

public class HistoryModel {
    public String id;
    public int score;
    public int total;
    public long timestamp;
    public String subject; // <-- MUST EXIST

    public HistoryModel() {}

    public HistoryModel(String id, int score, int total, long timestamp, String subject) {
        this.id = id;
        this.score = score;
        this.total = total;
        this.timestamp = timestamp;
        this.subject = subject;
    }
}

