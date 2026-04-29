package com.example.smartcampusapp;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class TimetableAdapter extends
        RecyclerView.Adapter<TimetableAdapter.VH> {

    List<Map<String, Object>> data;

    public TimetableAdapter(List<Map<String, Object>> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent,
                                 int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_timetable, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Map<String, Object> item = data.get(pos);
        h.day.setText(String.valueOf(
                item.getOrDefault("day", "")));
        h.time.setText(String.valueOf(
                item.getOrDefault("time", "")));
        h.subject.setText(String.valueOf(
                item.getOrDefault("subject", "")));
        h.venue.setText("📍 " + String.valueOf(
                item.getOrDefault("venue", "")));
        h.lecturer.setText("👨‍🏫 " + String.valueOf(
                item.getOrDefault("lecturer", "")));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView day, time, subject, venue, lecturer;
        VH(View v) {
            super(v);
            day      = v.findViewById(R.id.tvDay);
            time     = v.findViewById(R.id.tvTime);
            subject  = v.findViewById(R.id.tvSubject);
            venue    = v.findViewById(R.id.tvVenue);
            lecturer = v.findViewById(R.id.tvLecturer);
        }
    }
}