package com.bca6jagdish.myapplication;

public class HourlyForecast {
    private String time;
    private int temperature;
    private String condition;
    private int precipitationChance;
    private double windSpeed;
    private int humidity;
    
    public HourlyForecast() {
        // Default constructor
    }
    
    // Getters and Setters
    public String getTime() {
        return time;
    }
    
    public void setTime(String time) {
        this.time = time;
    }
    
    public int getTemperature() {
        return temperature;
    }
    
    public void setTemperature(int temperature) {
        this.temperature = temperature;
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
}