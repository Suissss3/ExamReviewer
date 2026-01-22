package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ListView;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.Collections;

public class LeaderboardActivity extends AppCompatActivity {

    ListView leaderboardList;
    ArrayList<UserScore> users = new ArrayList<>();
    LeaderboardAdapter adapter;

    DatabaseReference leaderboardRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        leaderboardList = findViewById(R.id.leaderboardList);

        adapter = new LeaderboardAdapter(this, users);
        leaderboardList.setAdapter(adapter);

        leaderboardRef = FirebaseDatabase.getInstance().getReference("Leaderboard");

        loadLeaderboard();
    }

    private void loadLeaderboard() {

        // Sort by totalScore (correct Firebase field)
        leaderboardRef.orderByChild("totalScore").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                users.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {

                    UserScore user = ds.getValue(UserScore.class);

                    if (user != null) {
                        users.add(user);
                    }
                }

                // Sort highest to lowest
                Collections.sort(users, (a, b) -> Integer.compare(b.totalScore, a.totalScore));

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // Correct model that matches Firebase Leaderboard data
    public static class UserScore {
        public String email;
        public int totalScore;

        public UserScore() { }

        public UserScore(String email, int totalScore) {
            this.email = email;
            this.totalScore = totalScore;
        }
    }
}
