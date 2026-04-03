package com.example.matchgame;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class LeaderboardActivity extends AppCompatActivity {

    TextView leaderboardText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        leaderboardText = findViewById(R.id.leaderboardText);

        SharedPreferences prefs = getSharedPreferences("GameScores", MODE_PRIVATE);
        String scores = prefs.getString("scores", "No scores yet");

        leaderboardText.setText("Leaderboard:\n\n" + scores);
    }
}