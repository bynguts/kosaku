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
import com.example.kosku.util.SignInPrompt;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Saved: kos the user marked with the heart. */
public class FavoriteActivity extends AppCompatActivity implements KosAdapter.OnKosActionListener {

    private DatabaseHelper db;
    private User user;
    private KosAdapter adapter;
    private View emptyView;
    private TextView tvSubtitle, tvEmptyTitle, tvEmptyMessage;
    private MaterialButton btnEmptyAction;
    private SignInPrompt signInPrompt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_favorite);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        BottomNav.setup(this, BottomNav.SAVED, recyclerView);

        db = DatabaseHelper.getInstance(this);
        signInPrompt = new SignInPrompt(this);
        ((TextView) findViewById(R.id.tvTitle)).setText(R.string.favorite_title);
        tvSubtitle = findViewById(R.id.tvSubtitle);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KosAdapter(this);
        recyclerView.setAdapter(adapter);

        emptyView = findViewById(R.id.emptyView);
        ((ImageView) findViewById(R.id.ivEmptyIcon)).setImageResource(R.drawable.ic_nav_saved);
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnEmptyAction = findViewById(R.id.btnEmptyAction);
        btnEmptyAction.setVisibility(View.VISIBLE);
        btnEmptyAction.setOnClickListener(v -> {
            if (user == null) {
                signInPrompt.signIn();
            } else {
                startActivity(new Intent(this, SearchActivity.class));
                finish();
                overridePendingTransition(R.anim.nav_fade_in, R.anim.nav_hold);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        user = db.getUserById(new SessionManager(this).getUserId());
        if (user == null) {
            // Guest: nothing saved yet, invite them to sign in
            adapter.setData(new ArrayList<>(), new HashSet<>(), null);
            tvSubtitle.setVisibility(View.GONE);
            tvEmptyTitle.setText(R.string.guest_saved_title);
            tvEmptyMessage.setText(R.string.guest_saved_message);
            btnEmptyAction.setText(R.string.sign_in);
            emptyView.setVisibility(View.VISIBLE);
            return;
        }
        tvEmptyTitle.setText(R.string.empty_favorite_title);
        tvEmptyMessage.setText(R.string.empty_favorite_message);
        btnEmptyAction.setText(R.string.explore_kos);
        List<Kos> favorites = db.getFavoriteKos(user.getId());
        Set<Long> ids = new HashSet<>();
        for (Kos kos : favorites) {
            ids.add(kos.getId());
        }
        adapter.setData(favorites, ids, user);
        tvSubtitle.setText(getString(R.string.saved_count, favorites.size()));
        tvSubtitle.setVisibility(favorites.isEmpty() ? View.GONE : View.VISIBLE);
        emptyView.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onKosClick(Kos kos) {
        Intent intent = new Intent(this, DetailKosActivity.class);
        intent.putExtra(DetailKosActivity.EXTRA_KOS_ID, kos.getId());
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Kos kos) {
        // On Saved, tapping the heart removes the kos from the list
        db.toggleFavorite(user.getId(), kos.getId());
        loadFavorites();
    }
}
