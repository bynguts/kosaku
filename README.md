# Kosaku — Find a Kos Near Campus

An Android app that helps students find a **kos** (an Indonesian boarding house, usually a furnished room rented monthly) near their campus that matches their **campus area, kos type, budget, and preferred facilities**. Anyone can browse kos as a guest; after signing up, users get personal recommendations, save favorites, and send rental requests directly from the app.

Final Project, Mobile Application Development, Semester 2026-1.

## Team members

| Name | Student ID | Part |
|---|---|---|
| Muhammad Muqorrobin Al Anshori | 001202500093 | Foundation & Account (Member 1) |
| Tyo Naufal Asyarif | 001202500186 | Kos & Booking (Member 2) |

## Problem

New students usually look for a kos by asking friends or walking around the neighborhood. Prices, facilities, and room availability are scattered and hard to compare. Kosaku collects kos data per campus area and **filters the kos that match** the preferences entered at sign up.

## Features

- **Browse as a guest**: the app opens on Home without an account; every kos, search, and kos details are open to everyone
- **Sign in only when needed**: saving a kos, sending a rental request, or opening Saved / Bookings / Profile asks a guest to sign in or sign up, then continues the action they started (like checkout in an online shop)
- **Stay signed in**: the session is kept in SharedPreferences, so a returning user goes straight to their personal Home
- **Sign up and sign in** (passwords are stored as SHA-256 hashes)
- **Kos preferences** in the sign-up form: campus area, kos type, facilities, and maximum budget
- **Automatic recommendations**, sorted by how many wanted facilities each kos has
- **Search and filter** by name/address, campus area (photo tiles), kos type (Male / Female / Mixed), and price, with sorting by price, rating, or distance; signed-in users also get "Within budget"
- **Floating bottom navigation**: Home, Search, Saved, Bookings, Profile
- **Rich Home**: personal matches, a "Near your campus" carousel, budget tiles, a "Top rated" carousel, and promo cards
- **Kos details**: swipeable photo gallery, reviews from tenants, facilities, description, rooms left, owner contact, similar kos nearby, share the kos, open the location in Maps, call the owner
- **Favorites**: save kos you like
- **Rental request**: pick a move-in date, rental period (long-stay discount), and payment method
- **My bookings**: track request status, cancel a request, or delete it from history
- **Profile**: preference summary, edit profile, and sign out

## Requirement checklist

| Requirement | Implementation |
|---|---|
| Intent & Activity | 10 Activities. Explicit Intents to move between screens and pass data (`EXTRA_KOS_ID`, `EXTRA_EDIT_MODE`). Login is opened for a result (Activity Result API) and returns `RESULT_OK` so the screen that asked can finish the guest's action. Implicit Intents to open Maps (`geo:`), the phone app (`ACTION_DIAL`), and the share sheet (`ACTION_SEND`). |
| Form: Text input | Name, email, phone number (`RegisterActivity`), note (`BookingFormActivity`) |
| Form: Password | Password + confirm password (`RegisterActivity`), sign in (`LoginActivity`) |
| Form: Spinner | Campus area (`RegisterActivity`) |
| Form: Checkbox / Radio | Kos type RadioButtons + facility CheckBoxes + agreement CheckBox (`RegisterActivity`); payment method RadioButtons (`BookingFormActivity`) |
| Form: Button | Sign up / Save / Send request buttons |
| Form: SeekBar | Maximum budget Rp500,000–Rp5,000,000 (`RegisterActivity`); rental period 1–12 months (`BookingFormActivity`) |
| Database | SQLite (`SQLiteOpenHelper`) with 5 tables: `users`, `kos`, `favorites`, `bookings`, `reviews` |

All required form components are in **one form**: the sign-up form in `RegisterActivity`.

## App flow

```
Splash ──► Home ◄──── bottom navigation ────► Search · Saved · Bookings · Profile
            │                                    │
            ▼                                    ▼
        Kos detail ── Save / Request to rent ── (guest?) ──► Login ──► Register (main form)
            │                                                   │            │
            │        ◄──────── RESULT_OK: the action continues ─┴────────────┘
            ▼
   Rental request form ──► Bookings            Profile ──► Edit profile (Register in edit mode)
```

Guests get "Popular kos" on Home. Signed-in users get "For you": the kos that match the preferences from the sign-up form.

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
├── MainActivity.java          home: popular kos (guest) or personal matches
├── SearchActivity.java        search by name/street, type and budget filters
├── DetailKosActivity.java     kos details, favorite, Maps, phone call
├── BookingFormActivity.java   rental request form
├── BookingListActivity.java   my bookings, cancel, delete
├── FavoriteActivity.java      favorite kos list
├── ProfileActivity.java       profile, preferences, sign out
├── adapter/                   KosAdapter, KosCardAdapter, BookingAdapter,
│                              ReviewAdapter, GalleryAdapter (RecyclerView / ViewPager2)
├── data/                      DatabaseHelper, KosSeeder, ReviewSeeder, SessionManager
├── model/                     User, Kos, Booking, Review, Facilities
├── widget/                    GlassBarLayout (frosted-glass bottom bar)
└── util/                      KosMatcher, PriceCalculator, FormatUtils,
                               PasswordUtils, KosImageHelper, SystemBars,
                               BottomNav (floating tab bar),
                               SignInPrompt (sign in only when needed),
                               Motion (animations), FacilityIcons
```

## Database schema

| Table | Main columns | Notes |
|---|---|---|
| `users` | id, name, email (unique), phone, password_hash, area, kos_type, facilities, max_budget | Account + kos preferences |
| `kos` | id, name, area, address, type, price, facilities, distance_m, owner_name, owner_phone, latitude, longitude, rating, rooms_available | 18 sample (fictional) kos, inserted by `KosSeeder` |
| `favorites` | user_id, kos_id | User ↔ favorite kos |
| `bookings` | id, user_id, kos_id, start_date, duration_months, payment_method, note, total_price, status | Rental requests |
| `reviews` | id, kos_id, author, rating, comment, review_date | 3 sample (fictional) reviews per kos, inserted by `ReviewSeeder` |

Creating a booking and decreasing `rooms_available` run in one **transaction**, so they always succeed or fail together. Cancelling a booking works the same way.

## How to run

1. Clone this repository and open the folder in Android Studio (**File → Open**).
2. Wait for the Gradle sync to finish.
3. Choose an emulator or a phone, then click **Run ▶**.
4. Browse as a guest, then tap **Save** on a kos. Choose **Create an account**, pick the *Kemanggisan* area and the *Male* type, and you return to the same kos, already saved. Home now shows your matches.

Run the unit tests (recommendation logic, pricing, and formatting) with:

```
./gradlew testDebugUnitTest
```

## Design

The logo is an arched door with a lowercase "k" cut into it: the door to your own room. It was designed in pen.dev and is drawn as vectors (`ic_logo_mark.xml`, `ic_logo.xml`, `ic_launcher_foreground.xml`), paired with the lowercase "kosaku" wordmark in Plus Jakarta Sans Bold (SIL Open Font License, `res/font/`).

The interface uses Material Components 3 with a custom theme: the Figtree typeface (SIL Open Font License, `res/font/`), a white background with one blue action color, pill-shaped buttons, and a floating bottom navigation bar with a frosted-glass effect: `widget/GlassBarLayout` draws the screen behind the bar into a small bitmap, blurs it, and paints it under a translucent white tint, so it works on every Android version.

Motion is used to explain what happened, not to decorate:

- **Photo transition**: tapping a kos photo makes it grow into the top of the detail screen (shared-element Activity transition), and it flies back to its card on Back.
- **Screen transitions**: other screens slide in on a shared horizontal axis (`res/anim/screen_*.xml`); the bottom tabs cross-fade.
- **Feedback**: cards sink slightly when pressed (`res/animator/press_scale.xml`), the heart pulses when a kos is saved, and the rental total counts to its new amount when the period changes.
- **Arrivals**: lists rise in one after another when a screen opens, filtered search results settle in, the splash logo assembles itself and a sent request draws a check mark (animated vectors `avd_logo.xml`, `avd_success.xml`).
- **Detail screen**: the photo scrolls with a slight parallax and a white bar with the kos name fades in once the photo is gone.

All of it lives in `util/Motion.java` and the theme, uses Material 3 easing curves (`res/interpolator/`), and is skipped when the phone's "Remove animations" setting is on.

Facilities, payment methods, and profile rows use one set of line icons drawn as vectors (`ic_fac_*`, `ic_pay_*`). Profile opens with a member card that shows the saved kos and rental requests.

Kos photos are in `app/src/main/res/drawable-nodpi/` as `kos_<id>.jpg` (for example `kos_1.jpg` for the kos with id 1) and are loaded by name in `KosImageHelper`. A kos without a photo falls back to a colored illustration. The detail gallery shows each kos's own photo first, followed by two photos borrowed from the same sample set. The photos come from Unsplash under the [Unsplash License](https://unsplash.com/license); sources are listed in [PHOTO_CREDITS.md](PHOTO_CREDITS.md). All kos names, owners, and prices are fictional.

## License

This project is licensed under the [MIT License](LICENSE).
