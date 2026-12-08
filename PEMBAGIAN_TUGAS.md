# Pembagian Tugas KosKu

Dua orang, dua bagian. Setiap file punya **satu pemilik**, jadi kalian tidak akan bentrok (merge conflict) saat PR digabung.

| | Orang 1: Fondasi & Akun | Orang 2: Kos & Booking |
|---|---|---|
| Fokus | Setup project, tema & desain, database, login/daftar, profil | Beranda, rekomendasi, detail kos, favorit, pengajuan sewa |
| Cara kirim ke GitHub | Push langsung ke `main` | Branch `fitur-kos-booking` → Pull Request → merge |

## Orang 1: Fondasi & Akun

**Activity**
- `SplashActivity.java`: layar pembuka, cek sesi login
- `LoginActivity.java`: login
- `RegisterActivity.java`: **form utama** (semua komponen wajib) + mode edit profil
- `ProfileActivity.java`: profil, preferensi, logout

**Data & logika**
- `data/DatabaseHelper.java`: membuat 4 tabel SQLite + semua query (CRUD)
- `data/SessionManager.java`: menyimpan user yang login (SharedPreferences)
- `model/User.java`, `model/Facilities.java`
- `util/PasswordUtils.java` (hash SHA-256), `util/FormatUtils.java` (format Rupiah & tanggal), `util/SystemBars.java` (warna status bar)

**Resource**
- `AndroidManifest.xml`, semua file Gradle
- `res/values/` (colors, themes, strings, arrays), `res/color/`, `res/drawable/` (ikon & shape), ikon launcher
- Layout: `activity_splash`, `activity_login`, `activity_register`, `activity_profile`, `view_top_bar`, `view_empty`, `item_spinner`, `item_chip_facility`

**Test:** `FormatUtilsTest.java`

**Yang perlu bisa dijelaskan ke dosen**
- Cara kerja `SQLiteOpenHelper`: `onCreate` membuat tabel, `onUpgrade` membuat ulang
- Validasi form Register: email (`Patterns.EMAIL_ADDRESS`), nomor HP (regex `08\d{8,11}`), password minimal 6 karakter, Spinner tidak boleh di posisi 0
- SeekBar budget: `progress × 100.000 + 500.000`
- Satu Activity dipakai untuk 2 mode lewat Intent extra `EXTRA_EDIT_MODE`
- Alasan password disimpan sebagai hash, bukan teks asli

## Orang 2: Kos & Booking

**Activity**
- `MainActivity.java`: beranda, rekomendasi, pencarian, filter Chip
- `DetailKosActivity.java`: detail kos, favorit, implicit Intent ke Maps & telepon
- `BookingFormActivity.java`: form ajukan sewa (DatePicker, SeekBar durasi, RadioButton pembayaran)
- `BookingListActivity.java`: daftar booking, batalkan, hapus
- `FavoriteActivity.java`: daftar favorit

**Data & logika**
- `model/Kos.java`, `model/Booking.java`
- `data/KosSeeder.java`: 18 data kos contoh
- `util/KosMatcher.java`: logika rekomendasi & filter
- `util/PriceCalculator.java`: hitung total sewa + diskon
- `util/KosImageHelper.java`: gambar kos (foto atau ilustrasi)
- `adapter/KosAdapter.java`, `adapter/BookingAdapter.java`: RecyclerView

**Resource**
- Layout: `activity_main`, `item_kos`, `activity_detail_kos`, `activity_booking_form`, `activity_booking_list`, `item_booking`, `activity_favorite`
- `res/drawable/illus_kos.xml`

**Test:** `KosMatcherTest.java`, `PriceCalculatorTest.java`

**Yang perlu bisa dijelaskan ke dosen**
- RecyclerView: Adapter, ViewHolder, `onBindViewHolder`
- Cara rekomendasi bekerja: area sama + tipe cocok (kos Campur menerima semua) + harga ≤ budget, lalu diurutkan dari jumlah fasilitas yang paling cocok
- Explicit Intent membawa `EXTRA_KOS_ID` ke halaman detail; implicit Intent `geo:` dan `ACTION_DIAL`
- Transaction di `createBooking`: insert booking + kurangi sisa kamar secara bersamaan
- Diskon: 5% untuk sewa 6–11 bulan, 10% untuk 12 bulan

## Alur GitHub

### Orang 1 (sudah dikerjakan)
Bagian Orang 1 sudah di-push ke `main` di https://github.com/bynguts/kosaku.

> Catatan: `main` baru bisa di-build setelah PR Orang 2 di-merge, karena beberapa file Orang 1 memanggil kelas milik Orang 2 (misalnya Login → `MainActivity`).

### Orang 2
1. Minta Orang 1 menambahkan akunmu sebagai collaborator: repo → **Settings → Collaborators → Add people**.
2. Clone repo dan buat branch baru:
   ```
   git clone https://github.com/bynguts/kosaku.git
   cd kosaku
   git checkout -b fitur-kos-booking
   ```
3. Extract `bagian-orang-2.zip` (yang dikirim Orang 1) langsung ke dalam folder `kosaku`. Folder `app` di zip akan bergabung dengan folder `app` di repo. Panduan lengkapnya ada di `BACA_DULU.md` di dalam zip.
4. Buka di Android Studio, tunggu sync, lalu **Run ▶** untuk memastikan aplikasinya jalan.
5. Commit sedikit demi sedikit, contohnya:
   ```
   git add app/src/main/java/com/example/kosku/model/Kos.java app/src/main/java/com/example/kosku/model/Booking.java app/src/main/java/com/example/kosku/data/KosSeeder.java
   git commit -m "Tambah model Kos, Booking, dan data kos contoh"

   git add app/src/main/java/com/example/kosku/util app/src/test
   git commit -m "Logika rekomendasi kos dan perhitungan harga sewa"

   git add app/src/main/java/com/example/kosku/adapter app/src/main/java/com/example/kosku/MainActivity.java app/src/main/res/layout/activity_main.xml app/src/main/res/layout/item_kos.xml app/src/main/res/drawable/illus_kos.xml
   git commit -m "Beranda: rekomendasi, pencarian, dan filter kos"

   git add app
   git commit -m "Detail kos, favorit, dan pengajuan sewa"
   ```
6. Push dan buat Pull Request:
   ```
   git push -u origin fitur-kos-booking
   ```
   Lalu buka repo di GitHub → **Compare & pull request** → **Create pull request**.
7. Orang 1 me-review lalu klik **Merge pull request**. Setelah itu keduanya cukup `git pull` di branch `main`.
