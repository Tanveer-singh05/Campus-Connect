package com.example.campusconnect;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import java.util.ArrayList;

public class Event {

    @Exclude
    private String id;

    private String eventId;
    private String title;
    private String description;
    private String hostEmail;
    private String createdBy;
    private String status;

    private Timestamp date;
    private ArrayList<String> eligibility;

    private String startTime;
    private String location;
    private String imageUrl;
    private Timestamp lastDate;

    public Event() {}

    public Event(String eventId, String title, String description,
                 String hostEmail, String createdBy, String status,
                 Timestamp date, String startTime,
                 String location, String imageUrl,
                 Timestamp lastDate,
                 ArrayList<String> eligibility) {

        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.hostEmail = hostEmail;
        this.createdBy = createdBy;
        this.status = status;
        this.date = date;
        this.startTime = startTime;
        this.location = location;
        this.imageUrl = imageUrl;
        this.lastDate = lastDate;
        this.eligibility = eligibility;
    }

    @Exclude
    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getEventId() { return eventId; }

    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public String getHostEmail() { return hostEmail; }

    public void setHostEmail(String hostEmail) { this.hostEmail = hostEmail; }

    public String getCreatedBy() { return createdBy; }

    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public Timestamp getDate() { return date; }

    public void setDate(Timestamp date) { this.date = date; }

    public ArrayList<String> getEligibility() { return eligibility; }

    public void setEligibility(ArrayList<String> eligibility) {
        this.eligibility = eligibility;
    }

    public String getStartTime() { return startTime; }

    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getLocation() { return location; }

    public void setLocation(String location) { this.location = location; }

    public String getImageUrl() { return imageUrl; }

    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Timestamp getLastDate() { return lastDate; }

    public void setLastDate(Timestamp lastDate) { this.lastDate = lastDate; }

    public String getName() { return title; }

    public void setName(String name) { this.title = name; }
}
