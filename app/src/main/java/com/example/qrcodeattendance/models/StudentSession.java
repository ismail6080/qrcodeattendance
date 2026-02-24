package com.example.qrcodeattendance.models;

public class StudentSession {

    private String eventId;
    private String eventName;
    private String date;
    private String startTime;
    private String endTime;
    private String createdByName;
    private String status;
    private int membersCount;

    public StudentSession() {}

    public StudentSession(String eventId,
                          String eventName,
                          String date,
                          String startTime,
                          String endTime,
                          String createdByName,
                          String status,
                          int membersCount) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.createdByName = createdByName;
        this.status = status;
        this.membersCount = membersCount;
    }

    public String getEventId() { return eventId; }
    public String getEventName() { return eventName; }
    public String getDate() { return date; }
    public String getTime() { return startTime + " - " + endTime; }
    public String getCreatedByName() { return createdByName; }
    public String getStatus() { return status; }
    public int getMembersCount() { return membersCount; }
}
