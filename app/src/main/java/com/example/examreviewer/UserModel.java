package com.example.examreviewer;

public class UserModel {

    public String email;
    public String role;
    public int quizScore;

    public UserModel() { }

    public UserModel(String email, String role, int quizScore) {
        this.email = email;
        this.role = role;
        this.quizScore = quizScore;
    }
}
