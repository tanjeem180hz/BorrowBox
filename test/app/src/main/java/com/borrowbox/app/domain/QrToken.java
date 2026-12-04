package com.borrowbox.app.domain;

import androidx.annotation.NonNull;
import com.borrowbox.app.domain.exception.TokenInvalidException;

/**
 * Single-use, 10-minute expiring QR handover/return token (SRS FR-26 / FR-27).
 */
public class QrToken {

    public static final long EXPIRY_MILLIS = 10 * 60 * 1000L; // 10 minutes

    private final long rentalId;
    private final String token;
    private final long createdAt;
    private boolean used;

    public QrToken(long rentalId, @NonNull String token, long createdAt) {
        this.rentalId = rentalId;
        this.token = token;
        this.createdAt = createdAt;
        this.used = false;
    }

    public long getRentalId() { return rentalId; }
    public String getToken() { return token; }
    public long getCreatedAt() { return createdAt; }
    public boolean isUsed() { return used; }

    public String toPayload() {
        return "BORROWBOX:RENTAL:" + rentalId + ":TOKEN:" + token;
    }

    public boolean isExpired(long nowMillis) {
        return (nowMillis - createdAt) > EXPIRY_MILLIS;
    }

    /**
     * Validates a scanned QR payload against this token (single-use + 10-min expiry).
     */
    public synchronized void validateAndConsume(String scannedPayload, long nowMillis) throws TokenInvalidException {
        if (used) {
            throw new TokenInvalidException("QR token has already been used.");
        }
        if (isExpired(nowMillis)) {
            throw new TokenInvalidException("QR token has expired (10-minute limit exceeded).");
        }
        if (scannedPayload == null || !scannedPayload.trim().equals(toPayload())) {
            throw new TokenInvalidException("Malformed or mismatched QR verification token.");
        }
        this.used = true;
    }
}
