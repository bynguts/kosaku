# KosKu — Cari Kos Dekat Kampus

Aplikasi Android untuk membantu mahasiswa mencari kos di sekitar kampus yang sesuai **area, tipe kos, budget, dan fasilitas** yang diinginkan. Pengguna bisa melihat rekomendasi, menyimpan kos favorit, lalu mengajukan sewa langsung dari aplikasi.

Final Project Mobile Application Development, Semester 2026-1.

## Anggota kelompok

| Nama | NIM | Bagian |
|---|---|---|
| _(isi nama)_ | _(isi NIM)_ | Fondasi & Akun (Orang 1) |
| _(isi nama)_ | _(isi NIM)_ | Kos & Booking (Orang 2) |

## Masalah yang diselesaikan

Mahasiswa baru biasanya mencari kos dengan bertanya ke kenalan atau berkeliling langsung. Informasi harga, fasilitas, dan sisa kamar tersebar dan sulit dibandingkan. KosKu mengumpulkan data kos per area kampus dan **langsung menyaring kos yang cocok** dengan preferensi yang diisi saat daftar.

## Fitur

- **Daftar & login** akun (password disimpan dalam bentuk hash SHA-256)
- **Preferensi kos** diisi di form pendaftaran: area kampus, tipe kos, fasilitas, dan budget maksimal
- **Rekomendasi otomatis**: kos diurutkan dari yang paling banyak fasilitasnya cocok
- **Pencarian & filter** berdasarkan nama/alamat dan tipe kos (Putra / Putri / Campur)
- **Detail kos**: fasilitas, deskripsi, sisa kamar, kontak pemilik, buka lokasi di Maps, telepon pemilik
- **Favorit**: simpan kos yang disukai
- **Ajukan sewa**: pilih tanggal mulai, lama sewa (diskon sewa panjang), dan metode bayar
- **Booking saya**: lihat status pengajuan, batalkan, atau hapus dari riwayat
- **Profil**: ringkasan preferensi, edit profil, dan logout

## Pemenuhan requirement

| Requirement | Implementasi |
|---|---|
| Intent & Activity | 9 Activity. Explicit Intent untuk pindah layar dan membawa data (`EXTRA_KOS_ID`, `EXTRA_EDIT_MODE`). Implicit Intent untuk membuka Maps (`geo:`) dan aplikasi telepon (`ACTION_DIAL`). |
| Form: Text input | Nama, email, nomor HP (`RegisterActivity`), catatan (`BookingFormActivity`) |
| Form: Password | Password + konfirmasi password (`RegisterActivity`), login (`LoginActivity`) |
| Form: Spinner | Area kampus (`RegisterActivity`) |
| Form: Checkbox / Radio | RadioButton tipe kos + CheckBox fasilitas + CheckBox persetujuan (`RegisterActivity`); RadioButton metode bayar (`BookingFormActivity`) |
| Form: Button | Tombol Daftar / Simpan / Kirim pengajuan |
| Form: SeekBar | Budget maksimal Rp500.000–Rp5.000.000 (`RegisterActivity`); lama sewa 1–12 bulan (`BookingFormActivity`) |
| Database | SQLite (`SQLiteOpenHelper`) dengan 4 tabel: `users`, `kos`, `favorites`, `bookings` |

Semua komponen form wajib ada **dalam satu form**, yaitu form pendaftaran di `RegisterActivity`.

## Alur aplikasi

```
Splash ──► Login ──► Register (form utama)
             │            │
             ▼            ▼
           Beranda (rekomendasi, cari, filter)
             │
   ┌─────────┼──────────────┬──────────────┐
   ▼         ▼              ▼              ▼
Detail kos  Favorit     Booking saya     Profil
   │                        ▲              │
   ▼                        │              ▼
Form ajukan sewa ───────────┘      Edit profil (Register mode edit)
```

## Teknologi

- Android Studio, template **Empty Views Activity**
- Bahasa **Java**, minimum SDK **API 24 (Android 7.0)**
- Build script **Kotlin DSL** (`build.gradle.kts`)
- Layout XML + **Material Components 3** (MaterialCardView, TextInputLayout, Chip, MaterialButton)
- **RecyclerView** untuk daftar kos dan booking
- **SQLite** lewat `SQLiteOpenHelper`
- **SharedPreferences** untuk menyimpan sesi login

## Struktur kode

```
app/src/main/java/com/example/kosku/
├── SplashActivity.java        layar pembuka, cek sesi login
├── LoginActivity.java         login
├── RegisterActivity.java      FORM UTAMA: daftar + edit profil
├── MainActivity.java          beranda: rekomendasi, cari, filter
├── DetailKosActivity.java     detail kos, favorit, Maps, telepon
├── BookingFormActivity.java   form ajukan sewa
├── BookingListActivity.java   daftar booking, batalkan, hapus
├── FavoriteActivity.java      daftar kos favorit
├── ProfileActivity.java       profil, preferensi, logout
├── adapter/                   KosAdapter, BookingAdapter (RecyclerView)
├── data/                      DatabaseHelper, KosSeeder, SessionManager
├── model/                     User, Kos, Booking, Facilities
└── util/                      KosMatcher, PriceCalculator, FormatUtils,
                               PasswordUtils, KosImageHelper
```

## Skema database

| Tabel | Kolom penting | Keterangan |
|---|---|---|
| `users` | id, name, email (unik), phone, password_hash, area, kos_type, facilities, max_budget | Akun + preferensi kos |
| `kos` | id, name, area, address, type, price, facilities, distance_m, owner_name, owner_phone, latitude, longitude, rating, rooms_available | 18 data kos contoh (fiktif), diisi otomatis oleh `KosSeeder` |
| `favorites` | user_id, kos_id | Relasi user ↔ kos favorit |
| `bookings` | id, user_id, kos_id, start_date, duration_months, payment_method, note, total_price, status | Pengajuan sewa |

Membuat booking dan mengurangi `rooms_available` dijalankan dalam satu **transaction**, supaya keduanya selalu berhasil atau gagal bersamaan. Hal yang sama berlaku saat membatalkan booking.

## Cara menjalankan

1. Clone repo ini, lalu buka foldernya di Android Studio (**File → Open**).
2. Tunggu Gradle sync selesai.
3. Pilih emulator atau HP, lalu klik **Run ▶**.
4. Buat akun baru di halaman **Daftar sekarang**. Pilih area *Kemanggisan* dan tipe *Putra* untuk melihat contoh rekomendasi.

Unit test (logika rekomendasi, harga, dan format) bisa dijalankan dengan:

```
./gradlew testDebugUnitTest
```

## Mengganti gambar kos

Saat ini setiap kos memakai ilustrasi gedung dengan warna berbeda. Untuk memakai foto asli, taruh file gambar di `app/src/main/res/drawable/` dengan nama `kos_<id>`, misalnya `kos_1.jpg` untuk kos dengan id 1. Aplikasi otomatis memakai foto itu.
