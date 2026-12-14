package com.ewaste.collector.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ewaste.collector.R;
import com.ewaste.collector.data.RequestDetail;
import com.ewaste.collector.util.StatusFlow;

import java.util.ArrayList;
import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.Holder> {

    public interface Listener {
        void onCancel(RequestDetail r);

        void onAdvance(RequestDetail r);
    }

    private final List<RequestDetail> rows = new ArrayList<>();
    private final Listener listener;

    public RequestAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<RequestDetail> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        RequestDetail r = rows.get(position);
        h.tvTitle.setText(r.itemName + "  (" + r.category + ", Qty " + r.quantity + ")");
        h.tvWhen.setText("Pickup: " + r.pickupDate + ", " + r.timeSlot);
        h.tvAddress.setText(r.address);
        h.tvStatus.setText(r.status);
        h.tvTracker.setText(buildTracker(r.status));
        h.btnCancel.setVisibility(StatusFlow.canCancel(r.status) ? View.VISIBLE : View.GONE);
        h.btnAdvance.setVisibility(StatusFlow.next(r.status) != null ? View.VISIBLE : View.GONE);
        h.btnCancel.setOnClickListener(v -> listener.onCancel(r));
        h.btnAdvance.setOnClickListener(v -> listener.onAdvance(r));
    }

    /** Text tracker, e.g. "● Pending  ›  ● Scheduled  ›  ○ Out for Pickup  ›  ○ Collected". */
    static String buildTracker(String status) {
        if (StatusFlow.CANCELLED.equals(status)) {
            return "Request cancelled";
        }
        int current = StatusFlow.stageIndex(status);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < StatusFlow.STAGES.length; i++) {
            if (i > 0) {
                sb.append("  >  ");
            }
            sb.append(i <= current ? "● " : "○ ").append(StatusFlow.STAGES[i]);
        }
        return sb.toString();
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvWhen;
        final TextView tvAddress;
        final TextView tvStatus;
        final TextView tvTracker;
        final Button btnCancel;
        final Button btnAdvance;

        Holder(@NonNull View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvWhen = v.findViewById(R.id.tvWhen);
            tvAddress = v.findViewById(R.id.tvAddress);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvTracker = v.findViewById(R.id.tvTracker);
            btnCancel = v.findViewById(R.id.btnCancel);
            btnAdvance = v.findViewById(R.id.btnAdvance);
        }
    }
}
