package com.example.kosku.util;

import androidx.annotation.DrawableRes;

import com.example.kosku.R;
import com.example.kosku.model.KosFeatures;
import com.example.kosku.model.NearbyPlace;

import java.util.HashMap;
import java.util.Map;

/** The line icon drawn next to each facility, parking type, house rule and landmark. */
public final class FacilityIcons {

    private static final Map<String, Integer> ICONS = new HashMap<>();

    static {
        // In the room
        ICONS.put(KosFeatures.AC, R.drawable.ic_fac_ac);
        ICONS.put(KosFeatures.FAN, R.drawable.ic_fac_fan);
        ICONS.put(KosFeatures.PRIVATE_BATH, R.drawable.ic_fac_bath);
        ICONS.put(KosFeatures.HOT_WATER, R.drawable.ic_fac_hot_water);
        ICONS.put(KosFeatures.BED, R.drawable.ic_fac_bed);
        ICONS.put(KosFeatures.WARDROBE, R.drawable.ic_fac_wardrobe);
        ICONS.put(KosFeatures.DESK, R.drawable.ic_fac_desk);
        ICONS.put(KosFeatures.TV, R.drawable.ic_fac_tv);
        ICONS.put(KosFeatures.WINDOW, R.drawable.ic_fac_window);
        // Shared
        ICONS.put(KosFeatures.WIFI, R.drawable.ic_fac_wifi);
        ICONS.put(KosFeatures.KITCHEN, R.drawable.ic_fac_kitchen);
        ICONS.put(KosFeatures.LAUNDRY, R.drawable.ic_fac_laundry);
        ICONS.put(KosFeatures.WASHER, R.drawable.ic_fac_washer);
        ICONS.put(KosFeatures.FRIDGE, R.drawable.ic_fac_fridge);
        ICONS.put(KosFeatures.LOUNGE, R.drawable.ic_fac_lounge);
        ICONS.put(KosFeatures.PRAYER_ROOM, R.drawable.ic_fac_prayer);
        ICONS.put(KosFeatures.CCTV, R.drawable.ic_fac_cctv);
        ICONS.put(KosFeatures.GUARD, R.drawable.ic_fac_guard);
        ICONS.put(KosFeatures.DRYING_AREA, R.drawable.ic_fac_drying);
        ICONS.put(KosFeatures.DRINKING_WATER, R.drawable.ic_fac_water);
        // Parking (the sign-up form uses one general "Parking" facility)
        ICONS.put("Parking", R.drawable.ic_fac_parking);
        ICONS.put(KosFeatures.MOTORBIKE, R.drawable.ic_park_motorbike);
        ICONS.put(KosFeatures.CAR, R.drawable.ic_park_car);
        ICONS.put(KosFeatures.BICYCLE, R.drawable.ic_park_bicycle);
        // House rules
        ICONS.put(KosFeatures.ACCESS_24H, R.drawable.ic_rule_access);
        ICONS.put(KosFeatures.COUPLES, R.drawable.ic_rule_couple);
        ICONS.put(KosFeatures.MAX_TWO, R.drawable.ic_rule_people);
        ICONS.put(KosFeatures.PETS, R.drawable.ic_rule_pets);
        ICONS.put(KosFeatures.KIDS, R.drawable.ic_rule_kids);
        ICONS.put(KosFeatures.WORKERS_ONLY, R.drawable.ic_rule_workers);
        ICONS.put(KosFeatures.NO_SMOKING, R.drawable.ic_rule_no_smoking);
        ICONS.put(KosFeatures.QUIET_HOURS, R.drawable.ic_rule_quiet);
        ICONS.put(KosFeatures.GUESTS_UNTIL_21, R.drawable.ic_rule_access);
        // Landmarks
        ICONS.put(NearbyPlace.CAMPUS, R.drawable.ic_place_campus);
        ICONS.put(NearbyPlace.OFFICE, R.drawable.ic_place_office);
        ICONS.put(NearbyPlace.MALL, R.drawable.ic_place_mall);
        ICONS.put(NearbyPlace.STATION, R.drawable.ic_place_station);
        ICONS.put(NearbyPlace.BUS, R.drawable.ic_place_bus);
        ICONS.put(NearbyPlace.HOSPITAL, R.drawable.ic_place_hospital);
        ICONS.put(NearbyPlace.STORE, R.drawable.ic_place_store);
        ICONS.put(NearbyPlace.FOOD, R.drawable.ic_place_food);
    }

    private FacilityIcons() { }

    @DrawableRes
    public static int forName(String name) {
        Integer icon = ICONS.get(name);
        return icon != null ? icon : R.drawable.ic_check;
    }
}
