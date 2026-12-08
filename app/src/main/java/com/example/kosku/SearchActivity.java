package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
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
import com.example.kosku.util.KosMatcher;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Search: every kos, with a keyword search, a kos type filter, and budget / area toggles. */
public class SearchActivity extends AppCompatActivity implements KosAdapter.OnKosActionListener {

    private EditText inputSearch;
    private View btnClearSearch, emptyView;
    private ChipGroup chipGroupFilter;
    private Chip chipBudget, chipMyArea;
    private TextView tvResultCount;

    private DatabaseHelper db;
    private SessionManager session;
    private SignInPrompt signInPrompt;
    private KosAdapter adapter;
    private User user;
    private List<Kos> allKos = new ArrayList<>();
    private Set<Long> favoriteIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_search);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });

        RecyclerView recyclerKos = findViewById(R.id.recyclerKos);
        BottomNav.setup(this, BottomNav.SEARCH, recyclerKos);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        signInPrompt = new SignInPrompt(this);
        inputSearch = findViewById(R.id.inputSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        chipBudget = findViewById(R.id.chipBudget);
        chipMyArea = findViewById(R.id.chipMyArea);
        tvResultCount = findViewById(R.id.tvResultCount);
        emptyView = findViewById(R.id.emptyView);
        ((TextView) findViewById(R.id.tvEmptyTitle)).setText(R.string.empty_search_title);
        ((TextView) findViewById(R.id.tvEmptyMessage)).setText(R.string.empty_search_message);

        recyclerKos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KosAdapter(this);
        recyclerKos.setAdapter(adapter);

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
        chipBudget.setOnCheckedChangeListener((button, checked) -> applyFilter());
        chipMyArea.setOnCheckedChangeListener((button, checked) -> applyFilter());
    }

    @Override
    protected void onResume() {
        super.onResume();
        user = db.getUserById(session.getUserId());
        allKos = db.getAllKos();
        favoriteIds = user == null ? new HashSet<>() : db.getFavoriteIds(user.getId());

        // "Within budget" and "My area" come from the user's preferences, so guests don't get them
        int personal = user == null ? View.GONE : View.VISIBLE;
        findViewById(R.id.chipDivider).setVisibility(personal);
        findViewById(R.id.chipGroupPersonal).setVisibility(personal);
        if (user == null) {
            chipBudget.setChecked(false);
            chipMyArea.setChecked(false);
        }
        applyFilter();
    }

    private void applyFilter() {
        String type = null;
        int checkedId = chipGroupFilter.getCheckedChipId();
        if (checkedId == R.id.chipMale) {
            type = Kos.TYPE_MALE;
        } else if (checkedId == R.id.chipFemale) {
            type = Kos.TYPE_FEMALE;
        } else if (checkedId == R.id.chipMixed) {
            type = Kos.TYPE_MIXED;
        }

        List<Kos> result = new ArrayList<>();
        for (Kos kos : KosMatcher.filter(allKos, inputSearch.getText().toString(), type)) {
            if (chipBudget.isChecked() && !KosMatcher.isWithinBudget(kos, user)) {
                continue;
            }
            if (chipMyArea.isChecked() && !kos.getArea().equals(user.getArea())) {
                continue;
            }
            result.add(kos);
        }

        adapter.setData(result, favoriteIds, user);
        tvResultCount.setText(user != null && chipMyArea.isChecked()
                ? getString(R.string.search_summary_area, result.size(), user.getArea())
                : getString(R.string.search_summary_all, result.size()));
        emptyView.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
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
