package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class AdminQuestionListActivity extends AppCompatActivity {

    ListView questionList;
    ArrayList<Question> questions = new ArrayList<>();
    ArrayList<String> questionTexts = new ArrayList<>();

    ArrayAdapter<String> adapter;

    DatabaseReference subjectRef;

    String subject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_question_list);

        subject = getIntent().getStringExtra("subject");

        questionList = findViewById(R.id.questionList);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, questionTexts);
        questionList.setAdapter(adapter);

        subjectRef = FirebaseDatabase.getInstance().getReference("Questions").child(subject);

        loadQuestions();

        // Add button
        findViewById(R.id.addQuestionBtn).setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditQuestionActivity.class);
            i.putExtra("subject", subject);
            startActivity(i);
        });

        // Click to edit
        questionList.setOnItemClickListener((parent, view, pos, id) -> {
            Question q = questions.get(pos);
            Intent i = new Intent(this, AddEditQuestionActivity.class);
            i.putExtra("subject", subject);
            i.putExtra("id", q.id); // Firebase key
            i.putExtra("questionObj", q);
            startActivity(i);
        });

        // Long press to delete
        questionList.setOnItemLongClickListener((parent, view, pos, id) -> {
            Question q = questions.get(pos);

            subjectRef.child(q.id).removeValue();

            Toast.makeText(this, "Question deleted", Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    private void loadQuestions() {
        subjectRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                questions.clear();
                questionTexts.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Question q = ds.getValue(Question.class);
                    if (q != null) {
                        q.id = ds.getKey();
                        questions.add(q);
                        questionTexts.add(q.question);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
