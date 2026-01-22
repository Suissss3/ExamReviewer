package com.example.examreviewer;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AddQuestionActivity extends AppCompatActivity {

    EditText questionInput, optionA, optionB, optionC, optionD, correctAnswerInput;
    Spinner subjectSpinner, typeSpinner, difficultySpinner;
    Button uploadBtn;

    DatabaseReference questionsRef, subjectsRef;

    ArrayList<String> subjectList = new ArrayList<>(); // displayed (capitalized)
    ArrayAdapter<String> subjectAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_question);

        questionInput = findViewById(R.id.questionInput);
        optionA = findViewById(R.id.optionA);
        optionB = findViewById(R.id.optionB);
        optionC = findViewById(R.id.optionC);
        optionD = findViewById(R.id.optionD);
        correctAnswerInput = findViewById(R.id.correctAnswerInput);

        subjectSpinner = findViewById(R.id.subjectSpinner);
        typeSpinner = findViewById(R.id.typeSpinner);
        difficultySpinner = findViewById(R.id.difficultySpinner);
        uploadBtn = findViewById(R.id.uploadBtn);

        questionsRef = FirebaseDatabase.getInstance().getReference("Questions");
        subjectsRef = FirebaseDatabase.getInstance().getReference("Subjects");

        subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjectList);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectSpinner.setAdapter(subjectAdapter);

        loadSubjects();

        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedType = typeSpinner.getSelectedItem().toString().toLowerCase();

                if (selectedType.equals("mcq")) {
                    optionA.setVisibility(View.VISIBLE);
                    optionB.setVisibility(View.VISIBLE);
                    optionC.setVisibility(View.VISIBLE);
                    optionD.setVisibility(View.VISIBLE);
                    correctAnswerInput.setVisibility(View.VISIBLE);
                    correctAnswerInput.setHint("Correct Answer (A/B/C/D)");

                } else if (selectedType.equals("tf")) {
                    optionA.setVisibility(View.GONE);
                    optionB.setVisibility(View.GONE);
                    optionC.setVisibility(View.GONE);
                    optionD.setVisibility(View.GONE);
                    correctAnswerInput.setVisibility(View.VISIBLE);
                    correctAnswerInput.setHint("Correct Answer (True/False)");

                } else { // identification
                    optionA.setVisibility(View.GONE);
                    optionB.setVisibility(View.GONE);
                    optionC.setVisibility(View.GONE);
                    optionD.setVisibility(View.GONE);
                    correctAnswerInput.setVisibility(View.VISIBLE);
                    correctAnswerInput.setHint("Correct Answer");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        uploadBtn.setOnClickListener(v -> uploadQuestion());
    }

    private void loadSubjects() {
        subjectsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                subjectList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String key = ds.getKey();
                    if (key == null) continue;
                    subjectList.add(capitalizeWords(key)); // display formatted
                }
                subjectAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(AddQuestionActivity.this, "Failed to load subjects", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadQuestion() {
        String displayed = (String) subjectSpinner.getSelectedItem();
        if (displayed == null) {
            Toast.makeText(this, "Please select a subject", Toast.LENGTH_SHORT).show();
            return;
        }
        String subjectLower = displayed.toLowerCase(); // persist lowercase only

        String type = typeSpinner.getSelectedItem().toString().toLowerCase();
        String difficulty = difficultySpinner.getSelectedItem().toString();
        String questionText = questionInput.getText().toString().trim();
        String answer = correctAnswerInput.getText().toString().trim();

        if (questionText.isEmpty() || answer.isEmpty()) {
            Toast.makeText(this, "Question and answer required", Toast.LENGTH_SHORT).show();
            return;
        }

        // Ensure subject exists in Subjects node (lowercase)
        subjectsRef.child(subjectLower).setValue(true);

        String questionId = questionsRef.child(subjectLower).push().getKey();

        Map<String, Object> questionMap = new HashMap<>();
        questionMap.put("question", questionText);
        questionMap.put("type", type);
        questionMap.put("difficulty", difficulty);
        questionMap.put("answer", answer);

        if (type.equals("mcq")) {
            Map<String, String> options = new HashMap<>();
            options.put("A", optionA.getText().toString().trim());
            options.put("B", optionB.getText().toString().trim());
            options.put("C", optionC.getText().toString().trim());
            options.put("D", optionD.getText().toString().trim());
            questionMap.put("options", options);
        }

        if (questionId != null) {
            questionsRef.child(subjectLower).child(questionId).setValue(questionMap)
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Question added", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } else {
            Toast.makeText(this, "Failed to create question id", Toast.LENGTH_SHORT).show();
        }

        questionInput.setText("");
        optionA.setText(""); optionB.setText("");
        optionC.setText(""); optionD.setText("");
        correctAnswerInput.setText("");
    }

    // Capitalize every word for display
    private String capitalizeWords(String text) {
        if (text == null) return "";
        String[] words = text.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.length() > 0) {
                sb.append(Character.toUpperCase(w.charAt(0)))
                        .append(w.substring(1).toLowerCase())
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }
}
