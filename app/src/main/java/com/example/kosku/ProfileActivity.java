package com.example.kosku;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.User;
import com.example.kosku.util.BottomNav;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.Motion;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** User profile: personal details, kos preferences, favorite and booking counts, edit, and sign out. */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvAvatar, tvName, tvEmail, tvPhone, tvFavoriteCount, tvBookingCount;
    private TextView tvPrefArea, tvPrefType, tvPrefBudget, tvPrefFacilities;

    private DatabaseHelper db;
    private SessionManager session;
    private SignInPrompt signInPrompt;
    private View profileContent, emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });
        BottomNav.setup(this, BottomNav.PROFILE, findViewById(R.id.scrollContent));

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        signInPrompt = new SignInPrompt(this);

        profileContent = findViewById(R.id.profileContent);
        emptyView = findViewById(R.id.emptyView);
        ((ImageView) findViewById(R.id.ivEmptyIcon)).setImageResource(R.drawable.ic_nav_profile);
        ((TextView) findViewById(R.id.tvEmptyTitle)).setText(R.string.guest_profile_title);
        ((TextView) findViewById(R.id.tvEmptyMessage)).setText(R.string.guest_profile_message);
        MaterialButton btnSignIn = findViewById(R.id.btnEmptyAction);
        btnSignIn.setVisibility(View.VISIBLE);
        btnSignIn.setText(R.string.sign_in);
        btnSignIn.setOnClickListener(v -> signInPrompt.signIn());

        tvAvatar = findViewById(R.id.tvAvatar);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvFavoriteCount = findViewById(R.id.tvFavoriteCount);
        tvBookingCount = findViewById(R.id.tvBookingCount);
        tvPrefArea = findViewById(R.id.tvPrefArea);
        tvPrefType = findViewById(R.id.tvPrefType);
        tvPrefBudget = findViewById(R.id.tvPrefBudget);
        tvPrefFacilities = findViewById(R.id.tvPrefFacilities);

        // Same as tapping the Saved / Bookings tabs
        findViewById(R.id.statFavorite).setOnClickListener(v -> findViewById(R.id.navSaved).performClick());
        findViewById(R.id.statBooking).setOnClickListener(v -> findViewById(R.id.navBookings).performClick());
        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            // Open the Register form in edit mode (data passed through an Intent extra)
            Intent intent = new Intent(this, RegisterActivity.class);
            intent.putExtra(RegisterActivity.EXTRA_EDIT_MODE, true);
            startActivity(intent);
        });
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
        findViewById(R.id.rowMessages).setOnClickListener(v -> startActivity(new Intent(this, InboxActivity.class)));
        findViewById(R.id.rowVisits).setOnClickListener(v -> startActivity(new Intent(this, BookingListActivity.class)
                .putExtra(BookingListActivity.EXTRA_TAB, BookingListActivity.TAB_VISITS)));
        findViewById(R.id.rowHelp).setOnClickListener(v -> showInfo(R.string.help_title,
                getString(R.string.help_message)));
        findViewById(R.id.rowAbout).setOnClickListener(v -> showInfo(R.string.about_title,
                getString(R.string.about_message, appVersion())));
        Motion.enter(findViewById(R.id.memberCard), findViewById(R.id.btnEditProfile));
    }

    private void showInfo(int title, String message) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private String appVersion() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        User user = db.getUserById(session.getUserId());
        // Guest: show the sign-in invitation instead of the profile
        profileContent.setVisibility(user == null ? View.GONE : View.VISIBLE);
        emptyView.setVisibility(user == null ? View.VISIBLE : View.GONE);
        if (user == null) {
            return;
        }
        tvAvatar.setText(user.getInitials());
        tvName.setText(user.getName());
        tvEmail.setText(user.getEmail());
        tvPhone.setText(user.getPhone());
        tvFavoriteCount.setText(String.valueOf(db.countFavorites(user.getId())));
        tvBookingCount.setText(String.valueOf(db.countBookings(user.getId())));
        tvPrefArea.setText(user.getCity());
        int unread = db.countUnreadMessages(user.getId());
        TextView tvUnread = findViewById(R.id.tvProfileUnread);
        tvUnread.setVisibility(unread > 0 ? View.VISIBLE : View.GONE);
        tvUnread.setText(String.valueOf(unread));
        tvPrefType.setText(user.getKosType());
        tvPrefBudget.setText(FormatUtils.rupiah(user.getMaxBudget()));

        tvPrefFacilities.setText(user.getFacilities().isEmpty()
                ? getString(R.string.pref_no_facilities)
                : TextUtils.join(", ", user.getFacilities()));
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.logout, (d, which) -> logout())
                .show();
    }

    /** Signing out returns to Home as a guest; the user can keep browsing. */
    private void logout() {
        session.logout();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
