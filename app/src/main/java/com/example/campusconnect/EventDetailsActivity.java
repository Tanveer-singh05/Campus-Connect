package com.example.campusconnect;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventDetailsActivity extends AppCompatActivity {

    TextView name, description, time, location, lastDate, eventDate, eventHostEmail, eventEligibility;
    String role,status;
    ImageView eventImage;
    Button approveBtn, rejectBtn, registerBtn, btnEdit,btnDelete,btnDownload ;
    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        name = findViewById(R.id.eventName);
        description = findViewById(R.id.eventDescription);
        time = findViewById(R.id.eventTime);
        location = findViewById(R.id.eventLocation);
        lastDate = findViewById(R.id.lastDate);
        registerBtn = findViewById(R.id.registerBtn);
        eventImage = findViewById(R.id.eventImage);
        eventDate = findViewById(R.id.eventDate);
        eventHostEmail = findViewById(R.id.eventHostEmail);
        eventEligibility = findViewById(R.id.eventEligibility);
        approveBtn = findViewById(R.id.approveBtn);
        rejectBtn = findViewById(R.id.rejectBtn);
        approveBtn.setVisibility(View.GONE);
        rejectBtn.setVisibility(View.GONE);
        registerBtn.setVisibility(View.GONE);
        btnEdit = findViewById(R.id.btnEdit);
        btnEdit.setVisibility(View.GONE);
        btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setVisibility(View.GONE);
        btnDownload = findViewById(R.id.btnDownload);
        btnDownload.setVisibility(View.GONE);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Log.e("AUTH_DEBUG", "User is NULL");
        } else {
            Log.e("AUTH_DEBUG", "User UID: " + user.getUid());
        }
        String uid = (user != null) ? user.getUid() : null;
        role = getSharedPreferences("CampusConnect", MODE_PRIVATE)
                .getString("role", "");
        Log.d("ROLE_CHECK", "Role: " + role);
            if ("admin".equals(role)) {
                approveBtn.setVisibility(View.VISIBLE);
                rejectBtn.setVisibility(View.VISIBLE);
            }

            if ("student".equals(role)) {
                registerBtn.setVisibility(View.VISIBLE);
            }



        approveBtn.setOnClickListener(v -> {
            approveBtn.setEnabled(false);
            if ("admin".equals(role)) {
                updateEventStatus("approved");
                approveBtn.setText("Approved");
            } else {
                approveBtn.setEnabled(true);
                Toast.makeText(this, "Unauthorized access", Toast.LENGTH_SHORT).show();
            }
        });
        rejectBtn.setOnClickListener(v -> {
            rejectBtn.setEnabled(false);
            if ("admin".equals(role)) {
                updateEventStatus("rejected");
                rejectBtn.setText("Rejected");
            } else {
                rejectBtn.setEnabled(true);
                Toast.makeText(this, "Unauthorized access", Toast.LENGTH_SHORT).show();
            }
        });



        Intent intent = getIntent();
        String eventId = intent.getStringExtra("eventId");
        if (eventId == null) {
            Toast.makeText(this, "Event ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        btnEdit.setOnClickListener(v -> {
            Intent intent1 = new Intent(EventDetailsActivity.this, AddEventActivity.class);
            intent1.putExtra("eventId", eventId);
            startActivity(intent1);
        });
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Event")
                    .setMessage("Are you sure you want to delete this event?")
                    .setPositiveButton("Yes", (d, w) -> deleteEvent())
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        btnDownload.setOnClickListener(v -> {
            db.collection("events")
                    .document(eventId)
                    .collection("participants")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            downloadCSV(queryDocumentSnapshots.getDocuments());
                        } else {
                            Toast.makeText(this, "No participants found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to fetch participants", Toast.LENGTH_SHORT).show()
                    );
        });
        if (eventId != null) {
            db.collection("events").document(eventId).get().addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    String currentUid = FirebaseAuth.getInstance().getUid();
                    String hostId = doc.getString("hostId");

                    if (currentUid != null && currentUid.equals(hostId)) {
                        btnEdit.setVisibility(View.VISIBLE);
                        btnDelete.setVisibility(View.VISIBLE);
                    }
                    Timestamp lastDateTs = doc.getTimestamp("lastDate");
                    Timestamp now = Timestamp.now();

                    if (lastDateTs != null && now.compareTo(lastDateTs) > 0
                            && currentUid != null && currentUid.equals(hostId)) {

                        btnDownload.setVisibility(View.VISIBLE);
                    }
                    name.setText(doc.getString("title"));
                    description.setText(doc.getString("description"));
                    location.setText("Location: " + doc.getString("location"));
                    time.setText("Time: " + doc.getString("startTime"));
                    eventHostEmail.setText("Hosted by: " + doc.getString("hostEmail"));
                    com.google.firebase.Timestamp lastTs = doc.getTimestamp("lastDate");
                    if (lastTs != null) {
                        java.text.SimpleDateFormat sdf =
                                new java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault());

                        lastDate.setText("Last Date: " + sdf.format(lastTs.toDate()));
                    }

                    com.google.firebase.Timestamp ts = doc.getTimestamp("date");
                    if (ts != null) {
                        java.text.SimpleDateFormat sdf =
                                new java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault());
                        eventDate.setText("Date: " + sdf.format(ts.toDate()));
                    }

                    String imageUrl = doc.getString("imageUrl");
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(this).load(imageUrl).into(eventImage);
                    }

                    ArrayList<String> eligibilityList = (ArrayList<String>) doc.get("eligibility");
                    if (eligibilityList != null) {
                        eventEligibility.setText("Eligible: " + eligibilityList.toString());
                    }
                }
            });
        }

        if (user != null && eventId != null) {
            checkAlreadyRegistered(eventId, user.getUid());
        }

        String uid2 = FirebaseAuth.getInstance().getUid();
        if (uid2 != null) {
            db.collection("users").document(uid2).get().addOnSuccessListener(userDoc -> {
                String studentCourse = userDoc.getString("course");
                checkEligibility(studentCourse);
            });
        }
        

        registerBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirm Registration")
                    .setMessage("Do you want to register for this event?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        if (user != null) {
                            registerForEvent(user.getUid());
                        } else {
                            Toast.makeText(this, "Please login to register", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    private void registerForEvent(String uid) {
        String eventId = getIntent().getStringExtra("eventId");
        if (eventId == null) return;
        db.collection("students").document(uid).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                processStudent(doc, uid);
            } else {
                db.collection("students").whereEqualTo("uid", uid).get()
                        .addOnSuccessListener(query -> {
                            if (!query.isEmpty()) {
                                processStudent(query.getDocuments().get(0), uid);
                            } else {
                                Toast.makeText(this, "Student data not found", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }

    private void incrementParticipationCount(DocumentSnapshot studentDoc) {
        Long count = studentDoc.getLong("participationCount");
        if (count == null) count = 0L;
        studentDoc.getReference().update("participationCount", count + 1);
    }

    private void checkEligibility(String studentCourse) {
        ArrayList<String> eligibilityList = (ArrayList<String>) getIntent().getSerializableExtra("eligibilityList");
        if (eligibilityList != null && studentCourse != null) {
            if (eligibilityList.contains("ALL")) {
                return;
            }

            if (!eligibilityList.contains(studentCourse)) {
                registerBtn.setEnabled(false);
                registerBtn.setText("Not Eligible");
            }
        }
    }

    private void checkAlreadyRegistered(String eventId, String uid) {
        db.collection("events")
                .document(eventId)
                .collection("participants")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        registerBtn.setEnabled(false);
                        registerBtn.setText("Already Registered");
                    }
                });
    }

    private void processStudent(DocumentSnapshot studentDoc, String uid) {
        String eventId = getIntent().getStringExtra("eventId");
        if (eventId == null) return;

        String name = studentDoc.getString("name");
        String rollNumber = studentDoc.getString("rollNumber");
        String email = studentDoc.getString("email");
        String department = studentDoc.getString("department");
        String course = studentDoc.getString("course");
        Long semester = studentDoc.getLong("semester");
        String phone = studentDoc.getString("phone");

        Map<String, Object> participant = new HashMap<>();
        participant.put("name", name);
        participant.put("rollNumber", rollNumber);
        participant.put("uid", uid);
        participant.put("email", email);
        participant.put("department", department);
        participant.put("course", course);
        participant.put("semester", semester);
        participant.put("phone", phone);
        participant.put("joinedAt", com.google.firebase.Timestamp.now());

        db.collection("events")
                .document(eventId)
                .update("participants", com.google.firebase.firestore.FieldValue.arrayUnion(uid));

        db.collection("events")
                .document(eventId)
                .collection("participants")
                .document(uid)
                .set(participant)
                .addOnSuccessListener(a -> {
                    Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show();
                    registerBtn.setEnabled(false);
                    registerBtn.setText("Registered");
                    incrementParticipationCount(studentDoc);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Registration Failed", Toast.LENGTH_SHORT).show()
                );
    }

    private void updateEventStatus(String status) {
        String eventId = getIntent().getStringExtra("eventId");
        if (eventId == null) {
            Toast.makeText(this, "Event ID missing", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("events")
                .document(eventId)
                .update("status", status)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Event " + status, Toast.LENGTH_SHORT).show();
                    approveBtn.setEnabled(false);
                    rejectBtn.setEnabled(false);
                    approveBtn.setAlpha(0.5f);
                    rejectBtn.setAlpha(0.5f);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
    private void deleteEvent() {
        String eventId = getIntent().getStringExtra("eventId");

        FirebaseFirestore.getInstance()
                .collection("events")
                .document(eventId)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Event Deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Delete Failed", Toast.LENGTH_SHORT).show()
                );
    }
    private void downloadCSV(List<DocumentSnapshot> participants) {
        try {
            String eventName = name.getText().toString(); // OR pass from Firestore
            String cleanName = eventName.replaceAll("[^a-zA-Z0-9]", "_");
            String fileName = cleanName + "_participants.csv";
            File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
            FileWriter writer = new FileWriter(file);

            writer.append("Name,Email,Roll Number,Department,Course,Semester,Phone\n");

            for (DocumentSnapshot doc : participants) {
                writer.append(doc.getString("name")).append(",");
                writer.append(doc.getString("email")).append(",");
                writer.append(doc.getString("rollNumber")).append(",");
                writer.append(doc.getString("department")).append(",");
                writer.append(doc.getString("course")).append(",");
                writer.append(String.valueOf(doc.getLong("semester"))).append(",");
                writer.append(doc.getString("phone")).append("\n");
            }

            writer.flush();
            writer.close();

            Toast.makeText(this, "CSV Saved", Toast.LENGTH_SHORT).show();

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "text/csv");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Open CSV with"));

        } catch (Exception e) {
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
        }
    }

}
