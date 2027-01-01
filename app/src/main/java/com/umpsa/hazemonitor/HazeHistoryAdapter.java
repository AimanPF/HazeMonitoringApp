package com.umpsa.hazemonitor;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HazeHistoryAdapter extends RecyclerView.Adapter<HazeHistoryAdapter.ViewHolder> {

    private final List<HazeRecord> recordList;

    public HazeHistoryAdapter(List<HazeRecord> recordList) {
        this.recordList = recordList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_haze_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HazeRecord record = recordList.get(position);
        int api = record.getApiReading();

        holder.tvApi.setText(String.valueOf(api));
        holder.tvLocation.setText(record.getLocationName() + ", " + record.getState());
        holder.tvDateTime.setText(record.getDate() + " " + record.getTime());
        holder.tvRecommendation.setText(record.getRecommendation());

        String status;
        int color;
        if (api <= 50) {
            status = "Good";
            color = Color.parseColor("#2E7D32");
        } else if (api <= 100) {
            status = "Moderate";
            color = Color.parseColor("#1565C0");
        } else if (api <= 200) {
            status = "Unhealthy";
            color = Color.parseColor("#EF6C00");
        } else if (api <= 300) {
            status = "Very Unhealthy";
            color = Color.parseColor("#C62828");
        } else {
            status = "Hazardous";
            color = Color.parseColor("#4A148C");
        }

        holder.tvStatus.setText(status);
        holder.tvStatus.setBackgroundColor(color);
    }

    @Override
    public int getItemCount() {
        return recordList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvApi, tvStatus, tvDateTime, tvLocation, tvRecommendation;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvApi = itemView.findViewById(R.id.tvItemApi);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
            tvDateTime = itemView.findViewById(R.id.tvItemDateTime);
            tvLocation = itemView.findViewById(R.id.tvItemLocation);
            tvRecommendation = itemView.findViewById(R.id.tvItemRecommendation);
        }
    }
}