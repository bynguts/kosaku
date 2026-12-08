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
import com.example.kosku.model.Conversation;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Inbox rows: one chat per kos. */
public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {

    public interface OnConversationClickListener {
        void onConversationClick(Conversation conversation);
    }

    private final List<Conversation> items = new ArrayList<>();
    private final OnConversationClickListener listener;

    public ConversationAdapter(OnConversationClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<Conversation> conversations) {
        items.clear();
        items.addAll(conversations);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ConversationViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_conversation, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        Conversation conv = items.get(position);
        Context context = holder.itemView.getContext();
        KosImageHelper.bind(holder.imgKos, conv.kosId, conv.kosColorIndex, 26);
        holder.tvKosName.setText(conv.kosName);
        holder.tvOwner.setText(conv.ownerName);
        holder.tvTime.setText(FormatUtils.chatTime(conv.lastSentAt, new Date()));
        holder.tvLastMessage.setText(conv.lastFromUser
                ? context.getString(R.string.chat_you_prefix, conv.lastMessage) : conv.lastMessage);
        boolean unread = conv.unread > 0;
        holder.tvUnread.setVisibility(unread ? View.VISIBLE : View.GONE);
        holder.tvUnread.setText(String.valueOf(conv.unread));
        holder.tvLastMessage.setTextColor(ContextCompat.getColor(context, unread ? R.color.ink : R.color.text_secondary));
        holder.itemView.setOnClickListener(v -> listener.onConversationClick(conv));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ConversationViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgKos;
        final TextView tvKosName, tvOwner, tvTime, tvLastMessage, tvUnread;

        ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            imgKos = itemView.findViewById(R.id.imgKos);
            tvKosName = itemView.findViewById(R.id.tvKosName);
            tvOwner = itemView.findViewById(R.id.tvOwner);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvUnread = itemView.findViewById(R.id.tvUnread);
        }
    }
}
