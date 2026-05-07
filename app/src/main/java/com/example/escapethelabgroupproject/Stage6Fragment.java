package com.example.escapethelabgroupproject;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import android.media.MediaPlayer;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

public class Stage6Fragment extends Fragment {

    private ProgressBar progressBar;
    private int progress = 0;
    private Button backButton;
    private boolean isClickable = true;
    private boolean[] flaskClicked;
    private int[] flaskIds;
    private int randomImageCount = 23;
    private int flaskCount = 8;
    private UserManager userManager; // UserManager to handle progress

    public Stage6Fragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stage6, container, false);

        progressBar = view.findViewById(R.id.frag6ProgressBar);
        backButton = view.findViewById(R.id.frag6_backbtn);
        Button restartButton = view.findViewById(R.id.frag6_restartbtn);
        TextView clearedText = view.findViewById(R.id.frag6tvCleared);
        TextView failedText = view.findViewById(R.id.frag6tvFailed);

        userManager = new UserManager(requireContext()); // Initialize UserManager

        flaskClicked = new boolean[flaskCount];
        flaskIds = new int[flaskCount];

        for (int i = 0; i < flaskCount; i++) {
            flaskIds[i] = getResources().getIdentifier("science_image_" + (i + 1), "id", getActivity().getPackageName());
        }

        progressBar.setMax(flaskCount);

        setFlaskClickListeners(view, clearedText, failedText, restartButton);

        // Set the backButton's onClickListener to update progress and navigate back
        backButton.setOnClickListener(v -> {
            userManager.updateUserProgress(6); // Mark Stage 6 as completed
            Log.d("Stage6Fragment", "Stage 6 completed! Stage 7 unlocked!");

            // Navigate back to the level select screen
            if (getActivity() != null) {
                getActivity().finish(); // End the current activity
            }
        });

        restartButton.setOnClickListener(v -> resetStage());

        return view;
    }

    private void setFlaskClickListeners(View view, TextView clearedText, TextView failedText, Button restartButton) {
        for (int i = 0; i < flaskCount; i++) {
            int id = flaskIds[i];
            ImageView flask = view.findViewById(id);
            if (flask != null) {
                final int index = i;
                flask.setOnClickListener(v -> {
                    if (isClickable && !flaskClicked[index]) {
                        flask.setImageResource(R.drawable.neon_flask);
                        progress++;
                        progressBar.setProgress(progress);
                        flaskClicked[index] = true;

                        // Play the sound effect when a correct flask is clicked
                        MediaPlayer mediaPlayer = MediaPlayer.create(getContext(), R.raw.pop_stage6);
                        mediaPlayer.start();
                        mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release()); // Release MediaPlayer after sound finishes

                        if (progress >= flaskCount) {
                            clearedText.setVisibility(View.VISIBLE);
                            backButton.setVisibility(View.VISIBLE); // Show the back button
                            disableRandomImageClicks(view);
                        }
                    }
                });
            } else {
                Log.e("Stage6Fragment", "Flask not found: " + id);
            }
        }

        for (int i = 1; i <= randomImageCount; i++) {
            int randomId = getResources().getIdentifier("random_image_" + i, "id", getActivity().getPackageName());
            ImageView randomImage = view.findViewById(randomId);
            if (randomImage != null) {
                randomImage.setOnClickListener(v -> {
                    if (isClickable) {
                        failedText.setVisibility(View.VISIBLE);
                        restartButton.setVisibility(View.VISIBLE);
                        isClickable = false;
                        disableRandomImageClicks(view);
                    }
                });
            } else {
                Log.e("Stage6Fragment", "Random image not found: " + randomId);
            }
        }
    }

    private void disableRandomImageClicks(View view) {
        for (int i = 1; i <= randomImageCount; i++) {
            int randomId = getResources().getIdentifier("random_image_" + i, "id", getActivity().getPackageName());
            ImageView randomImage = view.findViewById(randomId);
            if (randomImage != null) {
                randomImage.setClickable(false);
            }
        }
    }

    private void resetStage() {
        progress = 0;
        progressBar.setProgress(progress);
        getView().findViewById(R.id.frag6tvCleared).setVisibility(View.GONE);
        getView().findViewById(R.id.frag6tvFailed).setVisibility(View.GONE);
        getView().findViewById(R.id.frag6_restartbtn).setVisibility(View.GONE);
        backButton.setVisibility(View.GONE);
        isClickable = true;

        for (int i = 0; i < flaskClicked.length; i++) {
            flaskClicked[i] = false;
            ImageView flask = getView().findViewById(flaskIds[i]);
            if (flask != null) {
                flask.setImageResource(R.drawable.flask_grey);
            }
        }
    }
}
