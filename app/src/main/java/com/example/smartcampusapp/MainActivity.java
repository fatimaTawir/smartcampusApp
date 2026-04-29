package com.example.smartcampusapp;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessaging;

public class MainActivity extends AppCompatActivity {

    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        TextView tvEmail = findViewById(R.id.tvEmail);
        tvEmail.setText(user.getEmail());

        // Request notification permission for Android 13+
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), isGranted -> {
                    if (isGranted) {
                        subscribeToNotifications();
                    }
                });
        askNotificationPermission();

        findViewById(R.id.btnNotes).setOnClickListener(v ->
                startActivity(new Intent(this, NotesActivity.class)));

        findViewById(R.id.btnEvents).setOnClickListener(v ->
                startActivity(new Intent(this, EventsActivity.class)));

        findViewById(R.id.btnChat).setOnClickListener(v ->
                startActivity(new Intent(this, ChatActivity.class)));
        findViewById(R.id.btnTimetable).setOnClickListener(v ->
                startActivity(new Intent(this,
                        TimetableActivity.class)));
        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(this,
                        ProfileActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                subscribeToNotifications();
            } else {
                requestPermissionLauncher.launch(
                        android.Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            subscribeToNotifications();
        }
    }

    private void subscribeToNotifications() {
        // Subscribe to general campus topic
        FirebaseMessaging.getInstance()
                .subscribeToTopic("campus_updates")
                .addOnCompleteListener(task -> {
                    // Successfully subscribed
                });
    }
}