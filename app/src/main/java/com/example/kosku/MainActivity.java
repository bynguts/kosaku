package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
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
import com.example.kosku.util.KosFilter;
import com.example.kosku.util.KosImageHelper;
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
 * Guest: the most popular kos, with a prompt to sign up for personal matches.
 * Both get promo banners, cities, deals and more carousels.
 */
public class MainActivity extends AppCompatActivity implements KosAdapter.OnKosActionListener {

    /** How many kos the vertical list shows before "See all". */
    private static final int LIST_LIMIT = 3;
    /** Account actions that can wait for a guest to sign in (see SignInPrompt). */
    private static final String ACTION_SAVE = "save";
    private static final String ACTION_MESSAGES = "messages";
    private static final int CAROUSEL_LIMIT = 8;

    private TextView tvHomeTitle, tvListTitle, tvGreeting, tvPrefSummary, tvUnreadBadge;
    private TextView tvNearTitle, tvTopRatedTitle, tvHelperTitle, tvHelperMessage;
    private MaterialButton btnHelper;
    private ImageView ivHelperIcon;
    private KosCardAdapter dealsAdapter, nearAdapter, topRatedAdapter;
    private View emptyView;

    private DatabaseHelper db;
    private SessionManager session;
    private KosAdapter adapter;
    private SignInPrompt signInPrompt;

    private User user;
    private List<Kos> allKos = new ArrayList<>();
    private Set<Long> favoriteIds = new HashSet<>();
    /** What "See all" next to the second and third carousels opens. */
    private KosFilter nearFilter = new KosFilter();
    private KosFilter secondFilter = new KosFilter();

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
        // A guest who signs in to save a kos: it is saved unless that account already saved it
        signInPrompt.register(ACTION_MESSAGES, arg -> startActivity(new Intent(this, InboxActivity.class)));
        signInPrompt.register(ACTION_SAVE, kosId -> {
            if (!db.isFavorite(session.getUserId(), kosId)) {
                toggleFavorite(kosId);
            }
        });

        tvHomeTitle = findViewById(R.id.tvHomeTitle);
        tvListTitle = findViewById(R.id.tvListTitle);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvPrefSummary = findViewById(R.id.tvPrefSummary);
        tvUnreadBadge = findViewById(R.id.tvUnreadBadge);
        emptyView = findViewById(R.id.emptyView);

        RecyclerView recyclerKos = findViewById(R.id.recyclerKos);
        recyclerKos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KosAdapter(this);
        recyclerKos.setAdapter(adapter);

        // Horizontal carousels
        dealsAdapter = new KosCardAdapter(this::onKosClick);
        ((RecyclerView) findViewById(R.id.recyclerDeals)).setAdapter(dealsAdapter);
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

        // Explicit Intents to the other screens (Search gets its filters as an Intent extra)
        findViewById(R.id.searchPill).setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            intent.putExtra(SearchActivity.EXTRA_FOCUS_SEARCH, true);
            openSearch(intent);
        });
        findViewById(R.id.btnMessages).setOnClickListener(v ->
                signInPrompt.run(ACTION_MESSAGES));
        findViewById(R.id.btnBrowseAll).setOnClickListener(v -> openSearch(new KosFilter()));
        findViewById(R.id.tvResultCount).setOnClickListener(v -> {
            KosFilter filter = new KosFilter();
            if (user != null) {
                // The full list of matches: same city, type and budget
                filter.city = user.getCity();
                filter.type = user.getKosType();
                filter.orMixed = true; // a Mixed kos accepts everyone, like the matches on Home
                filter.maxPrice = Math.min(user.getMaxBudget(), KosFilter.PRICE_MAX);
            } else {
                filter.sort = KosFilter.SORT_RATING;
            }
            openSearch(filter);
        });
        findViewById(R.id.btnDealsAll).setOnClickListener(v -> openSearch(dealsFilter()));
        findViewById(R.id.btnNearAll).setOnClickListener(v -> openSearch(nearFilter));
        findViewById(R.id.btnTopRatedAll).setOnClickListener(v -> openSearch(secondFilter));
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

        allKos = db.getAllKos();
        buildBanners();
        buildCityTiles();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time Home is shown again (profile, favorites or rooms may have changed)
        allKos = db.getAllKos();
        user = db.getUserById(session.getUserId());
        dealsAdapter.setData(first(dealsFilter().apply(allKos), CAROUSEL_LIMIT));
        if (user == null) {
            showGuestHome();
        } else {
            showPersonalHome();
        }
        ((TextView) findViewById(R.id.tvBrowseAllMessage)).setText(getString(
                R.string.home_all_message, allKos.size(), db.getCityCounts().size()));
        updateUnreadBadge();
    }

    private void showPersonalHome() {
        db.processOwnerReplies(user.getId());
        tvHomeTitle.setText(R.string.home_title);
        tvListTitle.setText(R.string.home_matches);
        favoriteIds = db.getFavoriteIds(user.getId());
        List<Kos> matches = KosMatcher.recommend(allKos, user);

        tvGreeting.setText(getString(R.string.greeting_home, user.getFirstName()));
        tvPrefSummary.setText(getString(R.string.hero_subtitle,
                user.getCity(), user.getKosType(), FormatUtils.rupiah(user.getMaxBudget())));
        adapter.setData(first(matches, LIST_LIMIT), favoriteIds, user);
        emptyView.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);

        // More in the user's city, best rated first
        nearFilter = new KosFilter();
        nearFilter.city = user.getCity();
        nearFilter.sort = KosFilter.SORT_RATING;
        tvNearTitle.setText(getString(R.string.home_more_in_city, user.getCity()));
        nearAdapter.setData(first(nearFilter.apply(allKos), CAROUSEL_LIMIT));

        secondFilter = new KosFilter();
        secondFilter.sort = KosFilter.SORT_RATING;
        tvTopRatedTitle.setText(R.string.home_top_rated);
        topRatedAdapter.setData(first(secondFilter.apply(allKos), CAROUSEL_LIMIT));

        tvHelperTitle.setText(R.string.promo_compare_title);
        tvHelperMessage.setText(R.string.promo_compare_message);
        btnHelper.setText(R.string.promo_compare_button);
        ivHelperIcon.setImageResource(R.drawable.ic_heart_filled);
        btnHelper.setOnClickListener(v -> findViewById(R.id.navSaved).performClick());
    }

    /** Guests see the most popular kos; there are no preferences to match yet. */
    private void showGuestHome() {
        List<Kos> popular = new ArrayList<>(allKos);
        Collections.sort(popular, (a, b) -> {
            int byRating = Double.compare(b.getRating(), a.getRating());
            return byRating != 0 ? byRating : Integer.compare(b.getReviewCount(), a.getReviewCount());
        });
        favoriteIds = new HashSet<>();

        tvHomeTitle.setText(R.string.home_title_guest);
        tvGreeting.setText(R.string.greeting_guest);
        tvPrefSummary.setText(R.string.guest_pref_strip);
        tvListTitle.setText(R.string.home_popular);
        adapter.setData(first(popular, LIST_LIMIT), favoriteIds, null);
        emptyView.setVisibility(View.GONE);

        // Second carousel: top rated after the three above; third: cheapest first
        nearFilter = new KosFilter();
        nearFilter.sort = KosFilter.SORT_RATING;
        tvNearTitle.setText(R.string.home_top_rated);
        nearAdapter.setData(first(popular.subList(Math.min(LIST_LIMIT, popular.size()), popular.size()),
                CAROUSEL_LIMIT));

        secondFilter = new KosFilter();
        secondFilter.sort = KosFilter.SORT_PRICE_LOW;
        secondFilter.availableOnly = true;
        tvTopRatedTitle.setText(R.string.home_budget_picks);
        topRatedAdapter.setData(first(secondFilter.apply(allKos), CAROUSEL_LIMIT));

        tvHelperTitle.setText(R.string.promo_signup_title);
        tvHelperMessage.setText(R.string.promo_signup_message);
        btnHelper.setText(R.string.promo_signup_button);
        ivHelperIcon.setImageResource(R.drawable.ic_nav_profile);
        btnHelper.setOnClickListener(v -> signInPrompt.signIn());
    }

    private void updateUnreadBadge() {
        int unread = user == null ? 0 : db.countUnreadMessages(user.getId());
        tvUnreadBadge.setVisibility(unread > 0 ? View.VISIBLE : View.GONE);
        tvUnreadBadge.setText(unread > 9 ? "9+" : String.valueOf(unread));
        findViewById(R.id.btnMessages).setContentDescription(unread > 0
                ? getResources().getQuantityString(R.plurals.cd_messages_unread, unread, unread)
                : getString(R.string.messages_title));
    }

    private static KosFilter dealsFilter() {
        KosFilter filter = new KosFilter();
        filter.promoOnly = true;
        filter.availableOnly = true;
        return filter;
    }

    /** Three promo banners; each opens Search with the matching filter. */
    private void buildBanners() {
        int deals = dealsFilter().apply(allKos).size();
        long biggestDeal = 0;
        for (Kos kos : allKos) {
            biggestDeal = Math.max(biggestDeal, kos.getPromoDiscount());
        }
        ViewGroup row = findViewById(R.id.bannerRow);
        addBanner(row, R.drawable.bg_banner_blue, R.drawable.kos_13,
                getString(R.string.banner_deal_tag),
                getString(R.string.banner_deal_title, FormatUtils.rupiahShort(biggestDeal)),
                getResources().getQuantityString(R.plurals.banner_deal_action, deals, deals),
                dealsFilter());

        KosFilter yearly = new KosFilter();
        yearly.sort = KosFilter.SORT_RATING;
        addBanner(row, R.drawable.bg_banner_plum, R.drawable.kos_14,
                getString(R.string.banner_long_tag), getString(R.string.promo_long_title),
                getString(R.string.banner_long_action), yearly);

        KosFilter bandung = new KosFilter();
        bandung.city = "Bandung";
        addBanner(row, R.drawable.bg_banner_forest, R.drawable.kos_22,
                getString(R.string.banner_city_tag), getString(R.string.banner_city_title),
                getString(R.string.banner_city_action), bandung);
    }

    private void addBanner(ViewGroup row, @DrawableRes int background, @DrawableRes int photo,
                           String tag, String title, String action, KosFilter filter) {
        View banner = LayoutInflater.from(this).inflate(R.layout.item_promo_banner, row, false);
        banner.setBackgroundResource(background);
        ((ImageView) banner.findViewById(R.id.imgBanner)).setImageResource(photo);
        ((TextView) banner.findViewById(R.id.tvBannerTag)).setText(tag);
        ((TextView) banner.findViewById(R.id.tvBannerTitle)).setText(title);
        ((TextView) banner.findViewById(R.id.tvBannerAction)).setText(action);
        banner.setContentDescription(title);
        banner.setOnClickListener(v -> openSearch(filter));
        row.addView(banner);
    }

    /** One photo tile per city, with how many kos it has. */
    private void buildCityTiles() {
        ViewGroup tiles = findViewById(R.id.cityTiles);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String[] city : db.getCityCounts()) {
            View tile = inflater.inflate(R.layout.item_area_tile, tiles, false);
            int count = Integer.parseInt(city[1]);
            ((TextView) tile.findViewById(R.id.tvArea)).setText(city[0]);
            ((TextView) tile.findViewById(R.id.tvAreaCount)).setText(
                    getResources().getQuantityString(R.plurals.kos_count, count, count));
            KosImageHelper.bind(tile.findViewById(R.id.imgArea), Long.parseLong(city[2]), 0, 16);
            tile.setContentDescription(city[0]);
            tile.setOnClickListener(v -> {
                KosFilter filter = new KosFilter();
                filter.city = city[0];
                openSearch(filter);
            });
            tiles.addView(tile);
        }
    }

    private void bindBudgetTile(int tileId, long maxPrice) {
        findViewById(tileId).setOnClickListener(v -> {
            KosFilter filter = new KosFilter();
            filter.maxPrice = maxPrice;
            filter.sort = KosFilter.SORT_PRICE_LOW;
            openSearch(filter);
        });
    }

    private static List<Kos> first(List<Kos> list, int limit) {
        return new ArrayList<>(list.subList(0, Math.min(limit, list.size())));
    }

    private void openSearch(KosFilter filter) {
        Intent intent = new Intent(this, SearchActivity.class);
        intent.putExtra(SearchActivity.EXTRA_FILTER, filter);
        openSearch(intent);
    }

    private void openSearch(Intent intent) {
        startActivity(intent);
        overridePendingTransition(R.anim.nav_fade_in, R.anim.nav_hold);
    }

    private void openEditPreferences() {
        Intent intent = new Intent(this, RegisterActivity.class);
        intent.putExtra(RegisterActivity.EXTRA_EDIT_MODE, true);
        startActivity(intent);
    }

    @Override
    public void onKosClick(Kos kos, View photo) {
        // Explicit Intent with the kos id; the tapped photo flies into the detail screen
        DetailKosActivity.open(this, kos.getId(), photo);
    }

    @Override
    public void onFavoriteClick(Kos kos) {
        if (signInPrompt.isSignedIn()) {
            toggleFavorite(kos);
        } else {
            // A guest signs in first; the kos is then saved (unless that account already saved it)
            signInPrompt.run(ACTION_SAVE, kos.getId());
        }
    }

    private void toggleFavorite(Kos kos) {
        toggleFavorite(kos.getId());
    }

    private void toggleFavorite(long kosId) {
        boolean favorite = db.toggleFavorite(session.getUserId(), kosId);
        if (favorite) {
            favoriteIds.add(kosId);
        } else {
            favoriteIds.remove(kosId);
        }
        adapter.setFavorite(kosId, favorite);
        Snackbar.make(findViewById(R.id.main),
                favorite ? R.string.favorite_added : R.string.favorite_removed,
                Snackbar.LENGTH_SHORT).setAnchorView(R.id.bottomNav).show();
    }
}
