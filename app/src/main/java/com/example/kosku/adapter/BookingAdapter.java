package com.example.kosku.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.R;
import com.example.kosku.model.Booking;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for the "My bookings" list. */
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    public interface OnBookingActionListener {
        void onBookingClick(Booking booking);
        void onCancel(Booking booking);
        void onDelete(Booking booking);
    }

    private final List<Booking> items = new ArrayList<>();
    private final OnBookingActionListener listener;

    public BookingAdapter(OnBookingActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Booking> bookings) {
        items.clear();
        items.addAll(bookings);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = items.get(position);
        Context context = holder.itemView.getContext();

        KosImageHelper.bind(holder.imgKos, booking.getKosId(), booking.getKosColorIndex(), 8);
        holder.tvDateDay.setText(FormatUtils.dayMonth(booking.getStartDate()));
        holder.tvDateYear.setText(FormatUtils.year(booking.getStartDate()));
        holder.tvKosName.setText(booking.getKosName());
        holder.tvKosArea.setText(booking.getKosArea());
        holder.tvSchedule.setText(context.getString(R.string.kos_type_area,
                context.getResources().getQuantityString(R.plurals.months,
                        booking.getDurationMonths(), booking.getDurationMonths()),
                booking.getPaymentMethod()));
        holder.tvTotal.setText(context.getString(R.string.price_total, FormatUtils.rupiah(booking.getTotalPrice())));

        if (booking.isPending()) {
            holder.tvStatus.setText(R.string.status_pending);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.warning));
            holder.tvStatus.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.warning_container));
            holder.btnAction.setText(R.string.cancel_booking);
            holder.btnAction.setTextColor(ContextCompat.getColor(context, R.color.danger));
            holder.btnAction.setOnClickListener(v -> listener.onCancel(booking));
        } else {
            holder.tvStatus.setText(R.string.status_cancelled);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            holder.tvStatus.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.surface_muted));
            holder.btnAction.setText(R.string.delete_booking);
            holder.btnAction.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            holder.btnAction.setOnClickListener(v -> listener.onDelete(booking));
        }
        holder.itemView.setOnClickListener(v -> listener.onBookingClick(booking));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgKos;
        final TextView tvDateDay, tvDateYear, tvKosName, tvKosArea, tvStatus, tvSchedule, tvTotal;
        final MaterialButton btnAction;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            imgKos = itemView.findViewById(R.id.imgKos);
            tvDateDay = itemView.findViewById(R.id.tvDateDay);
            tvDateYear = itemView.findViewById(R.id.tvDateYear);
            tvKosName = itemView.findViewById(R.id.tvKosName);
            tvKosArea = itemView.findViewById(R.id.tvKosArea);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvSchedule = itemView.findViewById(R.id.tvSchedule);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            btnAction = itemView.findViewById(R.id.btnAction);
        }
    }
}
