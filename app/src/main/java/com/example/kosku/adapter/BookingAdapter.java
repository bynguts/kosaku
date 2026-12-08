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

/** RecyclerView adapter for the rental requests on Bookings. */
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
        holder.tvTotal.setVisibility(View.VISIBLE);
        holder.btnAction.setVisibility(View.VISIBLE);
        holder.tvSchedule.setText(context.getString(R.string.kos_type_area,
                context.getResources().getQuantityString(R.plurals.months,
                        booking.getDurationMonths(), booking.getDurationMonths()),
                booking.getPaymentMethod()));
        holder.tvTotal.setText(context.getString(R.string.price_total, FormatUtils.rupiah(booking.getTotalPrice())));

        // Status tag and the one action that moves the request forward
        if (booking.isPending()) {
            setStatus(holder, context, R.string.status_pending, R.color.warning, R.color.warning_container);
            setAction(holder, context, R.string.cancel_booking, R.color.danger, v -> listener.onCancel(booking));
        } else if (booking.isApproved()) {
            setStatus(holder, context, R.string.status_approved, R.color.on_primary_container, R.color.primary_container);
            setAction(holder, context, R.string.pay_now, R.color.primary, v -> listener.onBookingClick(booking));
        } else if (booking.isPaid()) {
            setStatus(holder, context, R.string.status_paid, R.color.success, R.color.success_container);
            setAction(holder, context, R.string.view_details, R.color.ink, v -> listener.onBookingClick(booking));
        } else if (booking.isActive()) {
            setStatus(holder, context, R.string.status_active, R.color.success, R.color.success_container);
            setAction(holder, context, R.string.view_details, R.color.ink, v -> listener.onBookingClick(booking));
        } else {
            setStatus(holder, context, R.string.status_cancelled, R.color.text_secondary, R.color.surface_muted);
            setAction(holder, context, R.string.delete_booking, R.color.text_secondary, v -> listener.onDelete(booking));
        }
        holder.itemView.setOnClickListener(v -> listener.onBookingClick(booking));
    }

    static void setStatus(BookingViewHolder holder, Context context, int text, int color, int background) {
        holder.tvStatus.setText(text);
        holder.tvStatus.setTextColor(ContextCompat.getColor(context, color));
        holder.tvStatus.setBackgroundTintList(ContextCompat.getColorStateList(context, background));
    }

    static void setAction(BookingViewHolder holder, Context context, int text, int color, View.OnClickListener click) {
        holder.btnAction.setText(text);
        holder.btnAction.setTextColor(ContextCompat.getColor(context, color));
        holder.btnAction.setOnClickListener(click);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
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
