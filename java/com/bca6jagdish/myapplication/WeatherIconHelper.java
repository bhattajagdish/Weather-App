package com.bca6jagdish.myapplication;

public class WeatherIconHelper {
    
    public static int getWeatherIconResource(String condition) {
        if (condition == null) return R.drawable.ic_weather_partly_cloudy;
        
        switch (condition.toLowerCase()) {
            case "sunny":
            case "clear":
                return R.drawable.ic_weather_sunny;
            case "partly-cloudy":
            case "partly cloudy":
                return R.drawable.ic_weather_partly_cloudy;
            case "cloudy":
            case "overcast":
                return R.drawable.ic_weather_cloudy;
            case "rainy":
            case "rain":
            case "drizzle":
                return R.drawable.ic_weather_rainy;
            case "stormy":
            case "thunderstorm":
                return R.drawable.ic_weather_stormy;
            case "snowy":
            case "snow":
                return R.drawable.ic_weather_snowy;
            case "foggy":
            case "fog":
            case "mist":
                return R.drawable.ic_weather_foggy;
            default:
                return R.drawable.ic_weather_partly_cloudy;
        }
    }
    
    public static int getWeatherBackgroundResource(String condition) {
        if (condition == null) return R.drawable.bg_default;
        
        switch (condition.toLowerCase()) {
            case "sunny":
            case "clear":
                return R.drawable.bg_sunny;
            case "partly-cloudy":
            case "partly cloudy":
                return R.drawable.bg_cloudy; // Fallback
            case "cloudy":
            case "overcast":
                return R.drawable.bg_cloudy;
            case "rainy":
            case "rain":
            case "drizzle":
                return R.drawable.bg_rainy;
            case "snowy":
            case "snow":
                return R.drawable.bg_snowy;
            default:
                return R.drawable.bg_default;
        }
    }
}