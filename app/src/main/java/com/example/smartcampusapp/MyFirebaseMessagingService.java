package com.example.smartcampusapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.HashMap;
import java.util.Map;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "FCM_Service";
    private static final String CHANNEL_ID = "smartcampus_channel";
    private static final String CHANNEL_NAME = "SmartCampus Notifications";
    private static final String CHANNEL_DESC = "Campus updates and alerts";

    // Create channel once (called from showNotification but only creates if not exists)
    private void createNotificationChannel() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription(CHANNEL_DESC);
            nm.createNotificationChannel(channel);
        }
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "From: " + remoteMessage.getFrom());

        String title = "SmartCampus";
        String body = "You have a new notification";

        // Get notification payload
        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle();
            body = remoteMessage.getNotification().getBody();
        }

        // Optional: handle data payload (if your admin sends extra data)
        if (remoteMessage.getData().size() > 0) {
            // Example: get custom field
            String type = remoteMessage.getData().get("type");
            Log.d(TAG, "Data message type: " + type);
        }

        showNotification(title, body);
    }

    private void showNotification(String title, String body) {
        createNotificationChannel(); // safe to call every time (channel only created once)

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info) // TODO: replace with your own icon
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVibrate(new long[]{0, 500, 200, 500});

        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.notify((int) System.currentTimeMillis(), builder.build());
    }

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "New token: " + token);
        saveTokenToFirestore(token);
    }

    private void saveTokenToFirestore(String token) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("timestamp", new java.util.Date());
        data.put("userId", userId); // helpful for admin

        if (userId != null) {
            // Use user's UID as document ID to avoid duplicates
            db.collection("fcm_tokens").document(userId).set(data)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Token saved for user: " + userId))
                    .addOnFailureListener(e -> Log.e(TAG, "Error saving token", e));
        } else {
            // No user logged in – just add as new doc (less ideal)
            db.collection("fcm_tokens").add(data)
                    .addOnSuccessListener(docRef -> Log.d(TAG, "Token saved (no user)"))
                    .addOnFailureListener(e -> Log.e(TAG, "Error saving token", e));
        }
    }
}