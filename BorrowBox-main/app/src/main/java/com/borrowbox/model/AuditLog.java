package com.borrowbox.model;

/**
 * Audit log model for tracking user registration, login events, and profile changes in Firestore.
 * Part of Member 01 (User Authentication & Trust System) - Chandan Acharjee Himel (252-15-891)
 */
public class AuditLog {
    private String logId;
    private String userId;
    private String action; // e.g., REGISTRATION, LOGIN, PROFILE_UPDATE, PASSWORD_RESET
    private String details;
    private long timestamp;

    public AuditLog() {
        this.timestamp = System.currentTimeMillis();
    }

    public AuditLog(String logId, String userId, String action, String details) {
        this.logId = logId;
        this.userId = userId;
        this.action = action;
        this.details = details;
        this.timestamp = System.currentTimeMillis();
    }

    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
