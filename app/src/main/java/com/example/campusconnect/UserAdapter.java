package com.example.campusconnect;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    private Context context;
    private ArrayList<User> userList;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public UserAdapter(Context context, ArrayList<User> userList) {
        this.context = context;
        this.userList = userList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = userList.get(position);
        holder.userName.setText(user.getName());
        holder.userEmail.setText(user.getEmail());
        holder.userRole.setText("Role: " + user.getRole());

        if (!user.isActive()) {
            holder.btnApprove.setVisibility(View.VISIBLE);
            holder.btnApprove.setOnClickListener(v -> approveUser(user, position));
        } else {
            holder.btnApprove.setVisibility(View.GONE);
        }
    }

    private void approveUser(User user, int position) {
        String uid = user.getUid();
        
        db.collection("users").document(uid).update("isActive", true)
                .addOnSuccessListener(aVoid -> {
                    user.setActive(true);
                    notifyItemChanged(position);
                    Toast.makeText(context, "User approved", Toast.LENGTH_SHORT).show();
                    
                    if ("student".equals(user.getRole())) {
                        String roll = user.getRollNumber();
                        if (roll != null && !roll.isEmpty()) {
                            db.collection("students").document(roll).update("isActive", true);
                        }
                    } else if ("host".equals(user.getRole())) {
                        db.collection("hosts").document(uid).update("isActive", true);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to approve user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView userName, userEmail, userRole;
        Button btnApprove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.userName);
            userEmail = itemView.findViewById(R.id.userEmail);
            userRole = itemView.findViewById(R.id.userRole);
            btnApprove = itemView.findViewById(R.id.btnApprove);
        }
    }
}
