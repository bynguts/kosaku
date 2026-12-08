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

    private TextView tvHomeTitle, tvListTitle, tvGreeting, tvPrefSummary, tvResultCount;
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

        // Explicit Intents to the other screens
        findViewById(R.id.btnSearch).setOnClickListener(v -> openSearch());
        findViewById(R.id.btnBrowseAll).setOnClickListener(v -> openSearch());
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
        tvResultCount.setText(getString(R.string.result_count, matches.size()));
        adapter.setData(matches, favoriteIds, user);
        emptyView.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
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
        tvResultCount.setText(getString(R.string.result_count, all.size()));
        adapter.setData(all, favoriteIds, null);
        emptyView.setVisibility(View.GONE);
    }

    private void openSearch() {
        startActivity(new Intent(this, SearchActivity.class));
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
