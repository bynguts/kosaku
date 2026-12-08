package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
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
import com.example.kosku.util.KosImageHelper;
import com.example.kosku.util.KosMatcher;
import com.example.kosku.util.Motion;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Search: every kos, with a keyword search, campus area tiles, a kos type filter,
 * sorting, and an optional price limit. Home opens it with filters as Intent extras.
 */
public class SearchActivity extends AppCompatActivity implements KosAdapter.OnKosActionListener {

    /** Optional extras, sent by Home (budget tiles, "See all" links). */
    public static final String EXTRA_AREA = "extra_area";
    public static final String EXTRA_MAX_PRICE = "extra_max_price";
    public static final String EXTRA_SORT = "extra_sort";

    public static final int SORT_RECOMMENDED = 0;
    public static final int SORT_PRICE = 1;
    public static final int SORT_RATING = 2;
    public static final int SORT_DISTANCE = 3;

    private static final int[] SORT_LABELS = {
            R.string.sort_recommended, R.string.sort_price_low, R.string.sort_rating, R.string.sort_distance
    };

    private EditText inputSearch;
    private View btnClearSearch, emptyView;
    private ChipGroup chipGroupFilter;
    private Chip chipBudget, chipSort, chipMaxPrice;
    private TextView tvResultCount;
    private ViewGroup areaTiles;

    private DatabaseHelper db;
    private SessionManager session;
    private SignInPrompt signInPrompt;
    private KosAdapter adapter;
    private User user;
    private List<Kos> allKos = new ArrayList<>();
    private Set<Long> favoriteIds = new HashSet<>();

    private String selectedArea;   // null = all areas
    private long maxPrice;         // 0 = no limit
    private int sort = SORT_RECOMMENDED;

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

        recyclerKos = findViewById(R.id.recyclerKos);
        BottomNav.setup(this, BottomNav.SEARCH, recyclerKos);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        signInPrompt = new SignInPrompt(this);
        inputSearch = findViewById(R.id.inputSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        chipBudget = findViewById(R.id.chipBudget);
        chipSort = findViewById(R.id.chipSort);
        chipMaxPrice = findViewById(R.id.chipMaxPrice);
        tvResultCount = findViewById(R.id.tvResultCount);
        areaTiles = findViewById(R.id.areaTiles);
        emptyView = findViewById(R.id.emptyView);
        ((TextView) findViewById(R.id.tvEmptyTitle)).setText(R.string.empty_search_title);
        ((TextView) findViewById(R.id.tvEmptyMessage)).setText(R.string.empty_search_message);

        recyclerKos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KosAdapter(this);
        recyclerKos.setAdapter(adapter);

        // Filters passed in by Home
        selectedArea = getIntent().getStringExtra(EXTRA_AREA);
        maxPrice = getIntent().getLongExtra(EXTRA_MAX_PRICE, 0);
        sort = getIntent().getIntExtra(EXTRA_SORT, SORT_RECOMMENDED);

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

        chipSort.setOnClickListener(v -> showSortMenu());
        chipSort.setOnCloseIconClickListener(v -> showSortMenu());
        chipMaxPrice.setOnCloseIconClickListener(v -> {
            maxPrice = 0;
            applyFilter();
        });
        chipMaxPrice.setOnClickListener(v -> {
            maxPrice = 0;
            applyFilter();
        });

        buildAreaTiles();
    }

    @Override
    protected void onResume() {
        super.onResume();
        user = db.getUserById(session.getUserId());
        allKos = db.getAllKos();
        favoriteIds = user == null ? new HashSet<>() : db.getFavoriteIds(user.getId());

        // "Within budget" comes from the user's preferences, so guests don't get it
        int personal = user == null ? View.GONE : View.VISIBLE;
        findViewById(R.id.chipDivider).setVisibility(personal);
        findViewById(R.id.chipGroupPersonal).setVisibility(personal);
        if (user == null) {
            chipBudget.setChecked(false);
        }
        applyFilter();
    }

    /** One photo tile per campus area (from the same list the sign-up Spinner uses). */
    private void buildAreaTiles() {
        List<String> areas = new ArrayList<>(Arrays.asList(getResources().getStringArray(R.array.area_options)));
        areas.remove(0); // "Select campus area" placeholder
        List<Kos> kosList = db.getAllKos();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String area : areas) {
            View tile = inflater.inflate(R.layout.item_area_tile, areaTiles, false);
            ((TextView) tile.findViewById(R.id.tvArea)).setText(area);
            // Cover photo: the first kos in that area
            for (Kos kos : kosList) {
                if (kos.getArea().equals(area)) {
                    KosImageHelper.bind(tile.findViewById(R.id.imgArea), kos.getId(), kos.getColorIndex(), 16);
                    break;
                }
            }
            tile.setTag(area);
            tile.setContentDescription(area);
            tile.setOnClickListener(v -> {
                // Tap again to clear the area filter
                selectedArea = area.equals(selectedArea) ? null : area;
                applyFilter();
            });
            areaTiles.addView(tile);
        }
    }

    private void updateAreaTiles() {
        float strokePx = 2.5f * getResources().getDisplayMetrics().density;
        for (int i = 0; i < areaTiles.getChildCount(); i++) {
            View tile = areaTiles.getChildAt(i);
            boolean selected = tile.getTag().equals(selectedArea);
            ((ShapeableImageView) tile.findViewById(R.id.imgArea)).setStrokeWidth(selected ? strokePx : 0f);
            tile.findViewById(R.id.ivCheck).setVisibility(selected ? View.VISIBLE : View.GONE);
            tile.setSelected(selected);
        }
    }

    /** PopupMenu with the four sort orders. */
    private void showSortMenu() {
        PopupMenu menu = new PopupMenu(this, chipSort);
        for (int i = 0; i < SORT_LABELS.length; i++) {
            menu.getMenu().add(Menu.NONE, i, i, SORT_LABELS[i]);
        }
        menu.setOnMenuItemClickListener(item -> {
            sort = item.getItemId();
            applyFilter();
            return true;
        });
        menu.show();
    }

    private RecyclerView recyclerKos;
    /** Ids of the results on screen, to animate only when the list really changed. */
    private List<Long> shownIds;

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
            if (user != null && chipBudget.isChecked() && !KosMatcher.isWithinBudget(kos, user)) {
                continue;
            }
            if (selectedArea != null && !kos.getArea().equals(selectedArea)) {
                continue;
            }
            if (maxPrice > 0 && kos.getPrice() > maxPrice) {
                continue;
            }
            result.add(kos);
        }
        sortResult(result);

        chipSort.setText(SORT_LABELS[sort]);
        chipMaxPrice.setVisibility(maxPrice > 0 ? View.VISIBLE : View.GONE);
        if (maxPrice > 0) {
            chipMaxPrice.setText(getString(R.string.chip_max_price, FormatUtils.rupiah(maxPrice)));
        }
        updateAreaTiles();

        List<Long> ids = new ArrayList<>();
        for (Kos kos : result) {
            ids.add(kos.getId());
        }
        if (shownIds != null && !shownIds.equals(ids)) {
            Motion.refresh(recyclerKos);
        }
        shownIds = ids;

        adapter.setData(result, favoriteIds, user);
        tvResultCount.setText(selectedArea != null
                ? getString(R.string.search_summary_area, result.size(), selectedArea)
                : getString(R.string.search_summary_all, result.size()));
        emptyView.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void sortResult(List<Kos> result) {
        switch (sort) {
            case SORT_PRICE:
                Collections.sort(result, (a, b) -> Long.compare(a.getPrice(), b.getPrice()));
                break;
            case SORT_RATING:
                Collections.sort(result, (a, b) -> Double.compare(b.getRating(), a.getRating()));
                break;
            case SORT_DISTANCE:
                Collections.sort(result, (a, b) -> Integer.compare(a.getDistanceMeters(), b.getDistanceMeters()));
                break;
            default:
                // Recommended: kept in the database order (grouped by campus area)
                break;
        }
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
