package com.example.campusconnect;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;

public class FeedbackActivity extends AppCompatActivity {

    EditText feedbackName, feedbackEmail, feedbackMessage;
    RatingBar ratingBar;
    Button submitBtn;

    DatabaseReference dbRef;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feedback);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Feedback");
        }

        feedbackName = findViewById(R.id.feedbackName);
        feedbackEmail = findViewById(R.id.feedbackEmail);
        feedbackMessage = findViewById(R.id.feedbackMessage);
        ratingBar = findViewById(R.id.ratingBar);
        submitBtn = findViewById(R.id.submitBtn);

        dbRef = FirebaseDatabase.getInstance().getReference("feedbacks");
        mAuth = FirebaseAuth.getInstance();
        String uid = mAuth.getUid();
        if (uid != null) {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            feedbackName.setText(doc.getString("name"));
                        }
                    });
        }

        if (mAuth.getCurrentUser() != null) {
            feedbackEmail.setText(mAuth.getCurrentUser().getEmail());
            feedbackEmail.setEnabled(false);
        }

        submitBtn.setOnClickListener(v -> {
            String name = feedbackName.getText().toString().trim();
            String email = feedbackEmail.getText().toString().trim();
            String message = feedbackMessage.getText().toString().trim();
            float rating = ratingBar.getRating();
            if (name.isEmpty()) {
                feedbackName.setError("Enter name");
                return;
            }

            if (email.isEmpty()) {
                feedbackEmail.setError("Enter email");
                return;
            }

            if (message.isEmpty()) {
                feedbackMessage.setError("Message is required");
                return;
            }

            submitBtn.setEnabled(false);

            String feedbackId = dbRef.push().getKey();
            long timestamp = System.currentTimeMillis();
            Feedback feedback = new Feedback(name, email, message, rating, timestamp);

            if (feedbackId != null) {
                dbRef.child(feedbackId).setValue(feedback)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Feedback Submitted!", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            submitBtn.setEnabled(true);
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            } else {
                submitBtn.setEnabled(true);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
