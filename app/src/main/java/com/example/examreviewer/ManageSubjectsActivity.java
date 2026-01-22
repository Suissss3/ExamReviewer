package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;

import com.google.firebase.database.*;

import java.util.ArrayList;

public class ManageSubjectsActivity extends AppCompatActivity {

    ListView subjectListView;
    Button addSubjectBtn;
    ArrayList<String> subjectList = new ArrayList<>(); // displayed
    ArrayAdapter<String> adapter;
    DatabaseReference subjectsRef, questionsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_subjects);

        subjectListView = findViewById(R.id.subjectListView);
        addSubjectBtn = findViewById(R.id.addSubjectBtn);

        subjectsRef = FirebaseDatabase.getInstance().getReference("Subjects");
        questionsRef = FirebaseDatabase.getInstance().getReference("Questions");

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subjectList);
        subjectListView.setAdapter(adapter);

        loadSubjects();

        addSubjectBtn.setOnClickListener(v -> showAddSubjectDialog());

        subjectListView.setOnItemLongClickListener((parent, view, position, id) -> {
            String displayed = subjectList.get(position);
            String subjectLower = displayed.toLowerCase();
            showEditDeleteDialog(subjectLower);
            return true;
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
                    subjectList.add(capitalizeWords(key));
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ManageSubjectsActivity.this, "Failed to load subjects", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddSubjectDialog() {
        EditText input = new EditText(this);
        input.setHint("Enter subject name");

        new AlertDialog.Builder(this)
                .setTitle("Add Subject")
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    if (raw.isEmpty()) return;
                    String lower = raw.toLowerCase();

                    // prevent duplicates by checking node
                    subjectsRef.child(lower).get().addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult().exists()) {
                            Toast.makeText(this, "Subject already exists", Toast.LENGTH_SHORT).show();
                        } else {
                            subjectsRef.child(lower).setValue(true);
                            Toast.makeText(this, "Subject added", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditDeleteDialog(String subjectLower) {
        String[] options = {"Rename Subject", "Delete Subject"};

        new AlertDialog.Builder(this)
                .setTitle(capitalizeWords(subjectLower))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) showRenameDialog(subjectLower);
                    else showDeleteDialog(subjectLower);
                })
                .show();
    }

    private void showRenameDialog(String oldLower) {
        EditText input = new EditText(this);
        input.setText(capitalizeWords(oldLower));

        new AlertDialog.Builder(this)
                .setTitle("Rename Subject")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    if (raw.isEmpty()) return;
                    String newLower = raw.toLowerCase();
                    if (newLower.equals(oldLower)) return;

                    // prevent duplicates
                    subjectsRef.child(newLower).get().addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult().exists()) {
                            Toast.makeText(this, "Subject already exists", Toast.LENGTH_SHORT).show();
                        } else {
                            // copy Subjects node value (if any) and remove old
                            subjectsRef.child(oldLower).get().addOnSuccessListener(data -> {
                                subjectsRef.child(newLower).setValue(data.getValue());
                                subjectsRef.child(oldLower).removeValue();

                                // copy Questions data
                                questionsRef.child(oldLower).get().addOnSuccessListener(qData -> {
                                    questionsRef.child(newLower).setValue(qData.getValue());
                                    questionsRef.child(oldLower).removeValue();
                                });

                                Toast.makeText(this, "Subject renamed", Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteDialog(String subjectLower) {
        new AlertDialog.Builder(this)
                .setTitle("Delete " + capitalizeWords(subjectLower) + "?")
                .setMessage("This will delete the subject and all questions inside it.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    subjectsRef.child(subjectLower).removeValue();
                    questionsRef.child(subjectLower).removeValue();
                    Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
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
