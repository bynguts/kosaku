package com.example.kosku;

import android.app.Activity;
import android.app.SharedElementCallback;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.transition.ChangeBounds;
import android.transition.ChangeClipBounds;
import android.transition.ChangeImageTransform;
import android.transition.ChangeTransform;
import android.transition.Fade;
import android.transition.Transition;
import android.transition.TransitionSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.kosku.adapter.GalleryAdapter;
import com.example.kosku.adapter.KosCardAdapter;
import com.example.kosku.adapter.ReviewAdapter;
import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.Kos;
import com.example.kosku.model.NearbyPlace;
import com.example.kosku.model.ReviewSummary;
import com.example.kosku.model.Survey;
import com.example.kosku.model.User;
import com.example.kosku.util.FacilityIcons;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;
import com.example.kosku.util.KosMatcher;
import com.example.kosku.util.Motion;
import com.example.kosku.util.PriceCalculator;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Details of one kos. Receives the kos id through the Intent extra EXTRA_KOS_ID. */
public class DetailKosActivity extends AppCompatActivity {

    public static final String EXTRA_KOS_ID = "extra_kos_id";
    /** True when the screen was opened with the photo transition. */
    private static final String EXTRA_SHARED_PHOTO = "extra_shared_photo";
    private static final String SHARED_PHOTO = "kos_photo";
    private static final String[] VISIT_TIMES = {"09:00", "11:00", "13:00", "15:00", "17:00", "19:00"};
    private static final int SIMILAR_LIMIT = 8;
    /** Account actions that can wait for a guest to sign in (see SignInPrompt). */
    private static final String ACTION_SAVE = "save";
    private static final String ACTION_VISIT = "visit";
    private static final String ACTION_CHAT = "chat";
    private static final String ACTION_APPLY = "apply";

    /** The list photo that was tapped last; only one view may carry the shared name. */
    private static WeakReference<View> lastSharedPhoto;

    /**
     * Opens the detail of a kos (explicit Intent with EXTRA_KOS_ID). When the tapped photo
     * is given, it flies from the list into the top of the detail screen.
     */
    public static void open(Activity from, long kosId, @Nullable View photo) {
        Intent intent = new Intent(from, DetailKosActivity.class);
        intent.putExtra(EXTRA_KOS_ID, kosId);
        if (photo == null || from instanceof DetailKosActivity
                || !photo.isAttachedToWindow() || !Motion.enabled(from)) {
            from.startActivity(intent);
            return;
        }
        View previous = lastSharedPhoto == null ? null : lastSharedPhoto.get();
        if (previous != null && previous != photo) {
            previous.setTransitionName(null);
        }
        photo.setTransitionName(SHARED_PHOTO);
        lastSharedPhoto = new WeakReference<>(photo);
        intent.putExtra(EXTRA_SHARED_PHOTO, true);
        ActivityOptionsCompat options =
                ActivityOptionsCompat.makeSceneTransitionAnimation(from, photo, SHARED_PHOTO);
        from.startActivity(intent, options.toBundle());
    }

    private ViewPager2 pagerPhotos;
    private TextView tvPhotoCounter;
    private final GalleryAdapter galleryAdapter = new GalleryAdapter();
    private final ReviewAdapter reviewAdapter = new ReviewAdapter();
    private KosCardAdapter similarAdapter;
    private MaterialButton btnFavorite, btnApply, btnVisit, btnVisitCard, btnWriteReview;
    private BottomSheetDialog visitSheet;
    private TextView tvVerified, tvRooms, tvName, tvAreaCity, tvRating, tvType;
    private TextView tvRoomSize, tvElectricity, tvDeposit, tvDescription, tvAddress;
    private TextView tvOwnerInitial, tvOwnerName, tvOwnerStats, tvPrice, tvPriceNote, tvSimilarTitle;
    private View photoHeader, topOverlay, btnBack, matchStrip, promoStrip;
    private TextView tvTopTitle, tvMatchSummary;
    private final ColorDrawable topBarBackground = new ColorDrawable(0xFFFFFFFF);
    private WindowInsetsControllerCompat insetsController;
    private boolean darkStatusIcons;
    private boolean sharedEnter;

    private DatabaseHelper db;
    private SessionManager session;
    private SignInPrompt signInPrompt;
    private long kosId;
    private Kos kos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Transparent status bar with white icons because it sits over the kos image
        SystemBars.enableDarkTop(this);
        setContentView(R.layout.activity_detail_kos);
        sharedEnter = getIntent().getBooleanExtra(EXTRA_SHARED_PHOTO, false) && savedInstanceState == null;
        if (sharedEnter) {
            setUpPhotoTransition();
        }

        topOverlay = findViewById(R.id.topOverlay);
        View bottomBar = findViewById(R.id.bottomBar);
        View scrollContent = findViewById(R.id.scrollContent);
        int overlayTop = topOverlay.getPaddingTop();
        int bottomBarBottom = bottomBar.getPaddingBottom();
        int scrollBottom = scrollContent.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, 0);
            topOverlay.setPadding(topOverlay.getPaddingLeft(), overlayTop + bars.top,
                    topOverlay.getPaddingRight(), topOverlay.getPaddingBottom());
            bottomBar.setPadding(bottomBar.getPaddingLeft(), bottomBar.getPaddingTop(),
                    bottomBar.getPaddingRight(), bottomBarBottom + bars.bottom);
            scrollContent.setPadding(0, 0, 0, scrollBottom + bars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        signInPrompt = new SignInPrompt(this);
        kosId = getIntent().getLongExtra(EXTRA_KOS_ID, -1);

        pagerPhotos = findViewById(R.id.pagerPhotos);
        if (sharedEnter) {
            galleryAdapter.setFirstPhotoTransitionName(SHARED_PHOTO);
        }
        pagerPhotos.setAdapter(galleryAdapter);
        photoHeader = findViewById(R.id.photoHeader);
        tvTopTitle = findViewById(R.id.tvTopTitle);
        btnBack = findViewById(R.id.btnBack);
        topBarBackground.setAlpha(0);
        topOverlay.setBackground(topBarBackground);
        insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        ((NestedScrollView) scrollContent).setOnScrollChangeListener(
                (NestedScrollView.OnScrollChangeListener) (v, x, y, oldX, oldY) -> onContentScrolled(y));
        tvPhotoCounter = findViewById(R.id.tvPhotoCounter);
        pagerPhotos.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                tvPhotoCounter.setText(getString(R.string.photo_counter,
                        position + 1, galleryAdapter.getItemCount()));
            }
        });
        ((RecyclerView) findViewById(R.id.recyclerReviews)).setAdapter(reviewAdapter);
        // Explicit Intent to another kos detail
        similarAdapter = new KosCardAdapter((other, photo) -> open(this, other.getId(), null));
        ((RecyclerView) findViewById(R.id.recyclerSimilar)).setAdapter(similarAdapter);

        btnFavorite = findViewById(R.id.btnFavorite);
        btnApply = findViewById(R.id.btnApply);
        btnVisit = findViewById(R.id.btnVisit);
        btnVisitCard = findViewById(R.id.btnVisitCard);
        btnWriteReview = findViewById(R.id.btnWriteReview);
        tvVerified = findViewById(R.id.tvVerified);
        tvRooms = findViewById(R.id.tvRooms);
        tvName = findViewById(R.id.tvName);
        tvAreaCity = findViewById(R.id.tvAreaCity);
        tvRating = findViewById(R.id.tvRating);
        tvType = findViewById(R.id.tvType);
        tvRoomSize = findViewById(R.id.tvRoomSize);
        tvElectricity = findViewById(R.id.tvElectricity);
        tvDeposit = findViewById(R.id.tvDeposit);
        tvDescription = findViewById(R.id.tvDescription);
        tvAddress = findViewById(R.id.tvAddress);
        tvOwnerInitial = findViewById(R.id.tvOwnerInitial);
        tvOwnerName = findViewById(R.id.tvOwnerName);
        tvOwnerStats = findViewById(R.id.tvOwnerStats);
        tvPrice = findViewById(R.id.tvPrice);
        tvPriceNote = findViewById(R.id.tvPriceNote);
        tvSimilarTitle = findViewById(R.id.tvSimilarTitle);
        matchStrip = findViewById(R.id.matchStrip);
        tvMatchSummary = findViewById(R.id.tvMatchSummary);
        promoStrip = findViewById(R.id.promoStrip);
        ((ImageView) findViewById(R.id.ivRoomSize)).setImageResource(R.drawable.ic_spec_size);
        ((ImageView) findViewById(R.id.ivElectricity)).setImageResource(R.drawable.ic_spec_power);
        ((ImageView) findViewById(R.id.ivDeposit)).setImageResource(R.drawable.ic_spec_deposit);

        btnBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        // Saving, visiting, chatting and renting need an account: guests sign in first,
        // then the action continues
        // A guest who signs in to save: the kos is saved unless that account already saved it
        // (These can run before onResume when the screen was recreated behind Login,
        // so they load the kos themselves.)
        signInPrompt.register(ACTION_SAVE, arg -> {
            if (loadKos() && !db.isFavorite(session.getUserId(), kos.getId())) {
                toggleFavorite();
            }
        });
        signInPrompt.register(ACTION_VISIT, arg -> {
            if (loadKos()) showVisitSheet();
        });
        signInPrompt.register(ACTION_CHAT, arg -> {
            if (loadKos()) ChatActivity.open(this, kos.getId());
        });
        signInPrompt.register(ACTION_APPLY, arg -> {
            if (loadKos()) openBookingForm();
        });
        btnFavorite.setOnClickListener(v -> {
            if (signInPrompt.isSignedIn()) {
                toggleFavorite();
            } else {
                signInPrompt.run(ACTION_SAVE);
            }
        });
        View.OnClickListener visit = v -> signInPrompt.run(ACTION_VISIT);
        btnVisit.setOnClickListener(visit);
        btnVisitCard.setOnClickListener(visit);
        View.OnClickListener chat = v -> signInPrompt.run(ACTION_CHAT);
        findViewById(R.id.btnChat).setOnClickListener(chat);
        findViewById(R.id.btnChatOwner).setOnClickListener(chat);
        findViewById(R.id.btnShare).setOnClickListener(v -> shareKos());
        findViewById(R.id.btnMaps).setOnClickListener(v -> openMaps());
        findViewById(R.id.btnCall).setOnClickListener(v -> callOwner());
        btnApply.setOnClickListener(v -> signInPrompt.run(ACTION_APPLY));
        btnWriteReview.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReviewFormActivity.class);
            intent.putExtra(ReviewFormActivity.EXTRA_KOS_ID, kos.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reloaded in onResume so rooms, rating and reviews are fresh after a booking or review
        kos = db.getKosById(kosId);
        if (kos == null) {
            finish();
            return;
        }
        bindKos();
    }

    /** Makes sure the kos is loaded; false when it no longer exists. */
    private boolean loadKos() {
        if (kos == null) {
            kos = db.getKosById(kosId);
        }
        return kos != null;
    }

    private void bindKos() {
        if (galleryAdapter.getItemCount() == 0) {
            galleryAdapter.setPhotos(KosImageHelper.galleryPhotos(kos.getId()), kos.getColorIndex());
            tvPhotoCounter.setText(getString(R.string.photo_counter, 1, galleryAdapter.getItemCount()));
            if (sharedEnter) {
                startPhotoTransitionWhenReady();
            }
        }
        tvTopTitle.setText(kos.getName());
        tvName.setText(kos.getName());
        tvAreaCity.setText(getString(R.string.area_city, kos.getArea(), kos.getCity()));
        tvRating.setText(getString(R.string.rating_with_count, FormatUtils.rating(kos.getRating()), kos.getReviewCount()));
        tvType.setText(getString(R.string.dot_prefix, getString(R.string.kos_type_only, kos.getType())));
        tvVerified.setVisibility(kos.isVerified() ? View.VISIBLE : View.GONE);
        tvDescription.setText(kos.getDescription());
        tvAddress.setText(getString(R.string.address_full, kos.getAddress(), kos.getArea(), kos.getCity()));

        if (kos.isFull()) {
            tvRooms.setText(R.string.rooms_full);
            tvRooms.setTextColor(ContextCompat.getColor(this, R.color.danger));
            tvRooms.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.danger_container));
            btnApply.setEnabled(false);
            btnApply.setText(R.string.apply_rent);
        } else {
            tvRooms.setText(getResources().getQuantityString(
                    R.plurals.rooms_left, kos.getRoomsAvailable(), kos.getRoomsAvailable()));
            tvRooms.setTextColor(ContextCompat.getColor(this, R.color.warning));
            tvRooms.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.warning_container));
            btnApply.setEnabled(true);
            btnApply.setText(R.string.apply_rent);
        }
        // Already asked for (or living in) this kos: the button leads to that request instead
        if (signInPrompt.isSignedIn() && db.hasOpenBooking(session.getUserId(), kos.getId())) {
            btnApply.setEnabled(true);
            btnApply.setText(R.string.see_request);
        }

        // Room specs
        tvRoomSize.setText(kos.getRoomSize());
        tvElectricity.setText(kos.isElectricityIncluded() ? R.string.electricity_included : R.string.electricity_excluded);
        tvDeposit.setText(kos.getDeposit() > 0 ? FormatUtils.rupiahShort(kos.getDeposit()) : getString(R.string.deposit_none));

        bindPrice();
        fillGrid(findViewById(R.id.gridRoom), kos.getRoomFacilities());
        findViewById(R.id.sectionShared).setVisibility(kos.getSharedFacilities().isEmpty() ? View.GONE : View.VISIBLE);
        fillGrid(findViewById(R.id.gridShared), kos.getSharedFacilities());
        findViewById(R.id.sectionParking).setVisibility(kos.getParking().isEmpty() ? View.GONE : View.VISIBLE);
        fillGrid(findViewById(R.id.gridParking), kos.getParking());
        bindRules();
        bindPlaces();
        bindPriceTable();
        bindOwner();
        bindVisit();
        updateFavoriteIcon(db.isFavorite(session.getUserId(), kos.getId()));
        bindMatch();
        bindReviews();
        bindSimilar();
    }

    /** Sticky bar price, plus the first-month deal when there is one. */
    private void bindPrice() {
        tvPrice.setText(FormatUtils.rupiah(kos.getPrice()));
        if (kos.hasPromo()) {
            promoStrip.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tvPromoTitle)).setText(getString(R.string.promo_detail_title,
                    FormatUtils.rupiah(kos.getPromoDiscount())));
            ((TextView) findViewById(R.id.tvPromoMessage)).setText(getString(R.string.promo_detail_message,
                    FormatUtils.rupiah(kos.getFirstMonthPrice()), FormatUtils.rupiah(kos.getPrice())));
            tvPriceNote.setText(getString(R.string.first_month_short, FormatUtils.rupiah(kos.getFirstMonthPrice())));
            tvPriceNote.setTextColor(ContextCompat.getColor(this, R.color.promo_plum));
        } else {
            promoStrip.setVisibility(View.GONE);
            tvPriceNote.setText(R.string.per_month_short);
            tvPriceNote.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        }
    }

    /** Two columns of features, each with its own line icon. */
    private void fillGrid(GridLayout grid, List<String> features) {
        grid.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String feature : features) {
            View cell = inflater.inflate(R.layout.item_facility, grid, false);
            ((ImageView) cell.findViewById(R.id.ivFacility)).setImageResource(FacilityIcons.forName(feature));
            ((TextView) cell.findViewById(R.id.tvFacility)).setText(feature);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            params.width = 0;
            grid.addView(cell, params);
        }
    }

    private void bindRules() {
        LinearLayout list = findViewById(R.id.listRules);
        list.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        List<String> rules = kos.getRules().isEmpty()
                ? Collections.singletonList(getString(R.string.rules_none)) : kos.getRules();
        for (String rule : rules) {
            View row = inflater.inflate(R.layout.item_facility, list, false);
            ((ImageView) row.findViewById(R.id.ivFacility)).setImageResource(FacilityIcons.forName(rule));
            ((TextView) row.findViewById(R.id.tvFacility)).setText(rule);
            list.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    /** Landmarks around the kos (campus, office, station...) with their distance. */
    private void bindPlaces() {
        LinearLayout list = findViewById(R.id.listPlaces);
        list.removeAllViews();
        List<NearbyPlace> places = db.getNearbyPlaces(kos.getId());
        findViewById(R.id.tvNearbyTitle).setVisibility(places.isEmpty() ? View.GONE : View.VISIBLE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (NearbyPlace place : places) {
            View row = inflater.inflate(R.layout.item_place, list, false);
            ((ImageView) row.findViewById(R.id.ivPlace)).setImageResource(FacilityIcons.forName(place.getCategory()));
            ((TextView) row.findViewById(R.id.tvPlaceName)).setText(place.getName());
            ((TextView) row.findViewById(R.id.tvPlaceCategory)).setText(place.getCategory());
            ((TextView) row.findViewById(R.id.tvPlaceDistance)).setText(FormatUtils.distance(place.getDistanceMeters()));
            list.addView(row);
        }
    }

    /** Weekly (when offered), monthly, 6 and 12 months with their discounts. */
    private void bindPriceTable() {
        LinearLayout list = findViewById(R.id.listPrices);
        list.removeAllViews();
        if (kos.getWeeklyPrice() > 0) {
            addPriceRow(list, getString(R.string.period_weekly), null,
                    getString(R.string.price_per_week, FormatUtils.rupiah(kos.getWeeklyPrice())));
        }
        addPriceRow(list, getString(R.string.period_monthly), null,
                getString(R.string.price_per_month, FormatUtils.rupiah(kos.getPrice())));
        for (int months : new int[]{6, 12}) {
            long perMonth = PriceCalculator.total(kos.getPrice(), months) / months;
            addPriceRow(list, getResources().getQuantityString(R.plurals.months, months, months),
                    getString(R.string.save_percent, PriceCalculator.discountPercent(months)),
                    getString(R.string.price_per_month, FormatUtils.rupiah(perMonth)));
        }
    }

    private void addPriceRow(LinearLayout list, String period, @Nullable String note, String price) {
        if (list.getChildCount() > 0) {
            View line = new View(this);
            line.setBackgroundColor(ContextCompat.getColor(this, R.color.outline));
            list.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        }
        View row = LayoutInflater.from(this).inflate(R.layout.item_price_row, list, false);
        ((TextView) row.findViewById(R.id.tvPeriod)).setText(period);
        ((TextView) row.findViewById(R.id.tvPeriodPrice)).setText(price);
        TextView tvNote = row.findViewById(R.id.tvPeriodNote);
        tvNote.setVisibility(note == null ? View.GONE : View.VISIBLE);
        tvNote.setText(note);
        list.addView(row);
    }

    private void bindOwner() {
        tvOwnerName.setText(kos.getOwnerName());
        tvOwnerInitial.setText(initialOf(kos.getOwnerName()));
        tvOwnerStats.setText(getString(R.string.owner_stats, kos.getOwnerSince(), kos.getRentalsDone()));
        if (kos.isVerified()) {
            tvOwnerName.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_verified_small, 0);
            tvOwnerName.setCompoundDrawablePadding((int) (6 * getResources().getDisplayMetrics().density));
        }
    }

    /** "Schedule a visit" turns into "Visit requested" once there is an open visit. */
    private void bindVisit() {
        boolean open = signInPrompt.isSignedIn() && db.hasOpenSurvey(session.getUserId(), kos.getId());
        btnVisit.setText(open ? R.string.visit_requested : R.string.schedule_visit);
        btnVisitCard.setText(open ? R.string.see_visit : R.string.schedule_visit_short);
        ((TextView) findViewById(R.id.tvVisitMessage)).setText(open
                ? R.string.visit_card_message_open : R.string.visit_card_message);
    }

    /** Overall rating, the four aspect bars, then the review cards. */
    private void bindReviews() {
        ReviewSummary summary = db.getReviewSummary(kos.getId());
        reviewAdapter.setData(db.getReviews(kos.getId()));
        ((TextView) findViewById(R.id.tvReviewAverage)).setText(FormatUtils.rating(summary.overall));
        ((RatingBar) findViewById(R.id.ratingAverage)).setRating((float) summary.overall);
        ((TextView) findViewById(R.id.tvReviewCount)).setText(getResources().getQuantityString(
                R.plurals.reviews, summary.count, summary.count));

        LinearLayout aspects = findViewById(R.id.listAspects);
        aspects.removeAllViews();
        addAspect(aspects, R.string.aspect_cleanliness, summary.cleanliness);
        addAspect(aspects, R.string.aspect_safety, summary.safety);
        addAspect(aspects, R.string.aspect_comfort, summary.comfort);
        addAspect(aspects, R.string.aspect_value, summary.value);

        boolean canReview = signInPrompt.isSignedIn() && db.canReview(session.getUserId(), kos.getId());
        btnWriteReview.setVisibility(canReview ? View.VISIBLE : View.GONE);
    }

    private void addAspect(LinearLayout parent, int label, double value) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_aspect, parent, false);
        ((TextView) row.findViewById(R.id.tvAspect)).setText(label);
        ((TextView) row.findViewById(R.id.tvAspectValue)).setText(FormatUtils.rating(value));
        ((LinearProgressIndicator) row.findViewById(R.id.barAspect)).setProgress((int) Math.round(value * 10));
        row.setContentDescription(getString(label) + " " + FormatUtils.rating(value));
        parent.addView(row);
    }

    /** Other kos in the same city: same district first, then the best rated. */
    private void bindSimilar() {
        List<Kos> similar = new ArrayList<>();
        for (Kos other : db.getAllKos()) {
            if (other.getCity().equals(kos.getCity()) && other.getId() != kos.getId()) {
                similar.add(other);
            }
        }
        Collections.sort(similar, (a, b) -> {
            boolean aSame = a.getArea().equals(kos.getArea());
            boolean bSame = b.getArea().equals(kos.getArea());
            if (aSame != bSame) return aSame ? -1 : 1;
            return Double.compare(b.getRating(), a.getRating());
        });
        tvSimilarTitle.setText(getString(R.string.detail_similar_city, kos.getCity()));
        similarAdapter.setData(similar.subList(0, Math.min(SIMILAR_LIMIT, similar.size())));
        int visibility = similar.isEmpty() ? View.GONE : View.VISIBLE;
        tvSimilarTitle.setVisibility(visibility);
        findViewById(R.id.recyclerSimilar).setVisibility(visibility);
    }

    /**
     * Bottom sheet to book a visit: the next 7 days and a few time slots.
     * The owner (simulated) confirms it after a moment, with a chat message.
     */
    private void showVisitSheet() {
        if (db.hasOpenSurvey(session.getUserId(), kos.getId())) {
            startActivity(new Intent(this, BookingListActivity.class)
                    .putExtra(BookingListActivity.EXTRA_TAB, BookingListActivity.TAB_VISITS));
            return;
        }
        if (visitSheet != null && visitSheet.isShowing()) {
            return; // already open (double tap)
        }
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        visitSheet = sheet;
        View content = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_visit, null);
        sheet.setContentView(content);
        sheet.getBehavior().setSkipCollapsed(true);
        sheet.getBehavior().setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
        ((TextView) content.findViewById(R.id.tvVisitKos)).setText(getString(R.string.kos_type_area,
                kos.getName(), getString(R.string.area_city, kos.getArea(), kos.getCity())));

        ChipGroup days = content.findViewById(R.id.groupDays);
        SimpleDateFormat chipFormat = new SimpleDateFormat("EEE\nd MMM", Locale.ENGLISH);
        Calendar day = Calendar.getInstance();
        List<String> dbDates = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            day.add(Calendar.DAY_OF_MONTH, 1);
            dbDates.add(FormatUtils.toDbDate(day.getTime()));
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_choice_chip, days, false);
            chip.setId(View.generateViewId());
            chip.setTag(i);
            chip.setText(i == 0 ? getString(R.string.tomorrow) : chipFormat.format(day.getTime()).replace("\n", " "));
            days.addView(chip);
            if (i == 0) chip.setChecked(true);
        }
        ChipGroup times = content.findViewById(R.id.groupTimes);
        for (int i = 0; i < VISIT_TIMES.length; i++) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_choice_chip, times, false);
            chip.setId(View.generateViewId());
            chip.setText(VISIT_TIMES[i]);
            times.addView(chip);
            if (i == 1) chip.setChecked(true);
        }

        content.findViewById(R.id.btnSendVisit).setOnClickListener(v -> {
            Chip dayChip = days.findViewById(days.getCheckedChipId());
            Chip timeChip = times.findViewById(times.getCheckedChipId());
            if (dayChip == null || timeChip == null) {
                return;
            }
            if (db.hasOpenSurvey(session.getUserId(), kos.getId())) {
                // Sent already (double tap): don't book a second visit
                sheet.dismiss();
                bindVisit();
                return;
            }
            v.setEnabled(false);
            TextInputEditText note = content.findViewById(R.id.inputVisitNote);
            Survey survey = new Survey();
            survey.setUserId(session.getUserId());
            survey.setKosId(kos.getId());
            survey.setDate(dbDates.get((Integer) dayChip.getTag()));
            survey.setTime(timeChip.getText().toString());
            survey.setNote(note.getText() == null ? "" : note.getText().toString().trim());
            if (db.createSurvey(survey) == -1) {
                v.setEnabled(true);
                Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show();
                return;
            }
            sheet.dismiss();
            bindVisit();
            Snackbar.make(findViewById(R.id.main), getString(R.string.visit_sent,
                            FormatUtils.weekdayDate(survey.getDate()), survey.getTime()), Snackbar.LENGTH_LONG)
                    .setAnchorView(R.id.bottomBar)
                    .setAction(R.string.view, a -> startActivity(new Intent(this, BookingListActivity.class)
                            .putExtra(BookingListActivity.EXTRA_TAB, BookingListActivity.TAB_VISITS)))
                    .show();
        });
        sheet.show();
    }

    /**
     * The photo moves and grows from the tapped card into the gallery, the rest of the
     * screen fades in around it. Going back, the photo on screen flies back to the card.
     */
    private void setUpPhotoTransition() {
        supportPostponeEnterTransition();
        TransitionSet photoMove = new TransitionSet()
                .addTransition(new ChangeBounds())
                .addTransition(new ChangeTransform())
                .addTransition(new ChangeClipBounds())
                .addTransition(new ChangeImageTransform())
                .setInterpolator(Motion.emphasized(this));
        getWindow().setSharedElementEnterTransition(photoMove.clone().setDuration(480));
        getWindow().setSharedElementReturnTransition(photoMove.clone().setDuration(360));
        Transition fade = new Fade().setDuration(260);
        fade.excludeTarget(android.R.id.statusBarBackground, true);
        fade.excludeTarget(android.R.id.navigationBarBackground, true);
        getWindow().setEnterTransition(fade);
        getWindow().setReturnTransition(fade.clone().setDuration(200));
        setEnterSharedElementCallback(new SharedElementCallback() {
            @Override
            public void onMapSharedElements(List<String> names, Map<String, View> sharedElements) {
                // After swiping the gallery, return with the photo that is on screen now
                View current = currentGalleryPhoto();
                if (current != null && sharedElements.containsKey(SHARED_PHOTO)) {
                    sharedElements.put(SHARED_PHOTO, current);
                }
            }
        });
    }

    private void startPhotoTransitionWhenReady() {
        pagerPhotos.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                pagerPhotos.getViewTreeObserver().removeOnPreDrawListener(this);
                supportStartPostponedEnterTransition();
                return true;
            }
        });
        // Never keep the screen waiting if the photo is late
        pagerPhotos.postDelayed(this::supportStartPostponedEnterTransition, 400);
    }

    @Nullable
    private View currentGalleryPhoto() {
        View child = pagerPhotos.getChildAt(0);
        if (!(child instanceof RecyclerView)) {
            return null;
        }
        RecyclerView.ViewHolder holder = ((RecyclerView) child)
                .findViewHolderForAdapterPosition(pagerPhotos.getCurrentItem());
        return holder == null ? null : holder.itemView;
    }

    /**
     * Photo parallax, and a white bar with the kos name that fades in once the photo
     * has scrolled away (status bar icons turn dark to stay readable on white).
     */
    private void onContentScrolled(int scrollY) {
        int photoHeight = photoHeader.getHeight();
        if (scrollY < photoHeight) {
            pagerPhotos.setTranslationY(scrollY * 0.4f);
        }
        float density = getResources().getDisplayMetrics().density;
        float start = photoHeight - topOverlay.getHeight() - 56 * density;
        float progress = Math.max(0f, Math.min(1f, (scrollY - start) / (48 * density)));
        topBarBackground.setAlpha(Math.round(255 * progress));
        topOverlay.setElevation(progress * 3 * density);
        tvTopTitle.setAlpha(progress);
        tvTopTitle.setTranslationY((1 - progress) * 8 * density);
        btnBack.setElevation((1 - progress) * 2 * density);
        boolean dark = progress > 0.5f;
        if (dark != darkStatusIcons) {
            darkStatusIcons = dark;
            insetsController.setAppearanceLightStatusBars(dark);
        }
    }

    /** Implicit Intent: share the kos as text to any app (WhatsApp, LINE, ...). */
    private void shareKos() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, kos.getName(),
                kos.getType().toLowerCase(Locale.ROOT),
                getString(R.string.area_city, kos.getArea(), kos.getCity()), FormatUtils.rupiah(kos.getPrice())));
        startActivity(Intent.createChooser(send, getString(R.string.share_title)));
    }

    /** Light-blue strip that explains why this kos fits the user's preferences. */
    private void bindMatch() {
        User user = db.getUserById(session.getUserId());
        if (user == null || !KosMatcher.isRecommended(kos, user)) {
            matchStrip.setVisibility(View.GONE);
            return;
        }
        matchStrip.setVisibility(View.VISIBLE);
        String summary = getString(R.string.match_budget);
        int wanted = user.getFacilities().size();
        if (wanted > 0) {
            int matched = KosMatcher.countMatchedFacilities(kos, user.getFacilities());
            summary = getString(R.string.kos_type_area, summary,
                    getResources().getQuantityString(R.plurals.match_facilities, wanted, matched, wanted));
        }
        tvMatchSummary.setText(summary);
    }

    private void toggleFavorite() {
        boolean favorite = db.toggleFavorite(session.getUserId(), kos.getId());
        updateFavoriteIcon(favorite);
        Motion.pop(btnFavorite);
        Snackbar.make(findViewById(R.id.main), favorite ? R.string.favorite_added : R.string.favorite_removed,
                Snackbar.LENGTH_SHORT).setAnchorView(R.id.bottomBar).show();
    }

    private void updateFavoriteIcon(boolean favorite) {
        btnFavorite.setIconResource(favorite ? R.drawable.ic_heart_filled : R.drawable.ic_nav_saved);
        btnFavorite.setIconTint(ContextCompat.getColorStateList(this, favorite ? R.color.danger : R.color.ink));
        btnFavorite.setText(favorite ? R.string.saved : R.string.save);
    }

    /** Implicit Intent: open the kos location in a maps app. */
    private void openMaps() {
        String coordinate = String.format(Locale.US, "%f,%f", kos.getLatitude(), kos.getLongitude());
        Uri geoUri = Uri.parse("geo:" + coordinate + "?q=" + coordinate + "(" + Uri.encode(kos.getName()) + ")");
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, geoUri));
        } catch (ActivityNotFoundException e) {
            // No maps app installed: open Google Maps in the browser
            Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + coordinate);
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
            } catch (ActivityNotFoundException ignored) {
                Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show();
            }
        }
    }

    /** Implicit Intent: open the phone app with the owner's number. */
    private void callOwner() {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + kos.getOwnerPhone()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show();
        }
    }

    private void openBookingForm() {
        long openBookingId = db.getOpenBookingId(session.getUserId(), kos.getId());
        if (openBookingId != -1) {
            // One request per kos: show the one that is already going
            Intent intent = new Intent(this, BookingDetailActivity.class);
            intent.putExtra(BookingDetailActivity.EXTRA_BOOKING_ID, openBookingId);
            startActivity(intent);
            return;
        }
        if (kos.isFull()) {
            Toast.makeText(this, R.string.kos_full_message, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, BookingFormActivity.class);
        intent.putExtra(BookingFormActivity.EXTRA_KOS_ID, kos.getId());
        startActivity(intent);
    }

    static String initialOf(String name) {
        if (TextUtils.isEmpty(name) || name.trim().isEmpty()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        // "Mr. Hendra" -> "H" (skip the Mr./Mrs. title)
        return parts[parts.length - 1].substring(0, 1).toUpperCase(Locale.ROOT);
    }

    @Override
    protected void onDestroy() {
        if (visitSheet != null && visitSheet.isShowing()) {
            visitSheet.dismiss();
        }
        super.onDestroy();
    }
}
