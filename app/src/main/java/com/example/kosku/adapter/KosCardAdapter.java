package com.example.kosku.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.R;
import com.example.kosku.model.Kos;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;

import java.util.ArrayList;
import java.util.List;

/** Horizontal carousel of photo cards (deals, "More in your city", "Top rated", "Similar kos"). */
public class KosCardAdapter extends RecyclerView.Adapter<KosCardAdapter.CardViewHolder> {

    public interface OnKosClickListener {
        /** photo is the card image, used for the photo transition into the detail screen. */
        void onKosClick(Kos kos, View photo);
    }

    /** A kos rated this high or more gets the "Popular" badge. */
    private static final double POPULAR_RATING = 4.8;

    private final List<Kos> items = new ArrayList<>();
    private final OnKosClickListener listener;

    public KosCardAdapter(OnKosClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<Kos> kosList) {
        items.clear();
        items.addAll(kosList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_kos_card, parent, false);
        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        Kos kos = items.get(position);
        KosImageHelper.bind(holder.imgKos, kos.getId(), kos.getColorIndex(), 24);
        holder.tvName.setText(kos.getName());
        android.content.Context context = holder.itemView.getContext();
        holder.tvMeta.setText(context.getString(R.string.area_city, kos.getArea(), kos.getCity()));
        holder.tvRatingPrice.setText(context.getString(R.string.card_rating_price,
                FormatUtils.rating(kos.getRating()),
                context.getString(R.string.price_per_month, FormatUtils.rupiah(kos.getPrice()))));
        // A deal wins over "Popular": it is the more useful fact
        if (kos.hasPromo()) {
            holder.tvBadge.setVisibility(View.VISIBLE);
            holder.tvBadge.setText(context.getString(R.string.badge_promo, FormatUtils.rupiahShort(kos.getPromoDiscount())));
            holder.tvBadge.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_promo_small, 0, 0, 0);
            holder.tvBadge.setTextColor(ContextCompat.getColor(context, R.color.promo_plum));
        } else if (kos.getRating() >= POPULAR_RATING) {
            holder.tvBadge.setVisibility(View.VISIBLE);
            holder.tvBadge.setText(R.string.badge_popular);
            holder.tvBadge.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_flame, 0, 0, 0);
            holder.tvBadge.setTextColor(ContextCompat.getColor(context, R.color.ink));
        } else {
            holder.tvBadge.setVisibility(View.GONE);
        }
        holder.itemView.setOnClickListener(v -> listener.onKosClick(kos, holder.imgKos));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CardViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgKos;
        final TextView tvName, tvMeta, tvRatingPrice, tvBadge;

        CardViewHolder(@NonNull View itemView) {
            super(itemView);
            imgKos = itemView.findViewById(R.id.imgKos);
            tvName = itemView.findViewById(R.id.tvName);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            tvRatingPrice = itemView.findViewById(R.id.tvRatingPrice);
            tvBadge = itemView.findViewById(R.id.tvBadge);
        }
    }
}
