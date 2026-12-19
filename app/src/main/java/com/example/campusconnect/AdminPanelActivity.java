package com.example.campusconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AdminPanelActivity extends AppCompatActivity {

    Button btnPendingEvents, btnConflicts, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);

        btnPendingEvents = findViewById(R.id.btnPendingEvents);
        btnConflicts = findViewById(R.id.btnConflicts);
        btnLogout = findViewById(R.id.btnLogout);


        btnPendingEvents.setOnClickListener(v -> {
            startActivity(new Intent(this, PendingEventsActivity.class));
        });

        btnConflicts.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminConflictActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
    @Override public void onBackPressed() {
        super.onBackPressed();
    }

}
