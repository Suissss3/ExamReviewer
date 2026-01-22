package com.example.examreviewer;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView historyList;
    ArrayList<String> displayList = new ArrayList<>();
    ArrayAdapter<String> adapter;

    DatabaseReference historyRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyList = findViewById(R.id.historyList);

        // Use custom layout if you want white text (history_item.xml)
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        historyList.setAdapter(adapter);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        historyRef = FirebaseDatabase.getInstance()
                .getReference("History")
                .child(uid);

        loadHistory();
    }

    void loadHistory() {
        historyRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                displayList.clear();

                ArrayList<HistoryModel> tempList = new ArrayList<>();

                // Collect all history entries
                for (DataSnapshot ds : snapshot.getChildren()) {
                    HistoryModel h = ds.getValue(HistoryModel.class);
                    if (h != null) {
                        tempList.add(h);
                    }
                }

                // Sort by timestamp descending (newest first)
                tempList.sort((h1, h2) -> Long.compare(h2.timestamp, h1.timestamp));

                // Build display strings
                for (HistoryModel h : tempList) {
                    String formattedDate = new SimpleDateFormat(
                            "MMM dd, yyyy  hh:mm a", Locale.getDefault()
                    ).format(new Date(h.timestamp));

                    displayList.add(
                            "Subject: " + h.subject +
                                    "\nScore: " + h.score + " / " + h.total +
                                    "\nDate: " + formattedDate
                    );
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }
}