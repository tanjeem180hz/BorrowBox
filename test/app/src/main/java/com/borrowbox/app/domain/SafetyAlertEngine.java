package com.borrowbox.app.domain;

import com.borrowbox.app.model.DamageReport;
import java.util.Locale;

/**
 * Domain engine for campus safety alerts, dispute risk evaluation,
 * emergency notifications, and student trust restriction triggers.
 */
public class SafetyAlertEngine {

    public static final double HIGH_RISK_LOSS_THRESHOLD = 500.0; // ৳500
    public static final double TRUST_RESTRICTION_THRESHOLD = 40.0;

    /**
     * Evaluates whether a damage dispute report represents a high-risk claim.
     */
    public static boolean isHighRiskDispute(DamageReport report) {
        if (report == null) {
            return false;
        }
        return report.getEstimatedLoss() >= HIGH_RISK_LOSS_THRESHOLD ||
                "Damaged Gear".equalsIgnoreCase(report.getIssueType());
    }

    /**
     * Determines if a student account requires safety restrictions or admin review
     * due to low trust score or active disputes.
     */
    public static boolean requiresSafetyRestriction(double trustScore, int activeDisputeCount) {
        return trustScore < TRUST_RESTRICTION_THRESHOLD || activeDisputeCount >= 2;
    }

    /**
     * Generates a high-priority safety alert notification title.
     */
    public static String formatSafetyAlertTitle(String incidentType) {
        String safeType = incidentType != null ? incidentType.trim() : "Incident Alert";
        return String.format(Locale.ROOT, "🚨 SAFETY ALERT: %s", safeType);
    }

    /**
     * Formats emergency request campus banner messages.
     */
    public static String formatEmergencyBanner(String location, String itemName) {
        String safeLoc = location != null ? location.trim() : "Campus";
        String safeItem = itemName != null ? itemName.trim() : "Item";
        return String.format(Locale.ROOT, "URGENT REQUEST: %s needed at %s", safeItem, safeLoc);
    }
}
