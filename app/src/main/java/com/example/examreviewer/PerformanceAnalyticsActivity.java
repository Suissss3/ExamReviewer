package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ListView;

import com.google.firebase.database.*;

import java.util.ArrayList;

public class PerformanceAnalyticsActivity extends AppCompatActivity {

    ListView analyticsList;
    DatabaseReference statsRef;
    ArrayList<StudentStats> statsList = new ArrayList<>();
    StudentStatsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_performance_analytics);

        analyticsList = findViewById(R.id.analyticsList);

        adapter = new StudentStatsAdapter(this, statsList);
        analyticsList.setAdapter(adapter);

        statsRef = FirebaseDatabase.getInstance().getReference("UserStats");

        loadAllStudentStats();
    }

    private void loadAllStudentStats() {
        statsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                statsList.clear();

                for (DataSnapshot userSnap : snapshot.getChildren()) {

                    String email = userSnap.child("email").getValue(String.class);

                    int total = userSnap.child("totalAnswered").getValue(Integer.class) == null ? 0 :
                            userSnap.child("totalAnswered").getValue(Integer.class);

                    int correct = userSnap.child("correctAnswers").getValue(Integer.class) == null ? 0 :
                            userSnap.child("correctAnswers").getValue(Integer.class);

                    int quizzes = userSnap.child("quizzesTaken").getValue(Integer.class) == null ? 0 :
                            userSnap.child("quizzesTaken").getValue(Integer.class);

                    double avgScore = userSnap.child("averageScore").getValue(Double.class) == null ? 0 :
                            userSnap.child("averageScore").getValue(Double.class);

                    double accuracy = total > 0 ? (correct * 100.0 / total) : 0;

                    statsList.add(new StudentStats(email, total, correct, accuracy, quizzes, avgScore));
                }

                adapter.notifyDataSetChanged();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // Data model for student stats
    public static class StudentStats {
        public String email;
        public int totalAnswered, correctAnswers, quizzesTaken;
        public double accuracy, avgScore;

        public StudentStats() {}

        public StudentStats(String email, int totalAnswered, int correctAnswers,
                            double accuracy, int quizzesTaken, double avgScore) {

            this.email = email;
            this.totalAnswered = totalAnswered;
            this.correctAnswers = correctAnswers;
            this.accuracy = accuracy;
            this.quizzesTaken = quizzesTaken;
            this.avgScore = avgScore;
        }
    }
}
