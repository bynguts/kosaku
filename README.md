<p align="center">
  <img src="docs/logo.png" width="96" alt="Kosaku logo">
</p>

<h1 align="center">Kosaku</h1>

<p align="center">
  <b>Find, compare, visit and rent a kos, all from one Android app.</b><br>
  Final Project · Mobile Application Development · Semester 20261
</p>

<p align="center">
  <img src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/language-Java-ED8B00?logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/database-SQLite-003B57?logo=sqlite&logoColor=white" alt="SQLite">
  <img src="https://img.shields.io/badge/min%20SDK-24%20(Android%207.0)-1F4BFF" alt="Min SDK 24">
  <img src="https://img.shields.io/badge/license-MIT-lightgrey" alt="MIT license">
</p>

<p align="center">
  <img src="docs/screenshots/02-home-guest.png" width="19%" alt="Home">
  <img src="docs/screenshots/05-detail.png" width="19%" alt="Kos detail">
  <img src="docs/screenshots/13-signup-preferences.png" width="19%" alt="Sign up form">
  <img src="docs/screenshots/18-rental-form-filled.png" width="19%" alt="Rental request">
  <img src="docs/screenshots/23-booking-paid.png" width="19%" alt="Rental progress">
</p>

A **kos** is an Indonesian boarding house: usually a furnished room rented by the week or month. Kosaku puts **40 sample kos in 8 cities** in one place. Anyone can browse them as a guest. After signing up, users get recommendations that match their **city, kos type, budget and wanted facilities**. They can save favorites, book a visit, chat with the owner and follow a rental from request to move-in.

**Report:** [docs/Kosaku_Final_Report.pdf](docs/Kosaku_Final_Report.pdf)

## Contents

- [Team](#team)
- [Problem](#problem)
- [Features](#features)
- [Screenshots](#screenshots)
- [Assignment requirements](#assignment-requirements)
- [App flow](#app-flow)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Database](#database)
- [Getting started](#getting-started)
- [Testing](#testing)
- [Design](#design)
- [Credits and license](#credits-and-license)

## Team

| Name | Student ID | GitHub | Part |
|---|---|---|---|
| Muhammad Muqorrobin Al Anshori | 001202500093 | [@bynguts](https://github.com/bynguts) | Member 1: foundation, account, design |
| Tyo Naufal Asyarif | 001202500186 | [@Flitz6](https://github.com/Flitz6) | Member 2: kos listing and booking |

The files each member owns are listed in [TEAM_TASKS.md](TEAM_TASKS.md).

## Problem

People who move to a new city for study or work usually look for a kos by asking friends or walking around the neighbourhood. Prices, facilities, house rules and free rooms are scattered and hard to compare, and reaching the owner takes calls and visits. Kosaku brings the listings, the filters and the owner into one app, and the rental can be finished without leaving it.

## Features

**Browse without an account**
- The app opens on Home. Every kos, the search and the full kos details are open to guests.
- Saving a kos, booking a visit, chatting or sending a rental request asks a guest to sign in or sign up. The action they started then continues, like checkout in an online shop.
- The session is kept in SharedPreferences, so a returning user goes straight to their personal Home.

**Home**
- Promo banners, "Browse by city" tiles with the number of kos in each city, a "Deals" carousel, "Top rated" and "Browse by budget" tiles.
- Signed-in users get **For you**: the kos that match the sign-up form, plus "More in {their city}". A message button shows the number of unread owner messages.

**Search and filters**
- Search by kos name, area, city or street. Quick chips for kos type, price and deals. Sort by recommendation, price or rating.
- A filter sheet with a price range slider, room facilities, shared facilities, parking and house rules, plus switches for rooms available, deals, verified kos and weekly rent. The button shows the number of results as the filters change.

**Kos details**
- Swipeable photo gallery, verified badge, rooms left, rating and kos type.
- Room size, whether electricity is included, and the deposit.
- Room facilities, shared facilities and parking in icon grids, plus the house rules.
- Address with "Directions" (opens Maps) and nearby places with their distance.
- Prices for weekly, monthly, 6-month and 12-month rent, including the first-month deal.
- Reviews with four aspects (cleanliness, safety, comfort, value for money), the owner's profile and similar kos.
- Save, share, call the owner, chat, book a visit and request to rent.

**Visits, chat and renting**
- **Book a visit:** pick a day in the next week and a time slot; the owner confirms it.
- **Chat with the owner** of each kos, with quick questions. All conversations are listed in Messages with unread counts.
- **Rental request:** move-in date, rental period (long-stay discount), payment method, first-month deal and deposit.
- **Rental steps:** Requested → Approved → Paid → Moved in. The user pays (simulated) and checks in on the move-in date, then writes a review. Bookings has two tabs, Rentals and Visits.

**Profile:** preferences from the sign-up form, saved kos, messages, visits, edit profile, how Kosaku works, and sign out.

> The owner side is **simulated** so the app works offline: `DatabaseHelper.processOwnerReplies` approves requests and visits after about 15 seconds, and `OwnerBot` answers chat messages by keyword. Payments are simulated too: no money is moved.

## Screenshots

**Browsing as a guest**

<p>
  <img src="docs/screenshots/01-splash.png" width="24%" alt="Splash">
  <img src="docs/screenshots/02-home-guest.png" width="24%" alt="Home for a guest">
  <img src="docs/screenshots/03-search.png" width="24%" alt="Search">
  <img src="docs/screenshots/04-filters.png" width="24%" alt="Filter sheet">
</p>
<p>
  <img src="docs/screenshots/05-detail.png" width="24%" alt="Kos detail">
  <img src="docs/screenshots/06-detail-facilities.png" width="24%" alt="Facilities">
  <img src="docs/screenshots/07-detail-location.png" width="24%" alt="House rules and location">
  <img src="docs/screenshots/08-detail-reviews.png" width="24%" alt="Prices and reviews">
</p>

**Sign in and the sign-up form** (the form with every required component)

<p>
  <img src="docs/screenshots/09-login.png" width="24%" alt="Login">
  <img src="docs/screenshots/11-signup-errors.png" width="24%" alt="Validation errors">
  <img src="docs/screenshots/13-signup-preferences.png" width="24%" alt="Spinner, RadioButtons, CheckBoxes">
  <img src="docs/screenshots/14-signup-budget.png" width="24%" alt="SeekBar and Sign up button">
</p>

**Renting a room**

<p>
  <img src="docs/screenshots/16-home-for-you.png" width="24%" alt="For you">
  <img src="docs/screenshots/18-rental-form-filled.png" width="24%" alt="Rental request form">
  <img src="docs/screenshots/20-bookings.png" width="24%" alt="Bookings">
  <img src="docs/screenshots/23-booking-paid.png" width="24%" alt="Rental progress">
</p>

**Messages, saved kos and profile**

<p>
  <img src="docs/screenshots/24-messages.png" width="24%" alt="Messages">
  <img src="docs/screenshots/25-chat.png" width="24%" alt="Chat with the owner">
  <img src="docs/screenshots/26-saved.png" width="24%" alt="Saved">
  <img src="docs/screenshots/27-profile.png" width="24%" alt="Profile">
</p>

All 27 screenshots are in [docs/screenshots](docs/screenshots).

## Assignment requirements

| Requirement | Implementation |
|---|---|
| Intent & Activity | 14 Activities. Explicit Intents move between screens and pass data: `EXTRA_KOS_ID`, `EXTRA_BOOKING_ID`, `EXTRA_TAB`, `EXTRA_EDIT_MODE`, and a whole `KosFilter` object (`Serializable`) in `EXTRA_FILTER`. Login is opened for a result (Activity Result API) and returns `RESULT_OK`, so the screen that asked can finish the guest's action. Implicit Intents open Maps (`geo:`), the phone app (`ACTION_DIAL`) and the share sheet (`ACTION_SEND`). |
| Form: text input | Name, email, phone number (`RegisterActivity`) |
| Form: password | Password + confirm password (`RegisterActivity`) |
| Form: Spinner | Preferred city (`RegisterActivity`) |
| Form: CheckBox / RadioButton | Kos type RadioButtons, six facility CheckBoxes and the agreement CheckBox (`RegisterActivity`) |
| Form: Button | Sign up (`RegisterActivity`) |
| Form: SeekBar | Maximum budget Rp500,000–Rp5,000,000 (`RegisterActivity`) |
| Database | SQLite (`SQLiteOpenHelper`) with 8 tables and full create, read, update and delete |

All required form components are in **one form**: the sign-up form in `RegisterActivity`. The rental request form (`BookingFormActivity`) adds a second SeekBar (rental period, 1–12 months) and RadioButtons (payment method).

## App flow

<p align="center"><img src="docs/diagrams/app-flow.png" width="760" alt="App flow"></p>

The five main screens (Home, Search, Saved, Bookings, Profile) share a floating bottom navigation bar. Guests get popular kos on Home; signed-in users get the kos that match their sign-up answers.

## Tech stack

| Layer | Choice |
|---|---|
| IDE and template | Android Studio, **Empty Views Activity** |
| Language | **Java** |
| Android versions | Minimum SDK **24 (Android 7.0)**, target SDK 37 |
| Build | Gradle with **Kotlin DSL** (`build.gradle.kts`), Android Gradle Plugin 9.3.3 |
| User interface | XML layouts, **Material Components 3** (MaterialCardView, TextInputLayout, Chip, RangeSlider, BottomSheetDialog, TabLayout) |
| Lists | **RecyclerView**; **ViewPager2** for the photo gallery |
| Database | **SQLite** through `SQLiteOpenHelper` |
| Session | **SharedPreferences** |
| Passwords | SHA-256 hash with `MessageDigest` |

No network, no backend and no third-party libraries beyond AndroidX and Material Components.

## Project structure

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
├── adapter/                     RecyclerView and ViewPager2 adapters
├── data/                        DatabaseHelper, seeders, SessionManager
├── model/                       User, Kos, Booking, Survey, ChatMessage, Review, ...
├── widget/                      GlassBarLayout (frosted-glass bottom bar)
└── util/                        KosMatcher, KosFilter, PriceCalculator, OwnerBot,
                                 SignInPrompt, PasswordUtils, FormatUtils, Motion, ...
```

## Database

<p align="center"><img src="docs/diagrams/database.png" width="760" alt="Database tables"></p>

| Table | Main columns | Notes |
|---|---|---|
| `users` | id, name, email (unique), phone, password_hash, city, kos_type, facilities, max_budget | Account + kos preferences |
| `kos` | id, name, area, city, address, type, price, weekly_price, facilities, parking, rules, room_size, deposit, promo_discount, verified, owner, rating, rooms_available | 40 fictional sample kos in 8 cities (`KosSeeder`) |
| `places` | id, kos_id, name, category, distance_m | Nearby places per kos (`PlaceSeeder`) |
| `favorites` | user_id, kos_id | Saved kos |
| `bookings` | id, user_id, kos_id, start_date, duration_months, payment_method, total_price, deposit, status, timestamps | Requested → approved → paid → moved in, or cancelled |
| `surveys` | id, user_id, kos_id, survey_date, survey_time, note, status | Visit requests |
| `messages` | id, user_id, kos_id, sender, body, sent_at, is_read | Chat with the owner of each kos |
| `reviews` | id, kos_id, user_id, author, rating, four aspect scores, comment, review_date | Sample reviews (`ReviewSeeder`) and user reviews |

Every arrow in the diagram is a foreign key with `ON DELETE CASCADE`. Creating a booking and decreasing `rooms_available` run in one **transaction**, so they succeed or fail together; cancelling works the same way. Posting a review also updates the kos rating.

## Getting started

1. Clone the repository and open the folder in Android Studio (**File → Open**).
   ```
   git clone https://github.com/bynguts/kosaku.git
   ```
2. Wait for the Gradle sync to finish.
3. Choose an emulator or a phone, then click **Run ▶**.
4. Browse as a guest, then tap **Save** on a kos. Choose **Create an account**, pick *Jakarta Barat* and *Female*, and you return to the same kos, already saved. Home now shows your matches.
5. On a kos, tap **Request to rent** and send the request. After about 15 seconds the owner approves it; open it in **Bookings** to pay, check in on the move-in date, and write a review.

> The database is recreated when its version changes. Installing a newer build over an older one removes accounts made in the older build.

## Testing

```
./gradlew testDebugUnitTest   # 26 unit tests
./gradlew lintDebug           # Android Lint, 0 errors
```

| Test class | What it checks |
|---|---|
| `KosFilterTest` | Price range, kos type, facilities, house rules and the filter switches |
| `KosMatcherTest` | City, type and budget matching; sorting by matched facilities |
| `PriceCalculatorTest` | Rental total, long-stay discount and first-month deal |
| `OwnerBotTest` | The simulated owner answers the topic that was asked |
| `FormatUtilsTest` | Rupiah amounts, distances and dates |

Every flow was also tested end to end on the Android emulator: as a guest, as a new user and as a returning user, including screen rotation during sign-in.

## Design

- **Logo:** an arched door with a lowercase "k" cut into it, the door to your own room. Designed in pen.dev and drawn as vectors (`ic_logo_mark.xml`, `ic_logo.xml`, `ic_launcher_foreground.xml`), with the "kosaku" wordmark in Plus Jakarta Sans Bold.
- **Theme:** Material Components 3 with the Figtree typeface, a white background, one blue action color, pill-shaped buttons, and a floating bottom bar with a frosted-glass effect (`widget/GlassBarLayout`), which works on every Android version.
- **Motion:** the kos photo grows from its card into the detail screen (shared-element transition), screens slide on a shared axis, cards sink when pressed, the heart pulses when saved, the rental total counts to its new amount, and a sent request draws a check mark. All of it lives in `util/Motion.java` and is skipped when the phone's "Remove animations" setting is on.
- **Icons:** one set of line icons for facilities, payment methods and profile rows (`ic_fac_*`, `ic_pay_*`).

## Credits and license

- Kos photos: [Unsplash](https://unsplash.com/license), listed in [PHOTO_CREDITS.md](PHOTO_CREDITS.md).
- Several icons are adapted from [Lucide](https://lucide.dev) (ISC License), listed in [ICON_CREDITS.md](ICON_CREDITS.md).
- Fonts: Figtree and Plus Jakarta Sans (SIL Open Font License), in `res/font/`.
- All kos, owners, prices, nearby places and reviews are fictional sample data.

This project is licensed under the [MIT License](LICENSE).
