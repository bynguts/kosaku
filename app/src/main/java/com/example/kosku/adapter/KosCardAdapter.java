package com.example.kosku.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.R;
import com.example.kosku.model.Kos;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;

import java.util.ArrayList;
import java.util.List;

/** Horizontal carousel of photo cards ("Near your campus", "Top rated", "Similar kos"). */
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
        holder.tvMeta.setText(holder.itemView.getContext().getString(R.string.card_meta,
                kos.getArea(), FormatUtils.distance(kos.getDistanceMeters())));
        holder.tvRatingPrice.setText(holder.itemView.getContext().getString(R.string.card_rating_price,
                FormatUtils.rating(kos.getRating()),
                holder.itemView.getContext().getString(R.string.price_per_month, FormatUtils.rupiah(kos.getPrice()))));
        holder.tvBadge.setVisibility(kos.getRating() >= POPULAR_RATING ? View.VISIBLE : View.GONE);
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
