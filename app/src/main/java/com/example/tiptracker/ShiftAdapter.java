package com.example.tiptracker;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Connects the list of shifts to the RecyclerView on the History screen.
 * Each row uses the item_shift.xml layout.
 */
public class ShiftAdapter extends RecyclerView.Adapter<ShiftAdapter.ShiftViewHolder> {

    public interface OnShiftClickListener {
        void onShiftClick(Shift shift);
    }

    private final List<Shift> shifts = new ArrayList<>();
    private final OnShiftClickListener listener;

    public ShiftAdapter(OnShiftClickListener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setShifts(List<Shift> newShifts) {
        shifts.clear();
        shifts.addAll(newShifts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ShiftViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shift, parent, false);
        return new ShiftViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShiftViewHolder holder, int position) {
        Shift s = shifts.get(position);
        holder.tvDate.setText(Utils.displayDate(s.date) + " · " + s.shiftType);

        if (s.job == null || s.job.isEmpty()) {
            holder.tvJob.setVisibility(View.GONE);
        } else {
            holder.tvJob.setVisibility(View.VISIBLE);
            holder.tvJob.setText(s.job);
        }

        holder.tvDetails.setText(Utils.hours(s.hours) + " hrs · Tips " + Utils.money(s.getNetTips())
                + " · " + Utils.money(s.getHourlyRate()) + "/hr");
        holder.tvTotal.setText(Utils.money(s.getTotalEarnings()));

        if (s.hasSales()) {
            holder.tvTipPct.setVisibility(View.VISIBLE);
            holder.tvTipPct.setText(Utils.percent(s.getTipPercent()));
        } else {
            holder.tvTipPct.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onShiftClick(s));
    }

    @Override
    public int getItemCount() {
        return shifts.size();
    }

    static class ShiftViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDate, tvJob, tvDetails, tvTotal, tvTipPct;

        ShiftViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvJob = itemView.findViewById(R.id.tvItemJob);
            tvDetails = itemView.findViewById(R.id.tvItemDetails);
            tvTotal = itemView.findViewById(R.id.tvItemTotal);
            tvTipPct = itemView.findViewById(R.id.tvItemTipPct);
        }
    }
}