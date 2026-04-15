package com.bca6jagdish.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class RadarActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private SupportMapFragment mapFragment;
    private LinearLayout layerControlsContainer;
    private SeekBar timeScrubber;
    private TextView currentTimeTextView;
    private ImageView playButton;
    private ProgressBar loadingProgressBar;
    private AnimationHelper animationHelper;

    private TextView coordinatesTextView;
    private TextView layerSubtitle, legendTitleTextView, legendLabel1, legendLabel2, legendLabel3;
    private TextView stormTrackingTitle;
    private TextView storm1Title, storm1Desc, storm1Value, storm1Label;
    private TextView storm2Title, storm2Desc, storm2Value, storm2Label;
    private TextView storm3Title, storm3Desc, storm3Value, storm3Label;
    private TextView summaryVal1, summaryLabel1, summaryVal2, summaryLabel2, summaryVal3, summaryLabel3, summaryVal4, summaryLabel4;
    private TextView radarSummaryText;

    private Handler handler = new Handler();
    private boolean isPlaying = false;
    private int currentTimeIndex = 6;
    private List<Circle> radarCircles = new ArrayList<>();
    private List<Marker> stormMarkers = new ArrayList<>();

    private double centerLat = 40.7128;
    private double centerLon = -74.0060;

    // Radar layers
    private enum RadarLayer {
        PRECIPITATION,
        TEMPERATURE,
        WIND,
        CLOUDS
    }

    private RadarLayer currentLayer = RadarLayer.PRECIPITATION;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_radar);

        initializeViews();
        setupMapFragment();
        setupControls();
        startAnimations();
    }

    private void initializeViews() {
        mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        layerControlsContainer = findViewById(R.id.layerControlsContainer);
        timeScrubber = findViewById(R.id.timeScrubber);
        currentTimeTextView = findViewById(R.id.currentTimeTextView);
        playButton = findViewById(R.id.playButton);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);
        coordinatesTextView = findViewById(R.id.coordinatesTextView);

        layerSubtitle = findViewById(R.id.layerSubtitle);
        legendTitleTextView = findViewById(R.id.legendTitleTextView);
        legendLabel1 = findViewById(R.id.legendLabel1);
        legendLabel2 = findViewById(R.id.legendLabel2);
        legendLabel3 = findViewById(R.id.legendLabel3);

        stormTrackingTitle = findViewById(R.id.stormTrackingTitle);
        storm1Title = findViewById(R.id.storm1Title); storm1Desc = findViewById(R.id.storm1Desc); storm1Value = findViewById(R.id.storm1Value); storm1Label = findViewById(R.id.storm1Label);
        storm2Title = findViewById(R.id.storm2Title); storm2Desc = findViewById(R.id.storm2Desc); storm2Value = findViewById(R.id.storm2Value); storm2Label = findViewById(R.id.storm2Label);
        storm3Title = findViewById(R.id.storm3Title); storm3Desc = findViewById(R.id.storm3Desc); storm3Value = findViewById(R.id.storm3Value); storm3Label = findViewById(R.id.storm3Label);

        summaryVal1 = findViewById(R.id.summaryVal1); summaryLabel1 = findViewById(R.id.summaryLabel1);
        summaryVal2 = findViewById(R.id.summaryVal2); summaryLabel2 = findViewById(R.id.summaryLabel2);
        summaryVal3 = findViewById(R.id.summaryVal3); summaryLabel3 = findViewById(R.id.summaryLabel3);
        summaryVal4 = findViewById(R.id.summaryVal4); summaryLabel4 = findViewById(R.id.summaryLabel4);
        radarSummaryText = findViewById(R.id.radarSummaryText);

        animationHelper = new AnimationHelper(this);

        // Setup toolbar
        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        // Load last selected location from preferences
        SharedPreferences prefs = getSharedPreferences("weather_prefs", MODE_PRIVATE);
        String displayName = prefs.getString("last_display_name", getString(R.string.city_name_default));
        float lastLat = prefs.getFloat("last_lat", (float) centerLat);
        float lastLon = prefs.getFloat("last_lon", (float) centerLon);
        centerLat = lastLat;
        centerLon = lastLon;

        if (coordinatesTextView != null) {
            coordinatesTextView.setText(String.format(Locale.getDefault(), "%.4f°, %.4f°", centerLat, centerLon));
        }
    }

    private void setupMapFragment() {
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void setupControls() {
        // Layer control buttons
        setupLayerControl(R.id.precipitationButton, RadarLayer.PRECIPITATION);
        setupLayerControl(R.id.temperatureButton, RadarLayer.TEMPERATURE);
        setupLayerControl(R.id.windButton, RadarLayer.WIND);
        setupLayerControl(R.id.cloudsButton, RadarLayer.CLOUDS);

        // Time scrubber
        timeScrubber.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentTimeIndex = progress;
                updateTimeDisplay();
                updateRadarData();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Play button
        playButton.setOnClickListener(v -> toggleAnimation());

        // Map controls
        findViewById(R.id.zoomInButton).setOnClickListener(v -> {
            if (googleMap != null) {
                googleMap.animateCamera(CameraUpdateFactory.zoomIn());
            }
        });

        findViewById(R.id.zoomOutButton).setOnClickListener(v -> {
            if (googleMap != null) {
                googleMap.animateCamera(CameraUpdateFactory.zoomOut());
            }
        });

        // Set initial time display
        updateTimeDisplay();
    }

    private void setupLayerControl(int buttonId, RadarLayer layer) {
        View layerButton = findViewById(buttonId);
        layerButton.setOnClickListener(v -> {
            currentLayer = layer;
            updateLayerSelection();
            updateRadarData();
        });
    }

    private void updateLayerSelection() {
        // Reset all buttons
        findViewById(R.id.precipitationButton).setBackgroundResource(R.drawable.bg_layer_control);
        findViewById(R.id.temperatureButton).setBackgroundResource(R.drawable.bg_layer_control);
        findViewById(R.id.windButton).setBackgroundResource(R.drawable.bg_layer_control);
        findViewById(R.id.cloudsButton).setBackgroundResource(R.drawable.bg_layer_control);

        // Highlight selected button
        int selectedButtonId = 0;
        switch (currentLayer) {
            case PRECIPITATION:
                selectedButtonId = R.id.precipitationButton;
                break;
            case TEMPERATURE:
                selectedButtonId = R.id.temperatureButton;
                break;
            case WIND:
                selectedButtonId = R.id.windButton;
                break;
            case CLOUDS:
                selectedButtonId = R.id.cloudsButton;
                break;
        }

        if (selectedButtonId != 0) {
            findViewById(selectedButtonId).setBackgroundResource(R.drawable.bg_layer_control_active);
        }
    }

    private void updateTimeDisplay() {
        String[] times = {
                "6:00 AM", "7:00 AM", "8:00 AM", "9:00 AM", "10:00 AM", "11:00 AM", "12:00 PM",
                "1:00 PM", "2:00 PM", "3:00 PM", "4:00 PM", "5:00 PM", "6:00 PM"
        };

        if (currentTimeIndex >= 0 && currentTimeIndex < times.length) {
            currentTimeTextView.setText(times[currentTimeIndex]);
        }
    }

    private void updateRadarData() {
        clearRadarData();

        // Simulate radar data based on current layer and time
        switch (currentLayer) {
            case PRECIPITATION:
                showPrecipitationData();
                break;
            case TEMPERATURE:
                showTemperatureData();
                break;
            case WIND:
                showWindData();
                break;
            case CLOUDS:
                showCloudData();
                break;
        }

        // Update storm tracking
        updateStormTracking();
        updateDynamicUI();
    }

    private void showPrecipitationData() {
        // Simulate precipitation radar circles around the selected location
        addRadarCircle(offset(0.04, 0.04), 5000, getPrecipitationColor(0.8f));
        addRadarCircle(offset(-0.03, -0.03), 3000, getPrecipitationColor(0.6f));
        addRadarCircle(offset(0.05, -0.02), 4000, getPrecipitationColor(0.7f));
        addRadarCircle(offset(-0.04, 0.03), 2500, getPrecipitationColor(0.4f));
    }

    private void showTemperatureData() {
        // Simulate temperature zones around the selected location
        addRadarCircle(offset(0.03, 0.02), 4000, getTemperatureColor(22));
        addRadarCircle(offset(-0.02, -0.03), 3500, getTemperatureColor(18));
        addRadarCircle(offset(0.05, -0.01), 4500, getTemperatureColor(25));
    }

    private void showWindData() {
        // Simulate wind zones around the selected location
        addRadarCircle(offset(0.02, 0.01), 3000, getWindColor(15));
        addRadarCircle(offset(-0.03, -0.02), 2500, getWindColor(25));
        addRadarCircle(offset(0.04, -0.03), 3500, getWindColor(12));
    }

    private void showCloudData() {
        // Simulate cloud coverage around the selected location
        addRadarCircle(offset(0.05, 0.0), 6000, getCloudColor(0.8f));
        addRadarCircle(offset(-0.04, -0.02), 4000, getCloudColor(0.4f));
        addRadarCircle(offset(0.03, -0.04), 5000, getCloudColor(0.6f));
    }

    private void addRadarCircle(LatLng center, double radius, int color) {
        CircleOptions circleOptions = new CircleOptions()
                .center(center)
                .radius(radius)
                .fillColor(color)
                .strokeColor(color)
                .strokeWidth(2f);

        Circle circle = googleMap.addCircle(circleOptions);
        radarCircles.add(circle);
    }

    private int getPrecipitationColor(float intensity) {
        if (intensity > 0.7f) {
            return ContextCompat.getColor(this, R.color.precipitation_heavy);
        } else if (intensity > 0.5f) {
            return ContextCompat.getColor(this, R.color.precipitation_moderate);
        } else if (intensity > 0.3f) {
            return ContextCompat.getColor(this, R.color.precipitation_light);
        } else {
            return ContextCompat.getColor(this, R.color.precipitation_very_light);
        }
    }

    private int getTemperatureColor(int temperature) {
        if (temperature > 30) {
            return ContextCompat.getColor(this, R.color.temp_hot);
        } else if (temperature > 20) {
            return ContextCompat.getColor(this, R.color.temp_warm);
        } else if (temperature > 10) {
            return ContextCompat.getColor(this, R.color.temp_cool);
        } else {
            return ContextCompat.getColor(this, R.color.temp_cold);
        }
    }

    private int getWindColor(double windSpeed) {
        if (windSpeed > 20) {
            return ContextCompat.getColor(this, R.color.wind_strong);
        } else if (windSpeed > 10) {
            return ContextCompat.getColor(this, R.color.wind_moderate);
        } else {
            return ContextCompat.getColor(this, R.color.wind_light);
        }
    }

    private int getCloudColor(float coverage) {
        if (coverage > 0.7f) {
            return ContextCompat.getColor(this, R.color.cloud_heavy);
        } else if (coverage > 0.4f) {
            return ContextCompat.getColor(this, R.color.cloud_moderate);
        } else {
            return ContextCompat.getColor(this, R.color.cloud_light);
        }
    }

    private void updateDynamicUI() {
        Random random = new Random((long) (centerLat * 10000 + centerLon * 10000));
        int baseWind = 10 + random.nextInt(40);
        int baseTemp = -5 + random.nextInt(40);
        int baseCloud = 20 + random.nextInt(80);
        int baseCoverage = 10 + random.nextInt(90);

        switch (currentLayer) {
            case PRECIPITATION:
                layerSubtitle.setText("Live Precipitation");
                legendTitleTextView.setText("Precipitation Intensity");
                legendLabel1.setText("Light"); legendLabel2.setText("Moderate"); legendLabel3.setText("Heavy");

                stormTrackingTitle.setText("Storm Tracking");
                storm1Title.setText("Storm Cell Alpha"); storm1Desc.setText((10 + random.nextInt(20)) + " km NE of city center"); storm1Value.setText((baseWind + 20) + " km/h"); storm1Label.setText("Wind speed");
                storm2Title.setText("Rain Band Beta"); storm2Desc.setText("Moving east at " + (15 + random.nextInt(20)) + " km/h"); storm2Value.setText((baseWind + 10) + " km/h"); storm2Label.setText("Wind speed");
                storm3Title.setText("Light Shower Gamma"); storm3Desc.setText("Approaching from west"); storm3Value.setText((baseWind) + " km/h"); storm3Label.setText("Wind speed");

                summaryVal1.setText(baseCoverage + "%"); summaryLabel1.setText("Coverage");
                summaryVal2.setText((20 + random.nextInt(40)) + " dBZ"); summaryLabel2.setText("Max Intensity");
                summaryVal3.setText((5 + random.nextInt(10)) + " km"); summaryLabel3.setText("Storm Height");
                summaryVal4.setText(new String[]{"N", "NE", "E", "SE", "S", "SW", "W", "NW"}[random.nextInt(8)]); summaryLabel4.setText("Movement");

                radarSummaryText.setText("Heavy precipitation detected northeast of city. Storm system moving at " + (20 + random.nextInt(10)) + " km/h. Expect moderate to heavy rainfall in the next 2-3 hours.");
                break;
            case TEMPERATURE:
                layerSubtitle.setText("Live Temperature");
                legendTitleTextView.setText("Temperature Scale");
                legendLabel1.setText("Cold"); legendLabel2.setText("Warm"); legendLabel3.setText("Hot");

                stormTrackingTitle.setText("Temperature Zones");
                storm1Title.setText("Heat Island"); storm1Desc.setText("City Center"); storm1Value.setText((baseTemp + 5) + " °C"); storm1Label.setText("Peak");
                storm2Title.setText("Cooler Suburbs"); storm2Desc.setText("Northern region"); storm2Value.setText((baseTemp - 2) + " °C"); storm2Label.setText("Avg");
                storm3Title.setText("Waterfront"); storm3Desc.setText("Coastal breeze effect"); storm3Value.setText((baseTemp - 3) + " °C"); storm3Label.setText("Avg");

                summaryVal1.setText(baseTemp + " °C"); summaryLabel1.setText("Average");
                summaryVal2.setText((baseTemp + 7) + " °C"); summaryLabel2.setText("High");
                summaryVal3.setText((baseTemp - 5) + " °C"); summaryLabel3.setText("Low");
                summaryVal4.setText((40 + random.nextInt(40)) + "%"); summaryLabel4.setText("Humidity");

                radarSummaryText.setText("Current average temperature is " + baseTemp + "°C. Temperatures will peak around " + (baseTemp + 7) + "°C later today.");
                break;
            case WIND:
                layerSubtitle.setText("Live Wind");
                legendTitleTextView.setText("Wind Speed");
                legendLabel1.setText("Calm"); legendLabel2.setText("Breezy"); legendLabel3.setText("Gale");

                stormTrackingTitle.setText("Wind Currents");
                storm1Title.setText("Jet Stream"); storm1Desc.setText("High altitude winds"); storm1Value.setText((baseWind + 40) + " km/h"); storm1Label.setText("Speed");
                storm2Title.setText("Surface Gusts"); storm2Desc.setText("Valley funneling"); storm2Value.setText((baseWind + 15) + " km/h"); storm2Label.setText("Speed");
                storm3Title.setText("Coastal Draft"); storm3Desc.setText("Onshore breeze"); storm3Value.setText(baseWind + " km/h"); storm3Label.setText("Speed");

                summaryVal1.setText(baseWind + " km/h"); summaryLabel1.setText("Avg Speed");
                summaryVal2.setText((baseWind + 25) + " km/h"); summaryLabel2.setText("Max Gust");
                summaryVal3.setText(new String[]{"N", "NE", "E", "SE", "S", "SW", "W", "NW"}[random.nextInt(8)]); summaryLabel3.setText("Direction");
                summaryVal4.setText((950 + random.nextInt(80)) + " hPa"); summaryLabel4.setText("Pressure");

                radarSummaryText.setText("Steady winds from the " + summaryVal3.getText().toString() + " at " + baseWind + " km/h. Gusts up to " + (baseWind + 25) + " km/h expected in open areas.");
                break;
            case CLOUDS:
                layerSubtitle.setText("Live Clouds");
                legendTitleTextView.setText("Cloud Coverage");
                legendLabel1.setText("Clear"); legendLabel2.setText("Partly"); legendLabel3.setText("Overcast");

                stormTrackingTitle.setText("Cloud Formations");
                storm1Title.setText("Cumulonimbus"); storm1Desc.setText("High vertical development"); storm1Value.setText((70 + random.nextInt(30)) + "%"); storm1Label.setText("Density");
                storm2Title.setText("Cirrus Bands"); storm2Desc.setText("High altitude"); storm2Value.setText((30 + random.nextInt(40)) + "%"); storm2Label.setText("Density");
                storm3Title.setText("Stratus Layer"); storm3Desc.setText("Low altitude blanket"); storm3Value.setText((50 + random.nextInt(50)) + "%"); storm3Label.setText("Density");

                summaryVal1.setText(baseCloud + "%"); summaryLabel1.setText("Coverage");
                summaryVal2.setText((2 + random.nextInt(8)) + " km"); summaryLabel2.setText("Ceiling");
                summaryVal3.setText((10 + random.nextInt(20)) + " km"); summaryLabel3.setText("Visibility");
                summaryVal4.setText(new String[]{"Rising", "Falling", "Stable"}[random.nextInt(3)]); summaryLabel4.setText("Trend");

                radarSummaryText.setText("Cloud coverage is currently at " + baseCloud + "%. The cloud ceiling is at " + summaryVal2.getText().toString() + " with visibility around " + summaryVal3.getText().toString() + ".");
                break;
        }
    }

    private void updateStormTracking() {
        Random random = new Random((long) (centerLat * 10000 + centerLon * 10000));
        int baseWind = 10 + random.nextInt(40);
        int baseTemp = -5 + random.nextInt(40);

        switch (currentLayer) {
            case PRECIPITATION:
                addStormMarker(offset(0.04, 0.02), "Storm Cell Alpha", baseWind + 20, "Wind speed");
                addStormMarker(offset(-0.03, -0.03), "Rain Band Beta", baseWind + 10, "Wind speed");
                addStormMarker(offset(0.05, -0.04), "Light Shower Gamma", baseWind, "Wind speed");
                break;
            case TEMPERATURE:
                addStormMarker(offset(0.04, 0.02), "Heat Island", baseTemp + 5, "Temp");
                addStormMarker(offset(-0.03, -0.03), "Cooler Suburbs", baseTemp - 2, "Temp");
                addStormMarker(offset(0.05, -0.04), "Waterfront", baseTemp - 3, "Temp");
                break;
            case WIND:
                addStormMarker(offset(0.04, 0.02), "Jet Stream", baseWind + 40, "Wind speed");
                addStormMarker(offset(-0.03, -0.03), "Surface Gusts", baseWind + 15, "Wind speed");
                addStormMarker(offset(0.05, -0.04), "Coastal Draft", baseWind, "Wind speed");
                break;
            case CLOUDS:
                addStormMarker(offset(0.04, 0.02), "Cumulonimbus", 70 + random.nextInt(30), "Density");
                addStormMarker(offset(-0.03, -0.03), "Cirrus Bands", 30 + random.nextInt(40), "Density");
                addStormMarker(offset(0.05, -0.04), "Stratus Layer", 50 + random.nextInt(50), "Density");
                break;
        }
    }

    private void addStormMarker(LatLng position, String title, int value, String unitLabel) {
        String snippet = unitLabel.equals("Temp") ? "Temperature: " + value + " °C" : 
                         unitLabel.equals("Density") ? "Density: " + value + "%" :
                         "Wind speed: " + value + " km/h";
        MarkerOptions markerOptions = new MarkerOptions()
                .position(position)
                .title(title)
                .snippet(snippet);

        Marker marker = googleMap.addMarker(markerOptions);
        if (marker != null) {
            stormMarkers.add(marker);
        }
    }

    private void clearRadarData() {
        // Clear circles
        for (Circle circle : radarCircles) {
            circle.remove();
        }
        radarCircles.clear();

        // Clear markers
        for (Marker marker : stormMarkers) {
            marker.remove();
        }
        stormMarkers.clear();
    }

    private LatLng offset(double dLat, double dLon) {
        return new LatLng(centerLat + dLat, centerLon + dLon);
    }

    private void toggleAnimation() {
        if (isPlaying) {
            stopAnimation();
        } else {
            startAnimation();
        }
    }

    private void startAnimation() {
        isPlaying = true;
        playButton.setImageResource(R.drawable.ic_pause);

        handler.post(new Runnable() {
            @Override
            public void run() {
                if (isPlaying) {
                    currentTimeIndex = (currentTimeIndex + 1) % 13;
                    timeScrubber.setProgress(currentTimeIndex);
                    updateTimeDisplay();
                    updateRadarData();

                    handler.postDelayed(this, 1000);
                }
            }
        });
    }

    private void stopAnimation() {
        isPlaying = false;
        playButton.setImageResource(R.drawable.ic_play);
        handler.removeCallbacksAndMessages(null);
    }

    private void startAnimations() {
        // Animate layer controls
        animationHelper.animateMetricCards(layerControlsContainer);

        // Animate storm tracking cards
        LinearLayout stormTrackingContainer = findViewById(R.id.stormTrackingContainer);
        animationHelper.animateMetricCards(stormTrackingContainer);

        // Animate play button
        animationHelper.animateButtonClick(playButton);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        this.googleMap = googleMap;

        // Configure map
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        googleMap.getUiSettings().setZoomControlsEnabled(false);
        googleMap.getUiSettings().setMyLocationButtonEnabled(false);
        googleMap.getUiSettings().setCompassEnabled(false);

        // Move camera to last selected location
        LatLng center = new LatLng(centerLat, centerLon);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 8));

        // Load initial radar data
        updateRadarData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
