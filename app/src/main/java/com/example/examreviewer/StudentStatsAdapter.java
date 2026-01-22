package com.example.examreviewer;

import android.content.Context;
import android.view.*;
import android.widget.*;

import java.util.ArrayList;

public class StudentStatsAdapter extends BaseAdapter {

    Context context;
    ArrayList<PerformanceAnalyticsActivity.StudentStats> list;
    LayoutInflater inflater;

    public StudentStatsAdapter(Context context, ArrayList<PerformanceAnalyticsActivity.StudentStats> list) {
        this.context = context;
        this.list = list;
        inflater = LayoutInflater.from(context);
    }

    @Override public int getCount() { return list.size(); }
    @Override public Object getItem(int i) { return list.get(i); }
    @Override public long getItemId(int i) { return i; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View v = inflater.inflate(R.layout.analytics_item, null);

        TextView emailText = v.findViewById(R.id.emailText);
        TextView correctText = v.findViewById(R.id.correctText);
        TextView accuracyText = v.findViewById(R.id.accuracyText);
        TextView quizzesText = v.findViewById(R.id.quizzesText);
        TextView avgScoreText = v.findViewById(R.id.avgScoreText);

        PerformanceAnalyticsActivity.StudentStats s = list.get(position);

        emailText.setText(s.email);
        correctText.setText("Correct: " + s.correctAnswers + "/" + s.totalAnswered);
        accuracyText.setText("Accuracy: " + String.format("%.1f", s.accuracy) + "%");
        quizzesText.setText("Quizzes: " + s.quizzesTaken);
        avgScoreText.setText("Avg Score: " + String.format("%.1f", s.avgScore) + "%");

        return v;
    }
}
