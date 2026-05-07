package com.example.escapethelabgroupproject;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.app.Activity;
import android.content.ClipData;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class Stage8Fragment extends Fragment {
    private UserManager userManager; // UserManager for tracking progress
    private Vibrator vibrator;
    private View correctButton;
    private Button[] buttons = new Button[1];
    private TextView resultText;
    private float initialX, initialY;

    public Stage8Fragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize Vibrator
        vibrator = (Vibrator) requireActivity().getSystemService(Activity.VIBRATOR_SERVICE);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        userManager = new UserManager(requireContext()); // Initialize UserManager
        View view = inflater.inflate(R.layout.fragment_stage8, container, false);
        FrameLayout targetLayout = view.findViewById(R.id.target_frame);
        LinearLayout buttonLayout = view.findViewById(R.id.button_layout);
        resultText = view.findViewById(R.id.result_text);
        Button backButton = view.findViewById(R.id.back_button);

        backButton.setVisibility(View.INVISIBLE);

        // Initialize buttons
        buttons[0] = new Button(requireContext());


        buttons[0].setText("Drag me");



        int sizeInDp = 75; // Set the size to 50dp for both width and height (smaller size)
        float scale = getResources().getDisplayMetrics().density;
        int sizeInPx = (int) (sizeInDp * scale + 0.5f); // Convert dp to pixels

        for (Button button : buttons) {
            button.setLayoutParams(new LinearLayout.LayoutParams(
                    sizeInPx, // Width in pixels
                    sizeInPx  // Height in pixels
            ));
            buttonLayout.addView(button);
            button.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        initialX = v.getX();
                        initialY = v.getY();
                        ScaleAnimation scaleAnimation = new ScaleAnimation(
                                1f, 1.2f,
                                1f, 1.2f,
                                Animation.RELATIVE_TO_SELF, 0.5f,
                                Animation.RELATIVE_TO_SELF, 0.5f
                        );
                        scaleAnimation.setDuration(200);
                        scaleAnimation.setFillAfter(true);
                        v.startAnimation(scaleAnimation);

                        ClipData data = ClipData.newPlainText("", "");
                        View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);
                        v.startDragAndDrop(data, shadowBuilder, v, 0);
                        return true;
                    }
                    return false;
                }
            });
        }



        correctButton = new View(requireContext());
        correctButton.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        ));
        correctButton.setBackgroundResource(R.drawable.circle_shape);
        targetLayout.addView(correctButton);

        targetLayout.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {
                View draggedView = (View) event.getLocalState();
                switch (event.getAction()) {
                    case DragEvent.ACTION_DROP:
                        float x = v.getX() + event.getX() - (draggedView.getWidth() / 2);
                        float y = v.getY() + event.getY() - (draggedView.getHeight() / 2);

                        float distance = (float) Math.sqrt(
                                Math.pow(x - correctButton.getX(), 2) +
                                        Math.pow(y - correctButton.getY(), 2)
                        );

                        if (distance < 50) {
                            long[] pattern = {0, 100};
                            vibrator.vibrate(pattern, -1);
                        } else if (distance < 100) {
                            long[] pattern = {0, 50};
                            vibrator.vibrate(pattern, -1);
                        } else if (distance < 150) {
                            long[] pattern = {0, 25};
                            vibrator.vibrate(pattern, -1);
                        } else {
                            vibrator.cancel();
                        }

                        if (distance < 1000) {
                            AlphaAnimation fadeOut = new AlphaAnimation(1f, 0f);
                            fadeOut.setDuration(500);
                            fadeOut.setFillAfter(true);
                            draggedView.startAnimation(fadeOut);
                            resultText.setText("Correct!");

                            // Play success sound effect
                            MediaPlayer mediaPlayer = MediaPlayer.create(requireContext(), R.raw.success_stage4);
                            mediaPlayer.start();
                            mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release()); // Release MediaPlayer

                            backButton.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    userManager.updateUserProgress(8);
                                    if (getActivity() != null) {
                                        getActivity().finish(); // End the current activity to return to the previous screen
                                    }
                                }
                            });

                            backButton.setVisibility(View.VISIBLE);
                        } else {
                            ((Button) draggedView).setX(initialX);
                            ((Button) draggedView).setY(initialY);
                            resultText.setText("Incorrect, try again.");
                        }
                        break;
                    case DragEvent.ACTION_DRAG_ENDED:
                        ScaleAnimation scaleAnimation = new ScaleAnimation(
                                1.2f, 1f,
                                1.2f, 1f,
                                Animation.RELATIVE_TO_SELF, 0.5f,
                                Animation.RELATIVE_TO_SELF, 0.5f
                        );
                        scaleAnimation.setDuration(200);
                        scaleAnimation.setFillAfter(true);
                        draggedView.startAnimation(scaleAnimation);
                        vibrator.cancel();
                        break;
                }
                return true;
            }
        });
        return view;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (vibrator != null) {
            vibrator.cancel();
        }
    }
}
