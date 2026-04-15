package com.bca6jagdish.myapplication;

/**
 * Represents a location suggestion from the OpenWeatherMap Geocoding API.
 */
public class LocationSuggestion {
    private String name;
    private String country;
    private String state;
    private double lat;
    private double lon;

    public LocationSuggestion(String name, String country, String state, double lat, double lon) {
        this.name = name;
        this.country = country;
        this.state = state;
        this.lat = lat;
        this.lon = lon;
    }

    public String getDisplayName() {
        if (state != null && !state.isEmpty()) {
            return name + ", " + state + ", " + country;
        }
        return name + ", " + country;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getState() {
        return state;
    }

    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }
}
