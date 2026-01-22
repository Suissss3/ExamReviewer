package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class DashboardActivity extends AppCompatActivity {

    TextView welcomeText;
    Button quizButton, logoutButton, historyButton, leaderboardButton;
    FirebaseAuth mAuth;
    DatabaseReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        welcomeText = findViewById(R.id.welcomeText);
        quizButton = findViewById(R.id.quizButton);
        logoutButton = findViewById(R.id.logoutButton);
        historyButton = findViewById(R.id.historyButton);
        leaderboardButton = findViewById(R.id.leaderboardButton);  // ⭐ NEW BUTTON

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        userRef = FirebaseDatabase.getInstance().getReference("Users")
                .child(currentUser.getUid());

        loadUserData();

        quizButton.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, SelectSubjectActivity.class))
        );

        historyButton.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, HistoryActivity.class))
        );

        leaderboardButton.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, LeaderboardActivity.class)) // ⭐ OPEN LEADERBOARD
        );

        logoutButton.setOnClickListener(v -> logoutUser());
    }

    private void loadUserData() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!snapshot.exists()) return;

                String email = snapshot.child("email").getValue(String.class);

                welcomeText.setText("Welcome, " + email);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void logoutUser() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
