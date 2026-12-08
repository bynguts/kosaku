package com.example.kosku.data;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

/**
 * Sample (fictional) kos data inserted when the database is first created.
 * Phone numbers are intentionally fake.
 */
final class KosSeeder {

    /** Number of sample kos inserted by seed(). */
    static final int COUNT = 18;

    private KosSeeder() { }

    static void seed(SQLiteDatabase db) {
        // ---- Kemanggisan ----
        insert(db, "Griya Asri", "Kemanggisan", "Jl. Kemanggisan Ilir III No. 12", "Male", 1_450_000,
                "AC,WiFi,Private Bath,Parking", 350,
                "A three-storey male kos, just a 5-minute walk to campus. Each 3x4 m room comes with a bed, wardrobe, and study desk. Electricity is prepaid per room, so you only pay for what you use.",
                "Mr. Hendra", "081200001001", -6.2009, 106.7841, 4.7, 3, 0);
        insert(db, "Wisma Melati", "Kemanggisan", "Jl. Rawa Belong No. 45", "Female", 1_750_000,
                "AC,WiFi,Private Bath,Kitchen,Laundry", 600,
                "A female kos with a 24-hour guard and CCTV on every floor. Laundry twice a week is included in the rent. Close to food stalls and a minimarket.",
                "Mrs. Ratna", "081200001002", -6.2032, 106.7870, 4.9, 2, 1);
        insert(db, "Palem Residence", "Kemanggisan", "Jl. Kemanggisan Raya No. 8", "Mixed", 2_300_000,
                "AC,WiFi,Private Bath,Parking,Kitchen,Laundry", 250,
                "An exclusive kos with separate floors for men and women. It has a rooftop study area, a fully equipped shared kitchen, and a water heater in every room.",
                "Mr. Andreas", "081200001003", -6.2015, 106.7818, 4.8, 4, 2);
        insert(db, "Darto House", "Kemanggisan", "Jl. Anggrek Rosliana No. 21", "Male", 950_000,
                "WiFi,Parking", 900,
                "A budget option for students. Shared bathrooms are cleaned every day, rooms have a fan, and the WiFi is fast enough for online classes.",
                "Mr. Darto", "081200001004", -6.1990, 106.7855, 4.3, 5, 3);

        // ---- Alam Sutera ----
        insert(db, "Sutera Living", "Alam Sutera", "Jl. Jalur Sutera Barat No. 17", "Mixed", 2_800_000,
                "AC,WiFi,Private Bath,Parking,Laundry", 400,
                "A modern apartment-style kos with key card access. Each 4x4 m room has a water heater and a smart TV. Great if you want a quiet place.",
                "Mrs. Felicia", "081200002001", -6.2241, 106.6512, 4.8, 2, 4);
        insert(db, "Kos Kenanga", "Alam Sutera", "Jl. Sutera Utama No. 5", "Female", 1_600_000,
                "AC,WiFi,Private Bath,Kitchen", 750,
                "A green female kos with a small garden in the middle of the building. The shared kitchen has a fridge and a stove.",
                "Mrs. Yuni", "081200002002", -6.2260, 106.6530, 4.6, 3, 5);
        insert(db, "Wisma Cendana", "Alam Sutera", "Jl. Alam Sutera Boulevard No. 30", "Male", 1_300_000,
                "AC,WiFi,Parking", 1100,
                "A male kos with a large covered motorbike parking area. Shared bathrooms: 6 bathrooms for 18 rooms.",
                "Mr. Budi", "081200002003", -6.2215, 106.6560, 4.4, 6, 0);
        insert(db, "Taman Sari", "Alam Sutera", "Jl. Sutera Delima No. 9", "Female", 2_100_000,
                "AC,WiFi,Private Bath,Kitchen,Laundry", 500,
                "A premium female kos where every room has a small balcony. Laundry and weekly room cleaning are included in the rent.",
                "Mrs. Lestari", "081200002004", -6.2250, 106.6480, 4.9, 1, 1);

        // ---- Kebon Jeruk ----
        insert(db, "Kos Bougenville", "Kebon Jeruk", "Jl. Kebon Jeruk Raya No. 27", "Female", 1_250_000,
                "WiFi,Private Bath,Kitchen", 800,
                "A clean and comfortable female kos with a family feel. The owner lives on the ground floor.",
                "Mrs. Sari", "081200003001", -6.1945, 106.7710, 4.5, 2, 2);
        insert(db, "Student Hall", "Kebon Jeruk", "Jl. Arjuna Utara No. 9", "Male", 1_150_000,
                "AC,WiFi,Parking", 650,
                "A male kos near the bus stop with plenty of cheap places to eat. There is a shared lounge with a TV.",
                "Mr. Joko", "081200003002", -6.1930, 106.7735, 4.2, 4, 3);
        insert(db, "Kos Teratai", "Kebon Jeruk", "Jl. Kelapa Dua Raya No. 14", "Mixed", 1_900_000,
                "AC,WiFi,Private Bath,Parking,Laundry", 1300,
                "A mixed kos with separate floors. New building, spacious rooms, and a rooftop drying area.",
                "Mr. Rudi", "081200003003", -6.1960, 106.7680, 4.6, 3, 4);
        insert(db, "Sri's Place", "Kebon Jeruk", "Jl. Kebon Jeruk XIII No. 3", "Female", 850_000,
                "WiFi,Kitchen", 1000,
                "A simple female kos with the most affordable price in the area. All rooms are currently occupied.",
                "Mrs. Sri", "081200003004", -6.1915, 106.7695, 4.1, 0, 5);

        // ---- Senayan ----
        insert(db, "Senayan Suites", "Senayan", "Jl. Gelora VII No. 11", "Mixed", 3_500_000,
                "AC,WiFi,Private Bath,Parking,Kitchen,Laundry", 450,
                "A fully furnished exclusive kos with a small gym and a co-working room. Close to the MRT station.",
                "Mrs. Clara", "081200004001", -6.2240, 106.8030, 4.9, 2, 0);
        insert(db, "Kos Flamboyan", "Senayan", "Jl. Tentara Pelajar No. 20", "Male", 2_200_000,
                "AC,WiFi,Private Bath,Laundry", 700,
                "A male kos with private bathrooms and water heaters. 3 kg of laundry per week is included.",
                "Mr. Wahyu", "081200004002", -6.2205, 106.7990, 4.5, 3, 2);
        insert(db, "Kos Seroja", "Senayan", "Jl. Palmerah Barat No. 33", "Female", 1_800_000,
                "AC,WiFi,Private Bath,Kitchen", 1200,
                "A female kos near Palmerah commuter station. 24-hour security and digital door locks.",
                "Mrs. Dewi", "081200004003", -6.2075, 106.7975, 4.7, 4, 1);

        // ---- Bekasi ----
        insert(db, "Kos Harapan", "Bekasi", "Jl. Ahmad Yani No. 40", "Male", 1_000_000,
                "WiFi,Private Bath,Parking", 550,
                "A male kos on the main road, close to shopping centers and public transport.",
                "Mr. Slamet", "081200005001", -6.2400, 106.9900, 4.3, 5, 3);
        insert(db, "Kos Mawar", "Bekasi", "Jl. Pekayon Raya No. 12", "Female", 1_350_000,
                "AC,WiFi,Private Bath,Laundry", 800,
                "A quiet female kos in a residential area. There is a laundry service on the ground floor.",
                "Mrs. Ani", "081200005002", -6.2550, 106.9750, 4.6, 2, 4);
        insert(db, "Bekasi Co-Living", "Bekasi", "Jl. KH Noer Ali No. 88", "Mixed", 2_000_000,
                "AC,WiFi,Private Bath,Parking,Kitchen", 300,
                "A co-living concept with a shared kitchen and workspace. There is a community event for residents every month.",
                "Mr. Kevin", "081200005003", -6.2350, 106.9800, 4.7, 3, 5);
    }

    private static void insert(SQLiteDatabase db, String name, String area, String address,
                               String type, long price, String facilities, int distance,
                               String description, String ownerName, String ownerPhone,
                               double lat, double lng, double rating, int rooms, int colorIndex) {
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.KOS_NAME, name);
        v.put(DatabaseHelper.KOS_AREA, area);
        v.put(DatabaseHelper.KOS_ADDRESS, address);
        v.put(DatabaseHelper.KOS_TYPE, type);
        v.put(DatabaseHelper.KOS_PRICE, price);
        v.put(DatabaseHelper.KOS_FACILITIES, facilities);
        v.put(DatabaseHelper.KOS_DISTANCE, distance);
        v.put(DatabaseHelper.KOS_DESCRIPTION, description);
        v.put(DatabaseHelper.KOS_OWNER_NAME, ownerName);
        v.put(DatabaseHelper.KOS_OWNER_PHONE, ownerPhone);
        v.put(DatabaseHelper.KOS_LAT, lat);
        v.put(DatabaseHelper.KOS_LNG, lng);
        v.put(DatabaseHelper.KOS_RATING, rating);
        v.put(DatabaseHelper.KOS_ROOMS, rooms);
        v.put(DatabaseHelper.KOS_COLOR, colorIndex);
        db.insert(DatabaseHelper.TABLE_KOS, null, v);
    }
}
