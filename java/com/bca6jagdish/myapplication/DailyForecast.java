package com.bca6jagdish.myapplication;

public class DailyForecast {
    private String day;
    private String date;
    private int highTemp;
    private int lowTemp;
    private String condition;
    private int precipitationChance;
    private double windSpeed;
    private int humidity;
    private int uvIndex;
    private String description;
    private String sunrise;
    private String sunset;
    private int pressure;
    
    public DailyForecast() {
        // Default constructor
    }
    
    // Getters and Setters
    public String getDay() {
        return day;
    }
    
    public void setDay(String day) {
        this.day = day;
    }
    
    public String getDate() {
        return date;
    }
    
    public void setDate(String date) {
        this.date = date;
    }
    
    public int getHighTemp() {
        return highTemp;
    }
    
    public void setHighTemp(int highTemp) {
        this.highTemp = highTemp;
    }
    
    public int getLowTemp() {
        return lowTemp;
    }
    
    public void setLowTemp(int lowTemp) {
        this.lowTemp = lowTemp;
    }
    
    public String getCondition() {
        return condition;
    }
    
    public void setCondition(String condition) {
        this.condition = condition;
    }
    
    public int getPrecipitationChance() {
        return precipitationChance;
    }
    
    public void setPrecipitationChance(int precipitationChance) {
        this.precipitationChance = precipitationChance;
    }
    
    public double getWindSpeed() {
        return windSpeed;
    }
    
    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }
    
    public int getHumidity() {
        return humidity;
    }
    
    public void setHumidity(int humidity) {
        this.humidity = humidity;
    }
    
    public int getUvIndex() {
        return uvIndex;
    }
    
    public void setUvIndex(int uvIndex) {
        this.uvIndex = uvIndex;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getSunrise() {
        return sunrise;
    }
    
    public void setSunrise(String sunrise) {
        this.sunrise = sunrise;
    }
    
    public String getSunset() {
        return sunset;
    }
    
    public void setSunset(String sunset) {
        this.sunset = sunset;
    }

    public int getPressure() {
        return pressure;
    }

    public void setPressure(int pressure) {
        this.pressure = pressure;
    }
}