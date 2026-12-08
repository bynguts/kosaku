package com.example.kosku.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.kosku.model.NearbyPlace;

import java.util.HashMap;
import java.util.Map;

/**
 * Landmarks near every sample kos (campuses, offices, malls, stations...).
 * Each area has a list of real places with a typical distance; every kos in that area
 * gets the same places at a slightly different distance, so no two listings look copied.
 */
final class PlaceSeeder {

    /** name, category, typical distance in meters */
    private static final Map<String, Object[][]> PLACES = new HashMap<>();

    static {
        PLACES.put("Kemanggisan", new Object[][]{
                {"Bina Nusantara University", NearbyPlace.CAMPUS, 450},
                {"Indomaret Rawa Belong", NearbyPlace.STORE, 200},
                {"Rawa Belong food stalls", NearbyPlace.FOOD, 300},
                {"Palmerah Station", NearbyPlace.STATION, 1700},
                {"RS Pelni", NearbyPlace.HOSPITAL, 2300},
                {"Mal Taman Anggrek", NearbyPlace.MALL, 2600}});
        PLACES.put("Kebon Jeruk", new Object[][]{
                {"Kebon Jeruk TransJakarta stop", NearbyPlace.BUS, 450},
                {"Alfamart Arjuna", NearbyPlace.STORE, 250},
                {"Esa Unggul University", NearbyPlace.CAMPUS, 900},
                {"Siloam Hospitals Kebon Jeruk", NearbyPlace.HOSPITAL, 1500},
                {"Lippo Mall Puri", NearbyPlace.MALL, 3600}});
        PLACES.put("Grogol", new Object[][]{
                {"Trisakti University", NearbyPlace.CAMPUS, 700},
                {"Tarumanagara University", NearbyPlace.CAMPUS, 900},
                {"Grogol TransJakarta stop", NearbyPlace.BUS, 400},
                {"Central Park Mall", NearbyPlace.MALL, 1400},
                {"Podomoro City offices", NearbyPlace.OFFICE, 1300},
                {"RS Sumber Waras", NearbyPlace.HOSPITAL, 1100}});
        PLACES.put("Senayan", new Object[][]{
                {"Senayan MRT Station", NearbyPlace.STATION, 800},
                {"Plaza Senayan", NearbyPlace.MALL, 1000},
                {"Palmerah Station", NearbyPlace.STATION, 1300},
                {"SCBD offices", NearbyPlace.OFFICE, 1600},
                {"Atma Jaya University", NearbyPlace.CAMPUS, 2100}});
        PLACES.put("Salemba", new Object[][]{
                {"Universitas Indonesia Salemba", NearbyPlace.CAMPUS, 450},
                {"RSCM Hospital", NearbyPlace.HOSPITAL, 650},
                {"Kramat TransJakarta stop", NearbyPlace.BUS, 350},
                {"Indomaret Salemba", NearbyPlace.STORE, 150},
                {"Atrium Senen", NearbyPlace.MALL, 2000}});
        PLACES.put("Tebet", new Object[][]{
                {"Tebet Station", NearbyPlace.STATION, 650},
                {"Tebet culinary street", NearbyPlace.FOOD, 350},
                {"RS Tebet", NearbyPlace.HOSPITAL, 900},
                {"Sahid University", NearbyPlace.CAMPUS, 1800},
                {"Kota Kasablanka", NearbyPlace.MALL, 2100}});
        PLACES.put("Setiabudi", new Object[][]{
                {"Karet Station", NearbyPlace.STATION, 800},
                {"Mal Ambassador", NearbyPlace.MALL, 700},
                {"Mega Kuningan offices", NearbyPlace.OFFICE, 900},
                {"Bakrie University", NearbyPlace.CAMPUS, 1300},
                {"RS Medistra", NearbyPlace.HOSPITAL, 1500}});
        PLACES.put("Alam Sutera", new Object[][]{
                {"Binus University Alam Sutera", NearbyPlace.CAMPUS, 800},
                {"Alam Sutera business district", NearbyPlace.OFFICE, 1000},
                {"Mall Alam Sutera", NearbyPlace.MALL, 1200},
                {"IKEA Alam Sutera", NearbyPlace.MALL, 1800},
                {"RS Omni Alam Sutera", NearbyPlace.HOSPITAL, 1600}});
        PLACES.put("BSD", new Object[][]{
                {"Green Office Park", NearbyPlace.OFFICE, 900},
                {"Rawa Buntu Station", NearbyPlace.STATION, 1100},
                {"Prasetiya Mulya University", NearbyPlace.CAMPUS, 1300},
                {"AEON Mall BSD", NearbyPlace.MALL, 1500},
                {"Eka Hospital BSD", NearbyPlace.HOSPITAL, 1700}});
        PLACES.put("Bekasi Barat", new Object[][]{
                {"Indomaret Ahmad Yani", NearbyPlace.STORE, 200},
                {"Metropolitan Mall Bekasi", NearbyPlace.MALL, 900},
                {"RS Mitra Keluarga Bekasi", NearbyPlace.HOSPITAL, 1000},
                {"Bekasi Barat LRT Station", NearbyPlace.STATION, 1200}});
        PLACES.put("Pekayon", new Object[][]{
                {"Alfamart Pekayon", NearbyPlace.STORE, 200},
                {"RS Hermina Galaxy", NearbyPlace.HOSPITAL, 1300},
                {"Grand Galaxy Park", NearbyPlace.MALL, 1500},
                {"Universitas Islam 45 Bekasi", NearbyPlace.CAMPUS, 1900}});
        PLACES.put("Bekasi Utara", new Object[][]{
                {"Alfamart Harapan Indah", NearbyPlace.STORE, 250},
                {"Summarecon Mall Bekasi", NearbyPlace.MALL, 1300},
                {"Bhayangkara University Bekasi", NearbyPlace.CAMPUS, 1600},
                {"Bekasi Station", NearbyPlace.STATION, 2500}});
        PLACES.put("Margonda", new Object[][]{
                {"Margo City", NearbyPlace.MALL, 600},
                {"Pondok Cina Station", NearbyPlace.STATION, 650},
                {"Gunadarma University", NearbyPlace.CAMPUS, 700},
                {"Universitas Indonesia Depok", NearbyPlace.CAMPUS, 1100},
                {"RS Hermina Depok", NearbyPlace.HOSPITAL, 2000}});
        PLACES.put("Beji", new Object[][]{
                {"Indomaret Kukusan", NearbyPlace.STORE, 200},
                {"Kukusan food stalls", NearbyPlace.FOOD, 250},
                {"Universitas Indonesia Depok", NearbyPlace.CAMPUS, 600},
                {"Pondok Cina Station", NearbyPlace.STATION, 1500},
                {"Depok Town Square", NearbyPlace.MALL, 1800}});
        PLACES.put("Dipatiukur", new Object[][]{
                {"Padjadjaran University Dipatiukur", NearbyPlace.CAMPUS, 350},
                {"Dipatiukur food street", NearbyPlace.FOOD, 200},
                {"Bandung Institute of Technology", NearbyPlace.CAMPUS, 1500},
                {"Borromeus Hospital", NearbyPlace.HOSPITAL, 1600},
                {"Cihampelas Walk", NearbyPlace.MALL, 2200}});
        PLACES.put("Dago", new Object[][]{
                {"Indomaret Dago", NearbyPlace.STORE, 250},
                {"Dago food street", NearbyPlace.FOOD, 300},
                {"Borromeus Hospital", NearbyPlace.HOSPITAL, 1000},
                {"Bandung Institute of Technology", NearbyPlace.CAMPUS, 1200},
                {"Bandung Indah Plaza", NearbyPlace.MALL, 1600}});
        PLACES.put("Pogung", new Object[][]{
                {"Pogung food stalls", NearbyPlace.FOOD, 200},
                {"Universitas Gadjah Mada", NearbyPlace.CAMPUS, 700},
                {"RS Sardjito", NearbyPlace.HOSPITAL, 900},
                {"Jogja City Mall", NearbyPlace.MALL, 2600},
                {"Tugu Station", NearbyPlace.STATION, 3900}});
        PLACES.put("Seturan", new Object[][]{
                {"Seturan culinary street", NearbyPlace.FOOD, 250},
                {"Atma Jaya Yogyakarta University", NearbyPlace.CAMPUS, 600},
                {"UPN Veteran Yogyakarta", NearbyPlace.CAMPUS, 900},
                {"Ambarrukmo Plaza", NearbyPlace.MALL, 2300},
                {"JIH Hospital", NearbyPlace.HOSPITAL, 2400}});
    }

    private PlaceSeeder() { }

    static void seed(SQLiteDatabase db) {
        try (Cursor c = db.rawQuery("SELECT " + DatabaseHelper.KOS_ID + ", " + DatabaseHelper.KOS_AREA
                + " FROM " + DatabaseHelper.TABLE_KOS, null)) {
            while (c.moveToNext()) {
                long kosId = c.getLong(0);
                Object[][] places = PLACES.get(c.getString(1));
                if (places == null) {
                    continue;
                }
                for (int i = 0; i < places.length; i++) {
                    ContentValues v = new ContentValues();
                    v.put(DatabaseHelper.PLACE_KOS_ID, kosId);
                    v.put(DatabaseHelper.PLACE_NAME, (String) places[i][0]);
                    v.put(DatabaseHelper.PLACE_CATEGORY, (String) places[i][1]);
                    v.put(DatabaseHelper.PLACE_DISTANCE, vary((Integer) places[i][2], kosId, i));
                    db.insert(DatabaseHelper.TABLE_PLACES, null, v);
                }
            }
        }
    }

    /** 70%–130% of the typical distance, rounded to 50 m. */
    static int vary(int typical, long kosId, int index) {
        double factor = 0.7 + ((kosId * 37 + index * 17) % 7) / 10.0;
        int meters = (int) Math.round(typical * factor / 50.0) * 50;
        return Math.max(100, meters);
    }
}
