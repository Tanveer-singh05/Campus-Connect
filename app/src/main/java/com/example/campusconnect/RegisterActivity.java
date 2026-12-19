package com.example.campusconnect;

import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText regName, regEmail, regPassword, regRollNumber, regPhone;
    private Spinner deptSpinner, courseSpinner, semSpinner;
    private RadioGroup roleGroup;
    private LinearLayout studentField, studentFields;
    private Button registerButton;

    private String role = "student";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private Handler handler = new Handler();
    private Runnable emailCheckRunnable;

    private Map<String, List<String>> departmentCourses = new HashMap<>();
    private Map<String, Integer> courseSemesters = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        ScrollView registerLayout = findViewById(R.id.registerLayout);
        AnimationDrawable animationDrawable = (AnimationDrawable) registerLayout.getBackground();
        animationDrawable.setEnterFadeDuration(2000);
        animationDrawable.setExitFadeDuration(4000);
        animationDrawable.start();

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        regName = findViewById(R.id.regName);
        regEmail = findViewById(R.id.regEmail);
        regPassword = findViewById(R.id.regPassword);
        regRollNumber = findViewById(R.id.regRollNumber);
        regPhone = findViewById(R.id.regPhone);
        deptSpinner = findViewById(R.id.spinnerDepartment);
        courseSpinner = findViewById(R.id.spinnerCourse);
        semSpinner = findViewById(R.id.spinnerSemester);
        roleGroup = findViewById(R.id.roleGroup);
        studentField = findViewById(R.id.studentField);
        studentFields = findViewById(R.id.studentFields);
        registerButton = findViewById(R.id.registerButton);

        setupData();

        List<String> departments = new ArrayList<>();
        departments.add("Select Department");
        departments.addAll(departmentCourses.keySet());

        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                departments
        );
        deptSpinner.setAdapter(deptAdapter);
        deptSpinner.setSelection(0);

        deptSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedDept = parent.getItemAtPosition(position).toString();

                if (selectedDept.equals("Select Department")) {
                    setSpinnerData(courseSpinner, new ArrayList<>(Arrays.asList("Select Course")), false);
                    setSpinnerData(semSpinner, new ArrayList<>(Arrays.asList("Select Semester")), false);
                    return;
                }

                List<String> courses = new ArrayList<>();
                courses.add("Select Course");
                courses.addAll(departmentCourses.get(selectedDept));
                setSpinnerData(courseSpinner, courses, true);

                setSpinnerData(semSpinner, new ArrayList<>(Arrays.asList("Select Semester")), false);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        courseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCourse = parent.getItemAtPosition(position).toString();
                if (selectedCourse.equals("Select Course")) {
                    setSpinnerData(semSpinner, new ArrayList<>(Arrays.asList("Select Semester")), false);
                    return;
                }

                Integer semCount = courseSemesters.get(selectedCourse);
                if (semCount == null) return;

                List<String> semesters = new ArrayList<>();
                semesters.add("Select Semester");
                for (int i = 1; i <= semCount; i++) {
                    semesters.add("Semester " + i);
                }
                setSpinnerData(semSpinner, semesters, true);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        semSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String selectedSem = parent.getItemAtPosition(position).toString();

                if (selectedSem.equals("Select Semester")) return;

                int semNumber = Integer.parseInt(selectedSem.replace("Semester ", ""));

                if (semNumber <= 2) {
                    regRollNumber.setHint("Roll Number (Optional)");
                    regRollNumber.setError(null);
                } else {
                    regRollNumber.setHint("Roll Number");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        registerButton.setEnabled(false);

        roleGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioStudent) {
                role = "student";
                studentField.setVisibility(View.VISIBLE);
                studentFields.setVisibility(View.VISIBLE);
            } else if (checkedId == R.id.radioHost) {
                role = "host";
                studentField.setVisibility(View.GONE);
                studentFields.setVisibility(View.GONE);
            }
        });

        regEmail.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (emailCheckRunnable != null) handler.removeCallbacks(emailCheckRunnable);

                emailCheckRunnable = () -> {
                    String email = s.toString().trim().toLowerCase();
                    if (email.isEmpty()) {
                        registerButton.setEnabled(false);
                        return;
                    }

                    mAuth.fetchSignInMethodsForEmail(email)
                            .addOnSuccessListener(result -> {
                                boolean exists = result.getSignInMethods() != null &&
                                        !result.getSignInMethods().isEmpty();
                                if (exists) {
                                    registerButton.setEnabled(false);
                                    regEmail.setError("Email already registered");
                                } else {
                                    registerButton.setEnabled(true);
                                    regEmail.setError(null);
                                }
                            });
                };
                handler.postDelayed(emailCheckRunnable, 500);
            }
        });

        registerButton.setOnClickListener(v -> handleRegistrationFlow());
    }

    private void setSpinnerData(Spinner spinner, List<String> data, boolean enabled) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                data
        );
        spinner.setAdapter(adapter);
        spinner.setSelection(0);
        spinner.setEnabled(enabled);
    }

    private void handleRegistrationFlow() {
        if (!role.equals("student")) {
            performRegistration();
            return;
        }

        String roll = regRollNumber.getText().toString().trim();
        String email = regEmail.getText().toString().trim().toLowerCase();
        String selectedDept = deptSpinner.getSelectedItem().toString();

        String semStr = semSpinner.getSelectedItem().toString();
        int selectedSemester = 0;
        if (!semStr.equals("Select Semester")) {
            selectedSemester = Integer.parseInt(semStr.replace("Semester ", ""));
        }

        if (selectedSemester > 2 && roll.isEmpty()) {
            regRollNumber.setError("Enter Roll Number");
            registerButton.setEnabled(true);
            return;
        }

        registerButton.setEnabled(false);

        if (!roll.isEmpty()) {
            db.collection("conflicts")
                    .whereEqualTo("rollNumber", roll)
                    .whereEqualTo("newEmail", email)
                    .whereEqualTo("status", "approved")
                    .get()
                    .addOnSuccessListener(query -> {
                        if (!query.isEmpty()) {
                            allowReRegistration(roll);
                        } else {
                            normalRegistration(roll);
                        }
                    })
                    .addOnFailureListener(e -> {
                        registerButton.setEnabled(true);
                        Toast.makeText(this, "Error checking conflicts", Toast.LENGTH_SHORT).show();
                    });
        } else {
            performRegistration();
        }
    }

    private void allowReRegistration(String roll) {
        db.collection("students")
                .whereEqualTo("rollNumber", roll)
                .get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        DocumentSnapshot doc = query.getDocuments().get(0);
                        String oldUid = doc.getString("uid");

                        db.collection("students").document(roll).update("isActive", false);
                        if (oldUid != null) {
                            db.collection("users").document(oldUid).update("isActive", false);
                        }
                    }
                    performRegistration();
                });
    }

    private void normalRegistration(String roll) {
        db.collection("students").document(roll).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        registerButton.setEnabled(true);
                        showConflictDialog(doc);
                    } else {
                        performRegistration();
                    }
                })
                .addOnFailureListener(err -> {
                    registerButton.setEnabled(true);
                    Toast.makeText(this, "Error checking roll number", Toast.LENGTH_SHORT).show();
                });
    }

    private void showConflictDialog(DocumentSnapshot existingDoc) {
        String roll = existingDoc.getId();
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Roll Number Conflict");
        builder.setMessage("This roll number (" + roll + ") is already registered. Is this your account?");

        builder.setPositiveButton("Recover Account", (dialog, which) -> showRecoverAccountDialog(existingDoc));
        builder.setNegativeButton("Request Admin Help", (dialog, which) -> requestAdminHelp(existingDoc));
        builder.setNeutralButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showRecoverAccountDialog(DocumentSnapshot existingDoc) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_recover_account, null);
        EditText verifyPhone = view.findViewById(R.id.verifyPhone);
        Spinner verifyDeptSpinner = view.findViewById(R.id.verifyDeptSpinner);

        List<String> departments = new ArrayList<>();
        departments.add("Select Department");
        departments.addAll(departmentCourses.keySet());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                departments
        );

        verifyDeptSpinner.setAdapter(adapter);
        verifyDeptSpinner.setSelection(0);

        new AlertDialog.Builder(this)
                .setTitle("Verify Identity")
                .setView(view)
                .setPositiveButton("Verify & Update Email", (dialog, which) -> {
                    String vPhone = verifyPhone.getText().toString().trim();
                    String vDept = verifyDeptSpinner.getSelectedItem().toString();

                    if (verifyDeptSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(this, "Select Department", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String sPhone = existingDoc.getString("phone");
                    String sDept = existingDoc.getString("department");

                    if (vPhone.equals(sPhone) && vDept.equalsIgnoreCase(sDept)) {
                        performRegistration();
                    } else {
                        Toast.makeText(this, "Verification failed. Details don't match.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void requestAdminHelp(DocumentSnapshot existingDoc) {
        String email = regEmail.getText().toString().trim().toLowerCase();
        String name = regName.getText().toString().trim();
        String phone = regPhone.getText().toString().trim();

        Map<String, Object> conflict = new HashMap<>();
        conflict.put("uid", existingDoc.getString("uid"));
        conflict.put("rollNumber", existingDoc.getId());
        conflict.put("oldEmail", existingDoc.getString("email"));
        conflict.put("newEmail", email);
        conflict.put("requestedName", name);
        conflict.put("requestedPhone", phone);
        conflict.put("status", "pending");
        conflict.put("timestamp", System.currentTimeMillis());

        db.collection("conflicts").add(conflict)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Conflict request sent to Admin.", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to send request", Toast.LENGTH_SHORT).show());
    }

    private void performRegistration() {
        String name = regName.getText().toString().trim();
        String email = regEmail.getText().toString().trim().toLowerCase();
        String pass = regPassword.getText().toString().trim();
        String dept = deptSpinner.getSelectedItem().toString();
        String phone = regPhone.getText().toString().trim();
        if (phone.length() != 10) {
            regPhone.setError("Enter valid 10-digit number");
            registerButton.setEnabled(true);
            return;
        }

        if (deptSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select department", Toast.LENGTH_SHORT).show();
            return;
        }

        if (role.equals("student")) {
            if (courseSpinner.getSelectedItemPosition() == 0 || semSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Please select course and semester", Toast.LENGTH_SHORT).show();
                registerButton.setEnabled(true);
                return;
            }
        }

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || dept.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show();
            registerButton.setEnabled(true);
            return;
        }

        int sem = 0;
        String roll = "";
        String course = "";

        if (role.equals("student")) {
            roll = regRollNumber.getText().toString().trim();
            course = courseSpinner.getSelectedItem().toString();
            sem = semSpinner.getSelectedItemPosition();

            if (sem > 2 && roll.isEmpty()) {
                regRollNumber.setError("Enter Roll Number");
                registerButton.setEnabled(true);
                return;
            }
        }

        final int finalSem = sem;
        final String finalRoll = roll;
        final String finalCourse = course;

        registerButton.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        user.sendEmailVerification();
                        saveDataToFirestore(user.getUid(), name, email, finalSem, finalRoll, dept, phone, finalCourse);
                        Toast.makeText(this, "Verification email sent", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    registerButton.setEnabled(true);
                    Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveDataToFirestore(String uid, String name, String email, int sem, String roll, String dept, String phone, String course) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("uid", uid);
        userData.put("name", name);
        userData.put("email", email);
        userData.put("role", role);
        userData.put("department", dept);
        userData.put("phone", phone);
        userData.put("isVerified", false);
        userData.put("hostRequest", false);
        userData.put("hostApproved", false);
        userData.put("isActive", true);

        if (role.equals("student")) {
            userData.put("semester", sem);
            userData.put("rollNumber", roll);
            userData.put("course", course);
            String docId = (roll.isEmpty()) ? uid : roll;
            db.collection("students").document(docId).set(userData);
        } else {
            db.collection("hosts").document(uid).set(userData);
        }

        db.collection("users").document(uid).set(userData);
    }

    private void setupData() {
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

        departmentCourses.put("Science", Arrays.asList(
                "B.Sc (General)", "B.Sc (Hons.)","M.Sc","BMLT (Medical Lab Tech)"
        ));
        courseSemesters.put("B.Sc (General)", 6);
        courseSemesters.put("B.Sc (Hons.)", 8);
        courseSemesters.put("M.Sc", 4);
        courseSemesters.put("BMLT (Medical Lab Tech)", 6);

        departmentCourses.put("Agriculture", Arrays.asList("B.Sc Agriculture"));
        courseSemesters.put("B.Sc Agriculture", 8);

        departmentCourses.put("Hotel Management & Tourism", Arrays.asList("BHMCT","BTTM (Tourism)","MHMCT"));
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

        departmentCourses.put("Applied Science", Arrays.asList(
                "Courses Physics, Chemistry, Maths (support subjects)","B.Tech"
        ));
        courseSemesters.put("Courses Physics, Chemistry, Maths (support subjects)", 1);
        courseSemesters.put("B.Tech", 8);
    }
}
