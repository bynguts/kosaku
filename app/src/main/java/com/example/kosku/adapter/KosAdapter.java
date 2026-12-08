package com.example.kosku.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.R;
import com.example.kosku.model.Kos;
import com.example.kosku.model.User;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;
import com.example.kosku.util.KosMatcher;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** RecyclerView adapter for the kos list (used on Home and Favorites). */
public class KosAdapter extends RecyclerView.Adapter<KosAdapter.KosViewHolder> {

    public interface OnKosActionListener {
        void onKosClick(Kos kos);
        void onFavoriteClick(Kos kos);
    }

    private final List<Kos> items = new ArrayList<>();
    private final Set<Long> favoriteIds = new HashSet<>();
    private final OnKosActionListener listener;
    private User user;

    public KosAdapter(OnKosActionListener listener) {
        this.listener = listener;
    }

    /** user is used to show the "x/y facilities match" badge. */
    public void setData(List<Kos> kosList, Set<Long> favorites, User user) {
        items.clear();
        items.addAll(kosList);
        favoriteIds.clear();
        favoriteIds.addAll(favorites);
        this.user = user;
        notifyDataSetChanged();
    }

    public void setFavorite(long kosId, boolean favorite) {
        if (favorite) {
            favoriteIds.add(kosId);
        } else {
            favoriteIds.remove(kosId);
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == kosId) {
                notifyItemChanged(i);
                break;
            }
        }
    }

    @NonNull
    @Override
    public KosViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_kos, parent, false);
        return new KosViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KosViewHolder holder, int position) {
        Kos kos = items.get(position);
        Context context = holder.itemView.getContext();

        KosImageHelper.bind(holder.imgKos, kos.getId(), kos.getColorIndex(), 20);
        holder.tvType.setText(kos.getType());
        holder.tvName.setText(kos.getName());
        holder.tvRating.setText(FormatUtils.rating(kos.getRating()));
        holder.tvLocation.setText(context.getString(R.string.location_line, kos.getArea(),
                context.getString(R.string.distance_from, FormatUtils.distance(kos.getDistanceMeters()))));
        holder.tvFacilities.setText(TextUtils.join("  ·  ", kos.getFacilities()));
        holder.tvPrice.setText(FormatUtils.rupiah(kos.getPrice()));

        if (kos.isFull()) {
            holder.tvRooms.setText(R.string.rooms_full);
            holder.tvRooms.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.danger));
        } else {
            holder.tvRooms.setText(context.getResources().getQuantityString(
                    R.plurals.rooms_left, kos.getRoomsAvailable(), kos.getRoomsAvailable()));
            holder.tvRooms.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.scrim_dark));
        }

        boolean favorite = favoriteIds.contains(kos.getId());
        holder.btnFavorite.setImageResource(favorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        holder.btnFavorite.setImageTintList(ContextCompat.getColorStateList(context,
                favorite ? R.color.danger : R.color.text_primary));

        bindMatchBadge(holder, kos, context);

        holder.itemView.setOnClickListener(v -> listener.onKosClick(kos));
        holder.btnFavorite.setOnClickListener(v -> listener.onFavoriteClick(kos));
    }

    private void bindMatchBadge(KosViewHolder holder, Kos kos, Context context) {
        if (user == null || !KosMatcher.isRecommended(kos, user)) {
            holder.tvMatch.setVisibility(View.GONE);
            return;
        }
        holder.tvMatch.setVisibility(View.VISIBLE);
        int wanted = user.getFacilities().size();
        if (wanted > 0) {
            int matched = KosMatcher.countMatchedFacilities(kos, user.getFacilities());
            holder.tvMatch.setText(context.getString(R.string.match_facilities, matched, wanted));
        } else {
            holder.tvMatch.setText(R.string.match_budget);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class KosViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgKos;
        final ImageButton btnFavorite;
        final TextView tvType, tvRooms, tvName, tvRating, tvLocation, tvFacilities, tvPrice, tvMatch;

        KosViewHolder(@NonNull View itemView) {
            super(itemView);
            imgKos = itemView.findViewById(R.id.imgKos);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            tvType = itemView.findViewById(R.id.tvType);
            tvRooms = itemView.findViewById(R.id.tvRooms);
            tvName = itemView.findViewById(R.id.tvName);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvFacilities = itemView.findViewById(R.id.tvFacilities);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvMatch = itemView.findViewById(R.id.tvMatch);
        }
    }
}
