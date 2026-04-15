package com.bca6jagdish.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    // UI Components
    private TextView cityNameTextView, temperatureTextView, descriptionTextView;
    private TextView feelsLikeTextView, humidityTextView, windSpeedTextView;
    private TextView pressureTextView, uvIndexTextView;
    private ImageView weatherIconImageView, locationButton;
    private AutoCompleteTextView locationSearchView;
    private LinearLayout alertBanner, metricsContainer, hourlyForecastContainer;
    private TextView alertMessageTextView;
    private ProgressBar loadingProgressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private BottomNavigationView bottomNavigationView;

    // Weather data
    private WeatherService weatherService;
    private CurrentWeather currentWeather;
    private List<HourlyForecast> hourlyForecasts;
    private List<String> citySuggestions;
    private List<LocationSuggestion> locationSuggestions;
    private ArrayAdapter<String> searchAdapter;

    // Location
    private FusedLocationProviderClient fusedLocationClient;

    // Animation
    private AnimationHelper animationHelper;
    private final Handler handler = new Handler();
    private Runnable searchDebounceRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences("WeatherFlowPrefs", MODE_PRIVATE);
        int themePosition = prefs.getInt("theme", 0);
        if (themePosition == 1) { // Dark
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES);
        } else if (themePosition == 2) { // Light
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        } else { // Auto
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        initializeServices();
        setupListeners();
        loadInitialData();
    }

    private void initializeViews() {
        // Initialize UI components
        cityNameTextView = findViewById(R.id.cityNameTextView);
        temperatureTextView = findViewById(R.id.temperatureTextView);
        descriptionTextView = findViewById(R.id.descriptionTextView);
        feelsLikeTextView = findViewById(R.id.feelsLikeTextView);
        humidityTextView = findViewById(R.id.humidityTextView);
        windSpeedTextView = findViewById(R.id.windSpeedTextView);
        pressureTextView = findViewById(R.id.pressureTextView);
        uvIndexTextView = findViewById(R.id.uvIndexTextView);
        weatherIconImageView = findViewById(R.id.weatherIconImageView);
        locationButton = findViewById(R.id.locationButton);
        locationSearchView = findViewById(R.id.locationSearchView);
        alertBanner = findViewById(R.id.alertBanner);
        alertMessageTextView = findViewById(R.id.alertMessageTextView);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        metricsContainer = findViewById(R.id.metricsContainer);
        hourlyForecastContainer = findViewById(R.id.hourlyForecastContainer);

        // Initialize animation helper
        animationHelper = new AnimationHelper(this);

        // Setup search autocomplete
        citySuggestions = new ArrayList<>();
        locationSuggestions = new ArrayList<>();
        searchAdapter = new ArrayAdapter<String>(this, R.layout.item_dropdown, citySuggestions) {
            @NonNull
            @Override
            public android.widget.Filter getFilter() {
                return new android.widget.Filter() {
                    @Override
                    protected FilterResults performFiltering(CharSequence constraint) {
                        FilterResults results = new FilterResults();
                        results.values = citySuggestions;
                        results.count = citySuggestions.size();
                        return results;
                    }
                    @Override
                    protected void publishResults(CharSequence constraint, FilterResults results) {
                        notifyDataSetChanged();
                    }
                };
            }
        };
        locationSearchView.setAdapter(searchAdapter);

        // Hide alert banner initially
        alertBanner.setVisibility(View.GONE);
    }

    private void initializeServices() {
        weatherService = new WeatherService(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize with sample data
        currentWeather = new CurrentWeather();
        hourlyForecasts = new ArrayList<>();
        generateSampleData();
    }

    private void setupListeners() {
        // Location button click
        locationButton.setOnClickListener(v -> getCurrentLocation());

        // Search functionality with debounce to avoid excessive API calls
        locationSearchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchDebounceRunnable != null) {
                    handler.removeCallbacks(searchDebounceRunnable);
                }
                if (s.length() > 2) {
                    String query = s.toString();
                    searchDebounceRunnable = () -> updateSearchSuggestions(query);
                    handler.postDelayed(searchDebounceRunnable, 400);
                } else {
                    searchAdapter.clear();
                    locationSuggestions.clear();
                    searchAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        locationSearchView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < locationSuggestions.size()) {
                LocationSuggestion selected = locationSuggestions.get(position);
                searchLocation(selected);
                locationSearchView.setText("");
                locationSearchView.dismissDropDown();
            }
        });

        // Search button click
        findViewById(R.id.searchButton).setOnClickListener(v -> {
            String query = locationSearchView.getText().toString().trim();
            if (query.length() > 0) {
                performSearch(query);
            }
        });

        // Search when user presses Enter/Go
        locationSearchView.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_GO
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                String query = locationSearchView.getText().toString().trim();
                if (query.length() > 0) {
                    performSearch(query);
                    return true;
                }
            }
            return false;
        });

        // Swipe to refresh
        swipeRefreshLayout.setOnRefreshListener(() -> {
            refreshWeatherData();
            swipeRefreshLayout.setRefreshing(false);
        });

        // Bottom navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_current) {
                // Already on current weather screen
                return true;
            } else if (itemId == R.id.nav_forecast) {
                startActivity(new Intent(this, ForecastActivity.class));
                return true;
            } else if (itemId == R.id.nav_radar) {
                startActivity(new Intent(this, RadarActivity.class));
                return true;
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }

            return false;
        });

        // Quick action buttons
        findViewById(R.id.radarQuickAction).setOnClickListener(v -> startActivity(new Intent(this, RadarActivity.class)));

        findViewById(R.id.forecastQuickAction).setOnClickListener(v -> startActivity(new Intent(this, ForecastActivity.class)));
    }

    private void loadInitialData() {
        showLoading(true);
        // Load default weather for Kathmandu (NP = Nepal country code)
        fetchWeatherForLocation("Kathmandu,NP");
    }

    private void generateSampleData() {
        // Sample current weather data
        currentWeather.setCity("New York");
        currentWeather.setCountry("US");
        currentWeather.setTemperature(22.0);
        currentWeather.setFeelsLike(24.0);
        currentWeather.setCondition("partly-cloudy");
        currentWeather.setDescription("Partly Cloudy");
        currentWeather.setHumidity(65);
        currentWeather.setWindSpeed(12.0);
        currentWeather.setPressure(1013);
        currentWeather.setUvIndex(5);

        // Sample hourly forecast data
        String[] times = {"12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00", "19:00"};
        String[] conditions = {"partly-cloudy", "sunny", "sunny", "cloudy", "rainy", "rainy", "cloudy", "cloudy"};
        int[] temperatures = {22, 23, 24, 23, 21, 20, 19, 18};
        int[] precipitationChances = {0, 0, 0, 10, 60, 80, 40, 20};

        hourlyForecasts.clear();
        for (int i = 0; i < times.length; i++) {
            HourlyForecast forecast = new HourlyForecast();
            forecast.setTime(times[i]);
            forecast.setTemperature(temperatures[i]);
            forecast.setCondition(conditions[i]);
            forecast.setPrecipitationChance(precipitationChances[i]);
            hourlyForecasts.add(forecast);
        }
    }

    private void updateWeatherDisplay() {
        runOnUiThread(() -> {
            cityNameTextView.setText(String.format(Locale.getDefault(), "%s, %s", currentWeather.getCity(), currentWeather.getCountry()));
            temperatureTextView.setText(String.format(Locale.getDefault(), "%.0f°", currentWeather.getTemperature()));
            descriptionTextView.setText(currentWeather.getDescription());
            feelsLikeTextView.setText(String.format(Locale.getDefault(), "Feels like %.0f°", currentWeather.getFeelsLike()));
            humidityTextView.setText(String.format(Locale.getDefault(), "%d%%", currentWeather.getHumidity()));
            windSpeedTextView.setText(String.format(Locale.getDefault(), "%.0f km/h", currentWeather.getWindSpeed()));
            pressureTextView.setText(String.format(Locale.getDefault(), "%d hPa", currentWeather.getPressure()));
            int uv = currentWeather.getUvIndex();
            uvIndexTextView.setText(uv > 0 ? String.format(Locale.getDefault(), "%d Moderate", uv) : "N/A");

            // Update weather icon
            int iconResource = WeatherIconHelper.getWeatherIconResource(currentWeather.getCondition());
            Glide.with(this)
                    .load(iconResource)
                    .into(weatherIconImageView);

            // Update background based on weather condition
            updateBackgroundForWeather(currentWeather.getCondition());
        });
    }

    private void generateHourlyForecast() {
        hourlyForecastContainer.removeAllViews();

        for (HourlyForecast forecast : hourlyForecasts) {
            View hourView = getLayoutInflater().inflate(R.layout.item_hourly_forecast, hourlyForecastContainer, false);

            TextView timeTextView = hourView.findViewById(R.id.timeTextView);
            ImageView iconImageView = hourView.findViewById(R.id.iconImageView);
            TextView tempTextView = hourView.findViewById(R.id.tempTextView);
            TextView precipitationTextView = hourView.findViewById(R.id.precipitationTextView);

            timeTextView.setText(forecast.getTime());
            tempTextView.setText(String.format(Locale.getDefault(), "%d°", forecast.getTemperature()));

            int iconResource = WeatherIconHelper.getWeatherIconResource(forecast.getCondition());
            Glide.with(this)
                    .load(iconResource)
                    .into(iconImageView);

            if (forecast.getPrecipitationChance() > 0) {
                precipitationTextView.setText(String.format(Locale.getDefault(), "%d%%", forecast.getPrecipitationChance()));
                precipitationTextView.setVisibility(View.VISIBLE);
            } else {
                precipitationTextView.setVisibility(View.GONE);
            }

            hourlyForecastContainer.addView(hourView);
        }
    }

    private void updateBackgroundForWeather(String condition) {
        // Keep a consistent light blue background on the home screen
        findViewById(R.id.mainLayout).setBackgroundResource(R.drawable.bg_default);
    }

    private void updateSearchSuggestions(String query) {
        if (query.length() < 2) {
            citySuggestions.clear();
            locationSuggestions.clear();
            searchAdapter.notifyDataSetChanged();
            return;
        }

        weatherService.fetchGeocodingSuggestions(query, new WeatherService.GeocodingCallback() {
            @Override
            public void onSuccess(List<LocationSuggestion> suggestions) {
                runOnUiThread(() -> {
                    searchAdapter.clear();
                    locationSuggestions.clear();
                    for (LocationSuggestion s : suggestions) {
                        searchAdapter.add(s.getDisplayName());
                        locationSuggestions.add(s);
                    }
                    searchAdapter.notifyDataSetChanged();
                    locationSearchView.showDropDown();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    searchAdapter.clear();
                    locationSuggestions.clear();
                    searchAdapter.notifyDataSetChanged();
                });
            }
        });
    }

    private void performSearch(String query) {
        // Hide keyboard
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(locationSearchView.getWindowToken(), 0);
        }

        showLoading(true);
        weatherService.fetchGeocodingSuggestions(query, new WeatherService.GeocodingCallback() {
            @Override
            public void onSuccess(List<LocationSuggestion> suggestions) {
                runOnUiThread(() -> {
                    if (suggestions.isEmpty()) {
                        showLoading(false);
                        Toast.makeText(MainActivity.this, "Location not found. Try a different search.", Toast.LENGTH_SHORT).show();
                    } else {
                        searchLocation(suggestions.get(0));
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(MainActivity.this, "Search failed: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void searchLocation(LocationSuggestion location) {
        showLoading(true);
        fetchWeatherByCoords(location.getLat(), location.getLon(), location.getDisplayName());
    }

    private void fetchWeatherForLocation(String cityQuery) {
        weatherService.getCurrentWeather(cityQuery, new WeatherService.WeatherCallback() {
            @Override
            public void onSuccess(CurrentWeather weather) {
                runOnUiThread(() -> {
                    currentWeather = weather;
                    saveLastLocationFromCurrentWeather();
                    weatherService.getForecast(cityQuery, new WeatherService.ForecastCallback() {
                        @Override
                        public void onSuccess(List<HourlyForecast> hourly, List<DailyForecast> daily) {
                            runOnUiThread(() -> {
                                hourlyForecasts = hourly != null ? hourly : new ArrayList<>();
                                updateWeatherDisplay();
                                generateHourlyForecast();
                                showLoading(false);
                                startAnimations();
                            });
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                hourlyForecasts = new ArrayList<>();
                                updateWeatherDisplay();
                                generateHourlyForecast();
                                showLoading(false);
                                startAnimations();
                            });
                        }
                    });
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(MainActivity.this, "Failed to load weather: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void fetchWeatherByCoords(double lat, double lon, String displayName) {
        weatherService.getCurrentWeatherByCoords(lat, lon, new WeatherService.WeatherCallback() {
            @Override
            public void onSuccess(CurrentWeather weather) {
                runOnUiThread(() -> {
                    currentWeather = weather;
                    saveLastLocationFromCurrentWeather(displayName);
                    weatherService.getForecastByCoords(lat, lon, new WeatherService.ForecastCallback() {
                        @Override
                        public void onSuccess(List<HourlyForecast> hourly, List<DailyForecast> daily) {
                            runOnUiThread(() -> {
                                hourlyForecasts = hourly != null ? hourly : new ArrayList<>();
                                updateWeatherDisplay();
                                generateHourlyForecast();
                                showLoading(false);
                                startAnimations();
                                Toast.makeText(MainActivity.this, "Weather for " + displayName, Toast.LENGTH_SHORT).show();
                            });
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                hourlyForecasts = new ArrayList<>();
                                updateWeatherDisplay();
                                generateHourlyForecast();
                                showLoading(false);
                                startAnimations();
                                Toast.makeText(MainActivity.this, "Weather for " + displayName, Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(MainActivity.this, "Failed to load weather: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void saveLastLocationFromCurrentWeather() {
        saveLastLocationFromCurrentWeather(null);
    }

    private void saveLastLocationFromCurrentWeather(String displayNameOverride) {
        if (currentWeather == null) return;

        String displayName;
        if (displayNameOverride != null && !displayNameOverride.isEmpty()) {
            displayName = displayNameOverride;
        } else {
            displayName = String.format(Locale.getDefault(), "%s, %s",
                    currentWeather.getCity(), currentWeather.getCountry());
        }

        SharedPreferences prefs = getSharedPreferences("weather_prefs", MODE_PRIVATE);
        prefs.edit()
                .putString("last_display_name", displayName)
                .putFloat("last_lat", (float) currentWeather.getLatitude())
                .putFloat("last_lon", (float) currentWeather.getLongitude())
                .apply();
    }

    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        showLoading(true);

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double lat = location.getLatitude();
                        double lon = location.getLongitude();
                        fetchWeatherByCoords(lat, lon, "Current Location");
                    } else {
                        showLoading(false);
                        Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void refreshWeatherData() {
        showLoading(true);
        String cityQuery = currentWeather.getCity() + "," + currentWeather.getCountry();
        weatherService.getCurrentWeather(cityQuery, new WeatherService.WeatherCallback() {
            @Override
            public void onSuccess(CurrentWeather weather) {
                runOnUiThread(() -> {
                    currentWeather = weather;
                    weatherService.getForecast(cityQuery, new WeatherService.ForecastCallback() {
                        @Override
                        public void onSuccess(List<HourlyForecast> hourly, List<DailyForecast> daily) {
                            runOnUiThread(() -> {
                                hourlyForecasts = hourly != null ? hourly : new ArrayList<>();
                                updateWeatherDisplay();
                                generateHourlyForecast();
                                showLoading(false);
                                Toast.makeText(MainActivity.this, "Weather refreshed", Toast.LENGTH_SHORT).show();
                            });
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                hourlyForecasts = new ArrayList<>();
                                updateWeatherDisplay();
                                generateHourlyForecast();
                                showLoading(false);
                            });
                        }
                    });
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(MainActivity.this, "Refresh failed: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void startAnimations() {
        animationHelper.animateWeatherIcon(weatherIconImageView);
        animationHelper.animateTemperatureDisplay(temperatureTextView);
        animationHelper.animateMetricCards(metricsContainer);
        animationHelper.animateHourlyForecast(hourlyForecastContainer);
    }

    private void showLoading(boolean show) {
        loadingProgressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        findViewById(R.id.contentLayout).setAlpha(show ? 0.5f : 1.0f);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}