package com.example.campusconnect;

public class Feedback {

    private String name;
    private String userEmail;
    private String message;
    private float rating;

    public Feedback() {}

    private long timestamp;

    public Feedback(String name, String userEmail, String message, float rating, long timestamp) {
        this.name = name;
        this.userEmail = userEmail;
        this.message = message;
        this.rating = rating;
        this.timestamp = timestamp;
    }

    public String getName() { return name; }
    public String getUserEmail() { return userEmail; }
    public String getMessage() { return message; }
    public float getRating() { return rating; }
}
