package com.example.campusconnect;

public class Registration {

    String studentId;
    String eventId;
    String studentName;
    String studentEmail;
    String phone;
    String eventName;

    public Registration(){}

    public Registration(String studentId, String eventId, String studentName, String studentEmail, String phone, String eventName){
        this.studentId = studentId;
        this.eventId = eventId;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.phone = phone;
        this.eventName = eventName;
    }

    public String getStudentId() { return studentId; }
    public String getEventId() { return eventId; }
    public String getStudentName() { return studentName; }
    public String getStudentEmail() { return studentEmail; }
    public String getPhone() { return phone; }
    public String getEventName() { return eventName; }
}