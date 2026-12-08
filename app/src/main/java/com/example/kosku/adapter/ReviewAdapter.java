package com.example.kosku.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.R;
import com.example.kosku.model.Review;
import com.example.kosku.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/** Horizontal list of review cards on the kos detail screen. */
public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private final List<Review> items = new ArrayList<>();

    public void setData(List<Review> reviews) {
        items.clear();
        items.addAll(reviews);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = items.get(position);
        holder.tvInitial.setText(review.getInitial());
        holder.tvAuthor.setText(review.getAuthor());
        holder.tvDate.setText(FormatUtils.displayDate(review.getDate()));
        holder.ratingStars.setRating(review.getRating());
        holder.ratingStars.setContentDescription(holder.itemView.getContext().getString(
                R.string.cd_rating, review.getRating()));
        holder.tvComment.setText(review.getComment());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        final TextView tvInitial, tvAuthor, tvDate, tvComment;
        final RatingBar ratingStars;

        ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvDate = itemView.findViewById(R.id.tvDate);
            ratingStars = itemView.findViewById(R.id.ratingStars);
            tvComment = itemView.findViewById(R.id.tvComment);
        }
    }
}
