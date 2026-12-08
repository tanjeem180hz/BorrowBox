package com.borrowbox.app.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Emergency SOS Broadcast entity as specified in SRS Section 2.2 & Member 03 Module (FR-25).
 * Supports configurable validity window (default 30 min) and 1-tap owner acceptance.
 */
@Entity(tableName = "emergency_requests")
public class EmergencyRequest {

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_EXPIRED = "EXPIRED";
    public static final int DEFAULT_VALIDITY_MINUTES = 30;

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long requesterId;
    @NonNull private String requesterName = "";
    @NonNull private String category = "Electronics";
    @NonNull private String keyword = "";
    @NonNull private String campusZone = "Daffodil Smart City Campus";
    private int broadcastRadiusMeters = 500;
    private int validityMinutes = DEFAULT_VALIDITY_MINUTES;
    @NonNull private String status = STATUS_OPEN;
    private long acceptedByOwnerId = 0L;
    private long productId = 0L;
    private long createdAt;
    private long expiresAt;

    public EmergencyRequest() {
    }

    @Ignore
    public EmergencyRequest(long requesterId, @NonNull String requesterName,
                            @NonNull String category, @NonNull String keyword,
                            @NonNull String campusZone, int broadcastRadiusMeters,
                            int validityMinutes, long createdAt) {
        this.requesterId = requesterId;
        this.requesterName = requesterName;
        this.category = category;
        this.keyword = keyword;
        this.campusZone = campusZone;
        this.broadcastRadiusMeters = broadcastRadiusMeters;
        this.validityMinutes = validityMinutes > 0 ? validityMinutes : DEFAULT_VALIDITY_MINUTES;
        this.status = STATUS_OPEN;
        this.createdAt = createdAt;
        this.expiresAt = createdAt + (this.validityMinutes * 60_000L);
    }

    public boolean isExpired(long nowMillis) {
        return nowMillis >= expiresAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getRequesterId() { return requesterId; }
    public void setRequesterId(long requesterId) { this.requesterId = requesterId; }

    @NonNull public String getRequesterName() { return requesterName; }
    public void setRequesterName(@NonNull String requesterName) { this.requesterName = requesterName; }

    @NonNull public String getCategory() { return category; }
    public void setCategory(@NonNull String category) { this.category = category; }

    @NonNull public String getKeyword() { return keyword; }
    public void setKeyword(@NonNull String keyword) { this.keyword = keyword; }

    @NonNull public String getCampusZone() { return campusZone; }
    public void setCampusZone(@NonNull String campusZone) { this.campusZone = campusZone; }

    public int getBroadcastRadiusMeters() { return broadcastRadiusMeters; }
    public void setBroadcastRadiusMeters(int broadcastRadiusMeters) { this.broadcastRadiusMeters = broadcastRadiusMeters; }

    public int getValidityMinutes() { return validityMinutes; }
    public void setValidityMinutes(int validityMinutes) { this.validityMinutes = validityMinutes; }

    @NonNull public String getStatus() { return status; }
    public void setStatus(@NonNull String status) { this.status = status; }

    public long getAcceptedByOwnerId() { return acceptedByOwnerId; }
    public void setAcceptedByOwnerId(long acceptedByOwnerId) { this.acceptedByOwnerId = acceptedByOwnerId; }

    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getExpiresAt() { return expiresAt; }
    public void setExpiresAt(long expiresAt) { this.expiresAt = expiresAt; }
}
