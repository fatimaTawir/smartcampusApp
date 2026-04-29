package com.example.smartcampusapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.util.*;

public class NotesActivity extends AppCompatActivity {

    RecyclerView rv;
    List<Map<String, Object>> notesList = new ArrayList<>();
    NotesAdapter adapter;
    FirebaseFirestore db;
    FirebaseStorage storage;
    Uri selectedFileUri = null;
    private static final int PICK_FILE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        rv = findViewById(R.id.rvNotes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotesAdapter(notesList);
        rv.setAdapter(adapter);

        // Load notes from Firestore
        db.collection("notes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;
                    notesList.clear();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        notesList.add(doc.getData());
                    }
                    adapter.notifyDataSetChanged();
                });

        findViewById(R.id.btnAddNote).setOnClickListener(v ->
                showAddNoteDialog());
    }

    void showAddNoteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Share a Note");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Note title");
        layout.addView(etTitle);

        EditText etContent = new EditText(this);
        etContent.setHint("Description");
        etContent.setMinLines(2);
        layout.addView(etContent);

        Button btnPickFile = new Button(this);
        btnPickFile.setText("📎 Attach PDF or File");
        btnPickFile.setOnClickListener(v -> openFilePicker());
        layout.addView(btnPickFile);

        TextView tvFileName = new TextView(this);
        tvFileName.setText("No file selected");
        tvFileName.setTextSize(12);
        layout.addView(tvFileName);

        builder.setView(layout);

        builder.setPositiveButton("Share", (dialog, which) -> {
            String title   = etTitle.getText().toString().trim();
            String content = etContent.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a title",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedFileUri != null) {
                uploadFileAndSaveNote(title, content, tvFileName);
            } else {
                saveNoteToFirestore(title, content, null, null);
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        String[] mimeTypes = {"application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument" +
                        ".wordprocessingml.document",
                "image/*"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        startActivityForResult(intent, PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST
                && resultCode == RESULT_OK
                && data != null) {
            selectedFileUri = data.getData();
            Toast.makeText(this, "File selected! ✅",
                    Toast.LENGTH_SHORT).show();
        }
    }

    void uploadFileAndSaveNote(String title,
                               String content, TextView tvStatus) {
        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Uploading file...");
        pd.show();

        String fileName = "notes/" + System.currentTimeMillis()
                + "_" + title;
        StorageReference ref = storage.getReference().child(fileName);

        ref.putFile(selectedFileUri)
                .addOnSuccessListener(taskSnapshot ->
                        ref.getDownloadUrl().addOnSuccessListener(uri -> {
                            pd.dismiss();
                            saveNoteToFirestore(title, content,
                                    uri.toString(), fileName);
                            selectedFileUri = null;
                        }))
                .addOnFailureListener(e -> {
                    pd.dismiss();
                    Toast.makeText(this, "Upload failed: "
                            + e.getMessage(), Toast.LENGTH_LONG).show();
                })
                .addOnProgressListener(snapshot -> {
                    double progress = (100.0
                            * snapshot.getBytesTransferred())
                            / snapshot.getTotalByteCount();
                    pd.setMessage("Uploading: "
                            + (int) progress + "%");
                });
    }

    void saveNoteToFirestore(String title, String content,
                             String fileUrl, String fileName) {
        Map<String, Object> note = new HashMap<>();
        note.put("title", title);
        note.put("content", content);
        note.put("author",
                FirebaseAuth.getInstance()
                        .getCurrentUser().getEmail());
        note.put("timestamp", new Date());
        if (fileUrl != null) {
            note.put("fileUrl", fileUrl);
            note.put("fileName", fileName);
            note.put("hasFile", true);
        } else {
            note.put("hasFile", false);
        }

        db.collection("notes").add(note)
                .addOnSuccessListener(r ->
                        Toast.makeText(this,
                                "Note shared successfully! ✅",
                                Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}