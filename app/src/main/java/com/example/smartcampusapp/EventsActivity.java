package com.example.smartcampusapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.google.firebase.firestore.*;
import java.util.*;

public class EventsActivity extends AppCompatActivity {

    List<Map<String, Object>> eventsList = new ArrayList<>();
    NotesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes); // reuses same layout

        // Hide the Add button — only admins add events
        findViewById(R.id.btnAddNote).setVisibility(android.view.View.GONE);

        RecyclerView rv = findViewById(R.id.rvNotes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotesAdapter(eventsList);
        rv.setAdapter(adapter);

        FirebaseFirestore.getInstance()
                .collection("events")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;
                    eventsList.clear();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        eventsList.add(doc.getData());
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
