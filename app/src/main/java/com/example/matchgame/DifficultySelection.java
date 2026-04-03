package com.example.matchgame;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DifficultySelection extends AppCompatActivity {

    Button easyButton, mediumButton, hardButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulty_selection);

        easyButton = findViewById(R.id.easyButton);
        mediumButton = findViewById(R.id.mediumButton);
        hardButton = findViewById(R.id.hardButton);

        easyButton.setOnClickListener(v -> openGame(3, 4));
        mediumButton.setOnClickListener(v -> openGame(4, 5));
        hardButton.setOnClickListener(v -> openGame(6, 6));
    }

    private void openGame(int rows, int cols) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("rows", rows);
        intent.putExtra("cols", cols);
        startActivity(intent);
    }
}