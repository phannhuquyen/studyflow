package com.example.studyflow.data.model;

public class Schedule {
    public enum ScheduleType {
        LECTURE, EXAM, DEADLINE
    }

    private String id;
    private String title;
    private ScheduleType type;
    private long date;
    private String startTime;
    private String endTime;
    private String location;
    private String note;
    private String userId;
    private int priority;

    public Schedule() {
        // Default constructor required for calls to DataSnapshot.getValue(Schedule.class)
    }

    public Schedule(String id, String title, ScheduleType type, long date, String startTime, String endTime, String location, String note, String userId, int priority) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.note = note;
        this.userId = userId;
        this.priority = priority;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public ScheduleType getType() { return type; }
    public void setType(ScheduleType type) { this.type = type; }
    
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
}
