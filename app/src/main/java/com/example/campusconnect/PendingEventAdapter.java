package com.example.campusconnect;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class PendingEventAdapter extends RecyclerView.Adapter<PendingEventAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Event> eventList;

    public PendingEventAdapter(Context context, ArrayList<Event> eventList) {
        this.context = context;
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Event event = eventList.get(position);
        holder.title.setText(event.getTitle());
        holder.hostEmail.setText("Created by: " + event.getHostEmail());
        if (event.getDate() != null) {
            java.text.SimpleDateFormat sdf =
                    new java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault());

            String formattedDate = sdf.format(event.getDate().toDate());

            holder.date.setText("Date: " + formattedDate);
        } else {
            holder.date.setText("Date: ");
        }
        holder.location.setText("Location: " + event.getLocation());
        String imageUrl = event.getImageUrl();

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_background) // optional
                    .error(R.drawable.ic_launcher_background)       // optional
                    .into(holder.eventImage);
        } else {
            holder.eventImage.setImageResource(R.drawable.ic_launcher_background);
        }
        holder.btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(context, EventDetailsActivity.class);
            intent.putExtra("eventId", event.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, location, hostEmail;
        Button btnViewDetails;
        ImageView eventImage;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            eventImage = itemView.findViewById(R.id.eventImage);
            title = itemView.findViewById(R.id.eventName);
            hostEmail = itemView.findViewById(R.id.hostEmail);
            date = itemView.findViewById(R.id.eventDate);
            location= itemView.findViewById(R.id.eventLocation);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}
