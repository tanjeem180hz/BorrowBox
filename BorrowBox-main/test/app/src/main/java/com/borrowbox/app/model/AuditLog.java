package com.borrowbox.app.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Audit log entry for authentication, registration, profile updates, and admin actions (SRS FR-08).
 */
@Entity(tableName = "audit_logs")
public class AuditLog {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long userId;
    @NonNull private String action = "";
    @NonNull private String details = "";
    private long timestamp;

    public AuditLog() {
    }

    @Ignore
    public AuditLog(long userId, @NonNull String action, @NonNull String details, long timestamp) {
        this.userId = userId;
        this.action = action;
        this.details = details;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    @NonNull public String getAction() { return action; }
    public void setAction(@NonNull String action) { this.action = action; }

    @NonNull public String getDetails() { return details; }
    public void setDetails(@NonNull String details) { this.details = details; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
