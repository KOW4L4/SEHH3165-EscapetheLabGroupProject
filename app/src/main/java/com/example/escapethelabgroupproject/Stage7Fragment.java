package com.example.escapethelabgroupproject;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import java.util.Arrays;
import java.util.Random;

public class Stage7Fragment extends Fragment {
    private UserManager userManager; // UserManager for tracking progress
    private GridLayout gameBoard;
    private TextView statusText, playerScoreText, aiScoreText;
    private Button exitButton;
    private String[] board = new String[9];
    private String currentPlayer = "X";
    private boolean gameActive = true;
    private int playerWins = 0, aiWins = 0;
    private final Random random = new Random();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_stage7, container, false);
        userManager = new UserManager(requireContext()); // Initialize UserManager
        gameBoard = rootView.findViewById(R.id.gameBoard);
        statusText = rootView.findViewById(R.id.textView3);
        playerScoreText = rootView.findViewById(R.id.playerScore);
        aiScoreText = rootView.findViewById(R.id.aiScore);
        exitButton = rootView.findViewById(R.id.button_exit);

        setupBoard();
        updateScores();

        exitButton.setOnClickListener(v -> {
            userManager.updateUserProgress(7); // Mark Stage 7 as completed
            Log.d("Stage7Fragment", "Stage 7 completed! Stage 8 unlocked!");

            if (getActivity() != null) {
                getActivity().finish(); // End the current activity to return to the previous screen
            }
        });

        return rootView;
    }

    private void setupBoard() {
        for (int i = 0; i < 9; i++) {
            Button cell = (Button) gameBoard.getChildAt(i);
            final int position = i;
            cell.setOnClickListener(v -> {
                if (gameActive && board[position] == null && currentPlayer.equals("X")) {
                    // Play the click sound
                    MediaPlayer mediaPlayer = MediaPlayer.create(getContext(), R.raw.click_stage7);
                    mediaPlayer.start();
                    mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release()); // Release MediaPlayer after sound finishes

                    makeMove(position, "X");
                    checkGameState();
                    if (gameActive) {
                        currentPlayer = "O";
                        statusText.setText("AI's turn");
                        statusText.setTextColor(getResources().getColor(android.R.color.holo_red_light));
                        new Handler().postDelayed(this::aiMove, 500);
                    }
                }
            });
        }
    }


    private void makeMove(int position, String player) {
        board[position] = player;
        Button cell = (Button) gameBoard.getChildAt(position);
        cell.setText(player);
        cell.setEnabled(false);
    }

    private void checkGameState() {
        if (checkWinner("X")) {
            endGame("Player");
            return;
        }
        if (checkWinner("O")) {
            endGame("AI");
            return;
        }
        if (isBoardFull()) {
            endGame("Draw");
        }
    }

    private void aiMove() {
        int move = getRandomMove();
        if (move != -1) {
            makeMove(move, "O");
            checkGameState();
            if (gameActive) {
                currentPlayer = "X";
                statusText.setText("Your turn");
                statusText.setTextColor(getResources().getColor(android.R.color.holo_blue_light));
            }
        }
    }

    private int getRandomMove() {
        int[] available = new int[9];
        int count = 0;
        for (int i = 0; i < 9; i++) {
            if (board[i] == null) available[count++] = i;
        }
        return count > 0 ? available[random.nextInt(count)] : -1;
    }

    private boolean checkWinner(String player) {
        int[][] winPatterns = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
        };

        for (int[] pattern : winPatterns) {
            if (board[pattern[0]] != null &&
                    board[pattern[0]].equals(board[pattern[1]]) &&
                    board[pattern[0]].equals(board[pattern[2]])) {
                return board[pattern[0]].equals(player);
            }
        }
        return false;
    }

    private void endGame(String result) {
        gameActive = false;
        switch (result) {
            case "Player":
                playerWins++;
                showFeedback("You Win!", "#2196F3");
                exitButton.setVisibility(View.VISIBLE);
                break;
            case "AI":
                aiWins++;
                showFeedback("AI Wins!", "#F44336");
                break;
            default:
                showFeedback("Draw!", "#9C27B0");
        }
        updateScores();

        if (playerWins >= 3) {
            checkForThreeWins();
        } else {
            new Handler().postDelayed(this::resetGame, 2000);
        }
    }

    private void checkForThreeWins() {
        statusText.setText("You won 3 times! Returning...");
        statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

        new Handler().postDelayed(() -> {
            playerWins = 0;
            aiWins = 0;
        }, 2000);
    }

    private void showFeedback(String text, String color) {
        statusText.setText(text);
        statusText.setTextColor(android.graphics.Color.parseColor(color));
        new CountDownTimer(2000, 1000) {
            public void onTick(long millisUntilFinished) {}
            public void onFinish() {
                statusText.setVisibility(View.VISIBLE);
            }
        }.start();
    }

    private void resetGame() {
        Arrays.fill(board, null);
        currentPlayer = "X";
        gameActive = true;
        statusText.setText("Your turn");
        statusText.setTextColor(android.graphics.Color.BLACK);
        for (int i = 0; i < 9; i++) {
            Button cell = (Button) gameBoard.getChildAt(i);
            cell.setText("");
            cell.setEnabled(true);
        }
    }

    private void updateScores() {
        playerScoreText.setText("Player: " + playerWins);
        aiScoreText.setText("AI: " + aiWins);
    }

    private boolean isBoardFull() {
        for (String cell : board) {
            if (cell == null) return false;
        }
        return true;
    }
}