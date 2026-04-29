package com.example.smartcampusapp;

import android.os.Bundle;
import android.widget.*;
        import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
        import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
        import java.util.*;

public class ChatActivity extends AppCompatActivity {

    EditText etMessage;
    RecyclerView rv;
    List<Map<String, Object>> messages = new ArrayList<>();
    ChatAdapter adapter;
    FirebaseFirestore db;
    String myEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        db = FirebaseFirestore.getInstance();
        myEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        rv = findViewById(R.id.rvChat);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChatAdapter(messages);
        rv.setAdapter(adapter);

        etMessage = findViewById(R.id.etMessage);

        // Listen for new messages in real time
        db.collection("chat")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;
                    messages.clear();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        messages.add(doc.getData());
                    }
                    adapter.notifyDataSetChanged();
                    if (!messages.isEmpty()) {
                        rv.scrollToPosition(messages.size() - 1);
                    }
                });

        findViewById(R.id.btnSend).setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (text.isEmpty()) return;

            Map<String, Object> msg = new HashMap<>();
            msg.put("text", text);
            msg.put("sender", myEmail);
            msg.put("timestamp", new Date());

            db.collection("chat").add(msg)
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Send failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());

            etMessage.setText("");
        });
    }
}