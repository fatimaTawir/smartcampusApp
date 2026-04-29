package com.example.smartcampusapp;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class ProfileActivity extends AppCompatActivity {

    EditText etFullName, etCourse, etYear, etStudentId;
    TextView tvProfileName, tvProfileEmail;
    Button btnSaveProfile;
    FirebaseFirestore db;
    String userId;
    String email; // moved to field level for clarity (optional)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        email = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        etFullName    = findViewById(R.id.etFullName);
        etCourse      = findViewById(R.id.etCourse);
        etYear        = findViewById(R.id.etYear);
        etStudentId   = findViewById(R.id.etStudentId);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail= findViewById(R.id.tvProfileEmail);
        btnSaveProfile= findViewById(R.id.btnSaveProfile);

        tvProfileEmail.setText(email);

        // Load existing profile – FIXED: using getString() with null check
        db.collection("profiles").document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        // Safe getString – returns null if field missing
                        String fullName = doc.getString("fullName");
                        String course = doc.getString("course");
                        String year = doc.getString("year");
                        String studentId = doc.getString("studentId");

                        etFullName.setText(fullName != null ? fullName : "");
                        etCourse.setText(course != null ? course : "");
                        etYear.setText(year != null ? year : "");
                        etStudentId.setText(studentId != null ? studentId : "");

                        String displayName = (fullName != null && !fullName.isEmpty()) ? fullName : "Student";
                        tvProfileName.setText(displayName);
                    }
                })
                .addOnFailureListener(e -> {
                    // Optional: handle load error (e.g., show toast)
                    Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                });

        btnSaveProfile.setOnClickListener(v -> {
            String name      = etFullName.getText().toString().trim();
            String course    = etCourse.getText().toString().trim();
            String year      = etYear.getText().toString().trim();
            String studentId = etStudentId.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> profile = new HashMap<>();
            profile.put("fullName", name);
            profile.put("course", course);
            profile.put("year", year);
            profile.put("studentId", studentId);
            profile.put("email", email);
            profile.put("timestamp", new Date());

            db.collection("profiles")
                    .document(userId)
                    .set(profile)
                    .addOnSuccessListener(r -> {
                        tvProfileName.setText(name);
                        Toast.makeText(this, "Profile saved! ✅", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });
    }
}