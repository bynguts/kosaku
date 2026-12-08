# Kosaku — Find Your Next Kos

An Android app for finding a **kos** (an Indonesian boarding house, usually a furnished room rented by the week or month) in any of the cities it covers, for students and workers alike. Anyone can browse, search, and read the full details of every kos as a guest. After signing up, users get recommendations that match their **city, kos type, budget, and wanted facilities**, save favorites, book a visit, chat with the owner, and follow a rental from request to move-in.

Final Project, Mobile Application Development, Semester 2026-1.

## Team members

| Name | Student ID | Part |
|---|---|---|
| Muhammad Muqorrobin Al Anshori | 001202500093 | Foundation & Account (Member 1) |
| Tyo Naufal Asyarif | 001202500186 | Kos & Booking (Member 2) |

## Problem

People who move to a new city for study or work usually look for a kos by asking friends or walking around the neighborhood. Prices, facilities, house rules, and free rooms are scattered and hard to compare, and it is hard to reach the owner. Kosaku puts **40 sample kos in 8 cities** in one place, with filters as detailed as the big kos platforms, and lets the user talk to the owner and rent the room without leaving the app.

## Features

**Browse without an account**
- The app opens on Home. Every kos, the search, and the full kos details are open to guests.
- Saving a kos, booking a visit, chatting, or sending a rental request asks a guest to sign in or sign up, then continues the action they started (like checkout in an online shop).
- The session is kept in SharedPreferences, so a returning user goes straight to their personal Home.

**Home**
- Promo banners, "Browse by city" tiles with the number of kos in each city, a "Deals" carousel, "Top rated", and "Browse by budget" tiles.
- Signed-in users get "For you" (kos that match the preferences from the sign-up form) and "More in {their city}". A message button shows the number of unread owner messages.

**Search and filters**
- Search by kos name, area, city, or street; quick chips for kos type, price, and deals; sorting by recommendation, price, or rating.
- A filter sheet with a price range slider, room facilities, shared facilities, parking, house rules (24-hour access, couples allowed, pets allowed, and more), and switches for rooms available, deals, verified kos, and weekly rent. The button shows the number of results while the filters change.

**Kos details**
- Swipeable photo gallery, verified badge, rooms left, rating, and kos type.
- Room size, electricity included or not, and the deposit.
- Room facilities, shared facilities, and parking in separate icon grids, plus the house rules.
- Address with "Open in Maps" and **nearby places** (campuses, offices, malls, stations, bus stops, hospitals, shops, food) with their distance.
- A price table for weekly, monthly, 6-month, and 12-month rent, including the first-month deal.
- Reviews with an average for four aspects (cleanliness, safety, comfort, value for money), the owner's profile, and similar kos in the same city.
- Save, share, call the owner, chat, book a visit, and request to rent.

**Visits, chat, and renting**
- **Book a visit**: pick a day in the next week and a time slot. The owner confirms it.
- **Chat with the owner** per kos, with quick questions. All conversations are listed in Messages, with unread counts.
- **Rental request**: move-in date, rental period (long-stay discount), payment method, first-month deal, and deposit.
- **Rental steps**: Requested → Approved → Paid → Moved in. The owner approves, the user pays (simulated) and checks in on the move-in date. Bookings has two tabs, Rentals and Visits, and refreshes itself while something waits for the owner.
- **Write a review** after moving in, rating the four aspects.

**Profile**: preferences, saved kos, messages, visits, edit profile, how Kosaku works, and sign out.

> The owner side is **simulated** so the app works offline: `DatabaseHelper.processOwnerReplies` approves requests and visits after a short wait, and `OwnerBot` answers chat messages by keyword. Payments are simulated too: no money is moved.

## Requirement checklist

| Requirement | Implementation |
|---|---|
| Intent & Activity | 14 Activities. Explicit Intents move between screens and pass data: `EXTRA_KOS_ID`, `EXTRA_BOOKING_ID`, `EXTRA_TAB`, `EXTRA_EDIT_MODE`, and a whole `KosFilter` object (`Serializable`) in `EXTRA_FILTER`. Login is opened for a result (Activity Result API) and returns `RESULT_OK` so the screen that asked can finish the guest's action. Implicit Intents open Maps (`geo:`), the phone app (`ACTION_DIAL`), and the share sheet (`ACTION_SEND`). |
| Form: Text input | Name, email, phone number (`RegisterActivity`); notes (`BookingFormActivity`, visit sheet); review (`ReviewFormActivity`); chat message (`ChatActivity`) |
| Form: Password | Password + confirm password (`RegisterActivity`), sign in (`LoginActivity`) |
| Form: Spinner | Preferred city (`RegisterActivity`) |
| Form: Checkbox / Radio | Kos type RadioButtons + facility CheckBoxes + agreement CheckBox (`RegisterActivity`); payment method RadioButtons (`BookingFormActivity`) |
| Form: Button | Sign up / Save / Send request / Pay / Post review buttons |
| Form: SeekBar | Maximum budget Rp500,000–Rp5,000,000 (`RegisterActivity`); rental period 1–12 months (`BookingFormActivity`) |
| Database | SQLite (`SQLiteOpenHelper`) with 8 tables: `users`, `kos`, `places`, `favorites`, `bookings`, `surveys`, `messages`, `reviews` |

All required form components are in **one form**: the sign-up form in `RegisterActivity`.

## App flow

```
Splash ──► Home ◄──── bottom navigation ────► Search · Saved · Bookings · Profile
            │  ▲                                         │          │
            │  └── Messages (Inbox) ──► Chat             │          └── Edit profile (Register in edit mode)
            ▼                                            ▼
        Kos detail ──► Chat · Book a visit         Booking detail ──► Pay ──► Check in ──► Write a review
            │
            └──► Request to rent ──► (guest?) ──► Login ──► Register (main form)
                        │                           │            │
                        │   ◄─── RESULT_OK: the action continues ┴────────────┘
                        ▼
                 Rental request form ──► Booking detail
```

Guests get popular kos on Home. Signed-in users get "For you": the kos that match the preferences from the sign-up form.

## Tech stack

- Android Studio, **Empty Views Activity** template
- **Java**, minimum SDK **API 24 (Android 7.0)**
- **Kotlin DSL** build scripts (`build.gradle.kts`)
- XML layouts + **Material Components 3** (MaterialCardView, TextInputLayout, Chip, RangeSlider, BottomSheetDialog, TabLayout, MaterialButton)
- **RecyclerView** for every list, **ViewPager2** for the photo gallery
- **SQLite** through `SQLiteOpenHelper`
- **SharedPreferences** for the login session

## Code structure

```
app/src/main/java/com/example/kosku/
├── SplashActivity.java          opening screen
├── LoginActivity.java           sign in (opened for a result)
├── RegisterActivity.java        MAIN FORM: sign up + edit profile
├── MainActivity.java            home: banners, cities, deals, recommendations
├── SearchActivity.java          search, quick chips, sorting, filter sheet
├── DetailKosActivity.java       kos details, visit sheet, Maps, call, share
├── BookingFormActivity.java     rental request form
├── BookingListActivity.java     rentals and visits (two tabs)
├── BookingDetailActivity.java   rental steps, pay, check in
├── ChatActivity.java            chat with the owner of one kos
├── InboxActivity.java           all conversations
├── ReviewFormActivity.java      review with four aspect ratings
├── FavoriteActivity.java        saved kos
├── ProfileActivity.java         profile, preferences, sign out
├── adapter/                     KosAdapter, KosCardAdapter, BookingAdapter,
│                                SurveyAdapter, ChatAdapter, ConversationAdapter,
│                                ReviewAdapter, GalleryAdapter
├── data/                        DatabaseHelper, KosSeeder, PlaceSeeder,
│                                ReviewSeeder, SessionManager
├── model/                       User, Kos, KosFeatures, Facilities, NearbyPlace,
│                                Booking, Survey, ChatMessage, Conversation,
│                                Review, ReviewSummary
├── widget/                      GlassBarLayout (frosted-glass bottom bar)
└── util/                        KosMatcher (recommendations), KosFilter (search
                                 filters), PriceCalculator, OwnerBot (simulated
                                 owner replies), FormatUtils, PasswordUtils,
                                 KosImageHelper, FacilityIcons, BottomNav,
                                 SignInPrompt, Motion, SystemBars
```

## Database schema

| Table | Main columns | Notes |
|---|---|---|
| `users` | id, name, email (unique), phone, password_hash, city, kos_type, facilities, max_budget | Account + kos preferences |
| `kos` | id, name, area, city, address, type, price, weekly_price, room_facilities, shared_facilities, parking, rules, room_size, electricity_included, deposit, promo_discount, verified, description, owner_name, owner_phone, owner_since, rentals_done, latitude, longitude, rating, rooms_available | 40 sample (fictional) kos in 8 cities, inserted by `KosSeeder` |
| `places` | id, kos_id, name, category, distance_m | Nearby places per kos, inserted by `PlaceSeeder` |
| `favorites` | user_id, kos_id | User ↔ saved kos |
| `bookings` | id, user_id, kos_id, start_date, duration_months, payment_method, note, total_price, deposit, status, created_at, approved_at, paid_at, moved_in_at | Rental requests: pending → approved → paid → active, or cancelled |
| `surveys` | id, user_id, kos_id, survey_date, survey_time, note, status, created_at | Visit requests |
| `messages` | id, user_id, kos_id, sender, body, sent_at, is_read | Chat with the owner of each kos |
| `reviews` | id, kos_id, user_id, author, rating, cleanliness, safety, comfort, value_for_money, comment, review_date | Sample reviews (`ReviewSeeder`) and reviews written by users |

Creating a booking and decreasing `rooms_available` run in one **transaction**, so they always succeed or fail together. Cancelling a booking works the same way. Posting a review also updates the kos rating.

## How to run

1. Clone this repository and open the folder in Android Studio (**File → Open**).
2. Wait for the Gradle sync to finish.
3. Choose an emulator or a phone, then click **Run ▶**.
4. Browse as a guest, then tap **Save** on a kos. Choose **Create an account**, pick the *Jakarta Barat* city and the *Male* type, and you return to the same kos, already saved. Home now shows your matches.
5. On a kos, tap **Request to rent** and send the request. After about 15 seconds the owner approves it; open it in **Bookings** to pay, check in, and write a review.

Run the unit tests (recommendations, filters, pricing, owner replies, and formatting) with:

```
./gradlew testDebugUnitTest
```

> The database version changes when the tables change. Installing a newer build over an older one recreates the database, so accounts made in the older build need to be created again.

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

Facilities, payment methods, and profile rows use one set of line icons drawn as vectors (`ic_fac_*`, `ic_pay_*`); several are adapted from [Lucide](https://lucide.dev) (ISC License, see [ICON_CREDITS.md](ICON_CREDITS.md)). Profile opens with a member card that shows the saved kos and rental requests.

Kos photos are in `app/src/main/res/drawable-nodpi/` as `kos_<id>.jpg` (for example `kos_1.jpg` for the kos with id 1) and are loaded by name in `KosImageHelper`. A kos without a photo falls back to a colored illustration. The detail gallery shows each kos's own photo first, followed by two room photos from a shared set (`shared_1.jpg`–`shared_6.jpg`). The photos come from Unsplash under the [Unsplash License](https://unsplash.com/license); sources are listed in [PHOTO_CREDITS.md](PHOTO_CREDITS.md). All kos, owners, prices, nearby places, and reviews are fictional sample data.

## License

This project is licensed under the [MIT License](LICENSE).
