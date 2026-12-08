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
import com.example.kosku.util.Motion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** RecyclerView adapter for the kos list (Home, Search and Saved). */
public class KosAdapter extends RecyclerView.Adapter<KosAdapter.KosViewHolder> {

    private static final Object PAYLOAD_FAVORITE = new Object();

    public interface OnKosActionListener {
        /** photo is the list image, used for the photo transition into the detail screen. */
        void onKosClick(Kos kos, View photo);
        void onFavoriteClick(Kos kos);
    }

    private final List<Kos> items = new ArrayList<>();
    private final Set<Long> favoriteIds = new HashSet<>();
    private final OnKosActionListener listener;
    private User user;

    public KosAdapter(OnKosActionListener listener) {
        this.listener = listener;
    }

    /** user is used for the green "why it matches" tag. */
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
                notifyItemChanged(i, PAYLOAD_FAVORITE);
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
    public void onBindViewHolder(@NonNull KosViewHolder holder, int position, @NonNull List<Object> payloads) {
        if (payloads.contains(PAYLOAD_FAVORITE)) {
            // Only the heart changed: swap the icon and pulse it instead of rebinding the row
            bindFavorite(holder, items.get(position));
            Motion.pop(holder.btnFavorite);
            return;
        }
        super.onBindViewHolder(holder, position, payloads);
    }

    @Override
    public void onBindViewHolder(@NonNull KosViewHolder holder, int position) {
        Kos kos = items.get(position);
        Context context = holder.itemView.getContext();

        KosImageHelper.bind(holder.imgKos, kos.getId(), kos.getColorIndex(), 14);
        holder.tvName.setText(kos.getName());
        holder.tvLocation.setText(context.getString(R.string.area_city, kos.getArea(), kos.getCity()));
        List<String> keyFacilities = kos.getFacilities();
        holder.tvFacilities.setText(keyFacilities.isEmpty()
                ? context.getString(R.string.kos_type_only, kos.getType())
                : context.getString(R.string.kos_type_facilities, kos.getType(),
                        TextUtils.join(", ", keyFacilities)));
        if (kos.getNearestPlace() != null) {
            holder.tvNearby.setVisibility(View.VISIBLE);
            holder.tvNearby.setText(context.getString(R.string.distance_to_place,
                    FormatUtils.distance(kos.getNearestDistance()), kos.getNearestPlace()));
        } else {
            holder.tvNearby.setVisibility(View.GONE);
        }
        holder.tvRating.setText(context.getString(R.string.rating_with_count,
                FormatUtils.rating(kos.getRating()), kos.getReviewCount()));
        holder.tvPrice.setText(context.getString(R.string.price_per_month, FormatUtils.rupiah(kos.getPrice())));

        // Tags: verified listing and the first-month deal
        holder.tvVerified.setVisibility(kos.isVerified() ? View.VISIBLE : View.GONE);
        if (kos.hasPromo()) {
            holder.tvPromo.setVisibility(View.VISIBLE);
            holder.tvPromo.setText(context.getString(R.string.badge_promo,
                    FormatUtils.rupiahShort(kos.getPromoDiscount())));
            holder.tvPriceNote.setVisibility(View.VISIBLE);
            holder.tvPriceNote.setText(context.getString(R.string.first_month_price,
                    FormatUtils.rupiah(kos.getFirstMonthPrice())));
        } else {
            holder.tvPromo.setVisibility(View.GONE);
            holder.tvPriceNote.setVisibility(View.GONE);
        }
        holder.tagRow.setVisibility(kos.isVerified() || kos.hasPromo() ? View.VISIBLE : View.GONE);

        if (kos.isFull()) {
            holder.tvRooms.setText(context.getString(R.string.dot_prefix, context.getString(R.string.rooms_full)));
            holder.tvRooms.setTextColor(ContextCompat.getColor(context, R.color.danger));
        } else {
            holder.tvRooms.setText(context.getString(R.string.dot_prefix, context.getResources().getQuantityString(
                    R.plurals.rooms_left, kos.getRoomsAvailable(), kos.getRoomsAvailable())));
            holder.tvRooms.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        }

        bindFavorite(holder, kos);
        bindMatchTag(holder, kos, context);

        holder.itemView.setOnClickListener(v -> listener.onKosClick(kos, holder.imgKos));
        holder.btnFavorite.setOnClickListener(v -> listener.onFavoriteClick(kos));
    }

    private void bindFavorite(KosViewHolder holder, Kos kos) {
        boolean favorite = favoriteIds.contains(kos.getId());
        holder.btnFavorite.setImageResource(favorite ? R.drawable.ic_heart_filled : R.drawable.ic_nav_saved);
        holder.btnFavorite.setContentDescription(holder.itemView.getContext().getString(
                favorite ? R.string.saved : R.string.cd_saved_toggle));
    }

    private void bindMatchTag(KosViewHolder holder, Kos kos, Context context) {
        if (user == null || !KosMatcher.isRecommended(kos, user)) {
            holder.tvMatch.setVisibility(View.GONE);
            return;
        }
        holder.tvMatch.setVisibility(View.VISIBLE);
        int wanted = user.getFacilities().size();
        if (wanted > 0) {
            int matched = KosMatcher.countMatchedFacilities(kos, user.getFacilities());
            holder.tvMatch.setText(context.getResources().getQuantityString(R.plurals.match_facilities, wanted, matched, wanted));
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
        final TextView tvRooms, tvName, tvRating, tvLocation, tvFacilities, tvPrice, tvMatch;
        final TextView tvNearby, tvVerified, tvPromo, tvPriceNote;
        final View tagRow;

        KosViewHolder(@NonNull View itemView) {
            super(itemView);
            imgKos = itemView.findViewById(R.id.imgKos);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            tvRooms = itemView.findViewById(R.id.tvRooms);
            tvName = itemView.findViewById(R.id.tvName);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvFacilities = itemView.findViewById(R.id.tvFacilities);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvMatch = itemView.findViewById(R.id.tvMatch);
            tvNearby = itemView.findViewById(R.id.tvNearby);
            tvVerified = itemView.findViewById(R.id.tvVerified);
            tvPromo = itemView.findViewById(R.id.tvPromo);
            tvPriceNote = itemView.findViewById(R.id.tvPriceNote);
            tagRow = itemView.findViewById(R.id.tagRow);
        }
    }
}
