package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.example.kosku.adapter.SurveyAdapter;
import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.Booking;
import com.example.kosku.model.Survey;
import com.example.kosku.util.BottomNav;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * The user's rental requests and visits, in two tabs. While something is waiting for the
 * owner, the screen checks every few seconds and shows the owner's answer when it comes.
 */
public class BookingListActivity extends AppCompatActivity
        implements BookingAdapter.OnBookingActionListener, SurveyAdapter.OnSurveyActionListener {

    /** Optional: which tab to open (TAB_RENTALS or TAB_VISITS). */
    public static final String EXTRA_TAB = "extra_tab";
    public static final int TAB_RENTALS = 0;
    public static final int TAB_VISITS = 1;
    private static final long REFRESH_MS = 5000;

    private DatabaseHelper db;
    private SessionManager session;
    private SignInPrompt signInPrompt;
    private BookingAdapter bookingAdapter;
    private SurveyAdapter surveyAdapter;
    private RecyclerView recyclerView;
    private TabLayout tabs;
    private View emptyView;
    private TextView tvSubtitle, tvEmptyTitle, tvEmptyMessage;
    private ImageView ivEmptyIcon;
    private MaterialButton btnEmptyAction;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refresh = new Runnable() {
        @Override
        public void run() {
            int answered = db.processOwnerReplies(session.getUserId());
            if (answered > 0) {
                load();
                Snackbar.make(findViewById(R.id.main), R.string.owner_answered, Snackbar.LENGTH_LONG)
                        .setAnchorView(R.id.bottomNav).show();
            }
            scheduleRefresh();
        }
    };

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

        recyclerView = findViewById(R.id.recyclerView);
        BottomNav.setup(this, BottomNav.BOOKINGS, recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookingAdapter = new BookingAdapter(this);
        surveyAdapter = new SurveyAdapter(this);

        tabs = findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText(R.string.tab_rentals));
        tabs.addTab(tabs.newTab().setText(R.string.tab_visits));
        int startTab = savedInstanceState != null
                ? savedInstanceState.getInt(EXTRA_TAB) : getIntent().getIntExtra(EXTRA_TAB, TAB_RENTALS);
        TabLayout.Tab tab = tabs.getTabAt(startTab);
        if (tab != null) {
            tab.select();
        }
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { load(); }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });

        emptyView = findViewById(R.id.emptyView);
        ivEmptyIcon = findViewById(R.id.ivEmptyIcon);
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
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        TabLayout.Tab tab = tabs.getTabAt(intent.getIntExtra(EXTRA_TAB, TAB_RENTALS));
        if (tab != null) {
            tab.select();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (signInPrompt.isSignedIn()) {
            db.processOwnerReplies(session.getUserId());
        }
        load();
        scheduleRefresh();
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(refresh);
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(EXTRA_TAB, tabs.getSelectedTabPosition());
    }

    private boolean showingVisits() {
        return tabs.getSelectedTabPosition() == TAB_VISITS;
    }

    private void load() {
        if (!signInPrompt.isSignedIn()) {
            // Guest: no bookings without an account, invite them to sign in
            tabs.setVisibility(View.GONE);
            recyclerView.setAdapter(bookingAdapter);
            bookingAdapter.setData(new ArrayList<>());
            tvSubtitle.setVisibility(View.GONE);
            ivEmptyIcon.setImageResource(R.drawable.ic_nav_bookings);
            tvEmptyTitle.setText(R.string.guest_bookings_title);
            tvEmptyMessage.setText(R.string.guest_bookings_message);
            btnEmptyAction.setText(R.string.sign_in);
            emptyView.setVisibility(View.VISIBLE);
            return;
        }
        tabs.setVisibility(View.VISIBLE);
        tvSubtitle.setVisibility(View.VISIBLE);
        btnEmptyAction.setText(R.string.explore_kos);
        boolean empty;
        if (showingVisits()) {
            tvSubtitle.setText(R.string.visits_subtitle);
            ivEmptyIcon.setImageResource(R.drawable.ic_survey);
            tvEmptyTitle.setText(R.string.empty_visit_title);
            tvEmptyMessage.setText(R.string.empty_visit_message);
            List<Survey> surveys = db.getSurveys(session.getUserId());
            if (recyclerView.getAdapter() != surveyAdapter) {
                recyclerView.setAdapter(surveyAdapter);
            }
            surveyAdapter.setData(surveys);
            empty = surveys.isEmpty();
        } else {
            tvSubtitle.setText(R.string.bookings_subtitle);
            ivEmptyIcon.setImageResource(R.drawable.ic_nav_bookings);
            tvEmptyTitle.setText(R.string.empty_booking_title);
            tvEmptyMessage.setText(R.string.empty_booking_message);
            List<Booking> bookings = db.getBookings(session.getUserId());
            if (recyclerView.getAdapter() != bookingAdapter) {
                recyclerView.setAdapter(bookingAdapter);
            }
            bookingAdapter.setData(bookings);
            empty = bookings.isEmpty();
        }
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    /** Keep checking for the owner's answer only while something is waiting for it. */
    private void scheduleRefresh() {
        handler.removeCallbacks(refresh);
        if (!signInPrompt.isSignedIn()) {
            return;
        }
        boolean waiting = false;
        for (Booking booking : db.getBookings(session.getUserId())) {
            if (booking.isPending()) {
                waiting = true;
                break;
            }
        }
        if (!waiting) {
            for (Survey survey : db.getSurveys(session.getUserId())) {
                if (!survey.isCancelled() && !survey.isConfirmed()) {
                    waiting = true;
                    break;
                }
            }
        }
        if (waiting) {
            handler.postDelayed(refresh, REFRESH_MS);
        }
    }

    private void openSearch() {
        startActivity(new Intent(this, SearchActivity.class));
        finish();
        overridePendingTransition(R.anim.nav_fade_in, R.anim.nav_hold);
    }

    @Override
    public void onBookingClick(Booking booking) {
        // Explicit Intent with the booking id
        Intent intent = new Intent(this, BookingDetailActivity.class);
        intent.putExtra(BookingDetailActivity.EXTRA_BOOKING_ID, booking.getId());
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
                        load();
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
                        load();
                        Snackbar.make(findViewById(R.id.main), R.string.booking_deleted,
                                Snackbar.LENGTH_SHORT).setAnchorView(R.id.bottomNav).show();
                    }
                })
                .show();
    }

    @Override
    public void onSurveyClick(Survey survey) {
        DetailKosActivity.open(this, survey.getKosId(), null);
    }

    @Override
    public void onCancelSurvey(Survey survey) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cancel_visit_title)
                .setMessage(getString(R.string.cancel_visit_message, survey.getKosName()))
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.yes, (d, which) -> {
                    if (db.cancelSurvey(survey.getId())) {
                        load();
                        Snackbar.make(findViewById(R.id.main), R.string.visit_cancelled,
                                Snackbar.LENGTH_SHORT).setAnchorView(R.id.bottomNav).show();
                    }
                })
                .show();
    }
}
