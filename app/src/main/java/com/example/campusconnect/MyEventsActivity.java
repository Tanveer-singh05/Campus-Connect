package com.example.campusconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class MyEventsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Event> eventList;
    EventAdapter adapter;
    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_events);
        recyclerView = findViewById(R.id.adminRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        eventList = new ArrayList<>();
        adapter = new EventAdapter(eventList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadEvents();
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void loadEvents() {
        String uid = FirebaseAuth.getInstance().getUid();

        db.collection("events")
                .whereEqualTo("hostId", uid)
                .whereEqualTo("status", "approved")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    eventList.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Event event = doc.toObject(Event.class);
                        if (event != null) {
                            event.setId(doc.getId());
                            eventList.add(event);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        }
        else if (id == R.id.menu_events) {
            startActivity(new Intent(this, MainActivity.class));
        }
        else if (id == R.id.menu_add_events) {
            startActivity(new Intent(this, AddEventActivity.class));
        }
        else if (id == R.id.menu_modify_events) {
            return true;
        }
        else if (id == R.id.menu_feedback) {
            startActivity(new Intent(this, FeedbackActivity.class));
        }
        else if (id == R.id.menu_logout) {
            logoutUser();
        }

        return super.onOptionsItemSelected(item);
    }

    private void logoutUser() {
        mAuth.signOut();

        SharedPreferences prefs = getSharedPreferences("CampusConnect", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("role", "guest");
        editor.apply();

        startActivity(new Intent(MyEventsActivity.this, LoginActivity.class));
        finish();
    }
}
