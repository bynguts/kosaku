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
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Kos the user marked as favorite. */
public class FavoriteActivity extends AppCompatActivity implements KosAdapter.OnKosActionListener {

    private DatabaseHelper db;
    private User user;
    private KosAdapter adapter;
    private View emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_favorite);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);

        ((TextView) findViewById(R.id.tvTopTitle)).setText(R.string.favorite_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KosAdapter(this);
        recyclerView.setAdapter(adapter);

        emptyView = findViewById(R.id.emptyView);
        ((ImageView) findViewById(R.id.ivEmptyIcon)).setImageResource(R.drawable.ic_favorite_border);
        ((TextView) findViewById(R.id.tvEmptyTitle)).setText(R.string.empty_favorite_title);
        ((TextView) findViewById(R.id.tvEmptyMessage)).setText(R.string.empty_favorite_message);
        MaterialButton btnEmptyAction = findViewById(R.id.btnEmptyAction);
        btnEmptyAction.setVisibility(View.VISIBLE);
        btnEmptyAction.setText(R.string.explore_kos);
        btnEmptyAction.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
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
            finish();
            return;
        }
        List<Kos> favorites = db.getFavoriteKos(user.getId());
        Set<Long> ids = new HashSet<>();
        for (Kos kos : favorites) {
            ids.add(kos.getId());
        }
        adapter.setData(favorites, ids, user);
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
        // On the favorites screen, tapping the heart removes the kos from the list
        db.toggleFavorite(user.getId(), kos.getId());
        loadFavorites();
    }
}
