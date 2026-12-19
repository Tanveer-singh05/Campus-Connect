package com.example.campusconnect;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class ParticipantsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FirebaseFirestore db;
    ArrayList<Event> list;
    EventAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_participants);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();
        list = new ArrayList<>();
        adapter = new EventAdapter(list);
        recyclerView.setAdapter(adapter);

        loadParticipants();
    }

    private void loadParticipants() {

        String uid = com.google.firebase.auth.FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        db.collection("events")
                .whereArrayContains("participants", uid)
                .get()
                .addOnSuccessListener(snapshot -> {

                    list.clear();

                    for (DocumentSnapshot doc : snapshot) {

                        Event event = doc.toObject(Event.class);

                        if (event != null) {
                            event.setId(doc.getId()); // IMPORTANT
                            list.add(event);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }

}