package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.User;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.SystemBars;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** User profile: personal details, kos preferences, favorite and booking counts, edit, and sign out. */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvAvatar, tvName, tvEmail, tvPhone, tvFavoriteCount, tvBookingCount;
    private TextView tvPrefArea, tvPrefType, tvPrefBudget;
    private ChipGroup chipGroupFacilities;

    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableDarkTop(this);
        setContentView(R.layout.activity_profile);

        View header = findViewById(R.id.header);
        int headerTop = header.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            header.setPadding(header.getPaddingLeft(), headerTop + bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        tvAvatar = findViewById(R.id.tvAvatar);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvFavoriteCount = findViewById(R.id.tvFavoriteCount);
        tvBookingCount = findViewById(R.id.tvBookingCount);
        tvPrefArea = findViewById(R.id.tvPrefArea);
        tvPrefType = findViewById(R.id.tvPrefType);
        tvPrefBudget = findViewById(R.id.tvPrefBudget);
        chipGroupFacilities = findViewById(R.id.chipGroupFacilities);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.statFavorite).setOnClickListener(v ->
                startActivity(new Intent(this, FavoriteActivity.class)));
        findViewById(R.id.statBooking).setOnClickListener(v ->
                startActivity(new Intent(this, BookingListActivity.class)));
        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            // Open the Register form in edit mode (data passed through an Intent extra)
            Intent intent = new Intent(this, RegisterActivity.class);
            intent.putExtra(RegisterActivity.EXTRA_EDIT_MODE, true);
            startActivity(intent);
        });
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        User user = db.getUserById(session.getUserId());
        if (user == null) {
            logout();
            return;
        }
        tvAvatar.setText(user.getInitials());
        tvName.setText(user.getName());
        tvEmail.setText(user.getEmail());
        tvPhone.setText(user.getPhone());
        tvFavoriteCount.setText(String.valueOf(db.countFavorites(user.getId())));
        tvBookingCount.setText(String.valueOf(db.countBookings(user.getId())));
        tvPrefArea.setText(user.getArea());
        tvPrefType.setText(user.getKosType());
        tvPrefBudget.setText(FormatUtils.rupiah(user.getMaxBudget()));

        chipGroupFacilities.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        if (user.getFacilities().isEmpty()) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip_facility, chipGroupFacilities, false);
            chip.setText(R.string.pref_no_facilities);
            chip.setChipIconVisible(false);
            chipGroupFacilities.addView(chip);
        }
        for (String facility : user.getFacilities()) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip_facility, chipGroupFacilities, false);
            chip.setText(facility);
            chipGroupFacilities.addView(chip);
        }
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.logout, (d, which) -> logout())
                .show();
    }

    private void logout() {
        session.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
