package com.example.examreviewer;

import android.content.Context;
import android.view.*;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.*;

import java.util.ArrayList;

public class LeaderboardAdapter extends BaseAdapter {

    Context context;
    ArrayList<LeaderboardActivity.UserScore> users;
    LayoutInflater inflater;

    public LeaderboardAdapter(Context context, ArrayList<LeaderboardActivity.UserScore> users) {
        this.context = context;
        this.users = users;
        inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return users.size();
    }

    @Override
    public Object getItem(int i) {
        return users.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View v = inflater.inflate(R.layout.leaderboard_item, null);

        ImageView medalImage = v.findViewById(R.id.medalImage);
        TextView medalNumber = v.findViewById(R.id.medalNumber);
        TextView rankText = v.findViewById(R.id.rankText);
        TextView nameText = v.findViewById(R.id.nameText);
        TextView scoreText = v.findViewById(R.id.scoreText);

        // Animations
        Animation fadeAnim = AnimationUtils.loadAnimation(context, R.anim.fade_in);
        v.startAnimation(fadeAnim);

        Animation glow = AnimationUtils.loadAnimation(context, R.anim.glow);
        medalImage.startAnimation(glow);

        LeaderboardActivity.UserScore user = users.get(position);

        int rank = position + 1;

        rankText.setText("#" + rank);

        // Show user email
        nameText.setText(user.email);

        // Show total score
        scoreText.setText("Score: " + user.totalScore);

        // Medals
        if (rank == 1) {
            medalImage.setBackgroundResource(R.drawable.gold_medal);
            medalNumber.setText("1");
        }
        else if (rank == 2) {
            medalImage.setBackgroundResource(R.drawable.silver_medal);
            medalNumber.setText("2");
        }
        else if (rank == 3) {
            medalImage.setBackgroundResource(R.drawable.bronze_medal);
            medalNumber.setText("3");
        }
        else {
            medalImage.setBackgroundResource(R.drawable.default_medal);
            medalNumber.setText(String.valueOf(rank));
        }

        return v;
    }
}
