package com.smartbuspass.app.home;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.smartbuspass.app.R;
import com.smartbuspass.app.utils.Constants;

public class RoutesActivity extends AppCompatActivity {

    private MaterialButton[] routeButtons;
    private TextView tvRouteTitle, tvRouteDetails, tvLiveStatus;
    private RouteTrackerView routeTrackerView;

    private int selectedRouteIndex = 0;
    private int currentStopIndex = 0;
    private float progressBetweenStops = 0.0f;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable simulationRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_routes);

        initViews();
        selectRoute(0);
        startSimulation();
    }

    private void initViews() {
        // Back button
        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Route selection buttons
        routeButtons = new MaterialButton[] {
            findViewById(R.id.btn_route_1),
            findViewById(R.id.btn_route_2),
            findViewById(R.id.btn_route_3),
            findViewById(R.id.btn_route_4)
        };

        for (int i = 0; i < routeButtons.length; i++) {
            final int index = i;
            routeButtons[i].setOnClickListener(v -> selectRoute(index));
        }

        tvRouteTitle = findViewById(R.id.tv_route_title);
        tvRouteDetails = findViewById(R.id.tv_route_details);
        tvLiveStatus = findViewById(R.id.tv_live_status);
        routeTrackerView = findViewById(R.id.route_tracker_view);
    }

    private void selectRoute(int index) {
        selectedRouteIndex = index;
        currentStopIndex = 0;
        progressBetweenStops = 0.0f;

        // Update titles
        String title = Constants.SAMPLE_ROUTES[index].split(" — ")[1].split("  ")[0]; // E.g., "Karad → JCEP"
        tvRouteTitle.setText("Route " + (index + 1) + " — " + title);
        tvRouteDetails.setText(Constants.ROUTE_DIRECTIONS[index] + "  |  " + Constants.ROUTE_DISTANCES[index]);

        // Configure tracker
        routeTrackerView.setStops(Constants.ROUTE_STOPS[index]);

        // Update button styles
        for (int i = 0; i < routeButtons.length; i++) {
            if (i == index) {
                // Highlight active button
                routeButtons[i].setBackgroundColor(getColor(R.color.primary));
                routeButtons[i].setTextColor(getColor(R.color.white));
                routeButtons[i].setStrokeColorResource(R.color.primary);
            } else {
                // Outline inactive button
                routeButtons[i].setBackgroundColor(0);
                routeButtons[i].setTextColor(getColor(R.color.primary));
                routeButtons[i].setStrokeColorResource(R.color.primary);
            }
        }
    }

    private void startSimulation() {
        simulationRunnable = new Runnable() {
            @Override
            public void run() {
                String[] stops = Constants.ROUTE_STOPS[selectedRouteIndex];
                
                // 1. Advance bus progress
                progressBetweenStops += 0.015f; // Step size
                if (progressBetweenStops >= 1.0f) {
                    progressBetweenStops = 0.0f;
                    currentStopIndex++;
                    
                    if (currentStopIndex >= stops.length - 1) {
                        // Bus arrived at JCEP (final stop), hold position, then restart
                        tvLiveStatus.setText("🏁 Bus arrived at JCEP Campus!");
                        handler.postDelayed(() -> {
                            currentStopIndex = 0;
                            progressBetweenStops = 0.0f;
                            handler.post(simulationRunnable);
                        }, 5000); // Wait 5 seconds at campus
                        return;
                    }
                }

                // 2. Update status text
                if (currentStopIndex < stops.length - 1) {
                    String from = stops[currentStopIndex];
                    String to = stops[currentStopIndex + 1];
                    int remainingMins = Math.max(1, (int)((1.0f - progressBetweenStops) * 8));
                    int speed = 35 + (int)(Math.sin(System.currentTimeMillis() / 1000.0) * 8) + (selectedRouteIndex * 2);
                    
                    tvLiveStatus.setText(String.format("🚌 In transit: %s → %s\n📍 Arriving in %d mins  |  Speed: %d km/h",
                            from, to, remainingMins, speed));
                }

                // 3. Update view
                routeTrackerView.setProgress(currentStopIndex, progressBetweenStops);

                // 4. Loop
                handler.postDelayed(this, 150); // Refresh ~6.6 times/sec for smooth animation
            }
        };

        handler.post(simulationRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (simulationRunnable != null) {
            handler.removeCallbacks(simulationRunnable);
        }
    }
}
