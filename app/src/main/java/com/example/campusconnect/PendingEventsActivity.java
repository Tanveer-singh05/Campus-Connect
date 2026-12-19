package com.example.campusconnect;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;

public class PendingEventsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Event> eventList;
    PendingEventAdapter adapter;
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users); // Reusing layout with RecyclerView

        recyclerView = findViewById(R.id.usersRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        eventList = new ArrayList<>();
        adapter = new PendingEventAdapter(this, eventList);
        recyclerView.setAdapter(adapter);

        loadPendingEvents();
    }

    private void loadPendingEvents() {
        com.google.firebase.Timestamp now = com.google.firebase.Timestamp.now();

        db.collection("events")
                .whereEqualTo("status", "pending")
                .whereGreaterThanOrEqualTo("lastDate", now)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    eventList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Event event = doc.toObject(Event.class);
                        if (event != null) {
                            event.setId(doc.getId());      // for adapter usage
                            event.setEventId(doc.getId());// Set document ID
                            eventList.add(event);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    public void approveEvent(String eventId, int position) {
        db.collection("events").document(eventId)
                .update("status", "approved")
                .addOnSuccessListener(a -> {
                    Toast.makeText(this, "Approved", Toast.LENGTH_SHORT).show();
                    eventList.remove(position);
                    adapter.notifyItemRemoved(position);
                });
    }

    public void rejectEvent(String eventId, int position) {
        db.collection("events").document(eventId)
                .update("status", "rejected")
                .addOnSuccessListener(a -> {
                    Toast.makeText(this, "Rejected", Toast.LENGTH_SHORT).show();
                    eventList.remove(position);
                    adapter.notifyItemRemoved(position);
                });
    }
    @Override
    protected void onStop() {
        super.onStop();
    }
}
