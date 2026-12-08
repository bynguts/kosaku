package com.example.kosku;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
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
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;
import com.example.kosku.util.KosMatcher;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Details of one kos. Receives the kos id through the Intent extra EXTRA_KOS_ID. */
public class DetailKosActivity extends AppCompatActivity {

    public static final String EXTRA_KOS_ID = "extra_kos_id";

    private ViewPager2 pagerPhotos;
    private TextView tvPhotoCounter, tvReviewAverage, tvReviewCount;
    private final GalleryAdapter galleryAdapter = new GalleryAdapter();
    private final ReviewAdapter reviewAdapter = new ReviewAdapter();
    private KosCardAdapter similarAdapter;
    private MaterialButton btnFavorite;
    private TextView tvType, tvRooms, tvRating, tvName, tvAddress, tvDistance, tvDescription;
    private TextView tvOwnerInitial, tvOwnerName, tvOwnerPhone, tvPrice;
    private ChipGroup chipGroupFacilities;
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

        View topOverlay = findViewById(R.id.topOverlay);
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
        pagerPhotos.setAdapter(galleryAdapter);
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
        similarAdapter = new KosCardAdapter(other -> {
            // Explicit Intent to another kos detail
            Intent intent = new Intent(this, DetailKosActivity.class);
            intent.putExtra(EXTRA_KOS_ID, other.getId());
            startActivity(intent);
        });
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
        chipGroupFacilities = findViewById(R.id.chipGroupFacilities);
        btnApply = findViewById(R.id.btnApply);
        matchStrip = findViewById(R.id.matchStrip);
        tvMatchSummary = findViewById(R.id.tvMatchSummary);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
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
        }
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

        chipGroupFacilities.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String facility : kos.getFacilities()) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip_facility, chipGroupFacilities, false);
            chip.setText(facility);
            chipGroupFacilities.addView(chip);
        }

        updateFavoriteIcon(db.isFavorite(session.getUserId(), kos.getId()));
        bindMatch();
        bindReviews();
        bindSimilar();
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
