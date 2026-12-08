package com.example.kosku.model;

/** A landmark near a kos (campus, office, station...), from the places table. */
public class NearbyPlace {

    public static final String CAMPUS = "Campus";
    public static final String OFFICE = "Office";
    public static final String MALL = "Mall";
    public static final String STATION = "Station";
    public static final String BUS = "Bus stop";
    public static final String HOSPITAL = "Hospital";
    public static final String STORE = "Minimarket";
    public static final String FOOD = "Food";

    private final String name;
    private final String category;
    private final int distanceMeters;

    public NearbyPlace(String name, String category, int distanceMeters) {
        this.name = name;
        this.category = category;
        this.distanceMeters = distanceMeters;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getDistanceMeters() { return distanceMeters; }
}
