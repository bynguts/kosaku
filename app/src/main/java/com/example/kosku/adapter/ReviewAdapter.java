package com.example.kosku.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
        holder.tvStars.setText(stars(review.getRating()));
        holder.tvStars.setContentDescription(review.getRating() + " / 5");
        holder.tvComment.setText(review.getComment());
    }

    /** "★★★★☆" for a rating of 4. */
    static String stars(int rating) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= rating ? '★' : '☆');
        }
        return sb.toString();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        final TextView tvInitial, tvAuthor, tvDate, tvStars, tvComment;

        ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStars = itemView.findViewById(R.id.tvStars);
            tvComment = itemView.findViewById(R.id.tvComment);
        }
    }
}
