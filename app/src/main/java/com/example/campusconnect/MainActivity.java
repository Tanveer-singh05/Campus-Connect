package com.example.campusconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    RecyclerView recyclerView;
    SearchView searchView;
    ArrayList<Event> eventList, fullList;
    EventAdapter adapter;
    FirebaseAuth mAuth;
    FloatingActionButton fabAddEvent;
    String role;
    TextView tvNoEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        androidx.constraintlayout.widget.ConstraintLayout mainLayout = findViewById(R.id.mainLayout);
        AnimationDrawable animationDrawable = (AnimationDrawable) mainLayout.getBackground();
        animationDrawable.setEnterFadeDuration(2000);
        animationDrawable.setExitFadeDuration(4000);
        animationDrawable.start();

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tvNoEvents = findViewById(R.id.tvNoEvents);
        searchView = findViewById(R.id.searchView);
        fullList = new ArrayList<>();

        eventList = new ArrayList<>();
        adapter = new EventAdapter(eventList);
        recyclerView.setAdapter(adapter);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

        fabAddEvent = findViewById(R.id.fabAddEvent);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            String uid = user.getUid();

            FirebaseFirestore.getInstance().collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {

                            String role = doc.getString("role");

                            getSharedPreferences("CampusConnect", MODE_PRIVATE)
                                    .edit()
                                    .putString("role", role)
                                    .apply();

                            updateFabVisibility();
                            invalidateOptionsMenu();
                            loadEvents();
                        }
                    });

        } else {
            getSharedPreferences("CampusConnect", MODE_PRIVATE)
                    .edit()
                    .putString("role", "guest")
                    .apply();

            updateFabVisibility();
            invalidateOptionsMenu();
            loadEvents();
        }
    }

    private void updateFabVisibility() {
        SharedPreferences prefs = getSharedPreferences("CampusConnect", MODE_PRIVATE);
        role = prefs.getString("role", "guest");

        if ("host".equals(role)) {
            fabAddEvent.setVisibility(View.VISIBLE);
            fabAddEvent.setOnClickListener(v ->
                    startActivity(new Intent(this, AddEventActivity.class)));
        } else {
            fabAddEvent.setVisibility(View.GONE);
        }
    }

    private void loadEvents() {
        com.google.firebase.Timestamp now = com.google.firebase.Timestamp.now();
        if (!NetworkUtils.isConnected(this)) {
            tvNoEvents.setText("No internet connection");
            tvNoEvents.setVisibility(View.VISIBLE);
            return;
        }
        db.collection("events")
                .whereEqualTo("status", "approved")
                .whereGreaterThanOrEqualTo("lastDate", now)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    eventList.clear();
                    fullList.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Event event = doc.toObject(Event.class);
                        if (event != null) {
                            event.setId(doc.getId());
                            eventList.add(event);
                            fullList.add(event);
                        }
                    }

                    adapter.notifyDataSetChanged();
                    if (eventList.isEmpty()) {
                        tvNoEvents.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvNoEvents.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.clear();

        SharedPreferences prefs = getSharedPreferences("CampusConnect", MODE_PRIVATE);
        role = prefs.getString("role", "guest");

        if ("student".equals(role)) {
            getMenuInflater().inflate(R.menu.menu_student, menu);
        } else if ("host".equals(role) || "admin".equals(role)) {
            getMenuInflater().inflate(R.menu.menu_admin, menu);
        } else {
            getMenuInflater().inflate(R.menu.menu_guest, menu);
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_login) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } else if (id == R.id.menu_register) {
            startActivity(new Intent(MainActivity.this, RegisterActivity.class));

        } else if (id == R.id.menu_events) {
            loadEvents();

        } else if (id == R.id.menu_participated_events) {
            startActivity(new Intent(this, ParticipantsActivity.class));

        } else if (id == R.id.menu_add_events) {
            if ("host".equals(role) || "admin".equals(role)) {
                startActivity(new Intent(this, AddEventActivity.class));
            } else {
                Toast.makeText(this, "Only hosts can add events", Toast.LENGTH_SHORT).show();
            }

        }
        else if (id == R.id.menu_modify_events) {
            if ("host".equals(role) || "admin".equals(role)) {
                startActivity(new Intent(this, MyEventsActivity.class));
            }else {
                Toast.makeText(this, "Only hosts can see their events", Toast.LENGTH_SHORT).show();
            }
        }
        else if (id == R.id.menu_feedback) {
            startActivity(new Intent(this, FeedbackActivity.class));

        } else if (id == R.id.menu_profile) {
            startActivity(new Intent(this, ProfileActivity.class));

        } else if (id == R.id.menu_logout) {
            logoutUser();
        }

        return true;
    }

    private void logoutUser() {
        mAuth.signOut();

        SharedPreferences prefs = getSharedPreferences("CampusConnect", MODE_PRIVATE);
        prefs.edit().putString("role", "guest").apply();

        Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show();

        updateFabVisibility();
        invalidateOptionsMenu();
        loadEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();

        updateFabVisibility();
        invalidateOptionsMenu();
        loadEvents();
    }
    private void filter(String text) {
        eventList.clear();

        for (Event event : fullList) {
            String name = event.getName() != null ? event.getName().toLowerCase() : "";
            String location = event.getLocation() != null ? event.getLocation().toLowerCase() : "";

            if (name.contains(text.toLowerCase()) || location.contains(text.toLowerCase())) {
                eventList.add(event);
            }
        }

        adapter.notifyDataSetChanged();
        if (eventList.isEmpty()) {
            tvNoEvents.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvNoEvents.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}
