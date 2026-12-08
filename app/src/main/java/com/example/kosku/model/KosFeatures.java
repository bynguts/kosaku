package com.example.kosku.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Everything a kos listing can offer, in four groups: what is inside the room,
 * what tenants share, where they can park, and the house rules.
 * The names are stored in the kos table as comma-separated text (see {@link Facilities#join}).
 */
public final class KosFeatures {

    // ---- In the room ----
    public static final String AC = Facilities.AC;
    public static final String FAN = "Fan";
    public static final String PRIVATE_BATH = Facilities.PRIVATE_BATH;
    public static final String HOT_WATER = "Hot Water";
    public static final String BED = "Bed";
    public static final String WARDROBE = "Wardrobe";
    public static final String DESK = "Desk";
    public static final String TV = "TV";
    public static final String WINDOW = "Window";

    // ---- Shared by tenants ----
    public static final String WIFI = Facilities.WIFI;
    public static final String KITCHEN = Facilities.KITCHEN;
    public static final String LAUNDRY = Facilities.LAUNDRY;
    public static final String WASHER = "Washing Machine";
    public static final String FRIDGE = "Fridge";
    public static final String LOUNGE = "Lounge";
    public static final String PRAYER_ROOM = "Prayer Room";
    public static final String CCTV = "CCTV";
    public static final String GUARD = "24h Guard";
    public static final String DRYING_AREA = "Drying Area";
    public static final String DRINKING_WATER = "Drinking Water";

    // ---- Parking ----
    public static final String MOTORBIKE = "Motorbike";
    public static final String CAR = "Car";
    public static final String BICYCLE = "Bicycle";

    // ---- House rules ----
    public static final String ACCESS_24H = "24-hour access";
    public static final String COUPLES = "Couples allowed";
    public static final String MAX_TWO = "Up to 2 per room";
    public static final String PETS = "Pets allowed";
    public static final String KIDS = "Kids allowed";
    public static final String WORKERS_ONLY = "Workers only";
    public static final String NO_SMOKING = "No smoking in rooms";
    public static final String QUIET_HOURS = "Quiet after 22:00";
    public static final String GUESTS_UNTIL_21 = "Guests until 21:00";

    public static final List<String> ROOM = Collections.unmodifiableList(Arrays.asList(
            AC, PRIVATE_BATH, HOT_WATER, FAN, BED, WARDROBE, DESK, TV, WINDOW));

    public static final List<String> SHARED = Collections.unmodifiableList(Arrays.asList(
            WIFI, KITCHEN, LAUNDRY, WASHER, FRIDGE, LOUNGE, PRAYER_ROOM, CCTV, GUARD,
            DRYING_AREA, DRINKING_WATER));

    public static final List<String> PARKING = Collections.unmodifiableList(Arrays.asList(
            MOTORBIKE, CAR, BICYCLE));

    /** The rules people search for (shown in the filter sheet). */
    public static final List<String> FILTER_RULES = Collections.unmodifiableList(Arrays.asList(
            ACCESS_24H, COUPLES, MAX_TWO, PETS, KIDS, WORKERS_ONLY));

    private KosFeatures() { }
}
