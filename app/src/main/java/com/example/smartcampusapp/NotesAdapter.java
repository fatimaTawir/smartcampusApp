package com.example.smartcampusapp;

import android.view.*;
        import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.VH> {

    List<Map<String, Object>> data;

    public NotesAdapter(List<Map<String, Object>> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Map<String, Object> item = data.get(pos);
        h.title.setText(String.valueOf(item.getOrDefault("title", "Untitled")));
        h.content.setText(String.valueOf(item.getOrDefault("content", "")));
        h.author.setText("Shared by: " + item.getOrDefault("author", "unknown"));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, content, author;
        VH(View v) {
            super(v);
            title   = v.findViewById(R.id.tvNoteTitle);
            content = v.findViewById(R.id.tvNoteContent);
            author  = v.findViewById(R.id.tvNoteAuthor);
        }
    }
}