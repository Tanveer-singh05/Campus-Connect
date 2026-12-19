package com.example.campusconnect;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.yalantis.ucrop.UCrop;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class EditProfileActivity extends AppCompatActivity {

    private EditText editName, editPhone, editEmail, editCCID, editRoll;
    private Spinner spinnerDepartment, spinnerCourse, spinnerSemester;
    private Button btnUpdate, btnSelectImage;
    private ImageView profileImageView;
    private TextView tvCourse, tvSemester;
    TextInputLayout layoutRoll;
    private boolean isFirstLoad = true;


    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private StorageReference storageRef;
    private Uri imageUri;

    private Map<String, List<String>> departmentCourses = new HashMap<>();
    private Map<String, Integer> courseSemesters = new HashMap<>();

    private String uid;
    private String role = "student";
    private Long semester;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        initViews();
        initFirebase();
        initData();
        loadUserProfile();
        setupSelectImage();
        setupUpdateButton();
    }

    private void initViews() {
        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);
        editEmail = findViewById(R.id.editEmail);
        editCCID = findViewById(R.id.editCCID);
        editRoll = findViewById(R.id.editRoll);

        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        spinnerCourse = findViewById(R.id.spinnerCourse);
        spinnerSemester = findViewById(R.id.spinnerSemester);

        profileImageView = findViewById(R.id.profileImageView);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnUpdate = findViewById(R.id.btnUpdate);

        tvCourse = findViewById(R.id.tvCourse);
        tvSemester = findViewById(R.id.tvSemester);
        layoutRoll = findViewById(R.id.layoutRoll);
    }

    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageRef = storage.getReference();
        uid = mAuth.getUid();
    }

    private void initData() {
        departmentCourses.put("Engineering (ACET)", Arrays.asList(
                "B.Tech COE","B.Tech CSE", "B.Tech AI & ML", "B.Tech Civil",
                "B.Tech Mechanical", "B.Tech Electrical", "B.Tech ECE",
                "M.Tech CSE", "M.Tech Civil", "M.Tech Mechanical", "M.Tech Electrical"
        ));
        courseSemesters.put("B.Tech COE", 8);
        courseSemesters.put("B.Tech CSE", 8);
        courseSemesters.put("B.Tech AI & ML", 8);
        courseSemesters.put("B.Tech Civil", 8);
        courseSemesters.put("B.Tech Mechanical", 8);
        courseSemesters.put("B.Tech Electrical", 8);
        courseSemesters.put("B.Tech ECE", 8);
        courseSemesters.put("M.Tech CSE", 4);
        courseSemesters.put("M.Tech Civil", 4);
        courseSemesters.put("M.Tech Mechanical", 4);
        courseSemesters.put("M.Tech Electrical", 4);

        departmentCourses.put("Computer Applications", Arrays.asList("BCA", "MCA"));
        courseSemesters.put("BCA", 6);
        courseSemesters.put("MCA", 4);

        departmentCourses.put("Management", Arrays.asList("BBA", "MBA"));
        courseSemesters.put("BBA", 6);
        courseSemesters.put("MBA", 4);

        departmentCourses.put("Pharmacy (APC)", Arrays.asList("B.Pharm", "D.Pharm", "Pharm.D"));
        courseSemesters.put("B.Pharm", 8);
        courseSemesters.put("D.Pharm", 4);
        courseSemesters.put("Pharm.D", 12);

        departmentCourses.put("Law (ALC)", Arrays.asList("BA LLB", "BBA LLB", "LLB"));
        courseSemesters.put("BA LLB", 10);
        courseSemesters.put("BBA LLB", 10);
        courseSemesters.put("LLB", 6);

        departmentCourses.put("Science", Arrays.asList("B.Sc (General)", "B.Sc (Hons.)", "M.Sc", "BMLT (Medical Lab Tech)"));
        courseSemesters.put("B.Sc (General)", 6);
        courseSemesters.put("B.Sc (Hons.)", 8);
        courseSemesters.put("M.Sc", 4);
        courseSemesters.put("BMLT (Medical Lab Tech)", 6);

        departmentCourses.put("Agriculture", Arrays.asList("B.Sc Agriculture"));
        courseSemesters.put("B.Sc Agriculture", 8);

        departmentCourses.put("Hotel Management & Tourism", Arrays.asList("BHMCT", "BTTM (Tourism)", "MHMCT"));
        courseSemesters.put("BHMCT", 8);
        courseSemesters.put("BTTM (Tourism)", 8);
        courseSemesters.put("MHMCT", 4);

        departmentCourses.put("Commerce", Arrays.asList("B.Com","B.Com (Hons.)","M.Com"));
        courseSemesters.put("B.Com", 6);
        courseSemesters.put("B.Com (Hons.)", 6);
        courseSemesters.put("M.Com", 4);

        departmentCourses.put("Vocational / Skill / Fashion Department", Arrays.asList("B.Voc","B.Sc Fashion Design"));
        courseSemesters.put("B.Voc", 6);
        courseSemesters.put("B.Sc Fashion Design", 6);

        departmentCourses.put("Journalism & Mass Communication", Arrays.asList("BJMC","BA Journalism","MA Journalism"));
        courseSemesters.put("BJMC", 6);
        courseSemesters.put("BA Journalism", 6);
        courseSemesters.put("MA Journalism", 4);

        departmentCourses.put("Arts / General Courses", Arrays.asList("BA"));
        courseSemesters.put("BA", 6);

        departmentCourses.put("Applied Science", Arrays.asList("Courses Physics, Chemistry, Maths (support subjects)","B.Tech"));
        courseSemesters.put("Courses Physics, Chemistry, Maths (support subjects)", 1);
        courseSemesters.put("B.Tech", 8);
    }

    private void loadUserProfile() {
        if (uid == null) return;

        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    editName.setText(defaultString(doc.getString("name")));
                    editPhone.setText(defaultString(doc.getString("phone")));
                    editEmail.setText(defaultString(doc.getString("email")));

                    role = doc.getString("role");
                    semester = doc.getLong("semester");
                    String roll = doc.getString("rollNumber");

                    editRoll.setText(defaultString(roll));

                    if ("host".equals(role)) {
                        layoutRoll.setVisibility(View.GONE);
                        spinnerCourse.setVisibility(View.GONE);
                        spinnerSemester.setVisibility(View.GONE);
                        tvCourse.setVisibility(View.GONE);
                        tvSemester.setVisibility(View.GONE);
                    } else {
                        spinnerCourse.setVisibility(View.VISIBLE);
                        spinnerSemester.setVisibility(View.VISIBLE);
                        layoutRoll.setVisibility(View.VISIBLE);

                        if (semester != null) {
                            if (semester <= 2) {
                                layoutRoll.setEnabled(true);
                            } else {
                                layoutRoll.setEnabled(roll == null || roll.isEmpty());
                            }
                        }
                    }

                    String dept = doc.getString("department");
                    String course = doc.getString("course");
                    setupDepartmentSpinner(dept, course, semester);

                    String imageUrl = doc.getString("profileImage");
                    Glide.with(this)
                            .load(imageUrl != null && !imageUrl.isEmpty() ? imageUrl : R.drawable.profile_picture_12225881)
                            .placeholder(R.drawable.profile_picture_12225881)
                            .into(profileImageView);
                });
    }

    private void setupDepartmentSpinner(String selectedDept, String selectedCourse, Long selectedSem) {
        List<String> deptList = new ArrayList<>(departmentCourses.keySet());
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, deptList);
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDepartment.setAdapter(deptAdapter);

        if (selectedDept != null) spinnerDepartment.setSelection(deptList.indexOf(selectedDept));

        spinnerDepartment.post(() ->
                updateCourseSpinner(selectedDept, selectedCourse, selectedSem)
        );
        spinnerDepartment.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (isFirstLoad) {
                    isFirstLoad = false;
                    return; // 🔥 skip first auto trigger
                }

                updateCourseSpinner(deptList.get(position), null, null);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateCourseSpinner(String department, String selectedCourse, Long selectedSem) {
        List<String> courses = departmentCourses.getOrDefault(department, Collections.emptyList());
        ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courses);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourse.setAdapter(courseAdapter);

        if (selectedCourse != null && !selectedCourse.isEmpty() && courses.contains(selectedCourse)) {
            spinnerCourse.setSelection(courses.indexOf(selectedCourse));
        }

        spinnerCourse.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String course = courses.get(position);
                Integer sem = courseSemesters.get(course);
                List<String> semList = new ArrayList<>();
                if (sem != null) {
                    for (int i = 1; i <= sem; i++) semList.add(String.valueOf(i));
                }

                ArrayAdapter<String> semAdapter = new ArrayAdapter<>(EditProfileActivity.this, android.R.layout.simple_spinner_item, semList);
                semAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerSemester.setAdapter(semAdapter);

                if (selectedSem != null && selectedSem > 0 && selectedSem <= semList.size()) {
                    spinnerSemester.post(() ->
                            spinnerSemester.setSelection(selectedSem.intValue() - 1)
                    );
                } else if (!semList.isEmpty()) {
                    spinnerSemester.setSelection(0);
                }

                spinnerSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        int selSem = Integer.parseInt(spinnerSemester.getSelectedItem().toString());
                        String currentRoll = editRoll.getText().toString().trim();

                        if (!"host".equals(role)) {
                            layoutRoll.setVisibility(View.VISIBLE);
                            if (selSem <= 2) {
                                layoutRoll.setEnabled(true);
                            } else {
                                layoutRoll.setEnabled(currentRoll.isEmpty());
                            }
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                });
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSelectImage() {
        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, 100);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            Uri sourceUri = data.getData();
            Uri destinationUri = Uri.fromFile(new File(getCacheDir(), "cropped.jpg"));

            UCrop.of(sourceUri, destinationUri)
                    .withAspectRatio(1, 1)
                    .withMaxResultSize(500, 500)
                    .start(this, UCrop.REQUEST_CROP);
        }

        else if (requestCode == UCrop.REQUEST_CROP && resultCode == RESULT_OK) {
            Uri resultUri = UCrop.getOutput(data);
            if (resultUri != null) {
                imageUri = resultUri;
                profileImageView.setImageURI(resultUri);
            }
        }

        else if (requestCode == UCrop.REQUEST_CROP && resultCode == UCrop.RESULT_ERROR) {
            Throwable cropError = UCrop.getError(data);
            Toast.makeText(this, "Crop error", Toast.LENGTH_SHORT).show();
        }
    }
    private void setupUpdateButton() {
        btnUpdate.setOnClickListener(v -> {
            if (uid == null) return;

            String name = editName.getText().toString().trim();
            String phone = editPhone.getText().toString().trim();
            String dept = spinnerDepartment.getSelectedItem().toString();
            String roll = editRoll.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> updates = new HashMap<>();
            updates.put("name", name);
            updates.put("phone", phone);
            updates.put("department", dept);

            if (!"host".equals(role)) {
                String course = spinnerCourse.getSelectedItem().toString();
                int selectedSem = Integer.parseInt(spinnerSemester.getSelectedItem().toString());

                updates.put("course", course);
                updates.put("semester", selectedSem);

                if (selectedSem == 1 || selectedSem == 2) {
                    if (roll.isEmpty()) {
                        editRoll.setError("Enter roll number");
                        return;
                    }

                    db.collection("students").whereEqualTo("rollNumber", roll).get()
                            .addOnSuccessListener(query -> {
                                boolean alreadyUsed = false;
                                for (DocumentSnapshot d : query.getDocuments()) {
                                    if (!uid.equals(d.getString("uid"))) {
                                        alreadyUsed = true;
                                        break;
                                    }
                                }

                                if (alreadyUsed) {
                                    editRoll.setError("Roll already used");
                                } else {
                                    updates.put("rollNumber", roll);
                                    saveProfileAndRedirect(updates);
                                }
                            });
                } else {
                    updates.put("rollNumber", roll.isEmpty() ? "" : roll);
                    saveProfileAndRedirect(updates);
                }
            } else {
                updates.put("course", "");
                updates.put("semester", null);
                saveProfileAndRedirect(updates);
            }
        });
    }

    private void saveProfileAndRedirect(Map<String, Object> updates) {
        if (imageUri != null) {
            uploadToCloudinary(imageUri, updates);
        } else {
            updateUserAndStudent(updates);
        }
    }

    private void updateUserAndStudent(Map<String, Object> updates) {
        db.collection("users").document(uid).update(updates)
                .addOnSuccessListener(a -> {
                    if ("host".equals(role)) {
                        db.collection("hosts").document(uid).update(updates)
                                .addOnSuccessListener(b -> redirectToProfile())
                                .addOnFailureListener(e -> Toast.makeText(this, "Host update failed", Toast.LENGTH_SHORT).show());
                        return;
                    }

                    db.collection("students").whereEqualTo("uid", uid).get()
                            .addOnSuccessListener(query -> {
                                if (query.isEmpty()) {
                                    redirectToProfile();
                                    return;
                                }

                                DocumentSnapshot doc = query.getDocuments().get(0);
                                String oldDocId = doc.getId();
                                String newRoll = updates.containsKey("rollNumber") ? updates.get("rollNumber").toString().trim() : "";

                                if (!newRoll.isEmpty()) {
                                    db.collection("students").document(newRoll).get()
                                            .addOnSuccessListener(existingDoc -> {
                                                if (existingDoc.exists() && !oldDocId.equals(newRoll)) {
                                                    Toast.makeText(this, "Roll already exists!", Toast.LENGTH_SHORT).show();
                                                    return;
                                                }

                                                if (oldDocId.equals(newRoll)) {
                                                    updates.put("isVerified", true);
                                                    doc.getReference().update(updates).addOnSuccessListener(b -> redirectToProfile());
                                                } else {
                                                    Map<String, Object> newData = doc.getData();
                                                    if (newData == null) newData = new HashMap<>();
                                                    newData.putAll(updates);
                                                    newData.put("isVerified", true);

                                                    db.collection("students").document(newRoll).set(newData)
                                                            .addOnSuccessListener(b -> doc.getReference().delete().addOnSuccessListener(c -> redirectToProfile()));
                                                }
                                            });
                                } else {
                                    doc.getReference().update(updates).addOnSuccessListener(b -> redirectToProfile());
                                }
                            });
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Profile update failed", Toast.LENGTH_SHORT).show());
    }

    private void redirectToProfile() {
        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(EditProfileActivity.this, ProfileActivity.class));
        finish();
    }

    private String defaultString(String str) { return str != null ? str : ""; }

    private void uploadToCloudinary(Uri imageUri, Map<String, Object> updates) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            okhttp3.RequestBody fileBody = okhttp3.RequestBody.create(
                    okhttp3.MediaType.parse("image/*"),
                    readBytes(inputStream)
            );

            okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
            okhttp3.RequestBody requestBody = new okhttp3.MultipartBody.Builder()
                    .setType(okhttp3.MultipartBody.FORM)
                    .addFormDataPart("file", "profile.jpg", fileBody)
                    .addFormDataPart("upload_preset", "campus_connect_upload")
                    .addFormDataPart("folder", "profile_images")
                    .build();

            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url("https://api.cloudinary.com/v1_1/dz4nq15il/image/upload")
                    .post(requestBody)
                    .build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(okhttp3.Call call, IOException e) {
                    runOnUiThread(() -> Toast.makeText(EditProfileActivity.this, "Upload failed", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(okhttp3.Call call, okhttp3.Response response) throws IOException {
                    String res = response.body().string();
                    try {
                        org.json.JSONObject json = new org.json.JSONObject(res);
                        String imageUrl = json.getString("secure_url").replace("/upload/", "/upload/w_300,h_300,c_thumb,g_face/");
                        runOnUiThread(() -> {
                            updates.put("profileImage", imageUrl);
                            updateUserAndStudent(updates);
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(EditProfileActivity.this, "Parse error", Toast.LENGTH_SHORT).show());
                    }
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Image error", Toast.LENGTH_SHORT).show();
        }
    }
    private byte[] readBytes(InputStream inputStream) throws IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];

        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }

        return buffer.toByteArray();
    }
}
