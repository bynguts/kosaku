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
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/** Daftar pengajuan sewa milik user: bisa dibatalkan atau dihapus dari riwayat. */
public class BookingListActivity extends AppCompatActivity implements BookingAdapter.OnBookingActionListener {

    private DatabaseHelper db;
    private long userId;
    private BookingAdapter adapter;
    private View emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_booking_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        userId = new SessionManager(this).getUserId();

        ((TextView) findViewById(R.id.tvTopTitle)).setText(R.string.booking_list_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookingAdapter(this);
        recyclerView.setAdapter(adapter);

        emptyView = findViewById(R.id.emptyView);
        ((ImageView) findViewById(R.id.ivEmptyIcon)).setImageResource(R.drawable.ic_receipt);
        ((TextView) findViewById(R.id.tvEmptyTitle)).setText(R.string.empty_booking_title);
        ((TextView) findViewById(R.id.tvEmptyMessage)).setText(R.string.empty_booking_message);
        MaterialButton btnEmptyAction = findViewById(R.id.btnEmptyAction);
        btnEmptyAction.setVisibility(View.VISIBLE);
        btnEmptyAction.setText(R.string.explore_kos);
        btnEmptyAction.setOnClickListener(v -> openHome());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }

    private void loadBookings() {
        List<Booking> bookings = db.getBookings(userId);
        adapter.setData(bookings);
        emptyView.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openHome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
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
                                Snackbar.LENGTH_SHORT).show();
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
                                Snackbar.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
