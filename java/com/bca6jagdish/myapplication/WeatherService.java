package com.bca6jagdish.myapplication;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class WeatherService {
    
    private static final String TAG = "WeatherService";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/";
    private static final String GEO_URL = "https://api.openweathermap.org/geo/1.0/";
    
    private OkHttpClient client;
    private Context context;
    
    public WeatherService(Context context) {
        this.context = context;
        this.client = new OkHttpClient();
    }
    
    public interface WeatherCallback {
        void onSuccess(CurrentWeather weather);
        void onError(String error);
    }
    
    public interface ForecastCallback {
        void onSuccess(List<HourlyForecast> hourlyForecast, List<DailyForecast> dailyForecast);
        void onError(String error);
    }
    
    private String getApiKey() {
        return BuildConfig.OPENWEATHER_API_KEY;
    }
    
    public void getCurrentWeather(String city, WeatherCallback callback) {
        String url = BASE_URL + "weather?q=" + city + "&appid=" + getApiKey() + "&units=metric";
        
        Request request = new Request.Builder()
                .url(url)
                .build();
        
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Failed to fetch weather data", e);
                callback.onError("Failed to fetch weather data");
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String responseData = response.body().string();
                        CurrentWeather weather = parseCurrentWeather(responseData);
                        callback.onSuccess(weather);
                    } catch (JSONException e) {
                        Log.e(TAG, "Failed to parse weather data", e);
                        callback.onError("Failed to parse weather data");
                    }
                } else {
                    callback.onError(getErrorMessage(response.code(), "weather"));
                }
            }
        });
    }
    
    public void getForecast(String city, ForecastCallback callback) {
        String url = BASE_URL + "forecast?q=" + city + "&appid=" + getApiKey() + "&units=metric";
        
        Request request = new Request.Builder()
                .url(url)
                .build();
        
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Failed to fetch forecast data", e);
                callback.onError("Failed to fetch forecast data");
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String responseData = response.body().string();
                        List<HourlyForecast> hourlyForecast = parseHourlyForecast(responseData);
                        List<DailyForecast> dailyForecast = parseDailyForecast(responseData);
                        callback.onSuccess(hourlyForecast, dailyForecast);
                    } catch (JSONException e) {
                        Log.e(TAG, "Failed to parse forecast data", e);
                        callback.onError("Failed to parse forecast data");
                    }
                } else {
                    callback.onError(getErrorMessage(response.code(), "forecast"));
                }
            }
        });
    }
    
    public void getCurrentWeatherByCoords(double lat, double lon, WeatherCallback callback) {
        String url = BASE_URL + "weather?lat=" + lat + "&lon=" + lon + "&appid=" + getApiKey() + "&units=metric";
        
        Request request = new Request.Builder()
                .url(url)
                .build();
        
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Failed to fetch weather data", e);
                callback.onError("Failed to fetch weather data");
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String responseData = response.body().string();
                        CurrentWeather weather = parseCurrentWeather(responseData);
                        callback.onSuccess(weather);
                    } catch (JSONException e) {
                        Log.e(TAG, "Failed to parse weather data", e);
                        callback.onError("Failed to parse weather data");
                    }
                } else {
                    callback.onError(getErrorMessage(response.code(), "weather"));
                }
            }
        });
    }
    
    private String getErrorMessage(int code, String type) {
        if (code == 401) {
            return "Invalid API key. Get a free key at openweathermap.org, add it to local.properties as OPENWEATHER_API_KEY, then rebuild the app.";
        }
        if (code == 429) {
            return "API limit reached. Try again later.";
        }
        return "Request failed (" + code + ")";
    }
    
    private CurrentWeather parseCurrentWeather(String jsonData) throws JSONException {
        JSONObject json = new JSONObject(jsonData);
        CurrentWeather weather = new CurrentWeather();
        
        // Parse main weather data
        JSONObject main = json.getJSONObject("main");
        weather.setTemperature(main.getDouble("temp"));
        weather.setFeelsLike(main.getDouble("feels_like"));
        weather.setHumidity(main.getInt("humidity"));
        weather.setPressure(main.getInt("pressure"));
        
        // Parse weather condition
        JSONArray weatherArray = json.getJSONArray("weather");
        if (weatherArray.length() > 0) {
            JSONObject weatherObj = weatherArray.getJSONObject(0);
            weather.setDescription(weatherObj.getString("description"));
            weather.setCondition(mapWeatherCondition(weatherObj.getString("main")));
        }
        
        // Parse wind data (OpenWeatherMap returns m/s, convert to km/h)
        JSONObject wind = json.getJSONObject("wind");
        weather.setWindSpeed(wind.getDouble("speed") * 3.6);
        
        // Parse city name
        weather.setCity(json.getString("name"));
        
        // Parse country
        JSONObject sys = json.getJSONObject("sys");
        weather.setCountry(sys.getString("country"));

        // Parse coordinates if available
        if (json.has("coord")) {
            JSONObject coord = json.getJSONObject("coord");
            weather.setLatitude(coord.optDouble("lat", 0.0));
            weather.setLongitude(coord.optDouble("lon", 0.0));
        }
        
        // UV index - not in free current weather API, set default
        weather.setUvIndex(0);
        
        return weather;
    }
    
    private List<HourlyForecast> parseHourlyForecast(String jsonData) throws JSONException {
        List<HourlyForecast> forecasts = new ArrayList<>();
        JSONObject json = new JSONObject(jsonData);
        JSONArray list = json.getJSONArray("list");
        
        for (int i = 0; i < Math.min(list.length(), 8); i++) {
            JSONObject item = list.getJSONObject(i);
            HourlyForecast forecast = new HourlyForecast();
            
            // Parse time
            String dateTime = item.getString("dt_txt");
            forecast.setTime(dateTime.split(" ")[1].substring(0, 5));
            
            // Parse temperature
            JSONObject main = item.getJSONObject("main");
            forecast.setTemperature((int) Math.round(main.getDouble("temp")));
            
            // Parse weather condition
            JSONArray weatherArray = item.getJSONArray("weather");
            if (weatherArray.length() > 0) {
                JSONObject weatherObj = weatherArray.getJSONObject(0);
                forecast.setCondition(mapWeatherCondition(weatherObj.getString("main")));
            }
            
            // Parse precipitation chance (if available)
            if (item.has("pop")) {
                forecast.setPrecipitationChance((int) Math.round(item.getDouble("pop") * 100));
            }
            
            // Parse wind speed
            JSONObject wind = item.getJSONObject("wind");
            forecast.setWindSpeed(wind.getDouble("speed"));
            
            // Parse humidity
            forecast.setHumidity(main.getInt("humidity"));
            
            forecasts.add(forecast);
        }
        
        return forecasts;
    }
    
    private List<DailyForecast> parseDailyForecast(String jsonData) throws JSONException {
        List<DailyForecast> forecasts = new ArrayList<>();
        JSONObject json = new JSONObject(jsonData);
        JSONArray list = json.getJSONArray("list");
        
        for (int i = 0; i < Math.min(list.length(), 40); i += 8) {
            JSONObject item = list.getJSONObject(i);
            DailyForecast forecast = new DailyForecast();
            
            // Parse date
            String dateTime = item.getString("dt_txt");
            forecast.setDate(dateTime.split(" ")[0]);
            
            // Parse temperatures
            JSONObject main = item.getJSONObject("main");
            forecast.setHighTemp((int) Math.round(main.getDouble("temp_max")));
            forecast.setLowTemp((int) Math.round(main.getDouble("temp_min")));
            
            // Parse weather condition
            JSONArray weatherArray = item.getJSONArray("weather");
            if (weatherArray.length() > 0) {
                JSONObject weatherObj = weatherArray.getJSONObject(0);
                forecast.setCondition(mapWeatherCondition(weatherObj.getString("main")));
                forecast.setDescription(weatherObj.getString("description"));
            }
            
            // Parse wind speed
            JSONObject wind = item.getJSONObject("wind");
            forecast.setWindSpeed(wind.getDouble("speed"));
            
            // Parse humidity
            forecast.setHumidity(main.getInt("humidity"));
            
            // Parse pressure
            forecast.setPressure(main.getInt("pressure"));
            
            forecasts.add(forecast);
        }
        
        return forecasts;
    }
    
    private String mapWeatherCondition(String mainCondition) {
        switch (mainCondition.toLowerCase()) {
            case "clear":
                return "sunny";
            case "clouds":
                return "cloudy";
            case "rain":
            case "drizzle":
                return "rainy";
            case "thunderstorm":
                return "stormy";
            case "snow":
                return "snowy";
            case "mist":
            case "fog":
                return "foggy";
            default:
                return "partly-cloudy";
        }
    }
    
    /**
     * Fetches location suggestions from OpenWeatherMap Geocoding API.
     * Supports any city, area, or place name worldwide (e.g., Kathmandu, Attariya, Lalitpur).
     */
    public void fetchGeocodingSuggestions(String query, GeocodingCallback callback) {
        if (query == null || query.trim().isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }
        
        try {
            String encodedQuery = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name());
            String url = GEO_URL + "direct?q=" + encodedQuery + "&limit=5&appid=" + getApiKey();
            
            Request request = new Request.Builder()
                    .url(url)
                    .build();
            
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Failed to fetch location suggestions", e);
                    callback.onError("Failed to search locations");
                }
                
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        try {
                            String responseData = response.body().string();
                            List<LocationSuggestion> suggestions = parseGeocodingResponse(responseData);
                            callback.onSuccess(suggestions);
                        } catch (JSONException e) {
                            Log.e(TAG, "Failed to parse geocoding data", e);
                            callback.onError("Failed to parse locations");
                        }
                    } else {
                        callback.onError(getErrorMessage(response.code(), "search"));
                    }
                }
            });
        } catch (UnsupportedEncodingException e) {
            callback.onError("Invalid search query");
        }
    }
    
    private List<LocationSuggestion> parseGeocodingResponse(String jsonData) throws JSONException {
        List<LocationSuggestion> suggestions = new ArrayList<>();
        JSONArray jsonArray = new JSONArray(jsonData);
        
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject obj = jsonArray.getJSONObject(i);
            String name = obj.getString("name");
            String country = obj.optString("country", "");
            String state = obj.optString("state", "");
            double lat = obj.getDouble("lat");
            double lon = obj.getDouble("lon");
            suggestions.add(new LocationSuggestion(name, country, state, lat, lon));
        }
        
        return suggestions;
    }
    
    public void getForecastByCoords(double lat, double lon, ForecastCallback callback) {
        String url = BASE_URL + "forecast?lat=" + lat + "&lon=" + lon + "&appid=" + getApiKey() + "&units=metric";
        
        Request request = new Request.Builder()
                .url(url)
                .build();
        
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Failed to fetch forecast data", e);
                callback.onError("Failed to fetch forecast data");
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String responseData = response.body().string();
                        List<HourlyForecast> hourlyForecast = parseHourlyForecast(responseData);
                        List<DailyForecast> dailyForecast = parseDailyForecast(responseData);
                        callback.onSuccess(hourlyForecast, dailyForecast);
                    } catch (JSONException e) {
                        Log.e(TAG, "Failed to parse forecast data", e);
                        callback.onError("Failed to parse forecast data");
                    }
                } else {
                    callback.onError(getErrorMessage(response.code(), "forecast"));
                }
            }
        });
    }
    
    public interface GeocodingCallback {
        void onSuccess(List<LocationSuggestion> suggestions);
        void onError(String error);
    }
}