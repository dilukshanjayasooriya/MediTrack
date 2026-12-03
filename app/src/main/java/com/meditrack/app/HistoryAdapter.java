package com.meditrack.app;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private final Context context;
    private final List<HistoryRecord> historyList;

    public HistoryAdapter(Context context, List<HistoryRecord> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryRecord record = historyList.get(position);
        holder.tvName.setText(record.getMedicineName());
        holder.tvTimestamp.setText(record.getTimestamp());

        if ("Missed".equalsIgnoreCase(record.getStatus())) {
            holder.tvIcon.setText("✖");
            holder.tvIcon.setTextColor(Color.parseColor("#D93025"));
            holder.tvIcon.setBackgroundResource(R.drawable.bg_badge_missed);
        } else {
            holder.tvIcon.setText("✔");
            holder.tvIcon.setTextColor(Color.parseColor("#1E8E3E"));
            holder.tvIcon.setBackgroundResource(R.drawable.bg_badge_taken);
        }
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvName, tvTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tvHistoryIcon);
            tvName = itemView.findViewById(R.id.tvHistoryMedName);
            tvTimestamp = itemView.findViewById(R.id.tvHistoryTimestamp);
        }
    }
}
