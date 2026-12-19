package com.example.campusconnect;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ParticipantsAdapter extends RecyclerView.Adapter<ParticipantsAdapter.ViewHolder> {

    ArrayList<Registration> list;

    public ParticipantsAdapter(ArrayList<Registration> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_participant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Registration registration = list.get(position);
        holder.participantName.setText(registration.studentName);
        holder.participantEmail.setText(registration.studentEmail);
        holder.participantPhone.setText(registration.phone);
        holder.registeredEventName.setText(registration.eventName);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView participantName, participantEmail, participantPhone, registeredEventName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            participantName = itemView.findViewById(R.id.participantName);
            participantEmail = itemView.findViewById(R.id.participantEmail);
            participantPhone = itemView.findViewById(R.id.participantPhone);
            registeredEventName = itemView.findViewById(R.id.registeredEventName);
        }
    }
}
