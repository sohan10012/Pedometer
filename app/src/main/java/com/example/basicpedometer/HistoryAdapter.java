package com.example.basicpedometer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * RecyclerView Adapter for history entries.
 * Uses item_history.xml for each row.
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryVH> {

    private final List<HistoryModel> items;

    public HistoryAdapter(List<HistoryModel> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public HistoryVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new HistoryVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryVH holder, int position) {
        HistoryModel m = items.get(position);
        holder.dateText.setText(m.getDate());
        holder.stepsText.setText(String.valueOf(m.getSteps()));
        // small toast on tap to show trend suggestion
        holder.itemView.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), m.getDate() + ": " + m.getSteps() + " steps", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HistoryVH extends RecyclerView.ViewHolder {
        TextView dateText, stepsText;

        HistoryVH(@NonNull View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.h_date);
            stepsText = itemView.findViewById(R.id.h_steps);
        }
    }
}
