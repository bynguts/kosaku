package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.adapter.BookingAdapter;
import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.Booking;
import com.example.kosku.util.BottomNav;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/** The user's rental requests: they can be cancelled or deleted from history. */
public class BookingListActivity extends AppCompatActivity implements BookingAdapter.OnBookingActionListener {

    private DatabaseHelper db;
    private SessionManager session;
    private SignInPrompt signInPrompt;
    private BookingAdapter adapter;
    private View emptyView;
    private TextView tvSubtitle, tvEmptyTitle, tvEmptyMessage;
    private MaterialButton btnEmptyAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_booking_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        signInPrompt = new SignInPrompt(this);

        ((TextView) findViewById(R.id.tvTitle)).setText(R.string.booking_list_title);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        tvSubtitle.setText(R.string.bookings_subtitle);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        BottomNav.setup(this, BottomNav.BOOKINGS, recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookingAdapter(this);
        recyclerView.setAdapter(adapter);

        emptyView = findViewById(R.id.emptyView);
        ((ImageView) findViewById(R.id.ivEmptyIcon)).setImageResource(R.drawable.ic_nav_bookings);
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnEmptyAction = findViewById(R.id.btnEmptyAction);
        btnEmptyAction.setVisibility(View.VISIBLE);
        btnEmptyAction.setOnClickListener(v -> {
            if (signInPrompt.isSignedIn()) {
                openSearch();
            } else {
                signInPrompt.signIn();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }

    private void loadBookings() {
        if (!session.isLoggedIn()) {
            // Guest: no bookings without an account, invite them to sign in
            adapter.setData(new ArrayList<>());
            tvSubtitle.setVisibility(View.GONE);
            tvEmptyTitle.setText(R.string.guest_bookings_title);
            tvEmptyMessage.setText(R.string.guest_bookings_message);
            btnEmptyAction.setText(R.string.sign_in);
            emptyView.setVisibility(View.VISIBLE);
            return;
        }
        tvSubtitle.setVisibility(View.VISIBLE);
        tvEmptyTitle.setText(R.string.empty_booking_title);
        tvEmptyMessage.setText(R.string.empty_booking_message);
        btnEmptyAction.setText(R.string.explore_kos);
        List<Booking> bookings = db.getBookings(session.getUserId());
        adapter.setData(bookings);
        emptyView.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openSearch() {
        startActivity(new Intent(this, SearchActivity.class));
        finish();
        overridePendingTransition(R.anim.nav_fade_in, R.anim.nav_hold);
    }

    @Override
    public void onBookingClick(Booking booking) {
        Intent intent = new Intent(this, DetailKosActivity.class);
        intent.putExtra(DetailKosActivity.EXTRA_KOS_ID, booking.getKosId());
        startActivity(intent);
    }

    @Override
    public void onCancel(Booking booking) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cancel_confirm_title)
                .setMessage(getString(R.string.cancel_confirm_message, booking.getKosName()))
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.yes, (d, which) -> {
                    if (db.cancelBooking(booking.getId(), booking.getKosId())) {
                        loadBookings();
                        Snackbar.make(findViewById(R.id.main), R.string.booking_cancelled,
                                Snackbar.LENGTH_SHORT).setAnchorView(R.id.bottomNav).show();
                    }
                })
                .show();
    }

    @Override
    public void onDelete(Booking booking) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.yes, (d, which) -> {
                    if (db.deleteBooking(booking.getId())) {
                        loadBookings();
                        Snackbar.make(findViewById(R.id.main), R.string.booking_deleted,
                                Snackbar.LENGTH_SHORT).setAnchorView(R.id.bottomNav).show();
                    }
                })
                .show();
    }
}
