package com.example.campusconnect;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import org.jspecify.annotations.NonNull;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    ArrayList<Event> eventList;
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public EventAdapter(ArrayList<Event> eventList){
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Event event = eventList.get(position);

        holder.eventName.setText(event.getTitle());

        if (event.getDate() != null) {
            holder.eventDate.setText(sdf.format(event.getDate().toDate()));
        } else {
            holder.eventDate.setText("");
        }

        holder.eventTime.setText("Time: " + event.getStartTime());

        holder.eventEligibility.setText("Eligible: " + event.getEligibility());

        holder.eventLocation.setText(event.getLocation());

        Glide.with(holder.itemView.getContext())
                .load(event.getImageUrl())
                .placeholder(R.drawable.image)
                .error(R.drawable.image)
                .centerCrop()
                .into(holder.image);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), EventDetailsActivity.class);

            intent.putExtra("eventId", event.getId());
            intent.putExtra("name", event.getTitle());
            intent.putExtra("desc", event.getDescription());
            intent.putExtra("location", event.getLocation());
            intent.putExtra("time", event.getStartTime());
            intent.putExtra("imageUrl", event.getImageUrl());
            if (event.getDate() != null) {
                intent.putExtra("date", sdf.format(event.getDate().toDate()));
            }
            intent.putExtra("hostEmail", event.getHostEmail());
            intent.putExtra("eligibility", event.getEligibility());
            intent.putStringArrayListExtra("eligibilityList", event.getEligibility());
            SharedPreferences prefs = v.getContext()
                    .getSharedPreferences("CampusConnect", Context.MODE_PRIVATE);

            String role = prefs.getString("role", "guest");

            intent.putExtra("role", role);

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        ImageView image;
        TextView eventName, eventDate, eventTime, eventEligibility, eventLocation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            image = itemView.findViewById(R.id.eventImage);
            eventName = itemView.findViewById(R.id.eventName);
            eventDate = itemView.findViewById(R.id.eventDate);
            eventTime = itemView.findViewById(R.id.eventTime);
            eventEligibility = itemView.findViewById(R.id.eventEligibility);
            eventLocation = itemView.findViewById(R.id.eventLocation);
        }
    }
}
