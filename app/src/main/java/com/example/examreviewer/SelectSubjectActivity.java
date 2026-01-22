package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class SelectSubjectActivity extends AppCompatActivity {

    ListView subjectListView;
    ArrayList<String> subjectList = new ArrayList<>(); // displayed (capitalized)
    ArrayAdapter<String> adapter;
    DatabaseReference subjectsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_subject);

        subjectListView = findViewById(R.id.subjectListView);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subjectList);
        subjectListView.setAdapter(adapter);

        subjectsRef = FirebaseDatabase.getInstance().getReference("Subjects");

        loadSubjects();

        subjectListView.setOnItemClickListener((parent, view, position, id) -> {
            String displayed = subjectList.get(position);

            // Convert displayed (Capitalized) → Firebase key (lowercase)
            String subjectLower = displayed.toLowerCase();

            showDifficultyDialog(subjectLower);
        });
    }

    private void loadSubjects() {
        subjectsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                subjectList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String key = ds.getKey();
                    if (key == null) continue;

                    // Display as Capitalized (UI only)
                    subjectList.add(capitalizeWords(key));
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SelectSubjectActivity.this, "Failed to load subjects", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDifficultyDialog(String subjectLower) {
        String[] difficulties = {"Easy", "Medium", "Hard"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Difficulty");
        builder.setItems(difficulties, (dialog, which) -> {
            String selectedDifficulty = difficulties[which];
            Intent intent = new Intent(SelectSubjectActivity.this, QuizActivity.class);
            intent.putExtra("subject", subjectLower); // pass lowercase key
            intent.putExtra("difficulty", selectedDifficulty.toLowerCase());
            startActivity(intent);
        });
        builder.show();
    }

    // Capitalize First Letter of Each Word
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
