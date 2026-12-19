package com.example.campusconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView name, department, phone, email, tvRoll, tvCourse, tvSemester, tvCCID, tvLeftTitle, tvLeftLabel, tvRightTitle, tvRightLabel;
    private ImageView btnEdit, profileImage;
    private LinearLayout studentLayout, hostLayout;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        profileImage.setOnClickListener(v -> {
            String imageUrl = (String) profileImage.getTag();

            if (imageUrl != null && !imageUrl.isEmpty()) {
                Intent intent = new Intent(ProfileActivity.this, FullImageActivity.class);
                intent.putExtra("imageUrl", imageUrl);
                startActivity(intent);
            }
        });

        setupEditButton();
        loadUserProfile();
    }

    private void initViews() {
        name = findViewById(R.id.profileName);
        department = findViewById(R.id.profileDepartment);
        phone = findViewById(R.id.profilePhone);
        email = findViewById(R.id.profileEmail);
        tvRoll = findViewById(R.id.tvRoll);
        tvCourse = findViewById(R.id.tvCourse);
        tvSemester = findViewById(R.id.tvSemester);
        tvCCID = findViewById(R.id.tvCCID);
        tvLeftTitle = findViewById(R.id.tvLeftTitle);
        tvLeftLabel = findViewById(R.id.tvLeftLabel);
        tvRightTitle = findViewById(R.id.tvRightTitle);
        tvRightLabel = findViewById(R.id.tvRightLabel);

        studentLayout = findViewById(R.id.studentLayout);
        hostLayout = findViewById(R.id.hostLayout);

        btnEdit = findViewById(R.id.btnEditProfile);
        profileImage = findViewById(R.id.profileImage);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
    }

    private void setupEditButton() {
        btnEdit.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class))
        );
    }

    private void loadUserProfile() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    name.setText(defaultString(doc.getString("name")));
                    email.setText(defaultString(doc.getString("email")));
                    phone.setText(defaultString(doc.getString("phone")));
                    department.setText(defaultString(doc.getString("department")));

                    String imageUrl = doc.getString("profileImage");
                    profileImage.setTag(imageUrl);
                    Glide.with(this)
                            .load(imageUrl != null && !imageUrl.isEmpty()
                                    ? imageUrl + "?t=" + System.currentTimeMillis() // 🔥 force refresh
                                    : R.drawable.profile_picture_12225881)
                            .placeholder(R.drawable.profile_picture_12225881)
                            .into(profileImage);

                    String role = doc.getString("role");
                    if (role != null) {
                        tvRightTitle.setText(role.toUpperCase());
                        tvRightLabel.setText("Role");
                    }
                    if ("host".equals(role)) {

                        tvLeftLabel.setText("Events Created");

                        db.collection("hosts")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(hostDoc -> {

                                    int count = 0;

                                    if (hostDoc.exists()) {

                                        if (hostDoc.contains("eventsCount")) {
                                            Long value = hostDoc.getLong("eventsCount");
                                            if (value != null) count = value.intValue();
                                        } else {
                                            hostDoc.getReference().update("eventsCount", 0);
                                        }
                                    }

                                    tvLeftTitle.setText(String.valueOf(count));
                                }).addOnFailureListener(e -> tvLeftTitle.setText("0"));
                    }else {

                        tvLeftLabel.setText("Events Participated");

                        db.collection("students")
                                .whereEqualTo("uid", uid)
                                .get()
                                .addOnSuccessListener(query -> {

                                    int count = 0;

                                    if (!query.isEmpty()) {
                                        DocumentSnapshot studentDoc = query.getDocuments().get(0);

                                        if (studentDoc.contains("participationCount")) {
                                            Long value = studentDoc.getLong("participationCount");
                                            if (value != null) count = value.intValue();
                                        } else {
                                            studentDoc.getReference().update("participationCount", 0);
                                        }
                                    }

                                    tvLeftTitle.setText(String.valueOf(count));
                                }).addOnFailureListener(e -> tvLeftTitle.setText("0"));
                    }
                    switch (role != null ? role : "") {
                        case "student":
                            showStudentLayout(doc);
                            break;
                        case "host":
                            showHostLayout(uid);
                            break;
                        default:
                            studentLayout.setVisibility(View.GONE);
                            hostLayout.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading profile", Toast.LENGTH_SHORT).show()
                );
    }

    private void showStudentLayout(DocumentSnapshot doc) {
        studentLayout.setVisibility(View.VISIBLE);
        hostLayout.setVisibility(View.GONE);

        String rollNumber = doc.getString("rollNumber");
        tvRoll.setText(rollNumber != null && !rollNumber.isEmpty()
                ? rollNumber
                : "Roll number not assigned");

        tvCourse.setText(defaultString(doc.getString("course")));
        Long semester = doc.getLong("semester");
        tvSemester.setText(semester != null ? String.valueOf(semester) : "N/A");
    }

    private void showHostLayout(String uid) {
        studentLayout.setVisibility(View.GONE);
        hostLayout.setVisibility(View.VISIBLE);

        db.collection("hosts").document(uid).get()
                .addOnSuccessListener(doc -> tvCCID.setText(defaultString(doc.getString("ccid"))))
                .addOnFailureListener(e -> tvCCID.setText("N/A"));
    }

    private String defaultString(String str) {
        return str != null && !str.isEmpty() ? str : "N/A";
    }
}
