package com.example.campusconnect;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class AdminEventManagerActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Event> eventList;
    AdminEventAdapter adapter;

    FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_events);

        recyclerView = findViewById(R.id.adminRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        eventList = new ArrayList<>();
        adapter = new AdminEventAdapter(this,eventList);

        recyclerView.setAdapter(adapter);

        loadEvents();
    }

    private void loadEvents(){

        db.collection("events")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    eventList.clear();

                    for(DocumentSnapshot doc : queryDocumentSnapshots){

                        Event event = doc.toObject(Event.class);
                        eventList.add(event);
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}