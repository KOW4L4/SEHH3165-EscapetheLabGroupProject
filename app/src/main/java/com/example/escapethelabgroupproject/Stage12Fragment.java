package com.example.escapethelabgroupproject;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

import java.util.Random;

public class Stage12Fragment extends Fragment {
    private UserManager userManager;
    private TextView equationText;
    private EditText answerInput;
    private Button submitButton;
    private TextView feedbackText;
    private Button backButton;
    private int correctAnswer; // The correct value of x

    private MediaPlayer buttonPlayer; // MediaPlayer for drag start sound

    private MediaPlayer failedPlayer; // MediaPlayer for drag start sound
    private MediaPlayer stageClearPlayer; // MediaPlayer for stage clear sound

    // Numpad buttons
    private Button button0, button1, button2, button3, button4, button5, button6, button7, button8, button9;
    private Button buttonNegative, buttonDelete, buttonClear;

    private TextView successMessage;

    public Stage12Fragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stage12, container, false);

        userManager = new UserManager(requireContext()); // Initialize UserManager
        // Initialize views
        equationText = view.findViewById(R.id.equation_text);
        answerInput = view.findViewById(R.id.answer_input);
        submitButton = view.findViewById(R.id.submit_button);
        feedbackText = view.findViewById(R.id.feedback_text);
        backButton = view.findViewById(R.id.back_button);

        // Initialize MediaPlayers for sound effects
        buttonPlayer = MediaPlayer.create(requireContext(), R.raw.button_sound_stage1);
        failedPlayer = MediaPlayer.create(requireContext(), R.raw.reset);
        stageClearPlayer = MediaPlayer.create(requireContext(), R.raw.success_stage4);

        // Initialize numpad buttons
        button0 = view.findViewById(R.id.button_0);
        button1 = view.findViewById(R.id.button_1);
        button2 = view.findViewById(R.id.button_2);
        button3 = view.findViewById(R.id.button_3);
        button4 = view.findViewById(R.id.button_4);
        button5 = view.findViewById(R.id.button_5);
        button6 = view.findViewById(R.id.button_6);
        button7 = view.findViewById(R.id.button_7);
        button8 = view.findViewById(R.id.button_8);
        button9 = view.findViewById(R.id.button_9);
        buttonNegative = view.findViewById(R.id.button_negative);
        buttonDelete = view.findViewById(R.id.button_delete);
        buttonClear = view.findViewById(R.id.button_clear);
        successMessage = view.findViewById(R.id.success_message);


        // Generate a new equation
        generateEquation();

        // Set up numpad button click listeners
        button0.setOnClickListener(v -> appendNumber("0"));
        button1.setOnClickListener(v -> appendNumber("1"));
        button2.setOnClickListener(v -> appendNumber("2"));
        button3.setOnClickListener(v -> appendNumber("3"));
        button4.setOnClickListener(v -> appendNumber("4"));
        button5.setOnClickListener(v -> appendNumber("5"));
        button6.setOnClickListener(v -> appendNumber("6"));
        button7.setOnClickListener(v -> appendNumber("7"));
        button8.setOnClickListener(v -> appendNumber("8"));
        button9.setOnClickListener(v -> appendNumber("9"));
        buttonNegative.setOnClickListener(v -> toggleNegative());
        buttonDelete.setOnClickListener(v -> deleteLastCharacter());
        buttonClear.setOnClickListener(v -> clearInput());

        // Set up the submit button click listener
        submitButton.setOnClickListener(v -> validateAnswer());

        // Set up the back button click listener
        backButton.setOnClickListener(v -> {
            userManager.updateUserProgress(12); // Mark Stage 8 as completed
            if (getActivity() != null) {
                getActivity().finish(); // End the current activity to return to the previous screen
            }
        });

        return view;
    }

    // Generate a new equation of the form "a + x = b" or "a - x = b"
    private void generateEquation() {
        Random random = new Random();
        int a = random.nextInt(9) + 1; // Random number between 1 and 9
        int x = random.nextInt(9) + 1; // Random number between 1 and 9
        boolean isAddition = random.nextBoolean(); // Randomly choose addition or subtraction

        int b;
        if (isAddition) {
            // Equation: a + x = b
            b = a + x;
            equationText.setText(a + " + x = " + b);
            correctAnswer = x;
        } else {
            // Equation: a - x = b
            b = a - x;
            // Ensure b is non-negative by adjusting if necessary
            if (b < 0) {
                a = x + (random.nextInt(5) + 1); // Adjust a to ensure b >= 0
                b = a - x;
            }
            equationText.setText(a + " - x = " + b);
            correctAnswer = x;
        }
    }

    // Append a number to the input
    private void appendNumber(String number) {
        String currentText = answerInput.getText().toString();
        // Play button sound for each move, restarting if already playing
        if (buttonPlayer != null) {
            if (buttonPlayer.isPlaying()) {
                buttonPlayer.stop();
                try {
                    buttonPlayer.prepare(); // Prepare for the next play
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            buttonPlayer.start();
        }
        if (currentText.equals("0")) {
            answerInput.setText(number);
        } else {
            answerInput.setText(currentText + number);
        }
    }

    // Toggle the negative sign
    private void toggleNegative() {
        String currentText = answerInput.getText().toString();
        if (currentText.isEmpty() || currentText.equals("0")) {
            return; // Do nothing if the input is empty or 0
        }
        if (currentText.startsWith("-")) {
            answerInput.setText(currentText.substring(1)); // Remove the negative sign
        } else {
            answerInput.setText("-" + currentText); // Add the negative sign
        }
    }

    // Delete the last character
    private void deleteLastCharacter() {
        String currentText = answerInput.getText().toString();
        if (currentText.length() > 0) {
            answerInput.setText(currentText.substring(0, currentText.length() - 1));
        }
    }

    // Clear the input
    private void clearInput() {
        answerInput.setText("");
    }

    // Validate the player's answer
    private void validateAnswer() {
        String input = answerInput.getText().toString().trim();
        if (input.isEmpty()) {
            feedbackText.setText("Please enter a number!");
            feedbackText.setTextColor(0xFFFF0000); // Red for error
            // Add fade-in animation
            AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
            fadeIn.setDuration(500); // 500ms fade-in
            feedbackText.startAnimation(fadeIn);
            return;
        }

        try {
            int userAnswer = Integer.parseInt(input);
            if (userAnswer == correctAnswer) {
                feedbackText.setText("Correct!");
                feedbackText.setTextColor(0xFF4CAF50); // Green for success
                // Play stage clear sound
                if (stageClearPlayer != null) {
                    stageClearPlayer.start();
                }
                // Add fade-in animation
                AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
                fadeIn.setDuration(500); // 500ms fade-in
                feedbackText.startAnimation(fadeIn);

                // Show the success message
                successMessage.setVisibility(View.VISIBLE);

                submitButton.setEnabled(false); // Disable the submit button
                // Disable all numpad buttons
                button0.setEnabled(false);
                button1.setEnabled(false);
                button2.setEnabled(false);
                button3.setEnabled(false);
                button4.setEnabled(false);
                button5.setEnabled(false);
                button6.setEnabled(false);
                button7.setEnabled(false);
                button8.setEnabled(false);
                button9.setEnabled(false);
                buttonNegative.setEnabled(false);
                buttonDelete.setEnabled(false);
                buttonClear.setEnabled(false);
                backButton.setVisibility(View.VISIBLE); // Show the back button
            }
            else {
                feedbackText.setText("Try Again!");
                feedbackText.setTextColor(0xFFFF0000); // Red for error
                // Play failed sound for each move, restarting if already playing
                if (failedPlayer != null) {
                    if (failedPlayer.isPlaying()) {
                        failedPlayer.stop();
                        try {
                            failedPlayer.prepare(); // Prepare for the next play
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    failedPlayer.start();
                }

                // Add fade-in animation
                AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
                fadeIn.setDuration(500); // 500ms fade-in
                feedbackText.startAnimation(fadeIn);
            }
        } catch (NumberFormatException e) {
            feedbackText.setText("Please enter a valid number!");
            feedbackText.setTextColor(0xFFFF0000); // Red for error
            // Add fade-in animation
            AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
            fadeIn.setDuration(500); // 500ms fade-in
            feedbackText.startAnimation(fadeIn);
        }
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        // Release MediaPlayer resources to prevent memory leaks
        if (buttonPlayer != null) {
            buttonPlayer.release();
            buttonPlayer = null;
        }
        if (failedPlayer != null) {
            failedPlayer.release();
            failedPlayer = null;
        }
        if (stageClearPlayer != null) {
            stageClearPlayer.release();
            stageClearPlayer = null;
        }
    }
}