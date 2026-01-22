package com.example.examreviewer;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.google.firebase.auth.FirebaseAuth;

public class AdminPanelActivity extends AppCompatActivity {

    Button addQuestionBtn, manageSubjectsBtn, performanceBtn, logoutBtn;
    Button adminSubjectListBtn; // <-- NEW BUTTON

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);

        // Buttons
        addQuestionBtn = findViewById(R.id.addQuestionBtn);
        manageSubjectsBtn = findViewById(R.id.manageSubjectsBtn);
        performanceBtn = findViewById(R.id.performanceBtn);
        logoutBtn = findViewById(R.id.logoutBtn);

        adminSubjectListBtn = findViewById(R.id.adminSubjectListBtn); // <-- NEW BUTTON

        // OPEN ADD QUESTION
        addQuestionBtn.setOnClickListener(v ->
                startActivity(new Intent(AdminPanelActivity.this, AddQuestionActivity.class)));

        // OPEN MANAGE SUBJECTS
        manageSubjectsBtn.setOnClickListener(v ->
                startActivity(new Intent(AdminPanelActivity.this, ManageSubjectsActivity.class)));

        // OPEN PERFORMANCE ANALYTICS
        performanceBtn.setOnClickListener(v ->
                startActivity(new Intent(AdminPanelActivity.this, PerformanceAnalyticsActivity.class)));

        // OPEN SUBJECT LIST (ADMIN)
        adminSubjectListBtn.setOnClickListener(v ->
                startActivity(new Intent(AdminPanelActivity.this, AdminSubjectListActivity.class)));

        // LOGOUT
        logoutBtn.setOnClickListener(v -> logoutUser());
    }

    private void logoutUser() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(AdminPanelActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
