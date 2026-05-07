package com.example.escapethelabgroupproject;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.MediaPlayer;
import androidx.fragment.app.Fragment;

public class Stage5Fragment extends Fragment {

    private ImageView redFlask, yellowFlask, blueFlask;
    private Button backButton, restartButton; // Existing backButton used as completion button
    private ProgressBar progressBar;
    private View pourLiquid;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private int pouredLiquid = 0;
    private float lastX, lastY, lastZ;
    private long lastUpdate;
    private boolean isCleared = false;
    private UserManager userManager; // UserManager for updating progress

    public Stage5Fragment() {
        // Required empty public constructor
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stage5, container, false);

        // Initialize views
        redFlask = view.findViewById(R.id.frag5_red_flask);
        yellowFlask = view.findViewById(R.id.frag5_yellow_flask);
        blueFlask = view.findViewById(R.id.frag5_blue_flask);
        pourLiquid = view.findViewById(R.id.frag5_greyFlask);
        progressBar = view.findViewById(R.id.frag5ProgressBar);
        backButton = view.findViewById(R.id.frag5_back_button); // Use this as the completion button
        restartButton = view.findViewById(R.id.frag5_restart_button);

        userManager = new UserManager(requireContext()); // Initialize UserManager

        // Initially set the backButton to invisible
        backButton.setVisibility(View.INVISIBLE);

        // Set touch listeners for flasks
        setTouchListener(redFlask);
        setTouchListener(yellowFlask);
        setTouchListener(blueFlask);

        // Button behavior
        backButton.setOnClickListener(v -> {
            userManager.updateUserProgress(5); // Mark Stage 5 as completed, unlocking Stage 6
            Log.d("Stage5Fragment", "Stage 5 completed! Stage 6 unlocked!");

            // Navigate back to the level select screen
            if (getActivity() != null) {
                getActivity().finish(); // End the current stage activity to return to the previous screen
            }
        });

        restartButton.setOnClickListener(v -> getActivity().recreate());

        // Initialize sensor manager
        sensorManager = (SensorManager) getActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        sensorManager.registerListener(sensorEventListener, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(sensorEventListener);
    }

    private final SensorEventListener sensorEventListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            long curTime = System.currentTimeMillis();

            if ((curTime - lastUpdate) > 100) {
                long diffTime = (curTime - lastUpdate);
                lastUpdate = curTime;

                float x = event.values[0];
                float y = event.values[1];
                float z = event.values[2];

                float speed = Math.abs(x + y + z - lastX - lastY - lastZ) / diffTime * 10000;

                if (speed > 800) { // Adjust sensitivity as needed
                    checkShake(getView());
                }

                lastX = x;
                lastY = y;
                lastZ = z;
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
            // Not used
        }
    };

    private void checkShake(View view) {
        if (pouredLiquid == 3) {
            view.findViewById(R.id.frag5tvCleared).setVisibility(View.VISIBLE);
            backButton.setVisibility(View.VISIBLE); // Make backButton visible for completion
            isCleared = true;
        } else if (pouredLiquid > 0 && !isCleared) {
            view.findViewById(R.id.frag5tvFailed).setVisibility(View.VISIBLE);
            restartButton.setVisibility(View.VISIBLE);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setTouchListener(final ImageView imageView) {
        imageView.setOnTouchListener(new View.OnTouchListener() {
            float dX, dY;

            @Override
            public boolean onTouch(View view, MotionEvent mEvent) {
                View fragmentView = getView();
                if (fragmentView == null) return false;

                if (fragmentView.findViewById(R.id.frag5tvFailed).getVisibility() == View.VISIBLE ||
                        restartButton.getVisibility() == View.VISIBLE) {
                    return true;
                }

                final int X = (int) mEvent.getRawX();
                final int Y = (int) mEvent.getRawY();

                switch (mEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dX = X - view.getX();
                        dY = Y - view.getY();
                        break;
                    case MotionEvent.ACTION_MOVE:
                        view.setX(X - dX);
                        view.setY(Y - dY);
                        break;
                    case MotionEvent.ACTION_UP:
                        if (isColliding(view, pourLiquid)) {
                            pouredLiquid++;
                            progressBar.setProgress(pouredLiquid);
                            ((ViewGroup) view.getParent()).removeView(view);

                            // Play the pouring sound effect
                            MediaPlayer mediaPlayer = MediaPlayer.create(getContext(), R.raw.pouring_stage5);
                            mediaPlayer.start();
                            mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release()); // Release MediaPlayer after sound finishes
                        }
                        break;
                }
                return true;
            }
        });
    }

    private boolean isColliding(View obj1, View obj2) {
        Rect rect1 = new Rect();
        Rect rect2 = new Rect();
        obj1.getGlobalVisibleRect(rect1);
        obj2.getGlobalVisibleRect(rect2);
        return Rect.intersects(rect1, rect2);
    }
}
