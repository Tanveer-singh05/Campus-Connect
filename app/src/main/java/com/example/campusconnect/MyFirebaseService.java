package com.example.campusconnect;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessagingService;

public class MyFirebaseService extends FirebaseMessagingService {

    @Override
    public void onNewToken(String token) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getUid() != null) {
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(auth.getUid())
                    .update("fcmToken", token);
        }
    }
}
