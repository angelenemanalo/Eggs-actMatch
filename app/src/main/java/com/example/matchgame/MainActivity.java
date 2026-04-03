package com.example.matchgame;
import com.example.matchgame.R;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button playButton, scoreButton, optionButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playButton = findViewById(R.id.playButton);
        scoreButton = findViewById(R.id.scoreButton);
        optionButton = findViewById(R.id.optionButton);

        playButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DifficultySelection.class);
            startActivity(intent);
        });

        scoreButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LeaderboardActivity.class);
            startActivity(intent);
        });

        optionButton.setOnClickListener(v ->
                Toast.makeText(this, "Options clicked", Toast.LENGTH_SHORT).show());
    }
}