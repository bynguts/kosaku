package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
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
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosMatcher;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Home: kos recommendations, search, and kos type filter. */
public class MainActivity extends AppCompatActivity implements KosAdapter.OnKosActionListener {

    private TextView tvGreeting, tvAvatar, tvHeroTitle, tvHeroSubtitle, tvResultCount;
    private EditText inputSearch;
    private View btnClearSearch;
    private ChipGroup chipGroupFilter;
    private View emptyView;
    private ImageView ivEmptyIcon;
    private TextView tvEmptyTitle, tvEmptyMessage;
    private MaterialButton btnEmptyAction;

    private DatabaseHelper db;
    private SessionManager session;
    private KosAdapter adapter;

    private User user;
    private List<Kos> allKos = new ArrayList<>();
    private Set<Long> favoriteIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        tvGreeting = findViewById(R.id.tvGreeting);
        tvAvatar = findViewById(R.id.tvAvatar);
        tvHeroTitle = findViewById(R.id.tvHeroTitle);
        tvHeroSubtitle = findViewById(R.id.tvHeroSubtitle);
        tvResultCount = findViewById(R.id.tvResultCount);
        inputSearch = findViewById(R.id.inputSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        emptyView = findViewById(R.id.emptyView);
        ivEmptyIcon = findViewById(R.id.ivEmptyIcon);
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnEmptyAction = findViewById(R.id.btnEmptyAction);

        RecyclerView recyclerKos = findViewById(R.id.recyclerKos);
        recyclerKos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KosAdapter(this);
        recyclerKos.setAdapter(adapter);

        // Navigate to other Activities with Intents
        findViewById(R.id.btnFavorites).setOnClickListener(v ->
                startActivity(new Intent(this, FavoriteActivity.class)));
        findViewById(R.id.btnBookings).setOnClickListener(v ->
                startActivity(new Intent(this, BookingListActivity.class)));
        tvAvatar.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.heroCard).setOnClickListener(v -> chipGroupFilter.check(R.id.chipRecommended));

        inputSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                btnClearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                applyFilter();
            }
        });
        btnClearSearch.setOnClickListener(v -> inputSearch.setText(""));
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> applyFilter());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time Home is shown again (profile / favorites / rooms may have changed)
        user = db.getUserById(session.getUserId());
        if (user == null) {
            session.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }
        allKos = db.getAllKos();
        favoriteIds = db.getFavoriteIds(user.getId());
        bindHeader();
        applyFilter();
    }

    private void bindHeader() {
        tvGreeting.setText(getString(R.string.greeting, user.getFirstName()));
        tvAvatar.setText(user.getInitials());
        int recommendedCount = KosMatcher.recommend(allKos, user).size();
        tvHeroTitle.setText(getString(R.string.hero_title, recommendedCount));
        tvHeroSubtitle.setText(getString(R.string.hero_subtitle,
                user.getArea(), user.getKosType(), FormatUtils.rupiah(user.getMaxBudget())));
    }

    private void applyFilter() {
        if (user == null) {
            return;
        }
        int checkedId = chipGroupFilter.getCheckedChipId();
        String query = inputSearch.getText().toString();

        List<Kos> source = allKos;
        String type = null;
        if (checkedId == R.id.chipRecommended) {
            source = KosMatcher.recommend(allKos, user);
        } else if (checkedId == R.id.chipMale) {
            type = Kos.TYPE_MALE;
        } else if (checkedId == R.id.chipFemale) {
            type = Kos.TYPE_FEMALE;
        } else if (checkedId == R.id.chipMixed) {
            type = Kos.TYPE_MIXED;
        }

        List<Kos> result = KosMatcher.filter(source, query, type);
        adapter.setData(result, favoriteIds, user);
        tvResultCount.setText(getString(R.string.result_count, result.size()));
        updateEmptyState(result.isEmpty(), checkedId == R.id.chipRecommended && query.trim().isEmpty());
    }

    private void updateEmptyState(boolean isEmpty, boolean recommendationMode) {
        emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (!isEmpty) {
            return;
        }
        if (recommendationMode) {
            ivEmptyIcon.setImageResource(R.drawable.ic_home);
            tvEmptyTitle.setText(R.string.empty_recommend_title);
            tvEmptyMessage.setText(R.string.empty_recommend_message);
            btnEmptyAction.setVisibility(View.VISIBLE);
            btnEmptyAction.setText(R.string.edit_preference);
            btnEmptyAction.setOnClickListener(v -> {
                Intent intent = new Intent(this, RegisterActivity.class);
                intent.putExtra(RegisterActivity.EXTRA_EDIT_MODE, true);
                startActivity(intent);
            });
        } else {
            ivEmptyIcon.setImageResource(R.drawable.ic_search);
            tvEmptyTitle.setText(R.string.empty_search_title);
            tvEmptyMessage.setText(R.string.empty_search_message);
            btnEmptyAction.setVisibility(View.GONE);
        }
    }

    @Override
    public void onKosClick(Kos kos) {
        Intent intent = new Intent(this, DetailKosActivity.class);
        intent.putExtra(DetailKosActivity.EXTRA_KOS_ID, kos.getId());
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Kos kos) {
        boolean favorite = db.toggleFavorite(user.getId(), kos.getId());
        if (favorite) {
            favoriteIds.add(kos.getId());
        } else {
            favoriteIds.remove(kos.getId());
        }
        adapter.setFavorite(kos.getId(), favorite);
        Snackbar.make(findViewById(R.id.main),
                favorite ? R.string.favorite_added : R.string.favorite_removed,
                Snackbar.LENGTH_SHORT).show();
    }
}
