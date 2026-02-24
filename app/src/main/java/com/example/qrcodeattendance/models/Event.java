package com.example.qrcodeattendance.models;

public class Event {

    private transient String id;

    private String name;
    private String date;
    private String startTime;
    private String endTime;
    private String location;
    private String qrHash;
    private String createdBy;
    private String createdByName;

    public Event() {}

    public Event(String name, String date, String startTime,
                 String endTime, String location,
                 String qrHash, String createdBy, String createdByName) {
        this.name = name;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.qrHash = qrHash;
        this.createdBy = createdBy;
        this.createdByName = createdByName;
    }

    // getters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getLocation() { return location; }
    public String getQrHash() { return qrHash; }
    public String getCreatedBy() { return createdBy; }
    public String getCreatedByName() { return createdByName; }
}
