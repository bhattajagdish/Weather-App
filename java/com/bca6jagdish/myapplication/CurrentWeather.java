package com.bca6jagdish.myapplication;

public class CurrentWeather {
    private String city;
    private String country;
    private double latitude;
    private double longitude;
    private double temperature;
    private double feelsLike;
    private String condition;
    private String description;
    private int humidity;
    private double windSpeed;
    private int pressure;
    private int uvIndex;
    private String alert;
    
    public CurrentWeather() {
        // Default constructor
    }
    
    // Getters and Setters
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    
    public double getTemperature() {
        return temperature;
    }
    
    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
    
    public double getFeelsLike() {
        return feelsLike;
    }
    
    public void setFeelsLike(double feelsLike) {
        this.feelsLike = feelsLike;
    }
    
    public String getCondition() {
        return condition;
    }
    
    public void setCondition(String condition) {
        this.condition = condition;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getHumidity() {
        return humidity;
    }
    
    public void setHumidity(int humidity) {
        this.humidity = humidity;
    }
    
    public double getWindSpeed() {
        return windSpeed;
    }
    
    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }
    
    public int getPressure() {
        return pressure;
    }
    
    public void setPressure(int pressure) {
        this.pressure = pressure;
    }
    
    public int getUvIndex() {
        return uvIndex;
    }
    
    public void setUvIndex(int uvIndex) {
        this.uvIndex = uvIndex;
    }
    
    public String getAlert() {
        return alert;
    }
    
    public void setAlert(String alert) {
        this.alert = alert;
    }
}