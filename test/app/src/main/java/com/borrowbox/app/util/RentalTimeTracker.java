package com.borrowbox.app.util;

import java.util.Locale;

/**
 * Utility for tracking active rental time progress percentages
 * and remaining duration formatting for campus peer rentals.
 */
public final class RentalTimeTracker {

    private RentalTimeTracker() {
    }

    /**
     * Calculates the elapsed percentage (0.0 to 100.0) of a rental duration.
     */
    public static double calculateProgressPercentage(long startTimestamp, long endTimestamp, long currentTimestamp) {
        if (startTimestamp <= 0 || endTimestamp <= startTimestamp) {
            return 100.0;
        }
        if (currentTimestamp <= startTimestamp) {
            return 0.0;
        }
        if (currentTimestamp >= endTimestamp) {
            return 100.0;
        }
        double totalDuration = endTimestamp - startTimestamp;
        double elapsed = currentTimestamp - startTimestamp;
        return (elapsed / totalDuration) * 100.0;
    }

    /**
     * Formats human-readable time remaining string (e.g., "1h 30m left" or "Overdue by 15m").
     */
    public static String formatTimeRemaining(long endTimestamp, long currentTimestamp) {
        if (currentTimestamp >= endTimestamp) {
            long overdueMins = (currentTimestamp - endTimestamp) / (1000 * 60);
            return String.format(Locale.ROOT, "Overdue by %dm", Math.max(1, overdueMins));
        }
        long remainingMillis = endTimestamp - currentTimestamp;
        long mins = (remainingMillis / (1000 * 60)) % 60;
        long hours = remainingMillis / (1000 * 60 * 60);

        if (hours > 0) {
            return String.format(Locale.ROOT, "%dh %dm left", hours, mins);
        } else {
            return String.format(Locale.ROOT, "%dm left", Math.max(1, mins));
        }
    }
}
