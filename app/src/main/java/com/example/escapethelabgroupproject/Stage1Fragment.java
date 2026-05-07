package com.example.escapethelabgroupproject;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import android.media.MediaPlayer;


public class Stage1Fragment extends Fragment {

    private EditText editText;
    private TextView questionText;
    private TextView feedbackText;
    private Button exitButton;
    private StringBuilder inputBuilder;
    private int currentQuestionIndex;
    private final String[] questions = {
            "Q1: What's the square of 5?",
            "Q2: How many seconds in 2 minutes?",
            "Q3: How many days in one year?"
    };
    private final int[] answers = {25, 120, 365};
    private UserManager userManager;
    private boolean stageCompleted = false;

    public Stage1Fragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_stage1, container, false);

        // Initialize UserManager
        userManager = new UserManager(getActivity());

        // Initialize UI components
        editText = rootView.findViewById(R.id.editTextText);
        questionText = rootView.findViewById(R.id.textView2);
        feedbackText = rootView.findViewById(R.id.textView3);
        exitButton = rootView.findViewById(R.id.button_exit);
        inputBuilder = new StringBuilder();
        currentQuestionIndex = 0;

        questionText.setText(questions[currentQuestionIndex]);
        questionText.setGravity(Gravity.CENTER_HORIZONTAL);

        feedbackText.setVisibility(View.INVISIBLE);
        exitButton.setVisibility(View.INVISIBLE);

        setupButtonListeners(rootView);

        exitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Mark stage as completed if all questions were answered correctly
                if (stageCompleted) {
                    userManager.updateUserProgress(1); // Stage 1 is completed
                }
                navigateToLevelSelect();
            }
        });

        return rootView;
    }

    private void setupButtonListeners(View rootView) {
        int[] buttonIds = {R.id.button0, R.id.button1, R.id.button2, R.id.button3, R.id.button4,
                R.id.button5, R.id.button6, R.id.button7, R.id.button8, R.id.button9};
        for (int id : buttonIds) {
            Button button = rootView.findViewById(id);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Play button sound
                    MediaPlayer mediaPlayer = MediaPlayer.create(getContext(), R.raw.button_sound_stage1);
                    mediaPlayer.start();

                    // Append the number to the input field
                    inputBuilder.append(button.getText().toString());
                    editText.setText(inputBuilder.toString());

                    // Release the media player after the sound finishes
                    mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release());
                }
            });
        }

        Button deleteButton = rootView.findViewById(R.id.button_delete);
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MediaPlayer mediaPlayer = MediaPlayer.create(getContext(), R.raw.button_sound_stage1);
                mediaPlayer.start();

                if (inputBuilder.length() > 0) {
                    inputBuilder.deleteCharAt(inputBuilder.length() - 1);
                    editText.setText(inputBuilder.toString());
                }

                mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release());
            }
        });

        Button enterButton = rootView.findViewById(R.id.button_enter);
        enterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MediaPlayer mediaPlayer = MediaPlayer.create(getContext(), R.raw.button_sound_stage1);
                mediaPlayer.start();

                checkAnswer();
                clearInputField();

                mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release());
            }
        });
    }


    private void checkAnswer() {
        String input = editText.getText().toString();
        int answer = currentQuestionIndex < answers.length ? answers[currentQuestionIndex] : -1;

        if (input.equals(String.valueOf(answer))) {
            feedbackText.setText("Correct!");
            feedbackText.setTextColor(getResources().getColor(android.R.color.holo_blue_light));
            feedbackText.setVisibility(View.VISIBLE);

            if (currentQuestionIndex < questions.length - 1) {
                currentQuestionIndex++;
                questionText.setText(questions[currentQuestionIndex]);
                questionText.setGravity(Gravity.CENTER_HORIZONTAL);
            } else {
                // All questions answered correctly - stage is completed
                stageCompleted = true;
                exitButton.setVisibility(View.VISIBLE);

                // Show completion message
                feedbackText.setText("Stage Completed!");
                feedbackText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                feedbackText.setVisibility(View.VISIBLE);
            }

            startFeedbackTimer();
        } else {
            feedbackText.setText("Wrong!");
            feedbackText.setTextColor(getResources().getColor(android.R.color.holo_red_light));
            feedbackText.setVisibility(View.VISIBLE);
            startFeedbackTimer();
        }
    }

    private void startFeedbackTimer() {
        new CountDownTimer(2000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                // Optional: You can update the UI here if needed during the countdown
            }

            @Override
            public void onFinish() {
                if (!stageCompleted) { // Don't hide the "Stage Completed" message
                    feedbackText.setVisibility(View.INVISIBLE);
                }
            }
        }.start();
    }

    private void clearInputField() {
        inputBuilder.setLength(0);
        editText.setText("");
    }

    private void navigateToLevelSelect() {
        Intent intent = new Intent(getActivity(), LevelSelectActivity.class);
        startActivity(intent);
        getActivity().finish();
    }
}