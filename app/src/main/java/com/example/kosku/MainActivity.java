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

import com.example.kosku.adapter.KosAdapter;
import com.example.kosku.adapter.KosCardAdapter;
import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.Kos;
import com.example.kosku.model.User;
import com.example.kosku.util.BottomNav;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosMatcher;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Home. Signed in: "For you", the kos that match the preferences from the sign-up form.
 * Guest: every kos, best rated first, with a prompt to sign up for personal matches.
 */
public class MainActivity extends AppCompatActivity implements KosAdapter.OnKosActionListener {

    /** How many kos the vertical list shows before "See all". */
    private static final int LIST_LIMIT = 3;
    private static final int CAROUSEL_LIMIT = 8;

    private TextView tvHomeTitle, tvListTitle, tvGreeting, tvPrefSummary, tvResultCount;
    private TextView tvNearTitle, tvTopRatedTitle, tvHelperTitle, tvHelperMessage;
    private MaterialButton btnHelper;
    private ImageView ivHelperIcon;
    private KosCardAdapter nearAdapter, topRatedAdapter;
    private int secondSort = SearchActivity.SORT_RATING;
    private View emptyView;

    private DatabaseHelper db;
    private SessionManager session;
    private KosAdapter adapter;
    private SignInPrompt signInPrompt;

    private User user;
    private Set<Long> favoriteIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });
        BottomNav.setup(this, BottomNav.HOME, findViewById(R.id.scrollContent));

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        signInPrompt = new SignInPrompt(this);

        tvHomeTitle = findViewById(R.id.tvHomeTitle);
        tvListTitle = findViewById(R.id.tvListTitle);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvPrefSummary = findViewById(R.id.tvPrefSummary);
        tvResultCount = findViewById(R.id.tvResultCount);
        emptyView = findViewById(R.id.emptyView);

        RecyclerView recyclerKos = findViewById(R.id.recyclerKos);
        recyclerKos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KosAdapter(this);
        recyclerKos.setAdapter(adapter);

        // Horizontal carousels
        nearAdapter = new KosCardAdapter(this::onKosClick);
        ((RecyclerView) findViewById(R.id.recyclerNear)).setAdapter(nearAdapter);
        topRatedAdapter = new KosCardAdapter(this::onKosClick);
        ((RecyclerView) findViewById(R.id.recyclerTopRated)).setAdapter(topRatedAdapter);
        tvNearTitle = findViewById(R.id.tvNearTitle);
        tvTopRatedTitle = findViewById(R.id.tvTopRatedTitle);
        tvHelperTitle = findViewById(R.id.tvHelperTitle);
        tvHelperMessage = findViewById(R.id.tvHelperMessage);
        btnHelper = findViewById(R.id.btnHelper);
        ivHelperIcon = findViewById(R.id.ivHelperIcon);

        // Explicit Intents to the other screens (Search gets its filters as Intent extras)
        findViewById(R.id.btnSearch).setOnClickListener(v -> openSearch(null));
        findViewById(R.id.btnBrowseAll).setOnClickListener(v -> openSearch(null));
        tvResultCount.setOnClickListener(v -> openSearch(null));
        findViewById(R.id.btnPromoLong).setOnClickListener(v -> openSearch(null));
        findViewById(R.id.btnNearAll).setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            intent.putExtra(SearchActivity.EXTRA_SORT, SearchActivity.SORT_DISTANCE);
            if (user != null) {
                intent.putExtra(SearchActivity.EXTRA_AREA, user.getArea());
            }
            openSearch(intent);
        });
        findViewById(R.id.btnTopRatedAll).setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            intent.putExtra(SearchActivity.EXTRA_SORT, secondSort);
            openSearch(intent);
        });
        bindBudgetTile(R.id.tileBudget1, 1_000_000);
        bindBudgetTile(R.id.tileBudget2, 1_500_000);
        bindBudgetTile(R.id.tileBudget3, 2_000_000);
        findViewById(R.id.prefStrip).setOnClickListener(v -> {
            if (user == null) {
                signInPrompt.signIn();
            } else {
                openEditPreferences();
            }
        });

        ((ImageView) findViewById(R.id.ivEmptyIcon)).setImageResource(R.drawable.ic_nav_home);
        ((TextView) findViewById(R.id.tvEmptyTitle)).setText(R.string.empty_recommend_title);
        ((TextView) findViewById(R.id.tvEmptyMessage)).setText(R.string.empty_recommend_message);
        MaterialButton btnEmptyAction = findViewById(R.id.btnEmptyAction);
        btnEmptyAction.setVisibility(View.VISIBLE);
        btnEmptyAction.setText(R.string.edit_preference);
        btnEmptyAction.setOnClickListener(v -> openEditPreferences());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time Home is shown again (profile, favorites or rooms may have changed)
        user = db.getUserById(session.getUserId());
        if (user == null) {
            showGuestHome();
            return;
        }
        tvHomeTitle.setText(R.string.home_title);
        tvListTitle.setText(R.string.home_matches);
        favoriteIds = db.getFavoriteIds(user.getId());
        List<Kos> matches = KosMatcher.recommend(db.getAllKos(), user);

        tvGreeting.setText(getString(R.string.greeting_home, user.getFirstName()));
        tvPrefSummary.setText(getString(R.string.hero_subtitle,
                user.getArea(), user.getKosType(), FormatUtils.rupiah(user.getMaxBudget())));
        tvResultCount.setText(R.string.see_all);
        adapter.setData(first(matches, LIST_LIMIT), favoriteIds, user);
        emptyView.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);

        // Near your campus: kos in the user's area, closest first
        List<Kos> all = db.getAllKos();
        List<Kos> near = new ArrayList<>();
        for (Kos kos : all) {
            if (kos.getArea().equals(user.getArea())) {
                near.add(kos);
            }
        }
        tvNearTitle.setText(R.string.home_near_title);
        bindCarousels(near.isEmpty() ? all : near, all);

        tvHelperTitle.setText(R.string.promo_compare_title);
        tvHelperMessage.setText(R.string.promo_compare_message);
        btnHelper.setText(R.string.promo_compare_button);
        ivHelperIcon.setImageResource(R.drawable.ic_heart_filled);
        btnHelper.setOnClickListener(v -> findViewById(R.id.navSaved).performClick());
    }

    /** Guests see every kos, best rated first; there are no preferences to match yet. */
    private void showGuestHome() {
        List<Kos> all = new ArrayList<>(db.getAllKos());
        Collections.sort(all, (a, b) -> Double.compare(b.getRating(), a.getRating()));
        favoriteIds = new HashSet<>();

        tvHomeTitle.setText(R.string.home_title_guest);
        tvGreeting.setText(R.string.greeting_guest);
        tvPrefSummary.setText(R.string.guest_pref_strip);
        tvListTitle.setText(R.string.home_popular);
        tvResultCount.setText(R.string.see_all);
        adapter.setData(first(all, LIST_LIMIT), favoriteIds, null);
        emptyView.setVisibility(View.GONE);

        tvNearTitle.setText(R.string.home_near_title_guest);
        bindCarousels(all, all);

        tvHelperTitle.setText(R.string.promo_signup_title);
        tvHelperMessage.setText(R.string.promo_signup_message);
        btnHelper.setText(R.string.promo_signup_button);
        ivHelperIcon.setImageResource(R.drawable.ic_nav_profile);
        btnHelper.setOnClickListener(v -> signInPrompt.signIn());
    }

    /**
     * First carousel: closest kos. Second carousel: best rated for signed-in users,
     * cheapest for guests (their list above is already sorted by rating).
     */
    private void bindCarousels(List<Kos> nearSource, List<Kos> all) {
        List<Kos> near = new ArrayList<>(nearSource);
        Collections.sort(near, (a, b) -> Integer.compare(a.getDistanceMeters(), b.getDistanceMeters()));
        nearAdapter.setData(first(near, CAROUSEL_LIMIT));

        List<Kos> second = new ArrayList<>(all);
        if (user == null) {
            tvTopRatedTitle.setText(R.string.home_budget_picks);
            secondSort = SearchActivity.SORT_PRICE;
            Collections.sort(second, (a, b) -> Long.compare(a.getPrice(), b.getPrice()));
        } else {
            tvTopRatedTitle.setText(R.string.home_top_rated);
            secondSort = SearchActivity.SORT_RATING;
            Collections.sort(second, (a, b) -> Double.compare(b.getRating(), a.getRating()));
        }
        topRatedAdapter.setData(first(second, CAROUSEL_LIMIT));
    }

    private void bindBudgetTile(int tileId, long maxPrice) {
        findViewById(tileId).setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            intent.putExtra(SearchActivity.EXTRA_MAX_PRICE, maxPrice);
            intent.putExtra(SearchActivity.EXTRA_SORT, SearchActivity.SORT_PRICE);
            openSearch(intent);
        });
    }

    private static List<Kos> first(List<Kos> list, int limit) {
        return new ArrayList<>(list.subList(0, Math.min(limit, list.size())));
    }

    /** Opens Search, optionally with filters already set (null = no filters). */
    private void openSearch(Intent intent) {
        startActivity(intent != null ? intent : new Intent(this, SearchActivity.class));
        overridePendingTransition(R.anim.nav_fade_in, R.anim.nav_hold);
    }

    private void openEditPreferences() {
        Intent intent = new Intent(this, RegisterActivity.class);
        intent.putExtra(RegisterActivity.EXTRA_EDIT_MODE, true);
        startActivity(intent);
    }

    @Override
    public void onKosClick(Kos kos) {
        Intent intent = new Intent(this, DetailKosActivity.class);
        intent.putExtra(DetailKosActivity.EXTRA_KOS_ID, kos.getId());
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Kos kos) {
        if (signInPrompt.isSignedIn()) {
            toggleFavorite(kos);
        } else {
            // A guest signs in first; the kos is then saved (unless that account already saved it)
            signInPrompt.run(() -> {
                if (!db.isFavorite(session.getUserId(), kos.getId())) {
                    toggleFavorite(kos);
                }
            });
        }
    }

    private void toggleFavorite(Kos kos) {
        boolean favorite = db.toggleFavorite(session.getUserId(), kos.getId());
        if (favorite) {
            favoriteIds.add(kos.getId());
        } else {
            favoriteIds.remove(kos.getId());
        }
        adapter.setFavorite(kos.getId(), favorite);
        Snackbar.make(findViewById(R.id.main),
                favorite ? R.string.favorite_added : R.string.favorite_removed,
                Snackbar.LENGTH_SHORT).setAnchorView(R.id.bottomNav).show();
    }
}
