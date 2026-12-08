package com.example.kosku.model;

import java.util.ArrayList;
import java.util.List;

/** One kos listing (the "kos" table). */
public class Kos {

    public static final String TYPE_MALE = "Male";
    public static final String TYPE_FEMALE = "Female";
    public static final String TYPE_MIXED = "Mixed";

    private long id;
    private String name;
    private String area;          // district, e.g. "Kemanggisan"
    private String city;          // e.g. "Jakarta Barat"
    private String address;
    private String type;
    private long price;           // per month
    private long weeklyPrice;     // 0 = no weekly rent
    private List<String> facilities = new ArrayList<>(); // the six key facilities used for matching
    private List<String> roomFacilities = new ArrayList<>();
    private List<String> sharedFacilities = new ArrayList<>();
    private List<String> parking = new ArrayList<>();
    private List<String> rules = new ArrayList<>();
    private String roomSize;
    private boolean electricityIncluded;
    private long deposit;
    private long promoDiscount;   // taken off the first month, 0 = no deal
    private boolean verified;
    private String description;
    private String ownerName;
    private String ownerPhone;
    private int ownerSince;
    private int rentalsDone;
    private double latitude;
    private double longitude;
    private double rating;
    private int reviewCount;
    private int roomsAvailable;
    private int colorIndex;
    /** The closest landmark, e.g. "Bina Nusantara University", and how far it is. */
    private String nearestPlace;
    private int nearestDistance;
    /** Names of every landmark nearby, so search can find "kos near Binus". */
    private String placeNames = "";

    public Kos() { }

    public boolean isFull() {
        return roomsAvailable <= 0;
    }

    public boolean hasPromo() {
        return promoDiscount > 0;
    }

    /** Price of the first month after the deal. */
    public long getFirstMonthPrice() {
        return Math.max(0, price - promoDiscount);
    }

    /** Has every item, whatever its group (room, shared, parking or rules). */
    public boolean hasAll(List<String> wanted) {
        for (String item : wanted) {
            if (!roomFacilities.contains(item) && !sharedFacilities.contains(item)
                    && !parking.contains(item) && !rules.contains(item)) {
                return false;
            }
        }
        return true;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }
    public long getWeeklyPrice() { return weeklyPrice; }
    public void setWeeklyPrice(long weeklyPrice) { this.weeklyPrice = weeklyPrice; }
    public List<String> getFacilities() { return facilities; }
    public void setFacilities(List<String> facilities) { this.facilities = nonNull(facilities); }
    public List<String> getRoomFacilities() { return roomFacilities; }
    public void setRoomFacilities(List<String> list) { this.roomFacilities = nonNull(list); }
    public List<String> getSharedFacilities() { return sharedFacilities; }
    public void setSharedFacilities(List<String> list) { this.sharedFacilities = nonNull(list); }
    public List<String> getParking() { return parking; }
    public void setParking(List<String> list) { this.parking = nonNull(list); }
    public List<String> getRules() { return rules; }
    public void setRules(List<String> list) { this.rules = nonNull(list); }
    public String getRoomSize() { return roomSize; }
    public void setRoomSize(String roomSize) { this.roomSize = roomSize; }
    public boolean isElectricityIncluded() { return electricityIncluded; }
    public void setElectricityIncluded(boolean included) { this.electricityIncluded = included; }
    public long getDeposit() { return deposit; }
    public void setDeposit(long deposit) { this.deposit = deposit; }
    public long getPromoDiscount() { return promoDiscount; }
    public void setPromoDiscount(long promoDiscount) { this.promoDiscount = promoDiscount; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getOwnerPhone() { return ownerPhone; }
    public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }
    public int getOwnerSince() { return ownerSince; }
    public void setOwnerSince(int ownerSince) { this.ownerSince = ownerSince; }
    public int getRentalsDone() { return rentalsDone; }
    public void setRentalsDone(int rentalsDone) { this.rentalsDone = rentalsDone; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public int getRoomsAvailable() { return roomsAvailable; }
    public void setRoomsAvailable(int roomsAvailable) { this.roomsAvailable = roomsAvailable; }
    public int getColorIndex() { return colorIndex; }
    public void setColorIndex(int colorIndex) { this.colorIndex = colorIndex; }
    public String getNearestPlace() { return nearestPlace; }
    public void setNearestPlace(String nearestPlace) { this.nearestPlace = nearestPlace; }
    public int getNearestDistance() { return nearestDistance; }
    public void setNearestDistance(int nearestDistance) { this.nearestDistance = nearestDistance; }
    public String getPlaceNames() { return placeNames; }
    public void setPlaceNames(String placeNames) { this.placeNames = placeNames == null ? "" : placeNames; }

    private static List<String> nonNull(List<String> list) {
        return list != null ? list : new ArrayList<>();
    }
}
