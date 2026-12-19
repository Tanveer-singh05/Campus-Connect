package com.example.campusconnect;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class ConflictAdapter extends RecyclerView.Adapter<ConflictAdapter.ViewHolder> {

    ArrayList<Conflict> list;
    Context context;
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    public ConflictAdapter(ArrayList<Conflict> list, Context context) {
        this.list = list;
        this.context = context;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView roll, oldEmail, newEmail;
        Button approve, reject;

        public ViewHolder(View itemView) {
            super(itemView);
            roll = itemView.findViewById(R.id.conflictRollNumber);
            oldEmail = itemView.findViewById(R.id.conflictOldEmail);
            newEmail = itemView.findViewById(R.id.conflictNewEmail);
            approve = itemView.findViewById(R.id.approveConflictBtn);
            reject = itemView.findViewById(R.id.rejectConflictBtn);
        }
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Conflict c = list.get(position);

        holder.roll.setText("Roll: " + c.rollNumber);
        holder.oldEmail.setText("Old: " + c.oldEmail);
        holder.newEmail.setText("New: " + c.newEmail);

        holder.approve.setOnClickListener(v -> {
            if (c.id != null) {
                db.collection("conflicts").document(c.id)
                        .update("status", "approved")
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Your request is approved. Please register again with correct email.", Toast.LENGTH_LONG).show();
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, list.size());
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });

        holder.reject.setOnClickListener(v -> {
            if (c.id != null) {
                db.collection("conflicts").document(c.id)
                        .update("status", "rejected")
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Conflict Rejected", Toast.LENGTH_SHORT).show();
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, list.size());
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_conflict, parent, false);
        return new ViewHolder(v);
    }
}
