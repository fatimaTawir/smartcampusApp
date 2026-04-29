package com.example.smartcampusapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.google.firebase.firestore.*;
import java.util.*;

public class TimetableActivity extends AppCompatActivity {

    List<Map<String, Object>> list = new ArrayList<>();
    TimetableAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timetable);

        RecyclerView rv = findViewById(R.id.rvTimetable);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TimetableAdapter(list);
        rv.setAdapter(adapter);

        // Load timetable from Firestore
        FirebaseFirestore.getInstance()
                .collection("timetable")
                .orderBy("order", Query.Direction.ASCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;
                    list.clear();
                    for (DocumentSnapshot doc :
                            snap.getDocuments()) {
                        list.add(doc.getData());
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}