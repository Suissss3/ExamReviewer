package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class ResultsActivity extends AppCompatActivity {

    TextView scoreText;
    ListView resultsListView;

    ArrayList<String> questions;
    ArrayList<String> correctAnswers;
    ArrayList<String> studentAnswers;

    int score, total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        scoreText = findViewById(R.id.scoreText);
        resultsListView = findViewById(R.id.resultsListView);

        // Receive data
        score = getIntent().getIntExtra("score", 0);
        total = getIntent().getIntExtra("total", 0);

        questions = getIntent().getStringArrayListExtra("questions");
        correctAnswers = getIntent().getStringArrayListExtra("correctAnswers");
        studentAnswers = getIntent().getStringArrayListExtra("studentAnswers");

        // Prevent null crashes
        if (questions == null) questions = new ArrayList<>();
        if (correctAnswers == null) correctAnswers = new ArrayList<>();
        if (studentAnswers == null) studentAnswers = new ArrayList<>();

        int minSize = Math.min(questions.size(),
                Math.min(correctAnswers.size(), studentAnswers.size()));

        while (questions.size() > minSize) questions.remove(questions.size() - 1);
        while (correctAnswers.size() > minSize) correctAnswers.remove(correctAnswers.size() - 1);
        while (studentAnswers.size() > minSize) studentAnswers.remove(studentAnswers.size() - 1);

        scoreText.setText("Score: " + score + " / " + total);

        ResultsAdapter adapter = new ResultsAdapter();
        resultsListView.setAdapter(adapter);


        updateStudentStats(score, total);
    }


    private void updateStudentStats(int correct, int total) {

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("UserStats")
                .child(uid);

        ref.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {

                Integer totalAnswered = currentData.child("totalAnswered").getValue(Integer.class);
                Integer correctAnswers = currentData.child("correctAnswers").getValue(Integer.class);
                Integer quizzesTaken = currentData.child("quizzesTaken").getValue(Integer.class);
                Double averageScore = currentData.child("averageScore").getValue(Double.class);

                if (totalAnswered == null) totalAnswered = 0;
                if (correctAnswers == null) correctAnswers = 0;
                if (quizzesTaken == null) quizzesTaken = 0;
                if (averageScore == null) averageScore = 0.0;

                // Add new quiz results
                totalAnswered += total;
                correctAnswers += correct;
                quizzesTaken += 1;

                // Compute score %
                double lastScorePercent = (correct * 100.0) / total;
                averageScore = ((averageScore * (quizzesTaken - 1)) + lastScorePercent) / quizzesTaken;

                // Save
                currentData.child("email").setValue(email);
                currentData.child("totalAnswered").setValue(totalAnswered);
                currentData.child("correctAnswers").setValue(correctAnswers);
                currentData.child("quizzesTaken").setValue(quizzesTaken);
                currentData.child("averageScore").setValue(averageScore);

                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) { }
        });
    }



    class ResultsAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return questions.size();
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int pos, View view, android.view.ViewGroup parent) {

            view = getLayoutInflater().inflate(R.layout.result_item, null);

            TextView qText = view.findViewById(R.id.qText);
            TextView userAnsText = view.findViewById(R.id.userAnsText);
            TextView correctAnsText = view.findViewById(R.id.correctAnsText);

            qText.setText("Q: " + questions.get(pos));

            String userAns = studentAnswers.get(pos);
            String correctAns = correctAnswers.get(pos);

            if (userAns == null) userAns = "";
            if (correctAns == null) correctAns = "";

            userAnsText.setText("Your Answer: " + (userAns.isEmpty() ? "No Answer" : userAns));
            correctAnsText.setText("Correct Answer: " + correctAns);

            // Color answers
            if (userAns.equalsIgnoreCase(correctAns)) {
                userAnsText.setTextColor(Color.parseColor("#2ECC71")); // green
            } else {
                userAnsText.setTextColor(Color.parseColor("#E74C3C")); // red
            }

            return view;
        }
    }
}
