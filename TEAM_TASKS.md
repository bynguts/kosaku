# Team Tasks

Two members, two parts. Every file has **one owner**, so the Pull Request can be merged without conflicts.

| | Member 1: Foundation & Account | Member 2: Kos & Booking |
|---|---|---|
| Focus | Project setup, theme & design, database and sample data, sign in / sign up, chat with the owner, profile | Home, search and filters, kos details, visits, rental steps, deals, reviews, favorites |
| How it reaches GitHub | Pushed directly to `main` | Branch `feature/kos-booking` → Pull Request → merge |

## Member 1: Foundation & Account

**Activities**
- `SplashActivity.java`: opening screen, always continues to Home (guests can browse)
- `LoginActivity.java`: sign in, opened for a result when a guest needs an account
- `RegisterActivity.java`: **main form** (all required components) + edit-profile mode
- `ProfileActivity.java`: profile, preferences, messages, visits, sign out
- `ChatActivity.java` + `InboxActivity.java`: chat with the owner of a kos and the list of conversations

**Data & logic**
- `data/DatabaseHelper.java`: creates the 8 SQLite tables and all queries (CRUD), plus `processOwnerReplies` (the simulated owner approves requests and visits)
- `data/PlaceSeeder.java`: nearby places for every sample kos
- `util/OwnerBot.java`: simulated owner replies in the chat; `model/ChatMessage.java`, `model/Conversation.java`
- `adapter/ChatAdapter.java`, `adapter/ConversationAdapter.java`
- `data/SessionManager.java`: stores the signed-in user (SharedPreferences)
- `model/User.java`, `model/Facilities.java`
- `util/PasswordUtils.java` (SHA-256 hash), `util/FormatUtils.java` (money and date formatting), `util/SystemBars.java` (status bar colors)
- `util/SignInPrompt.java`: runs an account action now, or after the guest signs in
- `util/BottomNav.java`: floating bottom navigation shared by the five main screens
- `widget/GlassBarLayout.java`: frosted-glass background of the bottom navigation
- `util/Motion.java` + `res/anim`, `res/animator`, `res/interpolator`: screen transitions, press feedback, list arrivals, counting total, heart pulse
- Photo transition from the lists into `DetailKosActivity` (`DetailKosActivity.open`), the fading top bar and the photo parallax
- `util/FacilityIcons.java` and the line icons for facilities, payment methods, and profile rows; the Profile member card; animated logo and success check (`avd_logo.xml`, `avd_success.xml`)
- Redesign additions: `model/Review.java`, `data/ReviewSeeder.java` (reviews table), `adapter/KosCardAdapter.java` (carousels), `adapter/ReviewAdapter.java`, `adapter/GalleryAdapter.java` (ViewPager2 photos), the logo (`ic_logo.xml`, launcher icon)

**Resources**
- `AndroidManifest.xml`, all Gradle files
- `res/values/` (colors, themes, strings, plurals, arrays), `res/color/`, `res/drawable/` (icons and shapes), launcher icon
- Layouts: `activity_splash`, `activity_login`, `activity_register`, `activity_profile`, `activity_chat`, `activity_inbox`, `item_chat_*`, `item_conversation`, `view_top_bar`, `view_empty`, `item_spinner`, `item_chip_facility`

**Tests:** `FormatUtilsTest.java`, `OwnerBotTest.java`

**Be ready to explain**
- How `SQLiteOpenHelper` works: `onCreate` creates the tables, `onUpgrade` recreates them
- Register form validation: email (`Patterns.EMAIL_ADDRESS`), phone number (regex `08\d{8,11}`), password of at least 6 characters, the city Spinner not left on the placeholder
- Budget SeekBar: `progress × 100,000 + 500,000`
- One Activity with two modes, switched by the `EXTRA_EDIT_MODE` Intent extra
- Why passwords are stored as a hash instead of plain text
- Guest mode: Login is started with `registerForActivityResult`; on success it calls `setResult(RESULT_OK)` and `finish()`, and the waiting action (save, request to rent) runs
- The simulated owner: requests and visits older than 15 seconds are approved in `processOwnerReplies`, and `OwnerBot` picks a reply from keywords in the message

## Member 2: Kos & Booking

**Activities**
- `MainActivity.java`: home, banners, city tiles, deals, recommendations
- `SearchActivity.java`: search, quick chips, sorting, filter sheet (`bottom_sheet_filter.xml`)
- `DetailKosActivity.java`: kos details, price table, nearby places, reviews, visit sheet, implicit Intents to Maps, the phone app, and the share sheet
- `BookingFormActivity.java`: rental request form (DatePicker, duration SeekBar, payment RadioButtons, deal and deposit)
- `BookingListActivity.java`: rentals and visits tabs, cancel, delete
- `BookingDetailActivity.java`: rental steps, pay (simulated), check in
- `ReviewFormActivity.java`: review with four aspect ratings
- `FavoriteActivity.java`: favorite list

**Data & logic**
- `model/Kos.java`, `model/KosFeatures.java`, `model/NearbyPlace.java`, `model/Booking.java`, `model/Survey.java`, `model/ReviewSummary.java`
- `data/KosSeeder.java`: 40 sample kos in 8 cities
- `util/KosMatcher.java`: recommendation logic
- `util/KosFilter.java`: search filters (passed between screens as a `Serializable` extra)
- `util/PriceCalculator.java`: rental total and discount
- `util/KosImageHelper.java`: kos image (photo or illustration)
- `adapter/KosAdapter.java`, `adapter/BookingAdapter.java`, `adapter/SurveyAdapter.java`: RecyclerView adapters

**Resources**
- Layouts: `activity_main`, `activity_search`, `bottom_sheet_filter`, `item_kos`, `item_promo_banner`, `activity_detail_kos`, `item_place`, `item_price_row`, `item_aspect`, `bottom_sheet_visit`, `activity_booking_form`, `activity_booking_list`, `item_booking`, `activity_booking_detail`, `item_step`, `activity_review_form`, `activity_favorite`
- `res/drawable/illus_kos.xml`

**Tests:** `KosMatcherTest.java`, `KosFilterTest.java`, `PriceCalculatorTest.java`

**Be ready to explain**
- RecyclerView: the Adapter creates ViewHolders (`onCreateViewHolder`) and fills them (`onBindViewHolder`)
- Recommendations: same city + compatible type (a Mixed kos accepts everyone) + price within budget, sorted by the number of matching facilities
- Filters: `KosFilter.matches` checks price range, type, facilities, parking, rules, and switches; the sheet edits a copy and shows the result count live
- Explicit Intent carrying `EXTRA_KOS_ID` to the detail screen; implicit Intents `geo:` and `ACTION_DIAL`
- The transaction in `createBooking`: insert the booking and decrease the rooms left together
- Discount: 5% for 6–11 months, 10% for 12 months, then the first-month deal is taken off
- Rental steps: pending → approved → paid → active (check-in allowed from the move-in date), or cancelled

## GitHub workflow

### Member 1 (done)
Member 1's part is already on `main` at https://github.com/bynguts/kosaku.

> Note: `main` only builds after Member 2's Pull Request is merged, because some Member 1 files use classes from Member 2 (for example Login → `MainActivity`).

### Member 2
1. Accept the collaborator invitation (repo → **Settings → Collaborators** on Member 1's side).
2. Clone the repository and create a branch:
   ```
   git clone https://github.com/bynguts/kosaku.git
   cd kosaku
   git checkout -b feature/kos-booking
   ```
3. Copy the `app` folder from the zip into the `kosaku` folder (merge the folders).
4. Open it in Android Studio, wait for the sync, then click **Run ▶** to check the app works.
5. Commit in small steps, in English:
   ```
   git add app/src/main/java/com/example/kosku/model app/src/main/java/com/example/kosku/data/KosSeeder.java
   git commit -m "Add Kos and Booking models with sample kos data"

   git add app/src/main/java/com/example/kosku/util app/src/test
   git commit -m "Add kos recommendation logic and rental price calculation"

   git add app/src/main/java/com/example/kosku/adapter app/src/main/java/com/example/kosku/MainActivity.java app/src/main/res/layout/activity_main.xml app/src/main/res/layout/item_kos.xml app/src/main/res/drawable/illus_kos.xml
   git commit -m "Add home screen with recommendations, search, and filters"

   git add app
   git commit -m "Add kos details, favorites, and rental requests"
   ```
6. Push and open a Pull Request:
   ```
   git push -u origin feature/kos-booking
   ```
   Then open the repository on GitHub → **Compare & pull request** → **Create pull request**.
7. Member 1 reviews and clicks **Merge pull request**. Both members then run `git pull` on `main`.
