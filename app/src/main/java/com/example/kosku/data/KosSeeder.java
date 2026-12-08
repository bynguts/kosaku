package com.example.kosku.data;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

/**
 * Data kos contoh (fiktif) yang dimasukkan saat database pertama kali dibuat.
 * Nomor telepon sengaja dibuat palsu.
 */
final class KosSeeder {

    private KosSeeder() { }

    static void seed(SQLiteDatabase db) {
        // ---- Kemanggisan ----
        insert(db, "Griya Asri", "Kemanggisan", "Jl. Kemanggisan Ilir III No. 12", "Putra", 1_450_000,
                "AC,WiFi,KM Dalam,Parkir Motor", 350,
                "Kos putra 3 lantai, cukup 5 menit jalan kaki ke kampus. Kamar 3x4 m sudah termasuk kasur, lemari, dan meja belajar. Listrik token per kamar, jadi bayar sesuai pemakaian.",
                "Pak Hendra", "081200001001", -6.2009, 106.7841, 4.7, 3, 0);
        insert(db, "Wisma Melati", "Kemanggisan", "Jl. Rawa Belong No. 45", "Putri", 1_750_000,
                "AC,WiFi,KM Dalam,Dapur,Laundry", 600,
                "Kos putri dengan penjaga 24 jam dan CCTV di setiap lantai. Laundry 2x seminggu sudah termasuk harga sewa. Dekat warung makan dan minimarket.",
                "Ibu Ratna", "081200001002", -6.2032, 106.7870, 4.9, 2, 1);
        insert(db, "Palem Residence", "Kemanggisan", "Jl. Kemanggisan Raya No. 8", "Campur", 2_300_000,
                "AC,WiFi,KM Dalam,Parkir Motor,Dapur,Laundry", 250,
                "Kos eksklusif dengan lantai putra dan putri terpisah. Ada rooftop untuk belajar bareng, dapur bersama lengkap, dan water heater di setiap kamar.",
                "Pak Andreas", "081200001003", -6.2015, 106.7818, 4.8, 4, 2);
        insert(db, "Kos Pak Darto", "Kemanggisan", "Jl. Anggrek Rosliana No. 21", "Putra", 950_000,
                "WiFi,Parkir Motor", 900,
                "Pilihan hemat untuk mahasiswa. Kamar mandi luar yang dibersihkan setiap hari, kipas angin, dan WiFi kencang untuk kuliah online.",
                "Pak Darto", "081200001004", -6.1990, 106.7855, 4.3, 5, 3);

        // ---- Alam Sutera ----
        insert(db, "Sutera Living", "Alam Sutera", "Jl. Jalur Sutera Barat No. 17", "Campur", 2_800_000,
                "AC,WiFi,KM Dalam,Parkir Motor,Laundry", 400,
                "Kos modern bergaya apartemen dengan akses kartu. Kamar 4x4 m, water heater, dan smart TV. Cocok untuk yang ingin suasana tenang.",
                "Ibu Felicia", "081200002001", -6.2241, 106.6512, 4.8, 2, 4);
        insert(db, "Kos Kenanga", "Alam Sutera", "Jl. Sutera Utama No. 5", "Putri", 1_600_000,
                "AC,WiFi,KM Dalam,Dapur", 750,
                "Kos putri yang asri dengan taman kecil di tengah bangunan. Dapur bersama dilengkapi kulkas dan kompor.",
                "Ibu Yuni", "081200002002", -6.2260, 106.6530, 4.6, 3, 5);
        insert(db, "Wisma Cendana", "Alam Sutera", "Jl. Alam Sutera Boulevard No. 30", "Putra", 1_300_000,
                "AC,WiFi,Parkir Motor", 1100,
                "Kos putra dengan parkiran motor luas dan beratap. Kamar mandi luar, tersedia 6 kamar mandi untuk 18 kamar.",
                "Pak Budi", "081200002003", -6.2215, 106.6560, 4.4, 6, 0);
        insert(db, "Taman Sari", "Alam Sutera", "Jl. Sutera Delima No. 9", "Putri", 2_100_000,
                "AC,WiFi,KM Dalam,Dapur,Laundry", 500,
                "Kos putri premium, setiap kamar punya balkon kecil. Laundry dan bersih kamar 1x seminggu termasuk harga sewa.",
                "Ibu Lestari", "081200002004", -6.2250, 106.6480, 4.9, 1, 1);

        // ---- Kebon Jeruk ----
        insert(db, "Kos Bougenville", "Kebon Jeruk", "Jl. Kebon Jeruk Raya No. 27", "Putri", 1_250_000,
                "WiFi,KM Dalam,Dapur", 800,
                "Kos putri yang bersih dan nyaman dengan suasana kekeluargaan. Ibu kos tinggal di lantai bawah.",
                "Ibu Sari", "081200003001", -6.1945, 106.7710, 4.5, 2, 2);
        insert(db, "Graha Mahasiswa", "Kebon Jeruk", "Jl. Arjuna Utara No. 9", "Putra", 1_150_000,
                "AC,WiFi,Parkir Motor", 650,
                "Kos putra yang dekat halte bus dan banyak tempat makan murah. Ada ruang santai bersama dengan TV.",
                "Pak Joko", "081200003002", -6.1930, 106.7735, 4.2, 4, 3);
        insert(db, "Kos Teratai", "Kebon Jeruk", "Jl. Kelapa Dua Raya No. 14", "Campur", 1_900_000,
                "AC,WiFi,KM Dalam,Parkir Motor,Laundry", 1300,
                "Kos campur dengan lantai terpisah. Bangunan baru, kamar luas, dan ada area jemur di rooftop.",
                "Pak Rudi", "081200003003", -6.1960, 106.7680, 4.6, 3, 4);
        insert(db, "Kos Bu Sri", "Kebon Jeruk", "Jl. Kebon Jeruk XIII No. 3", "Putri", 850_000,
                "WiFi,Dapur", 1000,
                "Kos putri sederhana dengan harga paling terjangkau di area ini. Saat ini semua kamar sedang terisi.",
                "Ibu Sri", "081200003004", -6.1915, 106.7695, 4.1, 0, 5);

        // ---- Senayan ----
        insert(db, "Senayan Suites", "Senayan", "Jl. Gelora VII No. 11", "Campur", 3_500_000,
                "AC,WiFi,KM Dalam,Parkir Motor,Dapur,Laundry", 450,
                "Kos eksklusif full furnished dengan gym kecil dan ruang kerja bersama. Dekat stasiun MRT.",
                "Ibu Clara", "081200004001", -6.2240, 106.8030, 4.9, 2, 0);
        insert(db, "Kos Flamboyan", "Senayan", "Jl. Tentara Pelajar No. 20", "Putra", 2_200_000,
                "AC,WiFi,KM Dalam,Laundry", 700,
                "Kos putra dengan kamar mandi dalam dan water heater. Laundry 3 kg per minggu sudah termasuk.",
                "Pak Wahyu", "081200004002", -6.2205, 106.7990, 4.5, 3, 2);
        insert(db, "Kos Seroja", "Senayan", "Jl. Palmerah Barat No. 33", "Putri", 1_800_000,
                "AC,WiFi,KM Dalam,Dapur", 1200,
                "Kos putri dekat stasiun KRL Palmerah. Keamanan 24 jam dan akses pintu dengan kunci digital.",
                "Ibu Dewi", "081200004003", -6.2075, 106.7975, 4.7, 4, 1);

        // ---- Bekasi ----
        insert(db, "Kos Harapan", "Bekasi", "Jl. Ahmad Yani No. 40", "Putra", 1_000_000,
                "WiFi,KM Dalam,Parkir Motor", 550,
                "Kos putra yang strategis di pinggir jalan utama, dekat pusat perbelanjaan dan angkutan umum.",
                "Pak Slamet", "081200005001", -6.2400, 106.9900, 4.3, 5, 3);
        insert(db, "Kos Mawar", "Bekasi", "Jl. Pekayon Raya No. 12", "Putri", 1_350_000,
                "AC,WiFi,KM Dalam,Laundry", 800,
                "Kos putri yang tenang di area perumahan. Tersedia laundry kiloan di lantai dasar.",
                "Ibu Ani", "081200005002", -6.2550, 106.9750, 4.6, 2, 4);
        insert(db, "Bekasi Co-Living", "Bekasi", "Jl. KH Noer Ali No. 88", "Campur", 2_000_000,
                "AC,WiFi,KM Dalam,Parkir Motor,Dapur", 300,
                "Konsep co-living dengan dapur dan ruang kerja bersama. Ada acara komunitas penghuni setiap bulan.",
                "Pak Kevin", "081200005003", -6.2350, 106.9800, 4.7, 3, 5);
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
