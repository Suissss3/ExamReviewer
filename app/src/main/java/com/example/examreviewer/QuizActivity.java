package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.*;

public class QuizActivity extends AppCompatActivity {

    TextView questionText, timerText;
    ProgressBar timerProgress;
    RadioGroup optionsGroup;
    RadioButton optionA, optionB, optionC, optionD;
    EditText idAnswerInput;
    Button nextButton;

    DatabaseReference questionsRef;

    List<Question> questionList = new ArrayList<>();
    ArrayList<String> questionIDs = new ArrayList<>();

    ArrayList<String> questionStrings = new ArrayList<>();
    ArrayList<String> correctAnswers = new ArrayList<>();
    ArrayList<String> studentAnswers = new ArrayList<>();

    ArrayList<Boolean> awardedThisQuestion = new ArrayList<>();

    int currentQuestionIndex = 0;
    int score = 0;

    String subject = "";
    String difficulty = "easy";

    CountDownTimer countDownTimer;
    final long QUESTION_TIME_MS = 60_000L;
    ToneGenerator tone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        questionText = findViewById(R.id.questionText);
        timerText = findViewById(R.id.timerText);
        timerProgress = findViewById(R.id.timerProgressBar);

        optionsGroup = findViewById(R.id.optionsGroup);
        optionA = findViewById(R.id.optionA);
        optionB = findViewById(R.id.optionB);
        optionC = findViewById(R.id.optionC);
        optionD = findViewById(R.id.optionD);

        idAnswerInput = findViewById(R.id.idAnswerInput);
        nextButton = findViewById(R.id.nextButton);

        subject = getIntent().getStringExtra("subject");
        String diffFromIntent = getIntent().getStringExtra("difficulty");
        if (diffFromIntent != null && !diffFromIntent.trim().isEmpty()) {
            difficulty = diffFromIntent;
        }

        if (subject == null || subject.trim().isEmpty()) {
            Toast.makeText(this, "Invalid subject!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // IMPORTANT: Do not assume difficulty folder in DB
        questionsRef = FirebaseDatabase.getInstance()
                .getReference("Questions")
                .child(subject);  // load questions directly under subject

        tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
        timerProgress.setMax((int) (QUESTION_TIME_MS / 1000));

        loadQuestions();

        nextButton.setOnClickListener(v -> {
            cancelTimer();
            checkAnswerAndNext();
        });
    }

    private void loadQuestions() {
        questionsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                questionList.clear();
                questionIDs.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Question q = ds.getValue(Question.class);
                    if (q != null) {
                        q.id = ds.getKey();  // <<< ADD THIS LINE

                        if (q.difficulty != null && q.difficulty.equalsIgnoreCase(difficulty)) {
                            questionList.add(q);
                            questionIDs.add(ds.getKey());
                        }
                    }

                }

                if (questionList.isEmpty()) {
                    Toast.makeText(QuizActivity.this,
                            "No " + difficulty + " questions found!",
                            Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }

                long seed = System.nanoTime();
                Collections.shuffle(questionList, new Random(seed));

                // Rebuild questionIDs from shuffled questionList so order aligns
                questionIDs = new ArrayList<>();
                for (Question q : questionList) {
                    questionIDs.add(q.id);
                }

                if (questionList.size() > 10) {
                    questionList = questionList.subList(0, 10);
                    questionIDs = new ArrayList<>(questionIDs.subList(0, 10));
                }

                resetTrackingLists();
                showNextQuestion();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(QuizActivity.this,
                        "Failed to load questions", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resetTrackingLists() {
        currentQuestionIndex = 0;
        score = 0;

        questionStrings.clear();
        studentAnswers.clear();
        correctAnswers.clear();
        awardedThisQuestion.clear();

        for (int i = 0; i < questionList.size(); i++) {
            awardedThisQuestion.add(false);
        }
    }

    private void showNextQuestion() {
        if (currentQuestionIndex >= questionList.size()) {
            finishQuiz();
            return;
        }

        Question q = questionList.get(currentQuestionIndex);

        questionText.setText(q.question);
        questionStrings.add(q.question);
        correctAnswers.add(q.answer);

        optionsGroup.clearCheck();
        idAnswerInput.setText("");

        if ("mcq".equalsIgnoreCase(q.type)) {

            optionsGroup.setVisibility(android.view.View.VISIBLE);
            idAnswerInput.setVisibility(android.view.View.GONE);

            optionA.setText("A. " + safeGetOption(q, "A"));
            optionB.setText("B. " + safeGetOption(q, "B"));
            optionC.setText("C. " + safeGetOption(q, "C"));
            optionD.setText("D. " + safeGetOption(q, "D"));

            optionC.setVisibility(android.view.View.VISIBLE);
            optionD.setVisibility(android.view.View.VISIBLE);

        } else if ("tf".equalsIgnoreCase(q.type)) {

            optionsGroup.setVisibility(android.view.View.VISIBLE);
            idAnswerInput.setVisibility(android.view.View.GONE);

            optionA.setText("True");
            optionB.setText("False");

            optionC.setVisibility(android.view.View.GONE);
            optionD.setVisibility(android.view.View.GONE);

        } else {

            optionsGroup.setVisibility(android.view.View.GONE);
            idAnswerInput.setVisibility(android.view.View.VISIBLE);
        }

        startTimer();
    }

    private String safeGetOption(Question q, String key) {
        if (q.options == null) return "";
        String val = q.options.get(key);
        return val == null ? "" : val;
    }

    private void startTimer() {
        cancelTimer();

        int totalSec = (int) (QUESTION_TIME_MS / 1000);
        timerProgress.setProgress(totalSec);
        timerText.setText(totalSec + "s");

        countDownTimer = new CountDownTimer(QUESTION_TIME_MS, 1000) {
            @Override
            public void onTick(long ms) {
                int secLeft = (int) ((ms + 999) / 1000);
                timerProgress.setProgress(secLeft);
                timerText.setText(secLeft + "s");

                if (secLeft <= 10) {
                    tone.startTone(ToneGenerator.TONE_PROP_BEEP, 150);
                }
            }

            @Override
            public void onFinish() {
                timerProgress.setProgress(0);
                timerText.setText("0s");
                tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500);

                // Add empty answer for timeout to preserve alignment
                studentAnswers.add("");
                currentQuestionIndex++;
                showNextQuestion();
            }
        }.start();
    }

    private void cancelTimer() {
        if (countDownTimer != null) {
            try { countDownTimer.cancel(); } catch (Exception ignored) {}
            countDownTimer = null;
        }
    }

    private void checkAnswerAndNext() {
        Question q = questionList.get(currentQuestionIndex);
        String selected = "";

        if ("mcq".equalsIgnoreCase(q.type) || "tf".equalsIgnoreCase(q.type)) {
            int checked = optionsGroup.getCheckedRadioButtonId();

            if (checked == R.id.optionA)
                selected = q.type.equalsIgnoreCase("tf") ? "True" : "A";
            else if (checked == R.id.optionB)
                selected = q.type.equalsIgnoreCase("tf") ? "False" : "B";
            else if (checked == R.id.optionC)
                selected = "C";
            else if (checked == R.id.optionD)
                selected = "D";
        } else {
            selected = idAnswerInput.getText().toString().trim();
        }

        // ⭐ FIX: Always store the answer in the correct index
        if (studentAnswers.size() > currentQuestionIndex) {
            studentAnswers.set(currentQuestionIndex, selected);
        } else {
            studentAnswers.add(selected);
        }

        // ⭐ FIX: Score based on aligned answers, never decreases
        if (!awardedThisQuestion.get(currentQuestionIndex)) {
            if (!selected.isEmpty() && selected.equalsIgnoreCase(q.answer)) {
                score++;
                awardedThisQuestion.set(currentQuestionIndex, true);
            }
        }

        currentQuestionIndex++;
        showNextQuestion();
    }


    private void finishQuiz() {
        cancelTimer();

        // Ensure current user exists
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "User not signed in", Toast.LENGTH_SHORT).show();
            return;
        }

        // Ensure studentAnswers list matches number of questions to avoid indexing issues later
        while (studentAnswers.size() < questionList.size()) {
            studentAnswers.add(""); // unanswered
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseDatabase.getInstance().getReference("Users")
                .child(uid)
                .child("scores")
                .child(subject)
                .setValue(score);

        DatabaseReference historyRef = FirebaseDatabase.getInstance()
                .getReference("History")
                .child(uid);
        String id = historyRef.push().getKey();
        HistoryModel history = new HistoryModel(
                id, score, questionList.size(),
                System.currentTimeMillis(), subject);
        historyRef.child(id).setValue(history);

        saveToLeaderboard(score);

        HashMap<String, Integer> difficultyStats = new HashMap<>();
        difficultyStats.put(difficulty, questionList.size());
        updateUserStats(score, questionList.size(), difficultyStats);

        checkAndAwardBadges(score, questionList.size());

        Intent intent = new Intent(QuizActivity.this, ResultsActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questionList.size());
        intent.putStringArrayListExtra("questions", questionStrings);
        intent.putStringArrayListExtra("correctAnswers", correctAnswers);
        intent.putStringArrayListExtra("studentAnswers", studentAnswers);

        startActivity(intent);
        finish();
    }

    private void saveToLeaderboard(int scoreFromQuiz) {

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("Leaderboard")
                .child(uid);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                // Get previous totalScore safely
                int totalScore = snapshot.child("totalScore").getValue(Integer.class) == null ?
                        0 : snapshot.child("totalScore").getValue(Integer.class);

                // Load previous correctQuestions into a HashSet (fast lookup, avoids format issues)
                HashSet<String> correctBefore = new HashSet<>();

                if (snapshot.child("correctQuestions").exists()) {
                    for (DataSnapshot s : snapshot.child("correctQuestions").getChildren()) {
                        if (s.getValue(Boolean.class) != null && s.getValue(Boolean.class)) {
                            correctBefore.add(s.getKey());
                        }
                    }
                }

                // Count newly answered correct questions by ID
                int newPoints = 0;

                for (int i = 0; i < questionList.size(); i++) {

                    Question q = questionList.get(i);
                    if (q == null || q.id == null) continue;

                    String qID = q.id;

                    // User answered correctly this session AND
                    // this question was never counted before
                    if (awardedThisQuestion.get(i)) {

                        if (!correctBefore.contains(qID)) {

                            newPoints++;

                            // Store this question as newly correct
                            ref.child("correctQuestions").child(qID).setValue(true);

                            // Add to HashSet so no duplicates next quizzes
                            correctBefore.add(qID);
                        }
                    }
                }

                // Add only new points, not whole quiz score
                int updatedTotal = totalScore + newPoints;

                HashMap<String, Object> update = new HashMap<>();
                update.put("email", email);
                update.put("totalScore", updatedTotal);

                ref.updateChildren(update);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }


    private void updateUserStats(int score, int totalQuestions, HashMap<String, Integer> difficultyCount) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("UserStats").child(uid);

        ref.get().addOnSuccessListener(snapshot -> {
            int previousQuizzes = snapshot.child("quizzesTaken").getValue(Integer.class) == null ? 0 :
                    snapshot.child("quizzesTaken").getValue(Integer.class);
            int previousTotalAnswered = snapshot.child("totalAnswered").getValue(Integer.class) == null ? 0 :
                    snapshot.child("totalAnswered").getValue(Integer.class);
            int previousCorrect = snapshot.child("correctAnswers").getValue(Integer.class) == null ? 0 :
                    snapshot.child("correctAnswers").getValue(Integer.class);

            int newCorrect = score;
            int newTotal = previousTotalAnswered + totalQuestions;
            int newCorrectTotal = previousCorrect + newCorrect;
            int newQuizzesTaken = previousQuizzes + 1;

            double newAverage = (double) newCorrectTotal / newTotal * 100.0;

            ref.child("totalAnswered").setValue(newTotal);
            ref.child("correctAnswers").setValue(newCorrectTotal);
            ref.child("quizzesTaken").setValue(newQuizzesTaken);
            ref.child("lastScore").setValue(score);
            ref.child("averageScore").setValue(newAverage);

            ref.child("difficultyStats").setValue(difficultyCount);
        });
    }

    private void checkAndAwardBadges(int score, int total) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference badgeRef = FirebaseDatabase.getInstance()
                .getReference("Users")
                .child(uid)
                .child("badges");

        badgeRef.child("first_quiz").setValue(true);
        if (score >= (total * 0.8)) {
            badgeRef.child("score_80_plus").setValue(true);
        }
        if (score == total) {
            badgeRef.child("perfect_score").setValue(true);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelTimer();
        try { tone.release(); } catch (Exception ignored) {}
    }
}
