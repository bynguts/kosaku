package com.example.kosku.model;

import java.util.ArrayList;
import java.util.List;

/** Satu data kos (tabel "kos"). */
public class Kos {

    public static final String TYPE_PUTRA = "Putra";
    public static final String TYPE_PUTRI = "Putri";
    public static final String TYPE_CAMPUR = "Campur";

    private long id;
    private String name;
    private String area;
    private String address;
    private String type;
    private long price;
    private List<String> facilities = new ArrayList<>();
    private int distanceMeters;
    private String description;
    private String ownerName;
    private String ownerPhone;
    private double latitude;
    private double longitude;
    private double rating;
    private int roomsAvailable;
    private int colorIndex;

    public Kos() { }

    public Kos(long id, String name, String area, String address, String type, long price,
               List<String> facilities, int distanceMeters, String description,
               String ownerName, String ownerPhone, double latitude, double longitude,
               double rating, int roomsAvailable, int colorIndex) {
        this.id = id;
        this.name = name;
        this.area = area;
        this.address = address;
        this.type = type;
        this.price = price;
        this.facilities = facilities != null ? facilities : new ArrayList<>();
        this.distanceMeters = distanceMeters;
        this.description = description;
        this.ownerName = ownerName;
        this.ownerPhone = ownerPhone;
        this.latitude = latitude;
        this.longitude = longitude;
        this.rating = rating;
        this.roomsAvailable = roomsAvailable;
        this.colorIndex = colorIndex;
    }

    public boolean isFull() {
        return roomsAvailable <= 0;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }
    public List<String> getFacilities() { return facilities; }
    public void setFacilities(List<String> facilities) {
        this.facilities = facilities != null ? facilities : new ArrayList<>();
    }
    public int getDistanceMeters() { return distanceMeters; }
    public void setDistanceMeters(int distanceMeters) { this.distanceMeters = distanceMeters; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getOwnerPhone() { return ownerPhone; }
    public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public int getRoomsAvailable() { return roomsAvailable; }
    public void setRoomsAvailable(int roomsAvailable) { this.roomsAvailable = roomsAvailable; }
    public int getColorIndex() { return colorIndex; }
    public void setColorIndex(int colorIndex) { this.colorIndex = colorIndex; }
}
