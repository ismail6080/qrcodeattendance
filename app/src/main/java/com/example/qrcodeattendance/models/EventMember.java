package com.example.qrcodeattendance.models;


public class EventMember {

    private String eventId;
    private String userId;
    private String userName;
    private String status; // present | absent | pending

    public EventMember() {}

    public EventMember(String eventId, String userId,
                       String userName, String status) {
        this.eventId = eventId;
        this.userId = userId;
        this.userName = userName;
        this.status = status;
    }

    public String getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getStatus() {
        return status;
    }
}
