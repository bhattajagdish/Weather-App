package com.bca6jagdish.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "WeatherFlowPrefs";

    private LinearLayout savedLocationsContainer;
    private AutoCompleteTextView newLocationInput;
    private ImageView addLocationButton;
    private Button saveSettingsButton;

    // Notification switches
    private Switch severeAlertsSwitch;
    private Switch dailyForecastSwitch;
    private Switch rainAlertsSwitch;
    private Switch tempAlertsSwitch;

    // Display settings
    private Spinner unitsSpinner;
    private Spinner themeSpinner;
    private Switch animationsSwitch;
    private Switch animatedIconsSwitch;

    // Alert thresholds
    private SeekBar windSpeedSeekBar;
    private SeekBar temperatureSeekBar;
    private SeekBar rainProbabilitySeekBar;
    private TextView windSpeedValue;
    private TextView temperatureValue;
    private TextView rainProbabilityValue;

    // Data & privacy
    private Switch locationServicesSwitch;
    private Switch backgroundRefreshSwitch;
    private Switch analyticsSwitch;

    private AnimationHelper animationHelper;
    private List<String> savedLocations;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initializeViews();
        loadSettings();
        setupListeners();
        generateSavedLocations();
        startAnimations();
    }

    private void initializeViews() {
        // Header
        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        // Location management
        savedLocationsContainer = findViewById(R.id.savedLocationsContainer);
        newLocationInput = findViewById(R.id.newLocationInput);
        addLocationButton = findViewById(R.id.addLocationButton);

        // Notification settings
        severeAlertsSwitch = findViewById(R.id.severeAlertsSwitch);
        dailyForecastSwitch = findViewById(R.id.dailyForecastSwitch);
        rainAlertsSwitch = findViewById(R.id.rainAlertsSwitch);
        tempAlertsSwitch = findViewById(R.id.tempAlertsSwitch);

        // Display settings
        unitsSpinner = findViewById(R.id.unitsSpinner);
        themeSpinner = findViewById(R.id.themeSpinner);
        animationsSwitch = findViewById(R.id.animationsSwitch);
        animatedIconsSwitch = findViewById(R.id.animatedIconsSwitch);

        // Alert thresholds
        windSpeedSeekBar = findViewById(R.id.windSpeedSeekBar);
        temperatureSeekBar = findViewById(R.id.temperatureSeekBar);
        rainProbabilitySeekBar = findViewById(R.id.rainProbabilitySeekBar);
        windSpeedValue = findViewById(R.id.windSpeedValue);
        temperatureValue = findViewById(R.id.temperatureValue);
        rainProbabilityValue = findViewById(R.id.rainProbabilityValue);

        // Data & privacy
        locationServicesSwitch = findViewById(R.id.locationServicesSwitch);
        backgroundRefreshSwitch = findViewById(R.id.backgroundRefreshSwitch);
        analyticsSwitch = findViewById(R.id.analyticsSwitch);

        // Save button
        saveSettingsButton = findViewById(R.id.saveSettingsButton);

        animationHelper = new AnimationHelper(this);
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        savedLocations = new ArrayList<>();

        // Setup spinners
        setupUnitsSpinner();
        setupThemeSpinner();
        setupLocationAutocomplete();
    }

    private void setupUnitsSpinner() {
        String[] units = {"Metric (°C, km/h)", "Imperial (°F, mph)", "Mixed (°C, mph)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitsSpinner.setAdapter(adapter);
    }

    private void setupThemeSpinner() {
        String[] themes = {"Auto (Weather-based)", "Dark", "Light"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, themes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        themeSpinner.setAdapter(adapter);
    }

    private void setupLocationAutocomplete() {
        String[] cities = {
                "New York, US", "Los Angeles, US", "Chicago, US", "Houston, US",
                "London, UK", "Paris, France", "Berlin, Germany", "Tokyo, Japan",
                "Sydney, Australia", "Toronto, Canada", "Mumbai, India", "São Paulo, Brazil"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cities);
        newLocationInput.setAdapter(adapter);
        newLocationInput.setThreshold(2);
    }

    private void loadSettings() {
        // Load locations
        String savedLocationsStr = preferences.getString("saved_locations", "New York, US|London, UK|Tokyo, JP|Sydney, AU");
        savedLocations.clear();
        for (String loc : savedLocationsStr.split("\\|")) {
            if (!loc.trim().isEmpty()) {
                savedLocations.add(loc);
            }
        }

        // Load notification settings
        severeAlertsSwitch.setChecked(preferences.getBoolean("severe_alerts", true));
        dailyForecastSwitch.setChecked(preferences.getBoolean("daily_forecast", true));
        rainAlertsSwitch.setChecked(preferences.getBoolean("rain_alerts", false));
        tempAlertsSwitch.setChecked(preferences.getBoolean("temp_alerts", true));

        // Load display settings
        unitsSpinner.setSelection(preferences.getInt("units", 0));
        themeSpinner.setSelection(preferences.getInt("theme", 0));
        animationsSwitch.setChecked(preferences.getBoolean("animations", true));
        animatedIconsSwitch.setChecked(preferences.getBoolean("animated_icons", true));

        // Load alert thresholds
        int windSpeed = preferences.getInt("wind_threshold", 50);
        int temperature = preferences.getInt("temp_threshold", 35);
        int rainProbability = preferences.getInt("rain_threshold", 70);

        windSpeedSeekBar.setProgress(windSpeed);
        temperatureSeekBar.setProgress(temperature);
        rainProbabilitySeekBar.setProgress(rainProbability);

        updateThresholdValues();

        // Load data & privacy settings
        locationServicesSwitch.setChecked(preferences.getBoolean("location_services", true));
        backgroundRefreshSwitch.setChecked(preferences.getBoolean("background_refresh", true));
        analyticsSwitch.setChecked(preferences.getBoolean("analytics", false));
    }

    private void setupListeners() {
        // Add location
        addLocationButton.setOnClickListener(v -> addNewLocation());

        newLocationInput.setOnEditorActionListener((v, actionId, event) -> {
            addNewLocation();
            return true;
        });

        // Seek bar listeners
        windSpeedSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                windSpeedValue.setText(progress + " km/h");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        temperatureSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                temperatureValue.setText(progress + "°C");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        rainProbabilitySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rainProbabilityValue.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Save settings
        saveSettingsButton.setOnClickListener(v -> saveSettings());
    }

    private void updateThresholdValues() {
        windSpeedValue.setText(windSpeedSeekBar.getProgress() + " km/h");
        temperatureValue.setText(temperatureSeekBar.getProgress() + "°C");
        rainProbabilityValue.setText(rainProbabilitySeekBar.getProgress() + "%");
    }

    private void generateSavedLocations() {
        savedLocationsContainer.removeAllViews();

        for (int i = 0; i < savedLocations.size(); i++) {
            String location = savedLocations.get(i);
            View locationView = createLocationItem(location, i);
            savedLocationsContainer.addView(locationView);
        }
    }

    private View createLocationItem(String location, int position) {
        View locationView = getLayoutInflater().inflate(R.layout.item_saved_location, savedLocationsContainer, false);

        TextView locationNameTextView = locationView.findViewById(R.id.locationNameTextView);
        TextView locationWeatherTextView = locationView.findViewById(R.id.locationWeatherTextView);
        ImageView deleteButton = locationView.findViewById(R.id.deleteButton);

        locationNameTextView.setText(location);
        locationWeatherTextView.setText("22° • Partly Cloudy");

        if (position == 0) {
            locationView.findViewById(R.id.defaultBadge).setVisibility(View.VISIBLE);
        }

        deleteButton.setOnClickListener(v -> {
            if (position > 0) { // Can't delete default location
                savedLocations.remove(position);
                persistLocations();
                generateSavedLocations();
                showToast(location + " removed from saved locations");
            } else {
                showToast("Cannot delete default location");
            }
        });

        return locationView;
    }

    private void persistLocations() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < savedLocations.size(); i++) {
            sb.append(savedLocations.get(i));
            if (i < savedLocations.size() - 1) sb.append("|");
        }
        preferences.edit().putString("saved_locations", sb.toString()).apply();
    }

    private void addNewLocation() {
        String location = newLocationInput.getText().toString().trim();
        if (!location.isEmpty()) {
            savedLocations.add(location);
            persistLocations();
            generateSavedLocations();
            newLocationInput.setText("");
            showToast(location + " added to saved locations");
        }
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = preferences.edit();

        // Save notification settings
        editor.putBoolean("severe_alerts", severeAlertsSwitch.isChecked());
        editor.putBoolean("daily_forecast", dailyForecastSwitch.isChecked());
        editor.putBoolean("rain_alerts", rainAlertsSwitch.isChecked());
        editor.putBoolean("temp_alerts", tempAlertsSwitch.isChecked());

        // Save display settings
        int themePosition = themeSpinner.getSelectedItemPosition();
        editor.putInt("units", unitsSpinner.getSelectedItemPosition());
        editor.putInt("theme", themePosition);
        editor.putBoolean("animations", animationsSwitch.isChecked());
        editor.putBoolean("animated_icons", animatedIconsSwitch.isChecked());

        // Apply Global Theme
        if (themePosition == 1) { // Dark
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES);
        } else if (themePosition == 2) { // Light
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        } else { // Auto
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }

        // Save alert thresholds
        editor.putInt("wind_threshold", windSpeedSeekBar.getProgress());
        editor.putInt("temp_threshold", temperatureSeekBar.getProgress());
        editor.putInt("rain_threshold", rainProbabilitySeekBar.getProgress());

        // Save data & privacy settings
        editor.putBoolean("location_services", locationServicesSwitch.isChecked());
        editor.putBoolean("background_refresh", backgroundRefreshSwitch.isChecked());
        editor.putBoolean("analytics", analyticsSwitch.isChecked());

        editor.apply();

        showToast("Settings saved successfully!");
        animationHelper.animateSuccess(saveSettingsButton);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void startAnimations() {
        // Animate settings sections
        LinearLayout mainContainer = findViewById(R.id.mainContainer);
        animationHelper.animateMetricCards(mainContainer);
    }
}
