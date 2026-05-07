package com.example.escapethelabgroupproject;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.HashMap;
import java.util.Map;

public class Stage2Fragment extends Fragment {

    private Map<String, Connection> connections = new HashMap<>();
    private TextView successMessage;
    private int connectedCount = 0;
    private WireCanvasView wireCanvasView;
    private UserManager userManager;

    private class Connection {
        View startWire;
        View endWire;
        int color;

        Connection(View start, View end, int color) {
            this.startWire = start;
            this.endWire = end;
            this.color = color;
        }
    }

    // Custom View for drawing wires
    private class WireCanvasView extends View {
        private Paint paint = new Paint();

        public WireCanvasView(Context context) {
            super(context);
            paint.setStrokeWidth(15f);
            paint.setStyle(Paint.Style.STROKE);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            for (Connection connection : connections.values()) {
                paint.setColor(connection.color);

                int[] startPos = new int[2];
                connection.startWire.getLocationOnScreen(startPos);
                int[] endPos = new int[2];
                connection.endWire.getLocationOnScreen(endPos);

                // Convert to canvas coordinates
                int[] canvasPos = new int[2];
                this.getLocationOnScreen(canvasPos);

                float startX = startPos[0] - canvasPos[0] + connection.startWire.getWidth() / 2f;
                float startY = startPos[1] - canvasPos[1] + connection.startWire.getHeight() / 2f;
                float endX = endPos[0] - canvasPos[0] + connection.endWire.getWidth() / 2f;
                float endY = endPos[1] - canvasPos[1] + connection.endWire.getHeight() / 2f;

                canvas.drawLine(startX, startY, endX, endY, paint);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_stage2, container, false);

        userManager = new UserManager(requireContext()); // Initialize UserManager

        // Replace the placeholder View with our custom drawing View
        ViewGroup parent = (ViewGroup) rootView.findViewById(R.id.wire_canvas).getParent();
        int index = parent.indexOfChild(rootView.findViewById(R.id.wire_canvas));
        parent.removeViewAt(index);
        wireCanvasView = new WireCanvasView(getContext());
        parent.addView(wireCanvasView, index);

        successMessage = rootView.findViewById(R.id.success_message);
        Button backButton = rootView.findViewById(R.id.back_button);

        // Setup drag-and-drop
        setupDragAndDrop(rootView.findViewById(R.id.left_red_wire), rootView.findViewById(R.id.right_red_wire), 0xFFFF0000);
        setupDragAndDrop(rootView.findViewById(R.id.left_green_wire), rootView.findViewById(R.id.right_green_wire), 0xFF00FF00);
        setupDragAndDrop(rootView.findViewById(R.id.left_blue_wire), rootView.findViewById(R.id.right_blue_wire), 0xFF0000FF);

        backButton.setOnClickListener(v -> {
            if (connectedCount == 3) {
                userManager.updateUserProgress(2); // Mark Stage 2 as completed
            }
            requireActivity().onBackPressed();
        });

        return rootView;
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupDragAndDrop(final View sourceWire, final View targetWire, final int wireColor) {
        sourceWire.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sourceWire.setTag(wireColor); // Store color in the view's tag
                View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);
                v.startDragAndDrop(null, shadowBuilder, v, 0);
                return true;
            }
            return false;
        });

        targetWire.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {
                switch (event.getAction()) {
                    case DragEvent.ACTION_DRAG_STARTED:
                        return true;

                    case DragEvent.ACTION_DROP:
                        View draggedView = (View) event.getLocalState();
                        int color = (int) draggedView.getTag();

                        if (color == wireColor && !connections.containsKey(String.valueOf(color))) {
                            // Add the new connection
                            connections.put(String.valueOf(color), new Connection(draggedView, v, color));
                            connectedCount++;
                            wireCanvasView.invalidate();

                            // Play the wire connection sound
                            MediaPlayer mediaPlayer = MediaPlayer.create(getContext(), R.raw.wire_connect_stage2);
                            mediaPlayer.start();
                            mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release()); // Release the media player

                            if (connectedCount == 3) {
                                successMessage.setVisibility(View.VISIBLE);
                                Button backButton = requireView().findViewById(R.id.back_button);
                                backButton.setVisibility(View.VISIBLE); // Make the button visible
                            }
                        }
                        return true;

                    default:
                        return false;
                }
            }
        });
    }
}

