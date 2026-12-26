package com.example.projetmobile.adapter;

import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.R;
import com.example.projetmobile.model.ChatMessage;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private final List<ChatMessage> list;

    public ChatAdapter(List<ChatMessage> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage msg = list.get(position);
        boolean isUser = "User".equalsIgnoreCase(msg.getSenderRole());

        holder.tvSender.setText(isUser ? "Vous" : "Compagnon CHIFAA 🎀");
        holder.tvMessageText.setText(msg.getMessageText());
        holder.tvTimestamp.setText(msg.getTimestamp());

        if (isUser) {
            holder.layoutBubble.setBackgroundResource(R.color.pink_light);
            ((LinearLayout) holder.itemView).setGravity(Gravity.END);
        } else {
            if (msg.isDistressFlag()) {
                holder.layoutBubble.setBackgroundColor(Color.parseColor("#FFCDD2"));
            } else {
                holder.layoutBubble.setBackgroundColor(Color.WHITE);
            }
            ((LinearLayout) holder.itemView).setGravity(Gravity.START);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutBubble;
        TextView tvSender, tvMessageText, tvTimestamp;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutBubble = itemView.findViewById(R.id.layoutMessageBubble);
            tvSender = itemView.findViewById(R.id.tvSender);
            tvMessageText = itemView.findViewById(R.id.tvMessageText);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }
    }
}
