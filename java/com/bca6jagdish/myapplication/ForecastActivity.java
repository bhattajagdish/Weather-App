package com.bca6jagdish.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.Locale;
import java.util.List;

public class ForecastActivity extends AppCompatActivity {

    private LineChart temperatureChart;
    private LinearLayout dailyForecastContainer;
    private ProgressBar loadingProgressBar;
    private TextView locationTextView;
    private AnimationHelper animationHelper;

    private List<DailyForecast> forecastData;
    private WeatherService weatherService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forecast);

        initializeViews();
        initializeData();
    }

    private void initializeViews() {
        temperatureChart = findViewById(R.id.temperatureChart);
        dailyForecastContainer = findViewById(R.id.dailyForecastContainer);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);
        locationTextView = findViewById(R.id.forecastLocationTextView);

        animationHelper = new AnimationHelper(this);

        // Setup toolbar
        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());
    }

    private void initializeData() {
        forecastData = new ArrayList<>();
        weatherService = new WeatherService(this);

        SharedPreferences prefs = getSharedPreferences("weather_prefs", MODE_PRIVATE);
        String displayName = prefs.getString("last_display_name", getString(R.string.city_name_default));
        float lastLat = prefs.getFloat("last_lat", 0f);
        float lastLon = prefs.getFloat("last_lon", 0f);

        locationTextView.setText(displayName);
        showLoading(true);

        if (lastLat != 0f || lastLon != 0f) {
            // Use coordinates if we have them
            weatherService.getForecastByCoords(lastLat, lastLon, new WeatherService.ForecastCallback() {
                @Override
                public void onSuccess(List<HourlyForecast> hourlyForecast, List<DailyForecast> dailyForecast) {
                    runOnUiThread(() -> {
                        forecastData.clear();
                        if (dailyForecast != null) {
                            forecastData.addAll(dailyForecast);
                        } else {
                            generateSampleForecastData();
                        }
                        setupTemperatureChart();
                        generateDailyForecast();
                        showLoading(false);
                        startAnimations();
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        forecastData.clear();
                        generateSampleForecastData();
                        setupTemperatureChart();
                        generateDailyForecast();
                        showLoading(false);
                    });
                }
            });
        } else {
            // Fallback to city name if coords missing
            weatherService.getForecast(displayName, new WeatherService.ForecastCallback() {
                @Override
                public void onSuccess(List<HourlyForecast> hourlyForecast, List<DailyForecast> dailyForecast) {
                    runOnUiThread(() -> {
                        forecastData.clear();
                        if (dailyForecast != null) {
                            forecastData.addAll(dailyForecast);
                        } else {
                            generateSampleForecastData();
                        }
                        setupTemperatureChart();
                        generateDailyForecast();
                        showLoading(false);
                        startAnimations();
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        forecastData.clear();
                        generateSampleForecastData();
                        setupTemperatureChart();
                        generateDailyForecast();
                        showLoading(false);
                    });
                }
            });
        }
    }

    private void generateSampleForecastData() {
        String[] days = {"Today", "Tomorrow", "Thursday", "Friday", "Saturday", "Sunday", "Monday"};
        String[] dates = {"Dec 7", "Dec 8", "Dec 9", "Dec 10", "Dec 11", "Dec 12", "Dec 13"};
        String[] conditions = {"partly-cloudy", "rainy", "rainy", "cloudy", "sunny", "sunny", "partly-cloudy"};
        int[] highTemps = {24, 22, 19, 21, 25, 26, 23};
        int[] lowTemps = {16, 14, 12, 13, 17, 18, 15};
        int[] precipitationChances = {10, 80, 60, 20, 5, 0, 15};
        double[] windSpeeds = {12, 18, 15, 10, 8, 6, 11};
        int[] humidityLevels = {65, 85, 75, 70, 55, 50, 60};
        int[] uvIndices = {5, 2, 3, 4, 7, 8, 6};
        String[] descriptions = {
                "Partly cloudy with gentle breeze",
                "Heavy rain expected throughout the day",
                "Morning showers, clearing in afternoon",
                "Overcast with occasional breaks",
                "Clear skies and plenty of sunshine",
                "Perfect weather for outdoor activities",
                "Partly cloudy with mild temperatures"
        };

        for (int i = 0; i < days.length; i++) {
            DailyForecast forecast = new DailyForecast();
            forecast.setDay(days[i]);
            forecast.setDate(dates[i]);
            forecast.setHighTemp(highTemps[i]);
            forecast.setLowTemp(lowTemps[i]);
            forecast.setCondition(conditions[i]);
            forecast.setPrecipitationChance(precipitationChances[i]);
            forecast.setWindSpeed(windSpeeds[i]);
            forecast.setHumidity(humidityLevels[i]);
            forecast.setUvIndex(uvIndices[i]);
            forecast.setDescription(descriptions[i]);
            forecast.setSunrise("6:42 AM");
            forecast.setSunset("7:28 PM");

            forecastData.add(forecast);
        }
    }

    private void setupTemperatureChart() {
        // Configure chart appearance
        temperatureChart.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
        temperatureChart.getDescription().setEnabled(false);
        temperatureChart.setTouchEnabled(true);
        temperatureChart.setDragEnabled(true);
        temperatureChart.setScaleEnabled(true);
        temperatureChart.setPinchZoom(true);

        // Configure X axis
        XAxis xAxis = temperatureChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < forecastData.size()) {
                    return forecastData.get(index).getDate();
                }
                return "";
            }
        });

        // Configure Y axis
        YAxis leftAxis = temperatureChart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(ContextCompat.getColor(this, R.color.grid_color));
        leftAxis.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int) value + "°";
            }
        });

        YAxis rightAxis = temperatureChart.getAxisRight();
        rightAxis.setEnabled(false);

        // Create data sets
        List<Entry> highTempEntries = new ArrayList<>();
        List<Entry> lowTempEntries = new ArrayList<>();

        for (int i = 0; i < forecastData.size(); i++) {
            DailyForecast forecast = forecastData.get(i);
            highTempEntries.add(new Entry(i, forecast.getHighTemp()));
            lowTempEntries.add(new Entry(i, forecast.getLowTemp()));
        }

        // High temperature line
        LineDataSet highTempSet = new LineDataSet(highTempEntries, "High");
        highTempSet.setColor(ContextCompat.getColor(this, R.color.orange_400));
        highTempSet.setLineWidth(3f);
        highTempSet.setCircleColor(ContextCompat.getColor(this, R.color.orange_400));
        highTempSet.setCircleRadius(6f);
        highTempSet.setDrawCircleHole(false);
        highTempSet.setValueTextColor(ContextCompat.getColor(this, R.color.text_primary));
        highTempSet.setValueTextSize(12f);
        highTempSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        // Low temperature line
        LineDataSet lowTempSet = new LineDataSet(lowTempEntries, "Low");
        lowTempSet.setColor(ContextCompat.getColor(this, R.color.blue_400));
        lowTempSet.setLineWidth(3f);
        lowTempSet.setCircleColor(ContextCompat.getColor(this, R.color.blue_400));
        lowTempSet.setCircleRadius(6f);
        lowTempSet.setDrawCircleHole(false);
        lowTempSet.setValueTextColor(ContextCompat.getColor(this, R.color.text_primary));
        lowTempSet.setValueTextSize(12f);
        lowTempSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        // Create chart data
        LineData lineData = new LineData(highTempSet, lowTempSet);
        lineData.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int) value + "°";
            }
        });

        temperatureChart.setData(lineData);
        temperatureChart.invalidate();

        // Animate chart
        temperatureChart.animateX(1000);
    }

    private void generateDailyForecast() {
        dailyForecastContainer.removeAllViews();

        for (int i = 0; i < forecastData.size(); i++) {
            DailyForecast forecast = forecastData.get(i);
            View forecastCard = createForecastCard(forecast, i);
            dailyForecastContainer.addView(forecastCard);
        }
    }

    private View createForecastCard(DailyForecast forecast, int position) {
        View cardView = getLayoutInflater().inflate(R.layout.item_daily_forecast, dailyForecastContainer, false);

        // Initialize views
        TextView dayTextView = cardView.findViewById(R.id.dayTextView);
        TextView dateTextView = cardView.findViewById(R.id.dateTextView);
        ImageView iconImageView = cardView.findViewById(R.id.iconImageView);
        TextView highTempTextView = cardView.findViewById(R.id.highTempTextView);
        TextView lowTempTextView = cardView.findViewById(R.id.lowTempTextView);
        TextView descriptionTextView = cardView.findViewById(R.id.descriptionTextView);
        TextView precipitationTextView = cardView.findViewById(R.id.precipitationTextView);
        LinearLayout detailsLayout = cardView.findViewById(R.id.detailsLayout);
        ImageView expandIcon = cardView.findViewById(R.id.expandIcon);

        // Set data
        dayTextView.setText(forecast.getDay());
        dateTextView.setText(forecast.getDate());
        highTempTextView.setText(forecast.getHighTemp() + "°");
        lowTempTextView.setText(forecast.getLowTemp() + "°");
        descriptionTextView.setText(forecast.getDescription());

        // Set weather icon
        int iconResource = WeatherIconHelper.getWeatherIconResource(forecast.getCondition());
        Glide.with(this)
                .load(iconResource)
                .into(iconImageView);

        // Show precipitation if available
        if (forecast.getPrecipitationChance() > 0) {
            precipitationTextView.setText(forecast.getPrecipitationChance() + "% rain");
            precipitationTextView.setVisibility(View.VISIBLE);
        } else {
            precipitationTextView.setVisibility(View.GONE);
        }

        // Setup expand/collapse functionality
        cardView.setOnClickListener(v -> {
            boolean isExpanded = detailsLayout.getVisibility() == View.VISIBLE;

            if (isExpanded) {
                detailsLayout.setVisibility(View.GONE);
                expandIcon.setRotation(0f);
            } else {
                detailsLayout.setVisibility(View.VISIBLE);
                expandIcon.setRotation(180f);

                // Populate detailed information
                populateForecastDetails(detailsLayout, forecast);
            }

            animationHelper.animateForecastCardExpansion(cardView, !isExpanded);
        });

        return cardView;
    }

    private void populateForecastDetails(LinearLayout detailsLayout, DailyForecast forecast) {
        // Wind speed
        TextView windSpeedTextView = detailsLayout.findViewById(R.id.windSpeedTextView);
        windSpeedTextView.setText(forecast.getWindSpeed() + " km/h");

        // Humidity
        TextView humidityTextView = detailsLayout.findViewById(R.id.humidityTextView);
        humidityTextView.setText(forecast.getHumidity() + "%");

        // UV Index
        TextView uvIndexTextView = detailsLayout.findViewById(R.id.uvIndexTextView);
        uvIndexTextView.setText(String.valueOf(forecast.getUvIndex()));

        // Precipitation progress bar
        android.widget.ProgressBar precipitationBar = detailsLayout.findViewById(R.id.precipitationBar);
        precipitationBar.setProgress(forecast.getPrecipitationChance());

        // Sunrise and sunset
        TextView sunriseTextView = detailsLayout.findViewById(R.id.sunriseTextView);
        sunriseTextView.setText(forecast.getSunrise());

        TextView sunsetTextView = detailsLayout.findViewById(R.id.sunsetTextView);
        sunsetTextView.setText(forecast.getSunset());
    }

    private void startAnimations() {
        // Animate forecast cards
        animationHelper.animateMetricCards(dailyForecastContainer);

        // Animate chart
        animationHelper.animateChartEntry(temperatureChart);
    }

    private void showLoading(boolean show) {
        loadingProgressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}
