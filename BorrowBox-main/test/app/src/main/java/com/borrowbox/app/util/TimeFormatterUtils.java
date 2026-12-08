package com.borrowbox.app.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Utility for formatting campus rental countdowns, relative timestamps,
 * and overdue time calculations.
 */
public final class TimeFormatterUtils {

    private static final SimpleDateFormat TIME_ONLY_FORMAT = new SimpleDateFormat("hh:mm a", Locale.US);
    private static final SimpleDateFormat DATE_SHORT_FORMAT = new SimpleDateFormat("dd MMM", Locale.US);

    private TimeFormatterUtils() {
    }

    /**
     * Formats timestamp into human-readable relative time (e.g. "Just now", "5m ago", "2h ago").
     */
    public static String formatRelativeTime(long timestamp, long now) {
        if (timestamp <= 0) {
            return "N/A";
        }
        long diffMillis = Math.max(0, now - timestamp);
        long diffSeconds = diffMillis / 1000;
        long diffMinutes = diffSeconds / 60;
        long diffHours = diffMinutes / 60;
        long diffDays = diffHours / 24;

        if (diffSeconds < 60) {
            return "Just now";
        } else if (diffMinutes < 60) {
            return diffMinutes + "m ago";
        } else if (diffHours < 24) {
            return diffHours + "h ago";
        } else if (diffDays == 1) {
            return "Yesterday";
        } else if (diffDays < 7) {
            return diffDays + "d ago";
        } else {
            return DATE_SHORT_FORMAT.format(new Date(timestamp));
        }
    }

    /**
     * Formats remaining rental time countdown into readable text.
     */
    public static String formatRentalCountdown(long remainingMillis) {
        if (remainingMillis <= 0) {
            return "00h 00m 00s";
        }
        long seconds = (remainingMillis / 1000) % 60;
        long minutes = (remainingMillis / (1000 * 60)) % 60;
        long hours = remainingMillis / (1000 * 60 * 60);

        return String.format(Locale.US, "%02dh %02dm %02ds", hours, minutes, seconds);
    }

    /**
     * Calculates overdue minutes past scheduled return time.
     */
    public static long calculateOverdueMinutes(long endTimestamp, long currentTimestamp) {
        if (currentTimestamp <= endTimestamp) {
            return 0L;
        }
        long overdueMillis = currentTimestamp - endTimestamp;
        return overdueMillis / (1000 * 60);
    }
}
