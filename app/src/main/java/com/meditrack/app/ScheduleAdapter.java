package com.meditrack.app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ViewHolder> {

    private final Context context;
    private final List<Medicine> medicineList;
    private final DatabaseHelper dbHelper;

    public ScheduleAdapter(Context context, List<Medicine> medicineList, DatabaseHelper dbHelper) {
        this.context = context;
        this.medicineList = medicineList;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_schedule, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Medicine med = medicineList.get(position);
        holder.tvName.setText(med.getName() + " (" + med.getDosage() + ")");
        String inst = (med.getInstructions() != null && !med.getInstructions().isEmpty()) ? " • " + med.getInstructions() : "";
        holder.tvTime.setText(med.getTime() + inst + " [" + med.getStatus() + "]");

        holder.btnTaken.setOnClickListener(v -> {
            String now = new SimpleDateFormat("hh:mm a (dd MMM yyyy)", Locale.getDefault()).format(new Date());
            dbHelper.updateMedicineStatus(med.getId(), "Taken");
            dbHelper.addHistoryRecord(med.getName(), "Taken", "Taken at " + now);
            med.setStatus("Taken");
            notifyItemChanged(position);
            Toast.makeText(context, med.getName() + " marked as Taken ✔", Toast.LENGTH_SHORT).show();
        });

        holder.btnMissed.setOnClickListener(v -> {
            String now = new SimpleDateFormat("hh:mm a (dd MMM yyyy)", Locale.getDefault()).format(new Date());
            dbHelper.updateMedicineStatus(med.getId(), "Missed");
            dbHelper.addHistoryRecord(med.getName(), "Missed", "Missed at " + now);
            med.setStatus("Missed");
            notifyItemChanged(position);
            Toast.makeText(context, med.getName() + " marked as Missed", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTime;
        Button btnTaken, btnMissed;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemMedName);
            tvTime = itemView.findViewById(R.id.tvItemMedTime);
            btnTaken = itemView.findViewById(R.id.btnMarkTaken);
            btnMissed = itemView.findViewById(R.id.btnMarkMissed);
        }
    }
}
