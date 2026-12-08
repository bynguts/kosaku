package com.example.kosku.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.R;
import com.example.kosku.model.Survey;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for the visits on Bookings (reuses the booking row layout). */
public class SurveyAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    public interface OnSurveyActionListener {
        void onSurveyClick(Survey survey);
        void onCancelSurvey(Survey survey);
    }

    private final List<Survey> items = new ArrayList<>();
    private final OnSurveyActionListener listener;

    public SurveyAdapter(OnSurveyActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Survey> surveys) {
        items.clear();
        items.addAll(surveys);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingAdapter.BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingAdapter.BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingAdapter.BookingViewHolder holder, int position) {
        Survey survey = items.get(position);
        Context context = holder.itemView.getContext();

        KosImageHelper.bind(holder.imgKos, survey.getKosId(), survey.getKosColorIndex(), 8);
        holder.tvDateDay.setText(FormatUtils.dayMonth(survey.getDate()));
        holder.tvDateYear.setText(FormatUtils.year(survey.getDate()));
        holder.tvKosName.setText(survey.getKosName());
        holder.tvKosArea.setText(survey.getKosArea());
        String when = context.getString(R.string.visit_at, survey.getTime());
        holder.tvSchedule.setText(TextUtils.isEmpty(survey.getNote())
                ? when : context.getString(R.string.kos_type_area, when, survey.getNote()));
        holder.tvTotal.setVisibility(View.GONE);

        if (survey.isCancelled()) {
            BookingAdapter.setStatus(holder, context, R.string.status_cancelled, R.color.text_secondary, R.color.surface_muted);
            holder.btnAction.setVisibility(View.GONE);
        } else {
            if (survey.isConfirmed()) {
                BookingAdapter.setStatus(holder, context, R.string.visit_confirmed, R.color.success, R.color.success_container);
            } else {
                BookingAdapter.setStatus(holder, context, R.string.status_pending, R.color.warning, R.color.warning_container);
            }
            holder.btnAction.setVisibility(View.VISIBLE);
            BookingAdapter.setAction(holder, context, R.string.cancel_visit, R.color.danger,
                    v -> listener.onCancelSurvey(survey));
        }
        holder.itemView.setOnClickListener(v -> listener.onSurveyClick(survey));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
