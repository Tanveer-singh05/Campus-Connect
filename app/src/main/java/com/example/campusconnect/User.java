package com.example.campusconnect;

public class User {
    private String uid;
    private String name;
    private String email;
    private String role;
    private String department;
    private String phone;
    private boolean isVerified;
    private boolean isActive;
    private boolean hostRequest;
    private boolean hostApproved;
    
    // For students
    private Integer semester;
    private String rollNumber;
    private String course;

    public User() {}

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public boolean isHostRequest() { return hostRequest; }
    public void setHostRequest(boolean hostRequest) { this.hostRequest = hostRequest; }

    public boolean isHostApproved() { return hostApproved; }
    public void setHostApproved(boolean hostApproved) { this.hostApproved = hostApproved; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
}
