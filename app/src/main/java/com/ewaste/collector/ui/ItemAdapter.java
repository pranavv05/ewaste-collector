package com.ewaste.collector.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ewaste.collector.R;
import com.ewaste.collector.data.ItemWithRequestCount;

import java.util.ArrayList;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.Holder> {

    public interface Listener {
        void onRequestPickup(ItemWithRequestCount row);

        void onDelete(ItemWithRequestCount row);
    }

    private final List<ItemWithRequestCount> rows = new ArrayList<>();
    private final Listener listener;

    public ItemAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<ItemWithRequestCount> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ewaste, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        ItemWithRequestCount row = rows.get(position);
        h.tvName.setText(row.item.name);
        h.tvDetails.setText(row.item.category + "  |  Qty " + row.item.quantity
                + "  |  " + row.item.condition);
        boolean requested = row.activeRequests > 0;
        h.tvStatus.setText(requested ? "Pickup requested" : "Not requested");
        h.btnRequest.setEnabled(!requested);
        h.btnRequest.setOnClickListener(v -> listener.onRequestPickup(row));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(row));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvDetails;
        final TextView tvStatus;
        final Button btnRequest;
        final Button btnDelete;

        Holder(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvDetails = v.findViewById(R.id.tvDetails);
            tvStatus = v.findViewById(R.id.tvStatus);
            btnRequest = v.findViewById(R.id.btnRequest);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
