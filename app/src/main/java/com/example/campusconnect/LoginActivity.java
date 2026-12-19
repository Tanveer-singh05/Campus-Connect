package com.example.campusconnect;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class LoginActivity extends AppCompatActivity {

    private EditText email, password, ccId, logRollNumber;
    private RadioGroup roleGroup;
    private LinearLayout student;
    private Button loginBtn;
    private TextView resendEmailText, forgotPassword, registerAgainText;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        ScrollView loginLayout = findViewById(R.id.loginLayout);
        AnimationDrawable animationDrawable = (AnimationDrawable) loginLayout.getBackground();
        animationDrawable.setEnterFadeDuration(2000);
        animationDrawable.setExitFadeDuration(4000);
        animationDrawable.start();

        initViews();
        initFirebase();
        setupRoleSwitch();
        setupEmailWatcher();
        setupButtons();
        updateButton(false);
    }

    private void initViews() {
        email = findViewById(R.id.email2);
        password = findViewById(R.id.password2);
        roleGroup = findViewById(R.id.roleGroup2);
        loginBtn = findViewById(R.id.loginBtn2);
        student = findViewById(R.id.studentFields1);
        ccId = findViewById(R.id.campusIdField);
        logRollNumber = findViewById(R.id.logRollNumber);
        progressBar = findViewById(R.id.progressBar);
        resendEmailText = findViewById(R.id.resendEmailText);
        forgotPassword = findViewById(R.id.forgotPassword);
        registerAgainText = findViewById(R.id.registerAgainText);
    }

    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    private void setupRoleSwitch() {
        roleGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioStudent2) {
                student.setVisibility(View.VISIBLE);
                findViewById(R.id.campusIdLayout).setVisibility(View.GONE);
            } else if (checkedId == R.id.radioHost2) {
                student.setVisibility(View.GONE);
                findViewById(R.id.campusIdLayout).setVisibility(View.GONE);
            } else {
                student.setVisibility(View.GONE);
                findViewById(R.id.campusIdLayout).setVisibility(View.GONE);
            }
        });
    }

    private void setupEmailWatcher() {
        email.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String emailStr = s.toString().trim().toLowerCase();
                int selectedRoleId = roleGroup.getCheckedRadioButtonId();

                if (emailStr.isEmpty() || emailStr.equals("campus_connect_agc@zohomail.in")) {
                    updateButton(true);
                    logRollNumber.setVisibility(View.VISIBLE);
                    findViewById(R.id.campusIdLayout).setVisibility(View.GONE);
                    return;
                }

                db.collection("users").whereEqualTo("email", emailStr).get()
                        .addOnSuccessListener(query -> {
                            if (query.isEmpty()) {
                                email.setError("Email not registered");
                                logRollNumber.setVisibility(View.VISIBLE);
                                findViewById(R.id.campusIdLayout).setVisibility(View.GONE);
                                updateButton(false);
                                return;
                            }

                            email.setError(null);
                            updateButton(true);

                            DocumentSnapshot doc = query.getDocuments().get(0);
                            Long sem = doc.getLong("semester");
                            String dept = doc.getString("department");
                            String role = doc.getString("role");

                            if (selectedRoleId == R.id.radioStudent2) {
                                if ((sem != null && (sem == 1 || sem == 2)) || "Applied Science".equals(dept)) {
                                    logRollNumber.setVisibility(View.GONE);
                                } else {
                                    logRollNumber.setVisibility(View.VISIBLE);
                                }
                                findViewById(R.id.campusIdLayout).setVisibility(View.GONE);
                            }

                            if (selectedRoleId == R.id.radioHost2 && "host".equals(role)) {
                                Boolean ccidGenerated = doc.getBoolean("ccidGenerated");
                                findViewById(R.id.campusIdLayout).setVisibility(
                                        ccidGenerated != null && ccidGenerated ? View.VISIBLE : View.GONE
                                );
                            } else {
                                findViewById(R.id.campusIdLayout).setVisibility(View.GONE);
                            }
                        })
                        .addOnFailureListener(e -> {
                            logRollNumber.setVisibility(View.VISIBLE);
                            findViewById(R.id.campusIdLayout).setVisibility(View.GONE);
                            updateButton(false);
                        });
            }
        });
    }

    private void setupButtons() {
        loginBtn.setOnClickListener(v -> loginUser());
        forgotPassword.setOnClickListener(v -> resetPassword());
        resendEmailText.setOnClickListener(v -> resendVerificationEmail());
        registerAgainText.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
    }

    private void loginUser() {
        showLoading(true);

        String e = email.getText().toString().trim().toLowerCase();
        String p = password.getText().toString().trim();
        String roll = logRollNumber.getText().toString().trim();
        String enteredCCID = ccId.getText().toString().trim();
        int roleId = roleGroup.getCheckedRadioButtonId();

        if (e.isEmpty() || p.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            showLoading(false);
            return;
        }

        mAuth.signInWithEmailAndPassword(e, p)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user == null) { showLoading(false); return; }

                    user.reload().addOnSuccessListener(aVoid -> {
                        if (!user.isEmailVerified() && !e.equals("campus_connect_agc@zohomail.in")) {
                            Toast.makeText(this, "Please verify email first", Toast.LENGTH_SHORT).show();
                            mAuth.signOut();
                            showLoading(false);
                            return;
                        }

                        handleUserAfterLogin(user.getUid(), roll, enteredCCID, roleId);
                    });
                })
                .addOnFailureListener(err -> {
                    showLoading(false);
                    Toast.makeText(this, err.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    private void handleUserAfterLogin(String uid, String roll, String enteredCCID, int roleId) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(userDoc -> {
                    if (!userDoc.exists()) { signOutWithMessage("User data not found"); return; }

                    String userRole = userDoc.getString("role");
                    String dept = userDoc.getString("department");
                    Long sem = userDoc.getLong("semester");

                    if (roleId == R.id.radioAdmin2) {
                        if ("admin".equals(userRole)) {
                            updateRole("admin");
                            Intent intent = new Intent(this, AdminPanelActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }
                        else { signOutWithMessage("Not an admin"); return; }
                        finish(); return;
                    }

                    if ((roleId == R.id.radioStudent2 && !"student".equals(userRole)) ||
                            (roleId == R.id.radioHost2 && !"host".equals(userRole))) {
                        signOutWithMessage("Role mismatch"); return;
                    }
                    updateRole(userRole);

                    if ("host".equals(userRole)) handleHost(uid, enteredCCID);
                    else handleStudent(uid, roll, sem, dept);
                })
                .addOnFailureListener(e -> signOutWithMessage("Error fetching user data"));
    }

    private void handleStudent(String uid, String roll, Long sem, String dept) {

        if ((sem != null && (sem == 1 || sem == 2)) || "Applied Science".equals(dept)) {
            db.collection("users").document(uid)
                    .update("isVerified", true)
                    .addOnSuccessListener(a -> navigateToMain())
                    .addOnFailureListener(e -> signOutWithMessage("Error verifying user"));
            return;
        }

        if (roll.isEmpty()) {
            logRollNumber.setError("Enter Roll Number");
            showLoading(false);
            return;
        }

        db.collection("students").document(roll).get()
                .addOnSuccessListener(doc -> {

                    if (!doc.exists()) {
                        signOutWithMessage("Invalid roll number");
                        return;
                    }

                    String storedUid = doc.getString("uid");

                    if (storedUid == null || !storedUid.equals(uid)) {
                        signOutWithMessage("Roll number does not belong to this account");
                        return;
                    }

                    doc.getReference().update("isVerified", true);
                    db.collection("users").document(uid).update("isVerified", true);

                    navigateToMain();
                })
                .addOnFailureListener(e -> signOutWithMessage("Error validating student"));
    }

    private void handleHost(String uid, String enteredCCID) {
        db.collection("hosts").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) { signOutWithMessage("Host data not found"); return; }

                    Boolean generated = doc.getBoolean("ccidGenerated");
                    String storedCCID = doc.getString("ccid");

                    if (generated == null || !generated) { generateUniqueCCID(uid); return; }
                    if (enteredCCID.isEmpty()) { ccId.setError("Enter CCID"); showLoading(false); return; }

                    if (storedCCID.equals(enteredCCID)) { updateRole("host"); navigateToMain(); }
                    else { ccId.setError("Wrong CCID"); showLoading(false); }
                })
                .addOnFailureListener(e -> signOutWithMessage(e.getMessage()));
    }

    private void generateUniqueCCID(String uid) {
        String newCCID = "CCID" + (1000 + new Random().nextInt(9000));
        db.collection("hosts").whereEqualTo("ccid", newCCID).get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) { generateUniqueCCID(uid); return; }

                    Map<String,Object> map = new HashMap<>();
                    map.put("ccid", newCCID);
                    map.put("ccidGenerated", true);
                    map.put("isVerified", true);

                    db.collection("hosts").document(uid).update(map);
                    db.collection("users").document(uid).update(map);

                    showCCIDDialog(newCCID);
                    mAuth.signOut(); showLoading(false);
                })
                .addOnFailureListener(e -> signOutWithMessage(e.getMessage()));
    }

    private void showCCIDDialog(String ccid) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_ccid, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        TextView txt = view.findViewById(R.id.txtCCID);
        Button copy = view.findViewById(R.id.btnCopy);
        Button close = view.findViewById(R.id.btnClose);

        txt.setText(ccid);

        copy.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("CCID", ccid));
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
        });

        close.setOnClickListener(v -> { dialog.dismiss(); findViewById(R.id.campusIdLayout).setVisibility(View.VISIBLE); });
        dialog.setCancelable(false); dialog.show();
    }

    private void resetPassword() {
        String e = email.getText().toString().trim().toLowerCase();
        if (e.isEmpty()) { email.setError("Enter email first"); return; }

        showLoading(true);
        db.collection("users").whereEqualTo("email", e).get()
                .addOnSuccessListener(query -> {
                    if (query.isEmpty()) { showLoading(false); Snackbar.make(loginBtn, "Email not registered", Snackbar.LENGTH_LONG).show(); return; }
                    mAuth.sendPasswordResetEmail(e)
                            .addOnSuccessListener(a -> Snackbar.make(loginBtn, "Reset email sent", Snackbar.LENGTH_LONG).show())
                            .addOnFailureListener(err -> Snackbar.make(loginBtn, err.getMessage(), Snackbar.LENGTH_SHORT).show());
                    showLoading(false);
                });
    }

    private void resendVerificationEmail() {
        String e = email.getText().toString().trim().toLowerCase();
        String p = password.getText().toString().trim();
        if (e.isEmpty() || p.isEmpty()) { Toast.makeText(this,"Enter email & password",Toast.LENGTH_SHORT).show(); return; }

        showLoading(true);
        mAuth.signInWithEmailAndPassword(e, p).addOnSuccessListener(auth -> {
            FirebaseUser user = mAuth.getCurrentUser();
            if(user != null && !user.isEmailVerified())
                user.sendEmailVerification().addOnSuccessListener(a -> Toast.makeText(this, "Verification sent", Toast.LENGTH_SHORT).show());
            mAuth.signOut(); showLoading(false);
        }).addOnFailureListener(err -> { showLoading(false); Toast.makeText(this, err.getMessage(), Toast.LENGTH_SHORT).show(); });
    }

    private void updateRole(String role) {
        getSharedPreferences("CampusConnect", MODE_PRIVATE).edit().putString("role", role).apply();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        updateButton(!show);
    }

    private void updateButton(boolean enabled) {
        loginBtn.setEnabled(enabled);
        loginBtn.setAlpha(enabled ? 1f : 0.5f);
    }

    private void navigateToMain() { showLoading(false); startActivity(new Intent(this, MainActivity.class)); finish(); }

    private void signOutWithMessage(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        mAuth.signOut();
        showLoading(false);
    }
}
