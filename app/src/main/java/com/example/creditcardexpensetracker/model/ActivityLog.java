package com.example.creditcardexpensetracker.model;

public class ActivityLog {

    private String text;
    private String userName;
    private long time;

    public ActivityLog() {
    }

    public ActivityLog(String text, String userName, long time) {
        this.text = text;
        this.userName = userName;
        this.time = time;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }
}
