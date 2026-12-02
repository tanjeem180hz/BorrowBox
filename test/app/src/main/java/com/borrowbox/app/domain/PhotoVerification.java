package com.borrowbox.app.domain;

import com.borrowbox.app.model.ProductCondition;
import java.util.Locale;

/**
 * Concrete implementation of {@link Verifiable} interface for photo, GPS & timestamp verification.
 * Authored by Mst. Tasnim Binty Ekram (252-15-074)
 */
public class PhotoVerification implements Verifiable {

    @Override
    public boolean verifyCondition(ProductCondition condition) {
        if (condition == null) {
            return false;
        }

        // Must have at least 1 pre-rental photo
        if (condition.getPrePhotoUrl() == null || condition.getPrePhotoUrl().isEmpty()) {
            return false;
        }

        // Must have at least 1 post-rental photo
        if (condition.getPostPhotoUrl() == null || condition.getPostPhotoUrl().isEmpty()) {
            return false;
        }

        // Post timestamp must be after or equal to pre timestamp
        if (condition.getPostTimestamp() < condition.getPreTimestamp()) {
            return false;
        }

        // Check if post-rental notes explicitly mention damage or breakdown
        String postNotes = condition.getPostNotes().toLowerCase();
        if (postNotes.contains("damage") || postNotes.contains("broken") || postNotes.contains("scratched") || postNotes.contains("cracked")) {
            return false;
        }

        return true;
    }

    @Override
    public String getVerificationNotes(ProductCondition condition) {
        if (condition == null) {
            return "No condition check record available.";
        }

        boolean preOk = condition.getPrePhotoUrl() != null && !condition.getPrePhotoUrl().isEmpty();
        boolean postOk = condition.getPostPhotoUrl() != null && !condition.getPostPhotoUrl().isEmpty();
        double confidence = calculateConfidenceScore(condition);
        double distanceMeters = calculateGpsDistanceMeters(condition.getPreGpsLocation(), condition.getPostGpsLocation());

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "🛡️ AI Confidence Score: %.1f%%\n", confidence));
        sb.append("📸 Pickup Photos: ").append(preOk ? condition.getPrePhotoUrl().size() + " captured" : "Missing").append("\n");
        sb.append("📸 Return Photos: ").append(postOk ? condition.getPostPhotoUrl().size() + " captured" : "Missing").append("\n");

        if (distanceMeters >= 0) {
            sb.append(String.format(Locale.US, "📍 Location Proximity: %.0f meters between handover points\n", distanceMeters));
        }

        if (preOk && postOk) {
            if (verifyCondition(condition)) {
                sb.append("✅ Status: PASS — Product returned in verified clean condition.");
            } else {
                sb.append("⚠️ Status: ATTENTION REQUIRED — Discrepancy or potential damage noted.");
            }
        } else {
            sb.append("❌ Status: INCOMPLETE EVIDENCE — Pre or post photos missing.");
        }

        return sb.toString();
    }

    /**
     * Calculates AI verification confidence score from 0.0% to 100.0%
     */
    public double calculateConfidenceScore(ProductCondition condition) {
        if (condition == null) return 0.0;
        double score = 0.0;

        if (condition.getPrePhotoUrl() != null && !condition.getPrePhotoUrl().isEmpty()) score += 35.0;
        if (condition.getPostPhotoUrl() != null && !condition.getPostPhotoUrl().isEmpty()) score += 35.0;

        if (condition.getPostTimestamp() >= condition.getPreTimestamp() && condition.getPreTimestamp() > 0) {
            score += 15.0;
        }

        String postNotes = condition.getPostNotes().toLowerCase();
        if (!postNotes.contains("damage") && !postNotes.contains("broken") && !postNotes.contains("scratched")) {
            score += 15.0;
        }

        return Math.min(100.0, score);
    }

    /**
     * Calculates distance in meters between pre-handover and post-handover GPS coordinates using Haversine formula.
     */
    public double calculateGpsDistanceMeters(String preGps, String postGps) {
        if (preGps == null || postGps == null || preGps.isEmpty() || postGps.isEmpty()) {
            return -1.0;
        }

        try {
            String[] preParts = preGps.split(",");
            String[] postParts = postGps.split(",");
            if (preParts.length != 2 || postParts.length != 2) return -1.0;

            double lat1 = Double.parseDouble(preParts[0].trim());
            double lon1 = Double.parseDouble(preParts[1].trim());
            double lat2 = Double.parseDouble(postParts[0].trim());
            double lon2 = Double.parseDouble(postParts[1].trim());

            final int EARTH_RADIUS_METERS = 6371000;
            double dLat = Math.toRadians(lat2 - lat1);
            double dLon = Math.toRadians(lon2 - lon1);

            double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                    Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                            Math.sin(dLon / 2) * Math.sin(dLon / 2);
            double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

            return EARTH_RADIUS_METERS * c;
        } catch (Exception e) {
            return -1.0;
        }
    }
}
