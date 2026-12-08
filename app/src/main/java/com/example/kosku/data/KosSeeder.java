package com.example.kosku.data;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.example.kosku.model.Facilities;
import com.example.kosku.model.Kos;
import com.example.kosku.model.KosFeatures;

import java.util.ArrayList;
import java.util.List;

/**
 * Sample (fictional) kos inserted when the database is first created: 40 listings in
 * eight cities. Names, owners and prices are made up and phone numbers are fake.
 * The landmarks in PlaceSeeder are real places, used only to describe the location.
 */
final class KosSeeder {

    /** Number of sample kos inserted by seed(). Photos kos_1 .. kos_40 match these ids. */
    static final int COUNT = 40;

    private static final String M = Kos.TYPE_MALE;
    private static final String F = Kos.TYPE_FEMALE;
    private static final String X = Kos.TYPE_MIXED;

    private KosSeeder() { }

    static void seed(SQLiteDatabase db) {
        List<Seed> all = new ArrayList<>();

        // ---- 1–18: the first sample set (ids match photos kos_1 .. kos_18) ----
        all.add(new Seed("Griya Asri", "Kemanggisan", "Jakarta Barat", "Jl. Kemanggisan Ilir III No. 12", M, 1_450_000)
                .room("3 x 4 m", "AC,Private Bath,Bed,Wardrobe,Desk,Window").shared("WiFi,CCTV,Drying Area")
                .parking("Motorbike").rules("24-hour access,No smoking in rooms").deposit(500_000)
                .owner("Mr. Hendra", "081200001001", 2016, 72).at(-6.2009, 106.7841).rating(4.7).rooms(3).verified()
                .about("A three-storey male kos, a 5-minute walk to Binus. Each 3x4 m room comes with a bed, wardrobe, and study desk. Electricity is prepaid per room, so you only pay for what you use."));
        all.add(new Seed("Wisma Melati", "Kemanggisan", "Jakarta Barat", "Jl. Rawa Belong No. 45", F, 1_750_000)
                .room("3 x 4 m", "AC,Private Bath,Bed,Wardrobe,Desk").shared("WiFi,Kitchen,Laundry,Fridge,CCTV,24h Guard")
                .parking("Motorbike").rules("Guests until 21:00,No smoking in rooms").electricityIncluded().deposit(1_000_000)
                .promo(200_000).owner("Mrs. Ratna", "081200001002", 2014, 118).at(-6.2032, 106.7870).rating(4.9).rooms(2).verified()
                .about("A female kos with a 24-hour guard and CCTV on every floor. Laundry twice a week is included in the rent. Close to the Rawa Belong food stalls and a minimarket."));
        all.add(new Seed("Palem Residence", "Kemanggisan", "Jakarta Barat", "Jl. Kemanggisan Raya No. 8", X, 2_300_000)
                .room("4 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,TV,Window")
                .shared("WiFi,Kitchen,Laundry,Lounge,CCTV,24h Guard,Drinking Water").parking("Motorbike,Car")
                .rules("24-hour access,Couples allowed,Up to 2 per room,No smoking in rooms").electricityIncluded().deposit(1_000_000)
                .owner("Mr. Andreas", "081200001003", 2019, 45).at(-6.2015, 106.7818).rating(4.8).rooms(4).verified()
                .about("An exclusive kos with separate floors for men and women, and corner rooms for married couples. It has a rooftop study area, a fully equipped shared kitchen, and a water heater in every room."));
        all.add(new Seed("Darto House", "Kemanggisan", "Jakarta Barat", "Jl. Anggrek Rosliana No. 21", M, 950_000)
                .weekly(300_000).room("3 x 3 m", "Fan,Bed,Wardrobe,Window").shared("WiFi,Drying Area,Drinking Water")
                .parking("Motorbike,Bicycle").rules("24-hour access").promo(100_000)
                .owner("Mr. Darto", "081200001004", 2012, 150).at(-6.1990, 106.7855).rating(4.3).rooms(5)
                .about("A budget option close to campus and the station. Shared bathrooms are cleaned every day, rooms have a fan, and the WiFi is fast enough for online classes. Weekly rent is available."));

        all.add(new Seed("Sutera Living", "Alam Sutera", "Tangerang", "Jl. Jalur Sutera Barat No. 17", X, 2_800_000)
                .weekly(800_000).room("4 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,TV,Window")
                .shared("WiFi,Laundry,Lounge,CCTV,24h Guard").parking("Motorbike,Car")
                .rules("24-hour access,Couples allowed,Up to 2 per room,No smoking in rooms").electricityIncluded().deposit(1_500_000)
                .owner("Mrs. Felicia", "081200002001", 2021, 28).at(-6.2241, 106.6512).rating(4.8).rooms(2).verified()
                .about("A modern apartment-style kos with key card access. Each 4x4 m room has a water heater and a smart TV. Great if you want a quiet place close to the Alam Sutera offices."));
        all.add(new Seed("Kos Kenanga", "Alam Sutera", "Tangerang", "Jl. Sutera Utama No. 5", F, 1_600_000)
                .room("3 x 4 m", "AC,Private Bath,Bed,Wardrobe,Window").shared("WiFi,Kitchen,Fridge,Drying Area")
                .parking("Motorbike").rules("Guests until 21:00").deposit(500_000).promo(150_000)
                .owner("Mrs. Yuni", "081200002002", 2018, 55).at(-6.2260, 106.6530).rating(4.6).rooms(3).verified()
                .about("A green female kos with a small garden in the middle of the building. The shared kitchen has a fridge and a stove."));
        all.add(new Seed("Wisma Cendana", "Alam Sutera", "Tangerang", "Jl. Alam Sutera Boulevard No. 30", M, 1_300_000)
                .weekly(400_000).room("3 x 3 m", "AC,Bed,Wardrobe").shared("WiFi,Drying Area,Drinking Water")
                .parking("Motorbike,Bicycle").rules("24-hour access")
                .owner("Mr. Budi", "081200002003", 2015, 77).at(-6.2215, 106.6560).rating(4.4).rooms(6)
                .about("A male kos with a large covered motorbike parking area. Shared bathrooms: 6 bathrooms for 18 rooms."));
        all.add(new Seed("Taman Sari", "Alam Sutera", "Tangerang", "Jl. Sutera Delima No. 9", F, 2_100_000)
                .room("3 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,Window").shared("WiFi,Kitchen,Laundry,CCTV")
                .parking("Motorbike").rules("Guests until 21:00,No smoking in rooms").electricityIncluded().deposit(1_000_000)
                .owner("Mrs. Lestari", "081200002004", 2016, 62).at(-6.2250, 106.6480).rating(4.9).rooms(1).verified()
                .about("A premium female kos where every room has a small balcony. Laundry and weekly room cleaning are included in the rent."));

        all.add(new Seed("Kos Bougenville", "Kebon Jeruk", "Jakarta Barat", "Jl. Kebon Jeruk Raya No. 27", F, 1_250_000)
                .room("3 x 3 m", "Fan,Private Bath,Bed,Wardrobe,Window").shared("WiFi,Kitchen,Fridge")
                .parking("Motorbike").rules("Guests until 21:00,Quiet after 22:00").electricityIncluded().deposit(500_000)
                .owner("Mrs. Sari", "081200003001", 2015, 58).at(-6.1945, 106.7710).rating(4.5).rooms(2).verified()
                .about("A clean and comfortable female kos with a family feel. The owner lives on the ground floor."));
        all.add(new Seed("Student Hall", "Kebon Jeruk", "Jakarta Barat", "Jl. Arjuna Utara No. 9", M, 1_150_000)
                .weekly(350_000).room("3 x 3 m", "AC,Bed,Desk").shared("WiFi,Lounge,Drying Area")
                .parking("Motorbike").rules("24-hour access").promo(150_000)
                .owner("Mr. Joko", "081200003002", 2020, 21).at(-6.1930, 106.7735).rating(4.2).rooms(4)
                .about("A male kos near the bus stop with plenty of cheap places to eat. There is a shared lounge with a TV."));
        all.add(new Seed("Kos Teratai", "Kebon Jeruk", "Jakarta Barat", "Jl. Kelapa Dua Raya No. 14", X, 1_900_000)
                .room("3 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Window").shared("WiFi,Laundry,Drying Area,CCTV")
                .parking("Motorbike,Car").rules("24-hour access,Couples allowed,Up to 2 per room").deposit(1_000_000)
                .owner("Mr. Rudi", "081200003003", 2021, 33).at(-6.1960, 106.7680).rating(4.6).rooms(3).verified()
                .about("A mixed kos with separate floors. New building, spacious rooms, and a rooftop drying area."));
        all.add(new Seed("Sri's Place", "Kebon Jeruk", "Jakarta Barat", "Jl. Kebon Jeruk XIII No. 3", F, 850_000)
                .weekly(250_000).room("3 x 3 m", "Fan,Bed,Window").shared("WiFi,Kitchen,Drinking Water")
                .parking("Bicycle").rules("Guests until 21:00,Quiet after 22:00").electricityIncluded()
                .owner("Mrs. Sri", "081200003004", 2010, 96).at(-6.1915, 106.7695).rating(4.1).rooms(0)
                .about("A simple female kos with the most affordable price in the area. All rooms are currently occupied."));

        all.add(new Seed("Senayan Suites", "Senayan", "Jakarta Pusat", "Jl. Gelora VII No. 11", X, 3_500_000)
                .weekly(1_000_000).room("4 x 5 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,TV,Window")
                .shared("WiFi,Kitchen,Laundry,Lounge,Fridge,CCTV,24h Guard").parking("Motorbike,Car")
                .rules("24-hour access,Couples allowed,Up to 2 per room,Pets allowed,No smoking in rooms")
                .electricityIncluded().deposit(2_000_000).promo(250_000)
                .owner("Mrs. Clara", "081200004001", 2020, 39).at(-6.2240, 106.8030).rating(4.9).rooms(2).verified()
                .about("A fully furnished exclusive kos with a small gym and a co-working room, close to the MRT station. Cats and small dogs are welcome."));
        all.add(new Seed("Kos Flamboyan", "Senayan", "Jakarta Pusat", "Jl. Tentara Pelajar No. 20", M, 2_200_000)
                .room("3 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk").shared("WiFi,Laundry,Prayer Room,CCTV")
                .parking("Motorbike").rules("24-hour access,No smoking in rooms").deposit(1_000_000)
                .owner("Mr. Wahyu", "081200004002", 2017, 51).at(-6.2205, 106.7990).rating(4.5).rooms(3).verified()
                .about("A male kos with private bathrooms and water heaters. 3 kg of laundry per week is included."));
        all.add(new Seed("Kos Seroja", "Senayan", "Jakarta Pusat", "Jl. Palmerah Barat No. 33", F, 1_800_000)
                .room("3 x 4 m", "AC,Private Bath,Bed,Wardrobe,Desk,Window").shared("WiFi,Kitchen,Fridge,CCTV,24h Guard")
                .parking("Motorbike").rules("Guests until 21:00").electricityIncluded().deposit(500_000)
                .owner("Mrs. Dewi", "081200004003", 2013, 104).at(-6.2075, 106.7975).rating(4.7).rooms(4).verified()
                .about("A female kos near Palmerah commuter station. 24-hour security and digital door locks."));

        all.add(new Seed("Kos Harapan", "Bekasi Barat", "Bekasi", "Jl. Ahmad Yani No. 40", M, 1_000_000)
                .weekly(300_000).room("3 x 3 m", "Fan,Private Bath,Bed,Wardrobe").shared("WiFi,Drying Area")
                .parking("Motorbike,Car").rules("24-hour access,Workers only")
                .owner("Mr. Slamet", "081200005001", 2014, 88).at(-6.2400, 106.9900).rating(4.3).rooms(5)
                .about("A male kos on the main road for working tenants, close to shopping centers and public transport."));
        all.add(new Seed("Kos Mawar", "Pekayon", "Bekasi", "Jl. Pekayon Raya No. 12", F, 1_350_000)
                .room("3 x 4 m", "AC,Private Bath,Bed,Wardrobe,Window").shared("WiFi,Kitchen,Laundry")
                .parking("Motorbike").rules("Guests until 21:00,Quiet after 22:00").electricityIncluded().deposit(500_000)
                .promo(100_000).owner("Mrs. Ani", "081200005002", 2016, 70).at(-6.2550, 106.9750).rating(4.6).rooms(2).verified()
                .about("A quiet female kos in a residential area. There is a laundry service on the ground floor."));
        all.add(new Seed("Bekasi Co-Living", "Bekasi Barat", "Bekasi", "Jl. KH Noer Ali No. 88", X, 2_000_000)
                .room("4 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk")
                .shared("WiFi,Kitchen,Lounge,Fridge,Washing Machine,CCTV").parking("Motorbike,Car")
                .rules("24-hour access,Couples allowed,Up to 2 per room,Kids allowed").deposit(1_000_000)
                .owner("Mr. Kevin", "081200005003", 2022, 24).at(-6.2350, 106.9800).rating(4.7).rooms(3).verified()
                .about("A co-living concept with a shared kitchen and workspace. Young families are welcome, and there is a community event for residents every month."));

        // ---- 19–40: more cities (ids match photos kos_19 .. kos_40) ----
        all.add(new Seed("Kos Karet", "Setiabudi", "Jakarta Selatan", "Jl. Karet Pasar Baru No. 7", M, 1_400_000)
                .weekly(400_000).room("3 x 3 m", "AC,Bed,Wardrobe,Desk").shared("WiFi,Kitchen,Prayer Room,Drying Area")
                .parking("Motorbike").rules("24-hour access,Workers only").deposit(500_000)
                .owner("Mr. Ujang", "081200006001", 2015, 84).at(-6.2105, 106.8180).rating(4.3).rooms(3)
                .about("A short walk to Karet station and the Sudirman offices. Built for workers who want a simple room close to the office."));
        all.add(new Seed("Kos Babarsari", "Seturan", "Yogyakarta", "Jl. Babarsari Gg. Mawar No. 4", M, 850_000)
                .weekly(250_000).room("3 x 3 m", "Fan,Bed,Wardrobe,Window").shared("WiFi,Drying Area,Drinking Water")
                .parking("Motorbike").rules("24-hour access,Up to 2 per room").electricityIncluded()
                .owner("Mr. Tono", "081200007001", 2014, 90).at(-7.7745, 110.4142).rating(4.1).rooms(5)
                .about("Rooms come with a bunk bed, so two friends can share one room and split the rent. Close to the Babarsari campuses and cheap food stalls."));
        all.add(new Seed("Tebet Garden House", "Tebet", "Jakarta Selatan", "Jl. Tebet Barat Dalam No. 19", X, 2_500_000)
                .weekly(750_000).room("4 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,TV")
                .shared("WiFi,Kitchen,Laundry,Lounge,Fridge,CCTV").parking("Motorbike,Car")
                .rules("24-hour access,Couples allowed,Up to 2 per room,Pets allowed").deposit(1_500_000)
                .owner("Mr. Arif", "081200006002", 2019, 41).at(-6.2310, 106.8510).rating(4.7).rooms(3).verified()
                .about("A house with a big garden in a quiet Tebet street, five minutes from Tebet station. Pets are welcome and the lounge opens to the garden."));
        all.add(new Seed("Dago Hills Residence", "Dago", "Bandung", "Jl. Ir. H. Juanda No. 210", X, 2_200_000)
                .weekly(650_000).room("4 x 4 m", "Private Bath,Hot Water,Bed,Wardrobe,Desk,TV,Window")
                .shared("WiFi,Kitchen,Laundry,Lounge,Fridge,CCTV,24h Guard").parking("Motorbike,Car")
                .rules("24-hour access,Couples allowed,Up to 2 per room,Pets allowed").electricityIncluded().deposit(1_000_000)
                .owner("Mr. Gilang", "081200008001", 2020, 34).at(-6.8850, 107.6135).rating(4.7).rooms(4).verified()
                .about("Cool Dago air means no AC needed. Large rooms with hot water, a lounge with a city view, and a weekly cleaning service."));
        all.add(new Seed("Griya Pinus", "BSD", "Tangerang", "Jl. Pinus Raya Blok C2 No. 8", X, 2_400_000)
                .weekly(700_000).room("4 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,Window")
                .shared("WiFi,Kitchen,Laundry,Lounge,Fridge,CCTV").parking("Motorbike,Car,Bicycle")
                .rules("24-hour access,Couples allowed,Up to 2 per room,Pets allowed").deposit(1_000_000).promo(200_000)
                .owner("Mr. Steven", "081200002005", 2022, 18).at(-6.3015, 106.6520).rating(4.7).rooms(5).verified()
                .about("A pet-friendly co-living near Green Office Park. Cats are welcome, there is a bike rack, and the shared kitchen is cleaned daily."));
        all.add(new Seed("Kos Kenari Residence", "Salemba", "Jakarta Pusat", "Jl. Kenari II No. 15", F, 1_650_000)
                .room("3 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk").shared("WiFi,Laundry,CCTV,24h Guard")
                .parking("Motorbike").rules("Guests until 21:00,No smoking in rooms").electricityIncluded().deposit(1_000_000)
                .owner("Mrs. Wulan", "081200004004", 2019, 40).at(-6.1945, 106.8475).rating(4.8).rooms(2).verified()
                .about("A calm female kos a few minutes from the UI Salemba campus and RSCM, popular with medical students and nurses on shifts."));
        all.add(new Seed("Rumah Dago", "Dago", "Bandung", "Jl. Dago Barat No. 6", F, 1_500_000)
                .room("3 x 4 m", "Private Bath,Hot Water,Bed,Wardrobe,Desk,Window").shared("WiFi,Kitchen,Laundry,Lounge,CCTV")
                .parking("Motorbike").rules("Guests until 21:00,No smoking in rooms").electricityIncluded().deposit(500_000)
                .promo(150_000).owner("Mrs. Euis", "081200008002", 2017, 66).at(-6.8880, 107.6150).rating(4.8).rooms(2).verified()
                .about("A Dutch-era house turned into a female kos, with tall windows and a reading corner in every room. Walking distance to ITB."));
        all.add(new Seed("Wisma Tanjung", "Grogol", "Jakarta Barat", "Jl. Tanjung Duren Raya No. 52", X, 2_100_000)
                .room("3 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,Window").shared("WiFi,Laundry,Lounge,CCTV")
                .parking("Motorbike,Car").rules("24-hour access,Workers only,No smoking in rooms").deposit(1_000_000)
                .promo(200_000).owner("Mrs. Linda", "081200001005", 2018, 67).at(-6.1745, 106.7880).rating(4.6).rooms(3).verified()
                .about("Popular with young professionals working around Central Park and Podomoro City. Quiet on weekdays, with a lounge for working from home."));
        all.add(new Seed("Kos Tebet Timur", "Tebet", "Jakarta Selatan", "Jl. Tebet Timur Dalam Raya No. 33", F, 1_900_000)
                .room("3 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,Window").shared("WiFi,Laundry,CCTV,24h Guard")
                .parking("Motorbike").rules("Workers only,Guests until 21:00").electricityIncluded().deposit(1_000_000)
                .promo(200_000).owner("Mrs. Yanti", "081200006003", 2018, 52).at(-6.2340, 106.8560).rating(4.8).rooms(2).verified()
                .about("A bright female kos for working women, near Tebet station and the culinary street. Laundry is included and the guard is on duty all night."));
        all.add(new Seed("Kos Anggrek BSD", "BSD", "Tangerang", "Jl. Anggrek Loka No. 21", F, 1_700_000)
                .room("3 x 4 m", "AC,Private Bath,Bed,Wardrobe,Desk").shared("WiFi,Kitchen,CCTV,24h Guard")
                .parking("Motorbike").rules("Workers only,Guests until 21:00").electricityIncluded().deposit(500_000)
                .owner("Mrs. Maria", "081200002006", 2017, 49).at(-6.2990, 106.6610).rating(4.6).rooms(2).verified()
                .about("A tidy female kos for workers in BSD, close to AEON Mall and the Rawa Buntu commuter station."));
        all.add(new Seed("Wisma Kaliurang", "Pogung", "Yogyakarta", "Jl. Kaliurang KM 5 Gg. Sitimulyo No. 3", F, 1_100_000)
                .room("3 x 3 m", "AC,Private Bath,Bed,Wardrobe,Desk").shared("WiFi,Kitchen,Laundry,CCTV")
                .parking("Motorbike").rules("Guests until 21:00,Quiet after 22:00").deposit(300_000).promo(100_000)
                .owner("Mrs. Sri Rahayu", "081200007002", 2016, 73).at(-7.7590, 110.3800).rating(4.7).rooms(2).verified()
                .about("A female kos on Jalan Kaliurang, 10 minutes by motorbike to UGM. AC and a private bathroom at a Jogja price."));
        all.add(new Seed("Depok Student Lodge", "Margonda", "Depok", "Jl. Margonda Raya No. 410", X, 1_800_000)
                .weekly(550_000).room("3 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,Window")
                .shared("WiFi,Laundry,Lounge,Fridge,CCTV,24h Guard").parking("Motorbike,Car")
                .rules("24-hour access,No smoking in rooms").electricityIncluded().deposit(1_000_000)
                .owner("Mr. Daniel", "081200009001", 2021, 31).at(-6.3685, 106.8320).rating(4.8).rooms(2).verified()
                .about("A modern lodge on Margonda, between UI and Gunadarma. Study rooms on every floor and a 24-hour guard."));
        all.add(new Seed("Wisma Harmoni", "Bekasi Utara", "Bekasi", "Jl. Harapan Indah Boulevard No. 18", X, 1_550_000)
                .weekly(450_000).room("3 x 4 m", "AC,Private Bath,Bed,Wardrobe,Window").shared("WiFi,Washing Machine,Drying Area,CCTV")
                .parking("Motorbike,Car").rules("24-hour access,Couples allowed,Kids allowed").deposit(500_000).promo(150_000)
                .owner("Mrs. Rina", "081200005004", 2019, 37).at(-6.1880, 107.0050).rating(4.5).rooms(4).verified()
                .about("A family-friendly kos near Summarecon Bekasi. Couples and small families are welcome, with a shared washing machine on each floor."));
        all.add(new Seed("Kos Kukusan Hijau", "Beji", "Depok", "Jl. Kukusan Raya Gg. H. Amat No. 9", F, 1_250_000)
                .room("3 x 3 m", "AC,Private Bath,Bed,Wardrobe,Desk").shared("WiFi,Kitchen,Laundry,CCTV")
                .parking("Motorbike,Bicycle").rules("Guests until 21:00,Quiet after 22:00").deposit(500_000).promo(100_000)
                .owner("Mrs. Fitri", "081200009002", 2018, 59).at(-6.3640, 106.8190).rating(4.7).rooms(3).verified()
                .about("A short walk to the UI Depok campus through Kukusan. Quiet, safe and clean, with a shared kitchen and bike parking."));
        all.add(new Seed("Kos Pogung Baru", "Pogung", "Yogyakarta", "Jl. Pogung Baru Blok B No. 12", M, 950_000)
                .room("3 x 3 m", "Fan,Bed,Wardrobe,Desk,Window").shared("WiFi,Kitchen,Prayer Room,Drying Area")
                .parking("Motorbike,Bicycle").rules("24-hour access").electricityIncluded()
                .owner("Mr. Bambang", "081200007003", 2011, 135).at(-7.7580, 110.3760).rating(4.5).rooms(4).verified()
                .about("A classic Pogung kos behind UGM. Ceiling fan, big window and a desk in every room, with electricity included in the rent."));
        all.add(new Seed("Kos Trisakti Indah", "Grogol", "Jakarta Barat", "Jl. Dr. Susilo Raya No. 27", M, 1_350_000)
                .room("3 x 3 m", "AC,Bed,Wardrobe,Desk").shared("WiFi,Kitchen,Drying Area")
                .parking("Motorbike").rules("24-hour access").deposit(500_000)
                .owner("Mr. Hasan", "081200001006", 2016, 80).at(-6.1665, 106.7905).rating(4.4).rooms(2)
                .about("Between Trisakti and Tarumanagara, with Central Park a short ride away. Simple rooms with AC for students who are out all day."));
        all.add(new Seed("Seturan Co-Living", "Seturan", "Yogyakarta", "Jl. Seturan Raya No. 88", X, 1_600_000)
                .weekly(450_000).room("3 x 4 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,Window")
                .shared("WiFi,Kitchen,Lounge,Washing Machine,Fridge,CCTV").parking("Motorbike,Car")
                .rules("24-hour access,Couples allowed,Up to 2 per room").deposit(500_000)
                .owner("Mr. Rio", "081200007004", 2021, 27).at(-7.7690, 110.4095).rating(4.6).rooms(3).verified()
                .about("Twin rooms with two beds and a desk, great for sharing with a friend. Near UPN and Atma Jaya, with the Seturan food street outside the door."));
        all.add(new Seed("Kos Sekeloa", "Dipatiukur", "Bandung", "Jl. Sekeloa Selatan No. 31", F, 900_000)
                .weekly(280_000).room("3 x 3 m", "Bed,Wardrobe,Desk,Window").shared("WiFi,Kitchen,Drying Area,Drinking Water")
                .parking("Bicycle").rules("Guests until 21:00,Quiet after 22:00").electricityIncluded()
                .owner("Mrs. Nining", "081200008003", 2009, 160).at(-6.8875, 107.6175).rating(4.2).rooms(6)
                .about("An affordable female kos run by the same family for 15 years, a short walk to Unpad Dipatiukur."));
        all.add(new Seed("Wisma Salemba", "Salemba", "Jakarta Pusat", "Jl. Salemba Tengah No. 22", M, 1_200_000)
                .room("3 x 3 m", "AC,Bed,Wardrobe,Desk,Window").shared("WiFi,Kitchen,Prayer Room,Drying Area")
                .parking("Motorbike").rules("24-hour access,Quiet after 22:00").deposit(500_000).promo(100_000)
                .owner("Mr. Agus", "081200004005", 2011, 132).at(-6.1965, 106.8505).rating(4.5).rooms(4).verified()
                .about("A male kos close to UI Salemba and RSCM. Quiet after 10 pm, which makes it a favorite of medical students."));
        all.add(new Seed("Kos Dipatiukur 21", "Dipatiukur", "Bandung", "Jl. Dipatiukur No. 21", M, 1_200_000)
                .room("3 x 4 m", "Private Bath,Hot Water,Bed,Wardrobe,Desk,Window").shared("WiFi,Kitchen,Drying Area")
                .parking("Motorbike").rules("24-hour access").deposit(500_000)
                .owner("Mr. Asep", "081200008004", 2012, 125).at(-6.8905, 107.6160).rating(4.5).rooms(3).verified()
                .about("Right on Dipatiukur street, opposite the Unpad campus. Hot water in every bathroom for cold Bandung mornings."));
        all.add(new Seed("Kuningan Studio", "Setiabudi", "Jakarta Selatan", "Jl. Setiabudi Tengah No. 3", X, 3_200_000)
                .weekly(950_000).room("4 x 5 m", "AC,Private Bath,Hot Water,Bed,Wardrobe,Desk,TV,Window")
                .shared("WiFi,Laundry,Lounge,CCTV,24h Guard").parking("Motorbike,Car")
                .rules("24-hour access,Couples allowed,Up to 2 per room,No smoking in rooms").electricityIncluded()
                .deposit(2_000_000).promo(250_000)
                .owner("Mrs. Natalia", "081200006004", 2020, 30).at(-6.2160, 106.8300).rating(4.9).rooms(2).verified()
                .about("Studio rooms with their own kitchenette and dining table, walking distance to the Kuningan offices. Weekly cleaning is included."));
        all.add(new Seed("Kos Margonda Asri", "Margonda", "Depok", "Jl. Margonda Raya Gg. Kapuk No. 5", M, 1_100_000)
                .room("3 x 3 m", "Fan,Bed,Wardrobe,Desk,Window").shared("WiFi,Kitchen,Prayer Room,Drying Area")
                .parking("Motorbike").rules("24-hour access").electricityIncluded().deposit(300_000)
                .owner("Mr. Yusuf", "081200009003", 2013, 140).at(-6.3720, 106.8335).rating(4.4).rooms(5)
                .about("A long-running male kos off Margonda, near Pondok Cina station. Electricity is included, so the price you see is the price you pay."));

        for (int i = 0; i < all.size(); i++) {
            all.get(i).insert(db, i);
        }
    }

    /** One sample kos, written with a small builder so each listing stays readable. */
    private static final class Seed {
        final ContentValues v = new ContentValues();
        String room = "";
        String shared = "";
        String parking = "";

        Seed(String name, String area, String city, String address, String type, long price) {
            v.put(DatabaseHelper.KOS_NAME, name);
            v.put(DatabaseHelper.KOS_AREA, area);
            v.put(DatabaseHelper.KOS_CITY, city);
            v.put(DatabaseHelper.KOS_ADDRESS, address);
            v.put(DatabaseHelper.KOS_TYPE, type);
            v.put(DatabaseHelper.KOS_PRICE, price);
            v.put(DatabaseHelper.KOS_WEEKLY_PRICE, 0);
            v.put(DatabaseHelper.KOS_ELECTRICITY, 0);
            v.put(DatabaseHelper.KOS_DEPOSIT, 0);
            v.put(DatabaseHelper.KOS_PROMO, 0);
            v.put(DatabaseHelper.KOS_VERIFIED, 0);
            v.put(DatabaseHelper.KOS_RULES, "");
        }

        Seed weekly(long price) {
            v.put(DatabaseHelper.KOS_WEEKLY_PRICE, price);
            return this;
        }

        Seed room(String size, String facilities) {
            v.put(DatabaseHelper.KOS_ROOM_SIZE, size);
            v.put(DatabaseHelper.KOS_ROOM_FACILITIES, facilities);
            room = facilities;
            return this;
        }

        Seed shared(String facilities) {
            v.put(DatabaseHelper.KOS_SHARED_FACILITIES, facilities);
            shared = facilities;
            return this;
        }

        Seed parking(String types) {
            v.put(DatabaseHelper.KOS_PARKING, types);
            parking = types;
            return this;
        }

        Seed rules(String rules) {
            v.put(DatabaseHelper.KOS_RULES, rules);
            return this;
        }

        Seed electricityIncluded() {
            v.put(DatabaseHelper.KOS_ELECTRICITY, 1);
            return this;
        }

        Seed deposit(long amount) {
            v.put(DatabaseHelper.KOS_DEPOSIT, amount);
            return this;
        }

        Seed promo(long amount) {
            v.put(DatabaseHelper.KOS_PROMO, amount);
            return this;
        }

        Seed verified() {
            v.put(DatabaseHelper.KOS_VERIFIED, 1);
            return this;
        }

        Seed owner(String name, String phone, int since, int rentals) {
            v.put(DatabaseHelper.KOS_OWNER_NAME, name);
            v.put(DatabaseHelper.KOS_OWNER_PHONE, phone);
            v.put(DatabaseHelper.KOS_OWNER_SINCE, since);
            v.put(DatabaseHelper.KOS_RENTALS_DONE, rentals);
            return this;
        }

        Seed at(double lat, double lng) {
            v.put(DatabaseHelper.KOS_LAT, lat);
            v.put(DatabaseHelper.KOS_LNG, lng);
            return this;
        }

        /** Target rating: ReviewSeeder writes reviews around it, then stores their real average. */
        Seed rating(double rating) {
            v.put(DatabaseHelper.KOS_RATING, rating);
            return this;
        }

        Seed rooms(int rooms) {
            v.put(DatabaseHelper.KOS_ROOMS, rooms);
            return this;
        }

        Seed about(String description) {
            v.put(DatabaseHelper.KOS_DESCRIPTION, description);
            return this;
        }

        void insert(SQLiteDatabase db, int index) {
            v.put(DatabaseHelper.KOS_FACILITIES, keyFacilities());
            v.put(DatabaseHelper.KOS_COLOR, index % 6);
            db.insert(DatabaseHelper.TABLE_KOS, null, v);
        }

        /** The six facilities from the sign-up form, derived from the full lists. */
        private String keyFacilities() {
            List<String> roomList = Facilities.split(room);
            List<String> sharedList = Facilities.split(shared);
            List<String> key = new ArrayList<>();
            if (roomList.contains(KosFeatures.AC)) key.add(Facilities.AC);
            if (sharedList.contains(KosFeatures.WIFI)) key.add(Facilities.WIFI);
            if (roomList.contains(KosFeatures.PRIVATE_BATH)) key.add(Facilities.PRIVATE_BATH);
            if (!Facilities.split(parking).isEmpty()) key.add(Facilities.PARKING);
            if (sharedList.contains(KosFeatures.KITCHEN)) key.add(Facilities.KITCHEN);
            if (sharedList.contains(KosFeatures.LAUNDRY)) key.add(Facilities.LAUNDRY);
            return Facilities.join(key);
        }
    }
}
