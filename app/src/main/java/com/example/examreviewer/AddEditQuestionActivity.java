package com.example.examreviewer;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class AddEditQuestionActivity extends AppCompatActivity {

    EditText questionBox, answerBox, difficultyBox;
    EditText optA, optB, optC, optD;
    Spinner typeSpinner;

    String subject;
    String id = null;

    Question existingQuestion;

    DatabaseReference subjectRef;

    LinearLayout mcqLayout;      // <-- container for options A–D
    LinearLayout tfLayout;       // <-- container for True/False choices

    Spinner tfSpinner;           // <-- TF selector (TRUE or FALSE)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_question);

        subject = getIntent().getStringExtra("subject");
        id = getIntent().getStringExtra("id");
        existingQuestion = (Question) getIntent().getSerializableExtra("questionObj");

        subjectRef = FirebaseDatabase.getInstance()
                .getReference("Questions")
                .child(subject);

        questionBox = findViewById(R.id.questionBox);
        answerBox = findViewById(R.id.answerBox);
        difficultyBox = findViewById(R.id.difficultyBox);

        optA = findViewById(R.id.optionA);
        optB = findViewById(R.id.optionB);
        optC = findViewById(R.id.optionC);
        optD = findViewById(R.id.optionD);

        typeSpinner = findViewById(R.id.typeSpinner);

        mcqLayout = findViewById(R.id.mcqLayout);
        tfLayout = findViewById(R.id.tfLayout);
        tfSpinner = findViewById(R.id.tfSpinner);

        setupSpinners();
        loadExistingData();

        Button saveBtn = findViewById(R.id.saveBtn);
        saveBtn.setOnClickListener(v -> saveQuestion());
    }

    private void setupSpinners() {
        // FIXED: Spinner now has dropdown items
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"MCQ", "TF", "Identification"}
        );
        typeSpinner.setAdapter(typeAdapter);

        ArrayAdapter<String> tfAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"True", "False"}
        );
        tfSpinner.setAdapter(tfAdapter);

        // SHOW/HIDE options based on selected type
        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String type = typeSpinner.getSelectedItem().toString().toLowerCase();

                if (type.equals("mcq")) {
                    mcqLayout.setVisibility(View.VISIBLE);
                    tfLayout.setVisibility(View.GONE);
                    answerBox.setVisibility(View.VISIBLE);
                }
                else if (type.equals("tf")) {
                    mcqLayout.setVisibility(View.GONE);
                    tfLayout.setVisibility(View.VISIBLE);
                    answerBox.setVisibility(View.GONE);
                }
                else {  // identification
                    mcqLayout.setVisibility(View.GONE);
                    tfLayout.setVisibility(View.GONE);
                    answerBox.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadExistingData() {
        if (existingQuestion == null) return;

        questionBox.setText(existingQuestion.question);
        answerBox.setText(existingQuestion.answer);
        difficultyBox.setText(existingQuestion.difficulty);

        if (existingQuestion.type.equals("mcq")) typeSpinner.setSelection(0);
        else if (existingQuestion.type.equals("tf")) typeSpinner.setSelection(1);
        else typeSpinner.setSelection(2);

        if (existingQuestion.options != null) {
            optA.setText(existingQuestion.options.get("A"));
            optB.setText(existingQuestion.options.get("B"));
            optC.setText(existingQuestion.options.get("C"));
            optD.setText(existingQuestion.options.get("D"));
        }
    }

    private void saveQuestion() {

        String question = questionBox.getText().toString();
        String difficulty = difficultyBox.getText().toString();
        String type = typeSpinner.getSelectedItem().toString().toLowerCase();

        String answer;
        HashMap<String, String> options = new HashMap<>();

        if (type.equals("mcq")) {
            answer = answerBox.getText().toString();
            options.put("A", optA.getText().toString());
            options.put("B", optB.getText().toString());
            options.put("C", optC.getText().toString());
            options.put("D", optD.getText().toString());
        }
        else if (type.equals("tf")) {
            answer = tfSpinner.getSelectedItem().toString();
            options.put("A", "True");
            options.put("B", "False");
        }
        else {  // identification
            answer = answerBox.getText().toString();
            options = null;
        }

        Question q = new Question(question, type, answer, difficulty, options);

        if (id == null) subjectRef.push().setValue(q);
        else subjectRef.child(id).setValue(q);

        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}
