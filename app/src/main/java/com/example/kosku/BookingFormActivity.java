package com.example.kosku;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

/** Rental request form (second form: date, duration SeekBar, payment RadioButtons). */
public class BookingFormActivity extends AppCompatActivity {

    public static final String EXTRA_KOS_ID = "extra_kos_id";
    private static final String STATE_SELECTED_DATE = "state_selected_date";
    private static final String STATE_SENT_BOOKING = "state_sent_booking";

    private TextInputLayout layoutStartDate;
    private TextInputEditText inputStartDate, inputNote;
    private SeekBar seekDuration;
    private RadioGroup radioGroupPayment;
    private TextView tvDurationValue, tvPaymentError;
    private TextView tvSubtotalLabel, tvSubtotal, tvDiscountLabel, tvDiscount, tvTotal;
    private long shownTotal = -1;
    private View rowDiscount, rowPromo;
    private TextView tvPromo;

    private DatabaseHelper db;
    private long userId;
    private Kos kos;
    private String selectedDate; // format yyyy-MM-dd
    private DatePickerDialog datePickerDialog;
    private AlertDialog successDialog;
    /** The request sent from this screen, so the success dialog survives a rotation. */
    private long sentBookingId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_booking_form);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        userId = new SessionManager(this).getUserId();
        kos = db.getKosById(getIntent().getLongExtra(EXTRA_KOS_ID, -1));
        // Only reachable after signing in (Detail asks guests to sign in first)
        if (kos == null || userId == -1) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvTopTitle)).setText(R.string.booking_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Summary of the selected kos
        KosImageHelper.bind(findViewById(R.id.imgKos), kos.getId(), kos.getColorIndex(), 8);
        ((TextView) findViewById(R.id.tvKosName)).setText(kos.getName());
        ((TextView) findViewById(R.id.tvKosArea)).setText(
                getString(R.string.kos_type_area, kos.getType(),
                        getString(R.string.area_city, kos.getArea(), kos.getCity())));
        ((TextView) findViewById(R.id.tvKosPrice)).setText(
                getString(R.string.price_per_month, FormatUtils.rupiah(kos.getPrice())));

        layoutStartDate = findViewById(R.id.layoutStartDate);
        inputStartDate = findViewById(R.id.inputStartDate);
        inputNote = findViewById(R.id.inputNote);
        seekDuration = findViewById(R.id.seekDuration);
        radioGroupPayment = findViewById(R.id.radioGroupPayment);
        tvDurationValue = findViewById(R.id.tvDurationValue);
        tvPaymentError = findViewById(R.id.tvPaymentError);
        tvSubtotalLabel = findViewById(R.id.tvSubtotalLabel);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDiscountLabel = findViewById(R.id.tvDiscountLabel);
        tvDiscount = findViewById(R.id.tvDiscount);
        tvTotal = findViewById(R.id.tvTotal);
        rowDiscount = findViewById(R.id.rowDiscount);
        rowPromo = findViewById(R.id.rowPromo);
        tvPromo = findViewById(R.id.tvPromo);
        TextView tvDepositNote = findViewById(R.id.tvDepositNote);
        if (kos.getDeposit() > 0) {
            tvDepositNote.setVisibility(View.VISIBLE);
            tvDepositNote.setText(getString(R.string.deposit_note, FormatUtils.rupiah(kos.getDeposit())));
        }

        inputStartDate.setOnClickListener(v -> showDatePicker());
        layoutStartDate.setEndIconOnClickListener(v -> showDatePicker());

        seekDuration.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateSummary();
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        radioGroupPayment.setOnCheckedChangeListener((group, checkedId) ->
                tvPaymentError.setVisibility(View.GONE));

        // Restore the chosen date when the screen rotates (the Activity is recreated)
        if (savedInstanceState != null) {
            selectedDate = savedInstanceState.getString(STATE_SELECTED_DATE);
            sentBookingId = savedInstanceState.getLong(STATE_SENT_BOOKING, -1);
        }

        findViewById(R.id.btnSubmit).setOnClickListener(v -> submit());
        updateSummary();
        if (sentBookingId != -1) {
            showSuccess(sentBookingId);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_SELECTED_DATE, selectedDate);
        outState.putLong(STATE_SENT_BOOKING, sentBookingId);
    }

    @Override
    protected void onDestroy() {
        // Dismiss dialogs so they do not leak (WindowLeaked) when the Activity is destroyed
        if (datePickerDialog != null) datePickerDialog.dismiss();
        if (successDialog != null) successDialog.dismiss();
        super.onDestroy();
    }

    /** The SeekBar starts at 0, so duration = progress + 1 (1–12 months). */
    private int getMonths() {
        return seekDuration.getProgress() + 1;
    }

    private void updateSummary() {
        int months = getMonths();
        long price = kos.getPrice();
        String monthsText = getResources().getQuantityString(R.plurals.months, months, months);
        tvDurationValue.setText(monthsText);
        tvSubtotalLabel.setText(getString(R.string.summary_rent, FormatUtils.rupiah(price), monthsText));
        tvSubtotal.setText(FormatUtils.rupiah(PriceCalculator.subtotal(price, months)));

        int discountPercent = PriceCalculator.discountPercent(months);
        rowDiscount.setVisibility(discountPercent > 0 ? View.VISIBLE : View.GONE);
        tvDiscountLabel.setText(getString(R.string.summary_discount, discountPercent));
        tvDiscount.setText(FormatUtils.rupiah(-PriceCalculator.discount(price, months)));
        // The first-month deal, if the kos has one
        long promo = PriceCalculator.promo(price, kos.getPromoDiscount());
        rowPromo.setVisibility(promo > 0 ? View.VISIBLE : View.GONE);
        tvPromo.setText(FormatUtils.rupiah(-promo));
        // The total counts up or down to the new amount so the change is easy to follow
        long total = PriceCalculator.total(price, months, kos.getPromoDiscount());
        Motion.countTo(tvTotal, shownTotal < 0 ? total : shownTotal, total, FormatUtils::rupiah);
        shownTotal = total;
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        datePickerDialog = new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, day);
            selectedDate = FormatUtils.toDbDate(picked.getTime());
            inputStartDate.setText(FormatUtils.displayDate(selectedDate));
            layoutStartDate.setError(null);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        // Past dates cannot be selected
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void submit() {
        if (sentBookingId != -1) {
            showSuccess(sentBookingId); // already sent (double tap)
            return;
        }
        boolean valid = true;
        if (selectedDate == null) {
            layoutStartDate.setError(getString(R.string.error_start_date));
            valid = false;
        } else if (selectedDate.compareTo(FormatUtils.toDbDate(new java.util.Date())) < 0) {
            // Picked earlier and the day has passed since (yyyy-MM-dd sorts like a date)
            layoutStartDate.setError(getString(R.string.error_start_date_past));
            valid = false;
        }
        int paymentId = radioGroupPayment.getCheckedRadioButtonId();
        if (paymentId == -1) {
            tvPaymentError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (!valid) {
            return;
        }
        if (db.hasOpenBooking(userId, kos.getId())) {
            Toast.makeText(this, R.string.error_active_booking, Toast.LENGTH_SHORT).show();
            return;
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setKosId(kos.getId());
        booking.setStartDate(selectedDate);
        booking.setDurationMonths(getMonths());
        booking.setPaymentMethod(((RadioButton) findViewById(paymentId)).getText().toString());
        booking.setNote(inputNote.getText() == null ? "" : inputNote.getText().toString().trim());
        booking.setTotalPrice(PriceCalculator.total(kos.getPrice(), getMonths(), kos.getPromoDiscount()));
        booking.setDeposit(kos.getDeposit());

        long bookingId = db.createBooking(booking);
        if (bookingId == -1) {
            Kos latest = db.getKosById(kos.getId());
            Toast.makeText(this, latest == null || latest.isFull()
                    ? R.string.kos_full_message : R.string.error_generic, Toast.LENGTH_SHORT).show();
            return;
        }
        sentBookingId = bookingId;
        showSuccess(bookingId);
    }

    private void showSuccess(long bookingId) {
        if (successDialog != null && successDialog.isShowing()) {
            return;
        }
        View successView = getLayoutInflater().inflate(R.layout.dialog_success, null);
        successDialog = new MaterialAlertDialogBuilder(this)
                .setView(successView)
                .setCancelable(false)
                .setPositiveButton(R.string.see_request, (d, which) -> {
                    Intent intent = new Intent(this, BookingDetailActivity.class);
                    intent.putExtra(BookingDetailActivity.EXTRA_BOOKING_ID, bookingId);
                    startActivity(intent);
                    finish();
                })
                .show();
        // The check mark draws itself once the dialog is on screen
        Drawable check = ((ImageView) successView.findViewById(R.id.ivSuccess)).getDrawable();
        if (check instanceof Animatable) {
            ((Animatable) check).start();
        }
    }
}
