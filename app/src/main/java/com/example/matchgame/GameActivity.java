package com.example.matchgame;

import android.os.Bundle;
import android.os.Handler;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.os.CountDownTimer;
import android.content.SharedPreferences;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class GameActivity extends AppCompatActivity {
    int rows, cols;
    int matchedPairs = 0;
    int totalPairs;
    int timeLeft = 60000; // 60 seconds (milliseconds)
    int currentScore = 0;
    int comboStreak = 0;
    boolean isBusy = false;
    boolean isPaused = false;
    long timeRemaining;
    long lastMatchTime = 0;

    GridLayout gameGrid;
    TextView timerText;
    CountDownTimer timer;
    TextView scoreText;

    Button firstCard = null;
    Button secondCard = null;
    Button pauseButton;

    ArrayList<String> cardValues = new ArrayList<>();

    Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gameGrid = findViewById(R.id.gameGrid);
        timerText = findViewById(R.id.timerText);
        pauseButton = findViewById(R.id.pauseButton);
        scoreText = findViewById(R.id.scoreText);

        rows = getIntent().getIntExtra("rows", 3);
        cols = getIntent().getIntExtra("cols", 4);
        totalPairs = (rows * cols) / 2;

        gameGrid.setColumnCount(cols);
        pauseButton.setOnClickListener(v -> {
            if (!isPaused) {
                pauseGame();
            }
        });

        setupCards();
        generateCards();
        startTimer();
    }

    private void setupCards() {
        int totalCards = rows * cols;

        // Create pairs (A, B, C...)
        for (int i = 0; i < totalCards / 2; i++) {
            String value = String.valueOf((char) ('A' + i));
            cardValues.add(value);
            cardValues.add(value);
        }

        // Shuffle cards
        Collections.shuffle(cardValues);
    }

    private void generateCards() {
        for (int i = 0; i < cardValues.size(); i++) {

            Button card = new Button(this);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);

            card.setLayoutParams(params);
            card.setText("?");
            card.setMinimumHeight(200);

            String value = cardValues.get(i);

            card.setOnClickListener(v -> onCardClick(card, value));

            gameGrid.addView(card);
        }
    }

    private void startTimer() {
        timer = new CountDownTimer(timeLeft, 1000) {

            public void onTick(long millisUntilFinished) {
                timeRemaining = millisUntilFinished;
                int seconds = (int) (millisUntilFinished / 1000);
                timerText.setText("Time: " + seconds);
            }

            public void onFinish() {
                showGameOver();
            }

        }.start();
    }

    private void onCardClick(Button card, String value) {

        if (isBusy || card.getText().toString().equals(value)) return;

        card.setText(value);

        if (firstCard == null) {
            firstCard = card;
        } else if (secondCard == null) {
            secondCard = card;
            checkMatch();
        }
    }

    private void checkMatch() {
        isBusy = true;

        String val1 = firstCard.getText().toString();
        String val2 = secondCard.getText().toString();

        if (val1.equals(val2)) {
            long currentTime = System.currentTimeMillis();

            // base random points
            int points = random.nextInt(8) + 8;

            // BONUS: fast match (within 2 seconds)
            if (currentTime - lastMatchTime < 2000) {
                points += 5;
            }

            // BONUS: combo streak
            comboStreak++;
            points += comboStreak * 2;

            lastMatchTime = currentTime;

            currentScore += points;
            scoreText.setText("Score: " + currentScore);

            showFloatingText("+" + points);

            matchedPairs++;

            firstCard = null;
            secondCard = null;
            isBusy = false;

            checkWin();

        } else {
            comboStreak = 0;

            // Not match → flip back after delay
            new Handler().postDelayed(() -> {
                firstCard.setText("?");
                secondCard.setText("?");

                firstCard = null;
                secondCard = null;
                isBusy = false;

            }, 800);
        }
    }

    private void pauseGame() {
        isPaused = true;
        timer.cancel();

        new android.app.AlertDialog.Builder(this)
                .setTitle("Game Paused")
                .setMessage("What do you want to do?")
                .setCancelable(false)
                .setPositiveButton("Resume", (dialog, which) -> resumeGame())
                .setNegativeButton("Quit", (dialog, which) -> finish())
                .show();
    }

    private void resumeGame() {
        isPaused = false;
        timeLeft = (int) timeRemaining;
        startTimer();
    }

    private void checkWin() {
        if (matchedPairs == totalPairs) {

            timer.cancel();

            saveScore();

            new android.app.AlertDialog.Builder(this)
                    .setTitle("You Win!")
                    .setMessage("Congratulations! You matched all cards!\nScore: " + currentScore)
                    .setCancelable(false)
                    .setPositiveButton("OK", (dialog, which) -> finish())
                    .show();
        }
    }

    private void showGameOver() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Time's Up!")
                .setMessage("You ran out of time!\nScore: " + currentScore)
                .setCancelable(false)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .show();
    }

    private void saveScore() {
        SharedPreferences prefs = getSharedPreferences("GameScores", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        int score = (int) (timeRemaining / 1000); // remaining time = score

        String existing = prefs.getString("scores", "");
        String newScore = score + "\n";

        editor.putString("scores", existing + newScore);
        editor.apply();
    }

    private void showFloatingText(String text) {
        TextView floatingText = new TextView(this);
        floatingText.setText(text);
        floatingText.setTextSize(16 + random.nextInt(6));

        int[] colors = {0xFF4CAF50, 0xFFFFC107, 0xFFFF5722};
        floatingText.setTextColor(colors[random.nextInt(colors.length)]);

        FrameLayout root = findViewById(android.R.id.content);

        int screenWidth = root.getWidth();
        int screenHeight = root.getHeight();

        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;

        int offsetX = random.nextInt(400) - 200;
        int offsetY = random.nextInt(200) - 100;

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        params.leftMargin = centerX + offsetX;
        params.topMargin = centerY + offsetY;

        floatingText.setLayoutParams(params);
        root.addView(floatingText);

        floatingText.setScaleX(0.5f);
        floatingText.setScaleY(0.5f);

        floatingText.animate()
                .scaleX(1f)
                .scaleY(1f)
                .translationYBy(-100 - random.nextInt(100))
                .alpha(0f)
                .setDuration(900)
                .withEndAction(() -> root.removeView(floatingText))
                .start();
    }
}