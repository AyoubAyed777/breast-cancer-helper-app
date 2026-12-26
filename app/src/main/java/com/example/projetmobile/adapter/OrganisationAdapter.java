package com.example.projetmobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.R;
import com.example.projetmobile.model.Organisation;

import java.util.List;

public class OrganisationAdapter extends RecyclerView.Adapter<OrganisationAdapter.OrgViewHolder> {

    public interface OnCallClickListener {
        void onCallClick(Organisation org);
    }

    private final List<Organisation> list;
    private final OnCallClickListener listener;

    public OrganisationAdapter(List<Organisation> list, OnCallClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrgViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_organisation, parent, false);
        return new OrgViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrgViewHolder holder, int position) {
        Organisation org = list.get(position);
        holder.tvName.setText(org.getOrgName());
        holder.tvTypeGov.setText("🏷️ " + org.getServiceType() + " | 📍 " + org.getGovernorate());
        holder.tvAddress.setText("🏠 " + org.getAddress());
        holder.tvCost.setText("💰 Coût : " + org.getCost());

        holder.btnCall.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCallClick(org);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class OrgViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTypeGov, tvAddress, tvCost;
        Button btnCall;

        public OrgViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvOrgName);
            tvTypeGov = itemView.findViewById(R.id.tvOrgTypeGov);
            tvAddress = itemView.findViewById(R.id.tvOrgAddress);
            tvCost = itemView.findViewById(R.id.tvOrgCost);
            btnCall = itemView.findViewById(R.id.btnCallOrg);
        }
    }
}
