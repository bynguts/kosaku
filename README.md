# KosKu — Find a Kos Near Campus

An Android app that helps students find a **kos** (an Indonesian boarding house, usually a furnished room rented monthly) near their campus that matches their **campus area, kos type, budget, and preferred facilities**. Users get recommendations, save favorites, and send rental requests directly from the app.

Final Project, Mobile Application Development, Semester 2026-1.

## Team members

| Name | Student ID | Part |
|---|---|---|
| Muhammad Muqorrobin Al Anshori | 001202500093 | Foundation & Account (Member 1) |
| Tyo Naufal Asyarif | 001202500186 | Kos & Booking (Member 2) |

## Problem

New students usually look for a kos by asking friends or walking around the neighborhood. Prices, facilities, and room availability are scattered and hard to compare. KosKu collects kos data per campus area and **filters the kos that match** the preferences entered at sign up.

## Features

- **Sign up and sign in** (passwords are stored as SHA-256 hashes)
- **Kos preferences** in the sign-up form: campus area, kos type, facilities, and maximum budget
- **Automatic recommendations**, sorted by how many wanted facilities each kos has
- **Search and filter** by name/address and kos type (Male / Female / Mixed)
- **Kos details**: facilities, description, rooms left, owner contact, open the location in Maps, call the owner
- **Favorites**: save kos you like
- **Rental request**: pick a move-in date, rental period (long-stay discount), and payment method
- **My bookings**: track request status, cancel a request, or delete it from history
- **Profile**: preference summary, edit profile, and sign out

## Requirement checklist

| Requirement | Implementation |
|---|---|
| Intent & Activity | 9 Activities. Explicit Intents to move between screens and pass data (`EXTRA_KOS_ID`, `EXTRA_EDIT_MODE`). Implicit Intents to open Maps (`geo:`) and the phone app (`ACTION_DIAL`). |
| Form: Text input | Name, email, phone number (`RegisterActivity`), note (`BookingFormActivity`) |
| Form: Password | Password + confirm password (`RegisterActivity`), sign in (`LoginActivity`) |
| Form: Spinner | Campus area (`RegisterActivity`) |
| Form: Checkbox / Radio | Kos type RadioButtons + facility CheckBoxes + agreement CheckBox (`RegisterActivity`); payment method RadioButtons (`BookingFormActivity`) |
| Form: Button | Sign up / Save / Send request buttons |
| Form: SeekBar | Maximum budget Rp500,000–Rp5,000,000 (`RegisterActivity`); rental period 1–12 months (`BookingFormActivity`) |
| Database | SQLite (`SQLiteOpenHelper`) with 4 tables: `users`, `kos`, `favorites`, `bookings` |

All required form components are in **one form**: the sign-up form in `RegisterActivity`.

## App flow

```
Splash ──► Login ──► Register (main form)
             │            │
             ▼            ▼
           Home (recommendations, search, filter)
             │
   ┌─────────┼──────────────┬──────────────┐
   ▼         ▼              ▼              ▼
Kos detail  Favorites   My bookings      Profile
   │                        ▲              │
   ▼                        │              ▼
Rental request form ────────┘      Edit profile (Register in edit mode)
```

## Tech stack

- Android Studio, **Empty Views Activity** template
- **Java**, minimum SDK **API 24 (Android 7.0)**
- **Kotlin DSL** build scripts (`build.gradle.kts`)
- XML layouts + **Material Components 3** (MaterialCardView, TextInputLayout, Chip, MaterialButton)
- **RecyclerView** for the kos and booking lists
- **SQLite** through `SQLiteOpenHelper`
- **SharedPreferences** for the login session

## Code structure

```
app/src/main/java/com/example/kosku/
├── SplashActivity.java        opening screen, checks the login session
├── LoginActivity.java         sign in
├── RegisterActivity.java      MAIN FORM: sign up + edit profile
├── MainActivity.java          home: recommendations, search, filter
├── DetailKosActivity.java     kos details, favorite, Maps, phone call
├── BookingFormActivity.java   rental request form
├── BookingListActivity.java   my bookings, cancel, delete
├── FavoriteActivity.java      favorite kos list
├── ProfileActivity.java       profile, preferences, sign out
├── adapter/                   KosAdapter, BookingAdapter (RecyclerView)
├── data/                      DatabaseHelper, KosSeeder, SessionManager
├── model/                     User, Kos, Booking, Facilities
└── util/                      KosMatcher, PriceCalculator, FormatUtils,
                               PasswordUtils, KosImageHelper, SystemBars
```

## Database schema

| Table | Main columns | Notes |
|---|---|---|
| `users` | id, name, email (unique), phone, password_hash, area, kos_type, facilities, max_budget | Account + kos preferences |
| `kos` | id, name, area, address, type, price, facilities, distance_m, owner_name, owner_phone, latitude, longitude, rating, rooms_available | 18 sample (fictional) kos, inserted by `KosSeeder` |
| `favorites` | user_id, kos_id | User ↔ favorite kos |
| `bookings` | id, user_id, kos_id, start_date, duration_months, payment_method, note, total_price, status | Rental requests |

Creating a booking and decreasing `rooms_available` run in one **transaction**, so they always succeed or fail together. Cancelling a booking works the same way.

## How to run

1. Clone this repository and open the folder in Android Studio (**File → Open**).
2. Wait for the Gradle sync to finish.
3. Choose an emulator or a phone, then click **Run ▶**.
4. Create an account with **Sign up**. Choose the *Kemanggisan* area and the *Male* type to see example recommendations.

Run the unit tests (recommendation logic, pricing, and formatting) with:

```
./gradlew testDebugUnitTest
```

## Using real kos photos

Each kos currently shows a building illustration in a different color. To use a real photo, put an image in `app/src/main/res/drawable/` named `kos_<id>`, for example `kos_1.jpg` for the kos with id 1. The app uses it automatically.

## License

This project is licensed under the [MIT License](LICENSE).
