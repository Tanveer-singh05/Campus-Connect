package com.example.campusconnect;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

public class AdminEventAdapter extends RecyclerView.Adapter<AdminEventAdapter.ViewHolder> {

    Context context;
    ArrayList<Event> eventList;
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    public AdminEventAdapter(Context context, ArrayList<Event> eventList){
        this.context = context;
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_event_admin,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Event event = eventList.get(position);

        holder.name.setText(event.getTitle());
        holder.hostEmail.setText(event.getHostEmail());
        holder.location.setText(event.getLocation());

        if (event.getDate() != null) {
            java.text.SimpleDateFormat sdf =
                    new java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault());

            String formattedDate = sdf.format(event.getDate().toDate());

            holder.date.setText("Date: " + formattedDate);
        } else {
            holder.date.setText("Date: ");
        }
        // ✅ Optional: load image (IMPORTANT)
        // Use Glide/Picasso
        Glide.with(context)
                .load(event.getImageUrl())
                .into(holder.image);

        // ✅ View Details button
        holder.btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(context, EventDetailsActivity.class);

            intent.putExtra("eventId", event.getId());
            intent.putExtra("name", event.getTitle());
            intent.putExtra("desc", event.getDescription());
            intent.putExtra("location", event.getLocation());
            intent.putExtra("time", event.getStartTime());
            intent.putExtra("imageUrl", event.getImageUrl());
            intent.putExtra("hostEmail", event.getHostEmail());
            intent.putStringArrayListExtra("eligibilityList", event.getEligibility());
            if (event.getDate() != null) {
                intent.putExtra("date", event.getDate().toDate().toString());
            }

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView name, date, location, hostEmail;
        ImageView image;
        Button btnViewDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.eventName);
            date = itemView.findViewById(R.id.eventDate);
            location = itemView.findViewById(R.id.eventLocation);
            hostEmail = itemView.findViewById(R.id.hostEmail);
            image = itemView.findViewById(R.id.eventImage);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}
