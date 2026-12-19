package com.example.campusconnect;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class AdminConflictActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Conflict> list;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_conflict);

        recyclerView = findViewById(R.id.conflictRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();
        db = FirebaseFirestore.getInstance();

        loadConflicts();
    }

    private void loadConflicts() {
        db.collection("conflicts")
                .whereEqualTo("status", "pending")
                .get()
                .addOnSuccessListener(query -> {
                    list.clear();
                    for (DocumentSnapshot doc : query) {
                        Conflict c = doc.toObject(Conflict.class);
                        c.id = doc.getId();
                        list.add(c);
                    }

                    recyclerView.setAdapter(new ConflictAdapter(list, this));
                });
    }
    @Override
    protected void onStop() {
        super.onStop();

        FirebaseAuth.getInstance().signOut();
    }
}