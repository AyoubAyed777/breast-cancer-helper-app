package com.example.projetmobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.R;
import com.example.projetmobile.model.KbItem;

import java.util.List;

public class KbAdapter extends RecyclerView.Adapter<KbAdapter.KbViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(KbItem item);
    }

    private final List<KbItem> list;
    private final OnItemClickListener listener;

    public KbAdapter(List<KbItem> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public KbViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_kb, parent, false);
        return new KbViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KbViewHolder holder, int position) {
        KbItem item = list.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvTopic.setText(item.getTopic());
        holder.tvSnippet.setText(item.getContentText());
        holder.tvStatus.setText("✔ " + item.getApprovalStatus());
        holder.tvLang.setText("🌐 " + item.getLanguage());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class KbViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTopic, tvSnippet, tvStatus, tvLang;

        public KbViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvKbTitle);
            tvTopic = itemView.findViewById(R.id.tvKbTopic);
            tvSnippet = itemView.findViewById(R.id.tvKbSnippet);
            tvStatus = itemView.findViewById(R.id.tvKbStatus);
            tvLang = itemView.findViewById(R.id.tvKbLang);
        }
    }
}
