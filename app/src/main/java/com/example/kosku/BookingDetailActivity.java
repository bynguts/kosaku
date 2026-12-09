package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.Booking;
import com.example.kosku.model.Kos;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;
import com.example.kosku.util.Motion;
import com.example.kosku.util.PriceCalculator;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.Date;

/**
 * One rental request, opened with the booking id as an Intent extra. Shows the four steps
 * (requested → approved → paid → moved in) and the action for the next step.
 * The owner and the payment are simulated: nothing real is charged.
 */
public class BookingDetailActivity extends AppCompatActivity {

    public static final String EXTRA_BOOKING_ID = "extra_booking_id";
    private static final long REFRESH_MS = 5000;

    private DatabaseHelper db;
    private long userId;
    private long bookingId;
    private Booking booking;
    private Kos kos;

    private TextView tvStatusTitle, tvStatusMessage;
    private LinearLayout listSteps, listDetails, listPrice;
    private MaterialButton btnNext, btnCancel;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refresh = new Runnable() {
        @Override
        public void run() {
            if (db.processOwnerReplies(userId) > 0) {
                load();
                Motion.pop(tvStatusTitle);
            }
            if (booking != null && booking.isPending()) {
                handler.postDelayed(this, REFRESH_MS);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_booking_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        userId = new SessionManager(this).getUserId();
        bookingId = getIntent().getLongExtra(EXTRA_BOOKING_ID, -1);

        ((TextView) findViewById(R.id.tvTopTitle)).setText(R.string.booking_detail_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        tvStatusTitle = findViewById(R.id.tvStatusTitle);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        listSteps = findViewById(R.id.listSteps);
        listDetails = findViewById(R.id.listDetails);
        listPrice = findViewById(R.id.listPrice);
        btnNext = findViewById(R.id.btnNext);
        btnCancel = findViewById(R.id.btnCancel);

        findViewById(R.id.kosRow).setOnClickListener(v -> DetailKosActivity.open(this, booking.getKosId(), null));
        findViewById(R.id.btnChat).setOnClickListener(v -> ChatActivity.open(this, booking.getKosId()));
        btnCancel.setOnClickListener(v -> confirmCancel());
    }

    @Override
    protected void onResume() {
        super.onResume();
        db.processOwnerReplies(userId);
        load();
        if (booking != null && booking.isPending()) {
            handler.postDelayed(refresh, REFRESH_MS);
        }
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(refresh);
        super.onPause();
    }

    private void load() {
        booking = db.getBooking(bookingId);
        if (booking == null || booking.getUserId() != userId) {
            finish();
            return;
        }
        kos = db.getKosById(booking.getKosId());

        KosImageHelper.bind(findViewById(R.id.imgKos), booking.getKosId(), booking.getKosColorIndex(), 8);
        ((TextView) findViewById(R.id.tvKosName)).setText(booking.getKosName());
        ((TextView) findViewById(R.id.tvKosArea)).setText(kos == null ? booking.getKosArea()
                : getString(R.string.area_city, kos.getArea(), kos.getCity()));

        bindStatus();
        bindSteps();
        bindDetails();
        bindPrice();
    }

    /** Headline, message and the button for the next step. */
    private void bindStatus() {
        btnNext.setVisibility(View.VISIBLE);
        btnNext.setEnabled(true);
        btnCancel.setVisibility(booking.isCancellable() ? View.VISIBLE : View.GONE);
        if (booking.isPending()) {
            tvStatusTitle.setText(R.string.status_pending);
            tvStatusMessage.setText(R.string.status_pending_message);
            btnNext.setVisibility(View.GONE);
        } else if (booking.isApproved()) {
            tvStatusTitle.setText(R.string.status_approved_title);
            tvStatusMessage.setText(R.string.status_approved_message);
            btnNext.setText(R.string.pay_now);
            btnNext.setOnClickListener(v -> confirmPay());
        } else if (booking.isPaid()) {
            tvStatusTitle.setText(R.string.status_paid_title);
            boolean canMoveIn = FormatUtils.toDbDate(new Date()).compareTo(booking.getStartDate()) >= 0;
            tvStatusMessage.setText(getString(canMoveIn ? R.string.status_paid_message_today
                    : R.string.status_paid_message, FormatUtils.displayDate(booking.getStartDate())));
            btnNext.setText(R.string.check_in);
            btnNext.setEnabled(canMoveIn);
            btnNext.setOnClickListener(v -> checkIn());
        } else if (booking.isActive()) {
            tvStatusTitle.setText(R.string.status_active_title);
            tvStatusMessage.setText(getString(R.string.status_active_message, booking.getKosName()));
            if (db.canReview(userId, booking.getKosId())) {
                btnNext.setText(R.string.write_review);
                btnNext.setOnClickListener(v -> {
                    Intent intent = new Intent(this, ReviewFormActivity.class);
                    intent.putExtra(ReviewFormActivity.EXTRA_KOS_ID, booking.getKosId());
                    startActivity(intent);
                });
            } else {
                btnNext.setVisibility(View.GONE);
            }
        } else {
            tvStatusTitle.setText(R.string.status_cancelled);
            tvStatusMessage.setText(R.string.status_cancelled_message);
            btnNext.setVisibility(View.GONE);
        }
    }

    /** The four steps with the time each one happened; the current one is highlighted. */
    private void bindSteps() {
        listSteps.removeAllViews();
        String[] times = {booking.getCreatedAt(), booking.getApprovedAt(), booking.getPaidAt(), booking.getMovedInAt()};
        int[] titles = {R.string.step_requested, R.string.step_approved, R.string.step_paid, R.string.step_moved_in};
        boolean moveInDay = FormatUtils.toDbDate(new Date()).compareTo(booking.getStartDate()) >= 0;
        int[] waiting = {R.string.step_requested, R.string.step_waiting_owner, R.string.step_waiting_payment,
                moveInDay ? R.string.step_ready_check_in : R.string.step_waiting_move_in};
        int reached = booking.getStep();
        for (int i = 0; i < titles.length; i++) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_step, listSteps, false);
            ImageView icon = row.findViewById(R.id.ivStep);
            TextView title = row.findViewById(R.id.tvStepTitle);
            TextView time = row.findViewById(R.id.tvStepTime);
            boolean done = i <= reached && !booking.isCancelled() || (booking.isCancelled() && !TextUtils.isEmpty(times[i]));
            if (done) {
                icon.setImageResource(R.drawable.ic_status_done);
                icon.setColorFilter(ContextCompat.getColor(this, R.color.success));
                title.setText(titles[i]);
                time.setText(FormatUtils.displayDateTime(times[i]));
            } else if (booking.isCancelled()) {
                icon.setImageResource(R.drawable.ic_status_x);
                icon.setColorFilter(ContextCompat.getColor(this, R.color.text_hint));
                title.setText(titles[i]);
                title.setTextColor(ContextCompat.getColor(this, R.color.text_hint));
                time.setVisibility(View.GONE);
            } else {
                boolean next = i == reached + 1;
                icon.setImageResource(R.drawable.ic_status_wait);
                icon.setColorFilter(ContextCompat.getColor(this, next ? R.color.warning : R.color.text_hint));
                title.setText(next ? waiting[i] : titles[i]);
                title.setTextColor(ContextCompat.getColor(this, next ? R.color.ink : R.color.text_hint));
                time.setVisibility(View.GONE);
            }
            row.findViewById(R.id.stepLine).setVisibility(i == titles.length - 1 ? View.INVISIBLE : View.VISIBLE);
            listSteps.addView(row);
        }
    }

    private void bindDetails() {
        listDetails.removeAllViews();
        addRow(listDetails, getString(R.string.label_start_date), FormatUtils.displayDate(booking.getStartDate()));
        addRow(listDetails, getString(R.string.label_duration), getResources().getQuantityString(
                R.plurals.months, booking.getDurationMonths(), booking.getDurationMonths()));
        addRow(listDetails, getString(R.string.label_payment), booking.getPaymentMethod());
        if (!TextUtils.isEmpty(booking.getNote())) {
            addRow(listDetails, getString(R.string.label_note), booking.getNote());
        }
    }

    /** Rent, discounts and deal from the kos price; the total is the amount saved with the request. */
    private void bindPrice() {
        listPrice.removeAllViews();
        int months = booking.getDurationMonths();
        if (kos != null) {
            long price = kos.getPrice();
            String monthsText = getResources().getQuantityString(R.plurals.months, months, months);
            addRow(listPrice, getString(R.string.summary_rent, FormatUtils.rupiah(price), monthsText),
                    FormatUtils.rupiah(PriceCalculator.subtotal(price, months)));
            long discount = PriceCalculator.discount(price, months);
            if (discount > 0) {
                addRow(listPrice, getString(R.string.summary_discount, PriceCalculator.discountPercent(months)),
                        FormatUtils.rupiah(-discount));
            }
            long subtotalAfterDiscount = PriceCalculator.total(price, months);
            long promo = subtotalAfterDiscount - booking.getTotalPrice();
            if (promo > 0) {
                addRow(listPrice, getString(R.string.summary_promo), FormatUtils.rupiah(-promo));
            }
        }
        View total = addRow(listPrice, getString(R.string.summary_total), FormatUtils.rupiah(booking.getTotalPrice()));
        ((TextView) total.findViewById(R.id.tvPeriodPrice)).setTextAppearance(R.style.TextAppearance_KosKu_Price);
        if (booking.getDeposit() > 0) {
            addRow(listPrice, getString(R.string.summary_deposit), FormatUtils.rupiah(booking.getDeposit()));
        }
    }

    private View addRow(LinearLayout list, String label, String value) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_price_row, list, false);
        ((TextView) row.findViewById(R.id.tvPeriod)).setText(label);
        ((TextView) row.findViewById(R.id.tvPeriodPrice)).setText(value);
        list.addView(row);
        return row;
    }

    /** Simulated payment: a confirmation dialog, then the booking moves to PAID. */
    private void confirmPay() {
        long amount = booking.getTotalPrice() + booking.getDeposit();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.pay_confirm_title)
                .setMessage(getString(R.string.pay_confirm_message, FormatUtils.rupiah(amount),
                        booking.getPaymentMethod()))
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.pay_now, (d, which) -> {
                    if (db.payBooking(booking.getId())) {
                        load();
                        Motion.pop(tvStatusTitle);
                        Snackbar.make(findViewById(R.id.main), R.string.payment_done, Snackbar.LENGTH_SHORT)
                                .setAnchorView(R.id.bottomBar).show();
                    }
                })
                .show();
    }

    private void checkIn() {
        if (db.checkInBooking(booking.getId())) {
            load();
            Motion.pop(tvStatusTitle);
            Snackbar.make(findViewById(R.id.main), R.string.checked_in, Snackbar.LENGTH_SHORT)
                    .setAnchorView(R.id.bottomBar).show();
        }
    }

    private void confirmCancel() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cancel_confirm_title)
                .setMessage(getString(R.string.cancel_confirm_message, booking.getKosName()))
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.yes, (d, which) -> {
                    if (db.cancelBooking(booking.getId(), booking.getKosId())) {
                        handler.removeCallbacks(refresh);
                        load();
                        Snackbar.make(findViewById(R.id.main), R.string.booking_cancelled, Snackbar.LENGTH_SHORT)
                                .setAnchorView(R.id.bottomBar).show();
                    }
                })
                .show();
    }
}
