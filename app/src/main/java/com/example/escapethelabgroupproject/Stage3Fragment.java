package com.example.escapethelabgroupproject;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

public class Stage3Fragment extends Fragment implements SensorEventListener {

    private MazeView mazeView;
    private TextView instructionsText;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private boolean isMazeCompleted = false;
    private Button completionButton;
    private UserManager userManager;

    public Stage3Fragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stage3, container, false);

        mazeView = view.findViewById(R.id.mazeView);
        instructionsText = view.findViewById(R.id.instructionsText);
        completionButton = view.findViewById(R.id.completionButton);

        userManager = new UserManager(requireContext());

        // Ensure completionButton starts as invisible
        completionButton.setVisibility(View.INVISIBLE);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        // Set the maze completion listener
        mazeView.setOnMazeCompletedListener(() -> onMazeCompleted());

        // Set up exit button functionality


        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        } else {
            Toast.makeText(requireContext(), "Accelerometer not available on this device", Toast.LENGTH_SHORT).show();
            instructionsText.setText("Accelerometer not available on this device");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER && !isMazeCompleted) {
            float x = event.values[0];
            float y = event.values[1];
            mazeView.updateBallPosition(x, y);
        }
    }

    public void onMazeCompleted() {
        isMazeCompleted = true; // Mark maze as completed
        instructionsText.setText("Stage completed! Good job!");

        // Play the win sound effect
        MediaPlayer mediaPlayer = MediaPlayer.create(requireContext(), R.raw.win_sound_stage3);
        mediaPlayer.start();
        mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release()); // Release MediaPlayer after the sound finishes

        // Show success message and exit button
        TextView successTextView = getView().findViewById(R.id.textView);
        if (successTextView != null) {
            successTextView.setVisibility(View.VISIBLE);
        }
        completionButton.setVisibility(View.VISIBLE);

        completionButton.setOnClickListener(v -> {
            // Only exit when this button is clicked
            userManager.updateUserProgress(3); // Update progress
            if (getActivity() != null) {
                getActivity().finish(); // Exit the activity
            }
        });
    }


    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }
}

