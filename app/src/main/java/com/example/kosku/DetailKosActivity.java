package com.example.kosku;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.transition.ChangeBounds;
import android.transition.ChangeClipBounds;
import android.transition.ChangeImageTransform;
import android.transition.ChangeTransform;
import android.transition.Fade;
import android.transition.Transition;
import android.transition.TransitionSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import android.app.SharedElementCallback;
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
import com.example.kosku.model.Review;
import com.example.kosku.model.User;
import com.example.kosku.util.FacilityIcons;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;
import com.example.kosku.util.KosMatcher;
import com.example.kosku.util.Motion;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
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
    private TextView tvPhotoCounter, tvReviewAverage, tvReviewCount;
    private final GalleryAdapter galleryAdapter = new GalleryAdapter();
    private final ReviewAdapter reviewAdapter = new ReviewAdapter();
    private KosCardAdapter similarAdapter;
    private MaterialButton btnFavorite;
    private TextView tvType, tvRooms, tvRating, tvName, tvAddress, tvDistance, tvDescription;
    private TextView tvOwnerInitial, tvOwnerName, tvOwnerPhone, tvPrice;
    private GridLayout gridFacilities;
    private View photoHeader, topOverlay, btnBack;
    private TextView tvTopTitle;
    private final ColorDrawable topBarBackground = new ColorDrawable(0xFFFFFFFF);
    private WindowInsetsControllerCompat insetsController;
    private boolean darkStatusIcons;
    private boolean sharedEnter;
    private MaterialButton btnApply;
    private View matchStrip;
    private TextView tvMatchSummary;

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
        tvReviewAverage = findViewById(R.id.tvReviewAverage);
        tvReviewCount = findViewById(R.id.tvReviewCount);
        ((RecyclerView) findViewById(R.id.recyclerReviews)).setAdapter(reviewAdapter);
        // Explicit Intent to another kos detail
        similarAdapter = new KosCardAdapter((other, photo) -> open(this, other.getId(), null));
        ((RecyclerView) findViewById(R.id.recyclerSimilar)).setAdapter(similarAdapter);
        btnFavorite = findViewById(R.id.btnFavorite);
        tvType = findViewById(R.id.tvType);
        tvRooms = findViewById(R.id.tvRooms);
        tvRating = findViewById(R.id.tvRating);
        tvName = findViewById(R.id.tvName);
        tvAddress = findViewById(R.id.tvAddress);
        tvDistance = findViewById(R.id.tvDistance);
        tvDescription = findViewById(R.id.tvDescription);
        tvOwnerInitial = findViewById(R.id.tvOwnerInitial);
        tvOwnerName = findViewById(R.id.tvOwnerName);
        tvOwnerPhone = findViewById(R.id.tvOwnerPhone);
        tvPrice = findViewById(R.id.tvPrice);
        gridFacilities = findViewById(R.id.gridFacilities);
        btnApply = findViewById(R.id.btnApply);
        matchStrip = findViewById(R.id.matchStrip);
        tvMatchSummary = findViewById(R.id.tvMatchSummary);

        btnBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        // Saving and renting need an account: guests sign in first, then the action continues
        btnFavorite.setOnClickListener(v -> {
            if (signInPrompt.isSignedIn()) {
                toggleFavorite();
            } else {
                signInPrompt.run(() -> {
                    if (!db.isFavorite(session.getUserId(), kos.getId())) {
                        toggleFavorite();
                    }
                });
            }
        });
        findViewById(R.id.btnShare).setOnClickListener(v -> shareKos());
        findViewById(R.id.btnMaps).setOnClickListener(v -> openMaps());
        findViewById(R.id.btnCall).setOnClickListener(v -> callOwner());
        btnApply.setOnClickListener(v -> signInPrompt.run(this::openBookingForm));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reloaded in onResume so the room count is fresh after a booking
        kos = db.getKosById(kosId);
        if (kos == null) {
            finish();
            return;
        }
        bindKos();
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
        tvType.setText(getString(R.string.dot_prefix, getString(R.string.kos_type_only, kos.getType())));
        tvRating.setText(FormatUtils.rating(kos.getRating()));
        tvName.setText(kos.getName());
        tvAddress.setText(kos.getAddress());
        tvDistance.setText(getString(R.string.distance_from_campus,
                FormatUtils.distance(kos.getDistanceMeters()), kos.getArea()));
        tvDescription.setText(kos.getDescription());
        tvOwnerName.setText(kos.getOwnerName());
        tvOwnerPhone.setText(kos.getOwnerPhone());
        tvOwnerInitial.setText(initialOf(kos.getOwnerName()));
        tvPrice.setText(FormatUtils.rupiah(kos.getPrice()));

        if (kos.isFull()) {
            tvRooms.setText(R.string.rooms_full);
            tvRooms.setTextColor(ContextCompat.getColor(this, R.color.danger));
            tvRooms.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.danger_container));
            btnApply.setEnabled(false);
        } else {
            tvRooms.setText(getResources().getQuantityString(
                    R.plurals.rooms_left, kos.getRoomsAvailable(), kos.getRoomsAvailable()));
            tvRooms.setTextColor(ContextCompat.getColor(this, R.color.warning));
            tvRooms.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.warning_container));
            btnApply.setEnabled(true);
        }

        bindFacilities();

        updateFavoriteIcon(db.isFavorite(session.getUserId(), kos.getId()));
        bindMatch();
        bindReviews();
        bindSimilar();
    }

    /** Two columns of facilities, each with its own line icon. */
    private void bindFacilities() {
        gridFacilities.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String facility : kos.getFacilities()) {
            View cell = inflater.inflate(R.layout.item_facility, gridFacilities, false);
            ((ImageView) cell.findViewById(R.id.ivFacility)).setImageResource(FacilityIcons.forName(facility));
            ((TextView) cell.findViewById(R.id.tvFacility)).setText(facility);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            params.width = 0;
            gridFacilities.addView(cell, params);
        }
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

    /** Overall rating, then the latest reviews from the reviews table. */
    private void bindReviews() {
        List<Review> reviews = db.getReviews(kos.getId());
        reviewAdapter.setData(reviews);
        tvReviewAverage.setText(FormatUtils.rating(kos.getRating()));
        tvReviewCount.setText(getResources().getQuantityString(
                R.plurals.review_count, reviews.size(), reviews.size()));
    }

    /** Other kos in the same campus area, closest first. */
    private void bindSimilar() {
        List<Kos> similar = new ArrayList<>();
        for (Kos other : db.getAllKos()) {
            if (other.getArea().equals(kos.getArea()) && other.getId() != kos.getId()) {
                similar.add(other);
            }
        }
        Collections.sort(similar, (a, b) -> Integer.compare(a.getDistanceMeters(), b.getDistanceMeters()));
        similarAdapter.setData(similar);
    }

    /** Implicit Intent: share the kos as text to any app (WhatsApp, LINE, ...). */
    private void shareKos() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, kos.getName(),
                kos.getType().toLowerCase(Locale.ROOT), kos.getArea(), FormatUtils.rupiah(kos.getPrice())));
        startActivity(Intent.createChooser(send, getString(R.string.share_title)));
    }

    /** Light-blue strip that explains why this kos fits the student's preferences. */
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
        if (kos.isFull()) {
            Toast.makeText(this, R.string.kos_full_message, Toast.LENGTH_SHORT).show();
            return;
        }
        if (db.hasPendingBooking(session.getUserId(), kos.getId())) {
            Toast.makeText(this, R.string.error_active_booking, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, BookingFormActivity.class);
        intent.putExtra(BookingFormActivity.EXTRA_KOS_ID, kos.getId());
        startActivity(intent);
    }

    private static String initialOf(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        // "Mr. Hendra" -> "H" (skip the Mr./Mrs. title)
        return parts[parts.length - 1].substring(0, 1).toUpperCase(Locale.ROOT);
    }
}
