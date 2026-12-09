package com.example.kosku;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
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
import com.example.kosku.model.KosFeatures;
import com.example.kosku.model.User;
import com.example.kosku.util.BottomNav;
import com.example.kosku.util.FacilityIcons;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosFilter;
import com.example.kosku.util.KosImageHelper;
import com.example.kosku.util.Motion;
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.RangeSlider;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Search: every kos, with a keyword search, city tiles, quick filters, sorting and a full
 * filter sheet (price range, facilities, parking, rules). Home opens it with a ready-made
 * KosFilter as an Intent extra.
 */
public class SearchActivity extends AppCompatActivity implements KosAdapter.OnKosActionListener {

    /** Optional KosFilter sent by Home (banners, city tiles, budget tiles, "See all"). */
    public static final String EXTRA_FILTER = "extra_filter";
    /** Account action that can wait for a guest to sign in (see SignInPrompt). */
    private static final String ACTION_SAVE = "save";
    /** Open with the keyboard up, ready to type. */
    public static final String EXTRA_FOCUS_SEARCH = "extra_focus_search";

    private static final int[] SORT_LABELS = {
            R.string.sort_recommended, R.string.sort_price_low, R.string.sort_price_high, R.string.sort_rating
    };

    private EditText inputSearch;
    private View btnClearSearch, emptyView;
    private ChipGroup chipGroupFilter;
    private Chip chipFilters, chipSort, chipPrice, chipDeals;
    private TextView tvResultCount;
    private ViewGroup areaTiles;
    private RecyclerView recyclerKos;

    private DatabaseHelper db;
    private SessionManager session;
    private SignInPrompt signInPrompt;
    private KosAdapter adapter;
    private User user;
    private List<Kos> allKos = new ArrayList<>();
    private Set<Long> favoriteIds = new HashSet<>();

    private KosFilter filter = new KosFilter();
    /** Ids of the results on screen, to animate only when the list really changed. */
    private List<Long> shownIds;
    /** True while the chips are set from code, so their listeners don't re-filter. */
    private boolean syncing;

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
        // A guest who signs in to save a kos: it is saved unless that account already saved it
        signInPrompt.register(ACTION_SAVE, kosId -> {
            if (!db.isFavorite(session.getUserId(), kosId)) {
                toggleFavorite(kosId);
            }
        });
        inputSearch = findViewById(R.id.inputSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        chipFilters = findViewById(R.id.chipFilters);
        chipSort = findViewById(R.id.chipSort);
        chipPrice = findViewById(R.id.chipPrice);
        chipDeals = findViewById(R.id.chipDeals);
        tvResultCount = findViewById(R.id.tvResultCount);
        areaTiles = findViewById(R.id.areaTiles);
        emptyView = findViewById(R.id.emptyView);
        ((TextView) findViewById(R.id.tvEmptyTitle)).setText(R.string.empty_search_title);
        ((TextView) findViewById(R.id.tvEmptyMessage)).setText(R.string.empty_search_message);

        recyclerKos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KosAdapter(this);
        recyclerKos.setAdapter(adapter);

        // Filter passed in by Home, or kept across a screen rotation
        Object saved = savedInstanceState != null
                ? savedInstanceState.getSerializable(EXTRA_FILTER)
                : getIntent().getSerializableExtra(EXTRA_FILTER);
        if (saved instanceof KosFilter) {
            filter = (KosFilter) saved;
        }

        inputSearch.setText(filter.query);
        inputSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                btnClearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                filter.query = s.toString();
                applyFilter();
            }
        });
        btnClearSearch.setOnClickListener(v -> inputSearch.setText(""));
        if (savedInstanceState == null && getIntent().getBooleanExtra(EXTRA_FOCUS_SEARCH, false)) {
            inputSearch.requestFocus();
            inputSearch.post(() -> {
                InputMethodManager imm = getSystemService(InputMethodManager.class);
                if (imm != null) {
                    imm.showSoftInput(inputSearch, InputMethodManager.SHOW_IMPLICIT);
                }
            });
        }

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (syncing) return;
            int id = group.getCheckedChipId();
            filter.type = id == R.id.chipMale ? Kos.TYPE_MALE
                    : id == R.id.chipFemale ? Kos.TYPE_FEMALE
                    : id == R.id.chipMixed ? Kos.TYPE_MIXED : null;
            filter.orMixed = false; // a chip picked by hand means exactly that type
            applyFilter();
        });
        chipDeals.setOnCheckedChangeListener((button, checked) -> {
            if (syncing) return;
            filter.promoOnly = checked;
            applyFilter();
        });
        chipFilters.setOnClickListener(v -> showFilterSheet());
        chipSort.setOnClickListener(v -> showSortMenu());
        chipSort.setOnCloseIconClickListener(v -> showSortMenu());
        View.OnClickListener clearPrice = v -> {
            filter.minPrice = KosFilter.PRICE_MIN;
            filter.maxPrice = KosFilter.PRICE_MAX;
            applyFilter();
        };
        chipPrice.setOnClickListener(clearPrice);
        chipPrice.setOnCloseIconClickListener(clearPrice);

        buildCityTiles();
    }

    @Override
    protected void onResume() {
        super.onResume();
        user = db.getUserById(session.getUserId());
        allKos = db.getAllKos();
        favoriteIds = user == null ? new HashSet<>() : db.getFavoriteIds(user.getId());
        applyFilter();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(EXTRA_FILTER, filter);
    }

    /** One photo tile per city, with how many kos it has. Tap again to clear. */
    private void buildCityTiles() {
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String[] city : db.getCityCounts()) {
            View tile = inflater.inflate(R.layout.item_area_tile, areaTiles, false);
            int count = Integer.parseInt(city[1]);
            ((TextView) tile.findViewById(R.id.tvArea)).setText(city[0]);
            ((TextView) tile.findViewById(R.id.tvAreaCount)).setText(
                    getResources().getQuantityString(R.plurals.kos_count, count, count));
            KosImageHelper.bind(tile.findViewById(R.id.imgArea), Long.parseLong(city[2]), 0, 16);
            tile.setTag(city[0]);
            tile.setContentDescription(city[0]);
            tile.setOnClickListener(v -> {
                filter.city = city[0].equals(filter.city) ? null : city[0];
                applyFilter();
            });
            areaTiles.addView(tile);
        }
    }

    private void updateCityTiles() {
        float strokePx = 2.5f * getResources().getDisplayMetrics().density;
        for (int i = 0; i < areaTiles.getChildCount(); i++) {
            View tile = areaTiles.getChildAt(i);
            boolean selected = tile.getTag().equals(filter.city);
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
            filter.sort = item.getItemId();
            applyFilter();
            return true;
        });
        menu.show();
    }

    /**
     * The full filter sheet. It edits a copy of the filter and shows a live result count;
     * "Show N kos" applies it, closing the sheet any other way discards it.
     */
    private void showFilterSheet() {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View content = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_filter, null);
        sheet.setContentView(content);
        // Tall enough for the sticky "Show" button to sit at the bottom of a scrollable list
        content.getLayoutParams().height = (int) (getResources().getDisplayMetrics().heightPixels * 0.86f);
        BottomSheetBehavior<?> behavior = sheet.getBehavior();
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        behavior.setSkipCollapsed(true);

        KosFilter draft = filter.copy();
        RangeSlider slider = content.findViewById(R.id.sliderPrice);
        TextView tvPriceRange = content.findViewById(R.id.tvPriceRange);
        MaterialButton btnShow = content.findViewById(R.id.btnShowResults);
        MaterialSwitch switchAvailable = content.findViewById(R.id.switchAvailable);
        MaterialSwitch switchPromo = content.findViewById(R.id.switchPromo);
        MaterialSwitch switchVerified = content.findViewById(R.id.switchVerified);
        MaterialSwitch switchWeekly = content.findViewById(R.id.switchWeekly);
        ChipGroup[] groups = {
                content.findViewById(R.id.groupRoom), content.findViewById(R.id.groupShared),
                content.findViewById(R.id.groupParking), content.findViewById(R.id.groupRules)
        };
        List<List<String>> options = new ArrayList<>();
        options.add(KosFeatures.ROOM);
        options.add(KosFeatures.SHARED);
        options.add(KosFeatures.PARKING);
        options.add(KosFeatures.FILTER_RULES);

        Runnable refresh = () -> {
            tvPriceRange.setText(priceRangeLabel(draft));
            int count = draft.apply(allKos).size();
            btnShow.setText(getResources().getQuantityString(R.plurals.show_results, count, count));
            btnShow.setEnabled(count > 0);
        };

        slider.setValues((float) draft.minPrice, (float) draft.maxPrice);
        slider.addOnChangeListener((s, value, fromUser) -> {
            List<Float> values = s.getValues();
            draft.minPrice = values.get(0).longValue();
            draft.maxPrice = values.get(1).longValue();
            refresh.run();
        });

        for (int g = 0; g < groups.length; g++) {
            for (String feature : options.get(g)) {
                Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_filter_chip, groups[g], false);
                chip.setText(feature);
                chip.setChipIconResource(FacilityIcons.forName(feature));
                chip.setChecked(draft.features.contains(feature));
                chip.setOnCheckedChangeListener((button, checked) -> {
                    if (checked) {
                        draft.features.add(feature);
                    } else {
                        draft.features.remove(feature);
                    }
                    refresh.run();
                });
                groups[g].addView(chip);
            }
        }

        bindSwitch(switchAvailable, draft.availableOnly, checked -> { draft.availableOnly = checked; refresh.run(); });
        bindSwitch(switchPromo, draft.promoOnly, checked -> { draft.promoOnly = checked; refresh.run(); });
        bindSwitch(switchVerified, draft.verifiedOnly, checked -> { draft.verifiedOnly = checked; refresh.run(); });
        bindSwitch(switchWeekly, draft.weeklyOnly, checked -> { draft.weeklyOnly = checked; refresh.run(); });

        content.findViewById(R.id.btnReset).setOnClickListener(v -> {
            draft.resetSheet();
            slider.setValues((float) KosFilter.PRICE_MIN, (float) KosFilter.PRICE_MAX);
            for (ChipGroup group : groups) {
                group.clearCheck();
                for (int i = 0; i < group.getChildCount(); i++) {
                    ((Chip) group.getChildAt(i)).setChecked(false);
                }
            }
            switchAvailable.setChecked(false);
            switchPromo.setChecked(false);
            switchVerified.setChecked(false);
            switchWeekly.setChecked(false);
            refresh.run();
        });
        btnShow.setOnClickListener(v -> {
            // The type chips on the screen stay in charge of the kos type
            draft.type = filter.type;
            filter = draft;
            sheet.dismiss();
            applyFilter();
        });
        refresh.run();
        sheet.show();
    }

    private interface OnChecked {
        void onChecked(boolean checked);
    }

    private static void bindSwitch(MaterialSwitch view, boolean value, OnChecked listener) {
        view.setChecked(value);
        view.setOnCheckedChangeListener((button, checked) -> listener.onChecked(checked));
    }

    private String priceRangeLabel(KosFilter f) {
        String max = f.maxPrice >= KosFilter.PRICE_MAX
                ? getString(R.string.price_and_above, FormatUtils.rupiahShort(KosFilter.PRICE_MAX))
                : FormatUtils.rupiahShort(f.maxPrice);
        return getString(R.string.price_range, FormatUtils.rupiahShort(f.minPrice), max);
    }

    private void applyFilter() {
        List<Kos> result = filter.apply(allKos);

        // Keep the quick chips in step with the filter (it may come from Home or the sheet)
        syncing = true;
        int typeChip = Kos.TYPE_MALE.equals(filter.type) ? R.id.chipMale
                : Kos.TYPE_FEMALE.equals(filter.type) ? R.id.chipFemale
                : Kos.TYPE_MIXED.equals(filter.type) ? R.id.chipMixed : R.id.chipAll;
        chipGroupFilter.check(typeChip);
        chipDeals.setChecked(filter.promoOnly);
        syncing = false;

        chipSort.setText(SORT_LABELS[filter.sort]);
        boolean priceSet = filter.minPrice > KosFilter.PRICE_MIN || filter.maxPrice < KosFilter.PRICE_MAX;
        // Type, deals and price have their own chips, so the badge counts the rest
        int sheetCount = filter.countSheetFilters() - (filter.type != null ? 1 : 0)
                - (filter.promoOnly ? 1 : 0) - (priceSet ? 1 : 0);
        chipFilters.setText(sheetCount > 0 ? getString(R.string.filters_count, sheetCount) : getString(R.string.filters));
        chipFilters.setChipBackgroundColorResource(sheetCount > 0 ? R.color.primary_container : R.color.chip_filter_bg);
        chipPrice.setVisibility(priceSet ? View.VISIBLE : View.GONE);
        if (priceSet) {
            chipPrice.setText(priceRangeLabel(filter));
        }
        updateCityTiles();

        List<Long> ids = new ArrayList<>();
        for (Kos kos : result) {
            ids.add(kos.getId());
        }
        if (shownIds != null && !shownIds.equals(ids)) {
            Motion.refresh(recyclerKos);
        }
        shownIds = ids;

        adapter.setData(result, favoriteIds, user);
        tvResultCount.setText(filter.city != null
                ? getString(R.string.search_summary_city, result.size(), filter.city)
                : getString(R.string.search_summary_all, result.size()));
        emptyView.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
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
