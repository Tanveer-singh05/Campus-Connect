package com.example.campusconnect;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddEventActivity extends AppCompatActivity {

    private EditText name, description, location;
    private TextView date, time;
    private Button addEventBtn;
    private ImageView eventImage;
    private Button btnSelectImage;
    private String eventId;
    private String existingImageUrl = null;
    private boolean isEditMode;
    private Uri imageUri;
    private LinearLayout eligibilityContainer;
    private Button btnAddCourse;
    private final ArrayList<String> selectedCourses = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private final Map<String, List<String>> departmentCourses = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        String uid = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        if (uid == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
            String role = doc.getString("role");

            if (!"host".equals(role)) {
                Toast.makeText(this, "Access Denied", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        name = findViewById(R.id.eventName);
        description = findViewById(R.id.eventDescription);
        date = findViewById(R.id.eventDate);
        time = findViewById(R.id.eventTime);
        location = findViewById(R.id.eventLocation);
        addEventBtn = findViewById(R.id.addEventBtn);
        eligibilityContainer = findViewById(R.id.eligibilityContainer);
        btnAddCourse = findViewById(R.id.btnAddCourse);
        eventImage = findViewById(R.id.eventImage);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        eventId = getIntent().getStringExtra("eventId");
        description.setMovementMethod(new ScrollingMovementMethod());
        description.setOnTouchListener((v, event) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });
        isEditMode = eventId != null;
        if (isEditMode) {
            db.collection("events").document(eventId)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            name.setText(doc.getString("title"));
                            description.setText(doc.getString("description"));
                            location.setText(doc.getString("location"));
                            time.setText(doc.getString("startTime"));

                            Timestamp ts = doc.getTimestamp("date");
                            if (ts != null) {
                                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                                date.setText(sdf.format(ts.toDate()));
                            }
                            String imageUrl = doc.getString("imageUrl");
                            existingImageUrl = imageUrl;
                            if (imageUrl != null) {
                                Glide.with(AddEventActivity.this)
                                        .load(imageUrl)
                                        .into(eventImage);
                            }
                            ArrayList<String> savedCourses = (ArrayList<String>) doc.get("eligibility");

                            if (savedCourses != null && !savedCourses.isEmpty()) {
                                eligibilityContainer.removeAllViews();

                                for (String course : savedCourses) {
                                    addCourseRowWithValue(course);
                                }
                            }
                        }
                    });

            addEventBtn.setText("Update Event");
        }

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, 101);
        });

        setupData();
        addCourseRow();
        btnAddCourse.setOnClickListener(v -> addCourseRow());


        date.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        String selected = day + "-" + (month + 1) + "-" + year;
                        date.setText(selected);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        time.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            TimePickerDialog tp = new TimePickerDialog(this,
                    (view, hour, minute) -> {
                        String selected = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
                        time.setText(selected);
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    true);
            tp.show();
        });

        addEventBtn.setOnClickListener(v -> {
            addEventBtn.setEnabled(false); // 🔥 prevent multiple clicks
            createEvent();
        });
    }

    private void createEvent() {
        String eventName = name.getText().toString().trim();
        String eventDesc = description.getText().toString().trim();
        String eventDateStr = date.getText().toString().trim();
        String eventTime = time.getText().toString().trim();
        String eventLoc = location.getText().toString().trim();

        if (!isEditMode && imageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (eventName.isEmpty() || eventDesc.isEmpty() || eventDateStr.isEmpty() ||
                eventTime.isEmpty() || eventLoc.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isEditMode) {
            eventId = db.collection("events").document().getId();
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            Date parsedDate = sdf.parse(eventDateStr);
            if (parsedDate == null) throw new Exception("Date parsing failed");

            SimpleDateFormat sdfFull = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
            Date fullDate = sdfFull.parse(eventDateStr + " " + eventTime);
            if (fullDate == null) throw new Exception("Full date parsing failed");

            long lastMillis = fullDate.getTime() - (8 * 60 * 60 * 1000);
            Timestamp lastDateTimestamp = new Timestamp(new Date(lastMillis));

            if (mAuth.getCurrentUser() == null) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            String email = mAuth.getCurrentUser().getEmail();
            String hostUid = mAuth.getCurrentUser().getUid();

            Map<String, Object> event = new HashMap<>();
            event.put("title", eventName);
            event.put("description", eventDesc);
            event.put("hostEmail", email);
            if (!isEditMode) {
                event.put("status", "pending");
            }
            event.put("date", new Timestamp(parsedDate));
            event.put("startTime", eventTime);
            event.put("location", eventLoc);
            event.put("lastDate", lastDateTimestamp);
            event.put("eventId", eventId);
            event.put("hostId", hostUid);
            event.put("participants", new ArrayList<String>());

            selectedCourses.clear();
            for (int i = 0; i < eligibilityContainer.getChildCount(); i++) {
                View v = eligibilityContainer.getChildAt(i);
                Spinner dSpinner = v.findViewById(R.id.spinnerDept);
                Spinner cSpinner = v.findViewById(R.id.spinnerCourse);
                String dept = dSpinner.getSelectedItem().toString();
                String course = cSpinner.getSelectedItem().toString();

                if (dept.equals("Select Department") || course.equals("Select Course")) {
                    Toast.makeText(this, "Please select valid department & course", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (course.equals("All Courses")) {
                    selectedCourses.clear();
                    selectedCourses.add("ALL");
                    break;
                }
                if (!selectedCourses.contains(course)) {
                    selectedCourses.add(course);
                }
            }

            if (selectedCourses.isEmpty()) {
                Toast.makeText(this, "Please select at least one course", Toast.LENGTH_SHORT).show();
                return;
            }

            event.put("eligibility", selectedCourses);
            if (isEditMode && imageUri == null) {
                event.put("imageUrl", existingImageUrl);
            }
            if (isEditMode) {

                if (imageUri == null) {

                    db.collection("events").document(eventId).get().addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String oldStatus = doc.getString("status");
                            event.put("status", oldStatus);

                            db.collection("events").document(eventId).update(event)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this, "Event Updated", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show()
                                    );
                        }
                    });

                } else {
                    db.collection("events").document(eventId).get().addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String oldStatus = doc.getString("status");
                            event.put("status", oldStatus);
                            uploadToCloudinary(imageUri, event, eventId, hostUid);
                        }
                    });
                }

            } else {
                event.put("status", "pending");
                uploadToCloudinary(imageUri, event, eventId, hostUid);
            }

        } catch (Exception e) {
            Toast.makeText(this, "Date format should be DD-MM-YYYY", Toast.LENGTH_SHORT).show();
        }
    }

    private void addCourseRow() {
        View rowView = getLayoutInflater().inflate(R.layout.item_course, eligibilityContainer, false);
        Spinner deptSpinner = rowView.findViewById(R.id.spinnerDept);
        Spinner courseSpinner = rowView.findViewById(R.id.spinnerCourse);
        ImageButton btnRemove = rowView.findViewById(R.id.btnRemove);

        btnRemove.setOnClickListener(v -> {
            if (eligibilityContainer.getChildCount() > 1) {
                eligibilityContainer.removeView(rowView);
            } else {
                Toast.makeText(this, "At least one course required", Toast.LENGTH_SHORT).show();
            }
        });

        List<String> departments = new ArrayList<>();
        departments.add("Select Department");
        departments.addAll(departmentCourses.keySet());

        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, departments);
        deptSpinner.setAdapter(deptAdapter);

        deptSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedDept = parent.getItemAtPosition(position).toString();
                if (selectedDept.equals("Select Department")) {
                    courseSpinner.setAdapter(new ArrayAdapter<>(AddEventActivity.this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Select Course"}));
                    return;
                }

                List<String> courses = new ArrayList<>();
                courses.add("Select Course");
                List<String> deptCoursesList = departmentCourses.get(selectedDept);
                if (deptCoursesList != null) {
                    courses.addAll(deptCoursesList);
                }

                ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(AddEventActivity.this, android.R.layout.simple_spinner_dropdown_item, courses);
                courseSpinner.setAdapter(courseAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        eligibilityContainer.addView(rowView);
    }

    private void setupData() {
        departmentCourses.put("All", Arrays.asList("All Courses"));
        departmentCourses.put("Engineering (ACET)", Arrays.asList("B.Tech COE","B.Tech CSE", "B.Tech AI & ML", "B.Tech Civil", "B.Tech Mechanical", "B.Tech Electrical", "B.Tech ECE", "M.Tech CSE", "M.Tech Civil", "M.Tech Mechanical", "M.Tech Electrical"));
        departmentCourses.put("Computer Applications", Arrays.asList("BCA", "MCA"));
        departmentCourses.put("Management", Arrays.asList("BBA", "MBA"));
        departmentCourses.put("Pharmacy (APC)", Arrays.asList("B.Pharm", "D.Pharm", "Pharm.D"));
        departmentCourses.put("Law (ALC)", Arrays.asList("BA LLB", "BBA LLB", "LLB"));
        departmentCourses.put("Science", Arrays.asList("B.Sc (General)", "B.Sc (Hons.)", "M.Sc", "BMLT (Medical Lab Tech)"));
        departmentCourses.put("Agriculture", Arrays.asList("B.Sc Agriculture"));
        departmentCourses.put("Hotel Management & Tourism", Arrays.asList("BHMCT", "BTTM (Tourism)", "MHMCT"));
        departmentCourses.put("Commerce", Arrays.asList("B.Com", "B.Com (Hons.)", "M.Com"));
        departmentCourses.put("Vocational / Skill / Fashion Department", Arrays.asList("B.Voc", "B.Sc Fashion Design"));
        departmentCourses.put("Journalism & Mass Communication", Arrays.asList("BJMC", "BA Journalism", "MA Journalism"));
        departmentCourses.put("Arts / General Courses", Arrays.asList("BA"));
        departmentCourses.put("Applied Science", Arrays.asList("Courses Physics, Chemistry, Maths (support subjects)", "B.Tech"));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            eventImage.setImageURI(imageUri);
        }
    }

    private void uploadToCloudinary(Uri imageUri, Map<String, Object> event, String eventId, String hostUid) {
        String cloudName = "dz4nq15il";
        String uploadPreset = "campus_connect_upload";
        String url = "https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload";

        VolleyMultipartRequest request = new VolleyMultipartRequest(Request.Method.POST, url,
                response -> {
                    try {
                        String res = new String(response.data);
                        JSONObject json = new JSONObject(res);
                        String imageUrl = json.getString("secure_url").replace("/upload/", "/upload/w_1080,h_1350,c_fill/");

                        event.put("imageUrl", imageUrl);

                        if (isEditMode) {
                            db.collection("events").document(eventId)
                                    .update(event)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(AddEventActivity.this, "Event Updated", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(AddEventActivity.this, "Update Failed", Toast.LENGTH_SHORT).show()
                                    );

                        } else {
                            db.collection("events").document(eventId)
                                    .set(event)
                                    .addOnSuccessListener(doc -> {

                                        Toast.makeText(AddEventActivity.this, "Event Added", Toast.LENGTH_SHORT).show();

                                        db.collection("hosts").document(hostUid)
                                                .update("eventsCount", FieldValue.increment(1));

                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(AddEventActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        addEventBtn.setEnabled(true);
                                    });
                        }
                    } catch (Exception e) {
                        Toast.makeText(AddEventActivity.this, "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(AddEventActivity.this, "Upload failed: " + error.getMessage(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("upload_preset", uploadPreset);
                return params;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                try {
                    byte[] imageData = getBytes(imageUri);
                    params.put("file", new DataPart("event.jpg", imageData));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private byte[] getBytes(Uri uri) throws Exception {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }
    private void addCourseRowWithValue(String selectedCourse) {
        View rowView = getLayoutInflater().inflate(R.layout.item_course, eligibilityContainer, false);

        Spinner deptSpinner = rowView.findViewById(R.id.spinnerDept);
        Spinner courseSpinner = rowView.findViewById(R.id.spinnerCourse);

        List<String> departments = new ArrayList<>();
        departments.add("Select Department");
        departments.addAll(departmentCourses.keySet());

        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, departments);
        deptSpinner.setAdapter(deptAdapter);

        String selectedDept = null;
        for (Map.Entry<String, List<String>> entry : departmentCourses.entrySet()) {
            if (entry.getValue().contains(selectedCourse)) {
                selectedDept = entry.getKey();
                break;
            }
        }

        if (selectedDept != null) {
            int deptIndex = departments.indexOf(selectedDept);
            deptSpinner.setSelection(deptIndex);
        }

        List<String> courses = new ArrayList<>();
        courses.add("Select Course");

        if (selectedDept != null) {
            courses.addAll(departmentCourses.get(selectedDept));
        }

        ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, courses);
        courseSpinner.setAdapter(courseAdapter);

        int courseIndex = courses.indexOf(selectedCourse);
        if (courseIndex >= 0) {
            courseSpinner.setSelection(courseIndex);
        }

        eligibilityContainer.addView(rowView);
    }
}
