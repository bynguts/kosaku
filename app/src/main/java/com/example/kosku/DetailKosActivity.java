package com.example.kosku;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.Kos;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.Locale;

/** Details of one kos. Receives the kos id through the Intent extra EXTRA_KOS_ID. */
public class DetailKosActivity extends AppCompatActivity {

    public static final String EXTRA_KOS_ID = "extra_kos_id";

    private ImageView imgKos;
    private ImageButton btnFavorite;
    private TextView tvType, tvRooms, tvRating, tvName, tvAddress, tvDistance, tvDescription;
    private TextView tvOwnerInitial, tvOwnerName, tvOwnerPhone, tvPrice;
    private ChipGroup chipGroupFacilities;
    private MaterialButton btnApply;

    private DatabaseHelper db;
    private long userId;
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
        int overlayTop = topOverlay.getPaddingTop();
        int bottomBarBottom = bottomBar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, 0);
            topOverlay.setPadding(topOverlay.getPaddingLeft(), overlayTop + bars.top,
                    topOverlay.getPaddingRight(), topOverlay.getPaddingBottom());
            bottomBar.setPadding(bottomBar.getPaddingLeft(), bottomBar.getPaddingTop(),
                    bottomBar.getPaddingRight(), bottomBarBottom + bars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        userId = new SessionManager(this).getUserId();
        kosId = getIntent().getLongExtra(EXTRA_KOS_ID, -1);

        imgKos = findViewById(R.id.imgKos);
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

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnFavorite.setOnClickListener(v -> toggleFavorite());
        findViewById(R.id.btnMaps).setOnClickListener(v -> openMaps());
        findViewById(R.id.btnCall).setOnClickListener(v -> callOwner());
        btnApply.setOnClickListener(v -> openBookingForm());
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
        KosImageHelper.bind(imgKos, kos.getId(), kos.getColorIndex(), 48);
        tvType.setText(kos.getType());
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
            tvRooms.setTextColor(ContextCompat.getColor(this, R.color.on_accent_container));
            tvRooms.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.accent_container));
            btnApply.setEnabled(true);
        }

        chipGroupFacilities.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String facility : kos.getFacilities()) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip_facility, chipGroupFacilities, false);
            chip.setText(facility);
            chipGroupFacilities.addView(chip);
        }

        updateFavoriteIcon(db.isFavorite(userId, kos.getId()));
    }

    private void toggleFavorite() {
        boolean favorite = db.toggleFavorite(userId, kos.getId());
        updateFavoriteIcon(favorite);
        Toast.makeText(this, favorite ? R.string.favorite_added : R.string.favorite_removed,
                Toast.LENGTH_SHORT).show();
    }

    private void updateFavoriteIcon(boolean favorite) {
        btnFavorite.setImageResource(favorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        btnFavorite.setImageTintList(ContextCompat.getColorStateList(this,
                favorite ? R.color.danger : R.color.text_primary));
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
        if (db.hasPendingBooking(userId, kos.getId())) {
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
