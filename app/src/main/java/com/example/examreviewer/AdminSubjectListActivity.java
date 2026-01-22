package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import com.google.firebase.database.*;

import java.util.ArrayList;

public class AdminSubjectListActivity extends AppCompatActivity {

    ListView subjectList;
    ArrayList<String> subjects = new ArrayList<>();
    ArrayAdapter<String> adapter;

    DatabaseReference questionsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_subject_list);

        subjectList = findViewById(R.id.subjectList);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subjects);
        subjectList.setAdapter(adapter);

        questionsRef = FirebaseDatabase.getInstance().getReference("Questions");

        loadSubjects();

        subjectList.setOnItemClickListener((parent, view, position, id) -> {
            String subject = subjects.get(position);
            Intent intent = new Intent(this, AdminQuestionListActivity.class);
            intent.putExtra("subject", subject);
            startActivity(intent);
        });
    }

    private void loadSubjects() {
        questionsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                subjects.clear();
                for (DataSnapshot s : snapshot.getChildren()) {
                    subjects.add(s.getKey());
                }
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
