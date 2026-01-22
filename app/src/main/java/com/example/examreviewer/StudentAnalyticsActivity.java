package com.example.examreviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class StudentAnalyticsActivity extends AppCompatActivity {

    ListView analyticsList;
    DatabaseReference usersRef;
    ArrayList<String> analyticsData = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_analytics);

        analyticsList = findViewById(R.id.analyticsList);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, analyticsData);
        analyticsList.setAdapter(adapter);

        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        loadAnalytics();
    }

    private void loadAnalytics() {
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                analyticsData.clear();
                for(DataSnapshot ds : snapshot.getChildren()) {
                    String email = ds.child("email").getValue(String.class);
                    StringBuilder sb = new StringBuilder();
                    sb.append(email).append(" - ");
                    for(DataSnapshot scoreSnap : ds.child("scores").getChildren()) {
                        String subject = scoreSnap.getKey();
                        Long score = scoreSnap.getValue(Long.class);
                        sb.append(subject).append(": ").append(score).append("  ");
                    }
                    analyticsData.add(sb.toString());
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }
}
