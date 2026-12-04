package com.borrowbox.app.util;

import com.borrowbox.app.model.PriceUnit;
import java.util.Locale;

/**
 * Core time and timer engine for calculating rental end times,
 * active countdowns, and expiration states for BorrowBox campus rentals.
 */
public final class RentalTimerEngine {

    public static final long MILLIS_PER_HOUR = 60 * 60 * 1000L;
    public static final long MILLIS_PER_DAY = 24 * 60 * 60 * 1000L;

    private RentalTimerEngine() {
    }

    /**
     * Calculates the exact scheduled end timestamp based on start time and duration.
     */
    public static long calculateEndTime(long startMillis, PriceUnit unit, int durationValue) {
        if (startMillis <= 0 || durationValue <= 0) {
            return startMillis;
        }
        long durationMillis = (unit == PriceUnit.DAY) ?
                durationValue * MILLIS_PER_DAY :
                durationValue * MILLIS_PER_HOUR;

        return startMillis + durationMillis;
    }

    /**
     * Calculates remaining time in milliseconds until rental expiration.
     */
    public static long calculateRemainingMillis(long endMillis, long currentMillis) {
        if (currentMillis >= endMillis) {
            return 0L;
        }
        return endMillis - currentMillis;
    }

    /**
     * Checks if a rental return deadline has passed.
     */
    public static boolean isExpired(long endMillis, long currentMillis) {
        return currentMillis > endMillis;
    }

    /**
     * Formats remaining time as a clean UI countdown string (e.g., "02h 15m remaining" or "EXPIRED").
     */
    public static String formatCountdownDisplay(long endMillis, long currentMillis) {
        if (isExpired(endMillis, currentMillis)) {
            return "EXPIRED";
        }
        long remaining = calculateRemainingMillis(endMillis, currentMillis);
        long seconds = (remaining / 1000) % 60;
        long minutes = (remaining / (1000 * 60)) % 60;
        long hours = remaining / (1000 * 60 * 60);

        return String.format(Locale.ROOT, "%02dh %02dm %02ds remaining", hours, minutes, seconds);
    }
}
