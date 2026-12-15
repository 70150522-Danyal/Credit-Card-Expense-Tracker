package com.example.creditcardexpensetracker.model;

public class Notice {

    private String id;
    private String title;
    private String message;
    private String authorName;
    private String authorUid;
    private long createdAt;

    public Notice() {
    }

    public Notice(String title, String message, String authorName, String authorUid, long createdAt) {
        this.title = title;
        this.message = message;
        this.authorName = authorName;
        this.authorUid = authorUid;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorUid() {
        return authorUid;
    }

    public void setAuthorUid(String authorUid) {
        this.authorUid = authorUid;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
