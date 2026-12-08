package com.example.kosku.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.R;
import com.example.kosku.model.ChatMessage;
import com.example.kosku.util.FormatUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Chat bubbles (user on the right, owner on the left) with a day label between days. */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private static final int TYPE_USER = 0;
    private static final int TYPE_OWNER = 1;
    private static final int TYPE_DAY = 2;

    /** Either a ChatMessage or a String day label. */
    private final List<Object> rows = new ArrayList<>();

    public void setData(List<ChatMessage> messages) {
        rows.clear();
        String lastDay = null;
        Date now = new Date();
        for (ChatMessage message : messages) {
            String sentAt = message.getSentAt() == null ? "" : message.getSentAt();
            String day = sentAt.length() >= 10 ? sentAt.substring(0, 10) : sentAt;
            if (!day.equals(lastDay)) {
                rows.add(dayLabel(day, now));
                lastDay = day;
            }
            rows.add(message);
        }
        notifyDataSetChanged();
    }

    private static String dayLabel(String dbDate, Date now) {
        if (dbDate.equals(FormatUtils.toDbDate(now))) {
            return "Today";
        }
        if (dbDate.equals(FormatUtils.toDbDate(new Date(now.getTime() - 24L * 60 * 60 * 1000)))) {
            return "Yesterday";
        }
        return FormatUtils.weekdayDate(dbDate);
    }

    @Override
    public int getItemViewType(int position) {
        Object row = rows.get(position);
        if (row instanceof String) {
            return TYPE_DAY;
        }
        return ((ChatMessage) row).isFromUser() ? TYPE_USER : TYPE_OWNER;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == TYPE_DAY ? R.layout.item_chat_day
                : viewType == TYPE_USER ? R.layout.item_chat_user : R.layout.item_chat_owner;
        return new ChatViewHolder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        Object row = rows.get(position);
        if (row instanceof String) {
            holder.tvDay.setText((String) row);
            return;
        }
        ChatMessage message = (ChatMessage) row;
        Context context = holder.itemView.getContext();
        holder.tvBody.setText(message.getBody());
        String time = FormatUtils.chatTime(message.getSentAt(), new Date());
        holder.tvTime.setText(time);
        holder.itemView.setContentDescription(context.getString(message.isFromUser()
                ? R.string.cd_message_you : R.string.cd_message_owner, message.getBody(), time));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        final TextView tvBody, tvTime, tvDay;

        ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBody = itemView.findViewById(R.id.tvBody);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvDay = itemView.findViewById(R.id.tvDay);
        }
    }
}
