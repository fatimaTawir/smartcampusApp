package com.example.smartcampusapp;


import android.view.*;
        import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.VH> {

    List<Map<String, Object>> data;

    public ChatAdapter(List<Map<String, Object>> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Map<String, Object> item = data.get(pos);
        h.sender.setText(String.valueOf(item.getOrDefault("sender", "unknown")));
        h.message.setText(String.valueOf(item.getOrDefault("text", "")));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView sender, message;
        VH(View v) {
            super(v);
            sender  = v.findViewById(R.id.tvSender);
            message = v.findViewById(R.id.tvMessage);
        }
    }
}