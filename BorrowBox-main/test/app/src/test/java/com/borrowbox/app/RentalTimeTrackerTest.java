package com.borrowbox.app;

import com.borrowbox.app.util.RentalTimeTracker;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for RentalTimeTracker.
 */
public class RentalTimeTrackerTest {

    @Test
    public void testCalculateProgressPercentage() {
        long start = 1000L;
        long end = 5000L;

        assertEquals(0.0, RentalTimeTracker.calculateProgressPercentage(start, end, 1000L), 0.001);
        assertEquals(50.0, RentalTimeTracker.calculateProgressPercentage(start, end, 3000L), 0.001);
        assertEquals(100.0, RentalTimeTracker.calculateProgressPercentage(start, end, 5000L), 0.001);
    }

    @Test
    public void testFormatTimeRemaining() {
        long start = 1000000000000L;
        long end = start + 90 * 60 * 1000L; // 1h 30m

        assertEquals("1h 30m left", RentalTimeTracker.formatTimeRemaining(end, start));
        assertEquals("Overdue by 15m", RentalTimeTracker.formatTimeRemaining(end, end + 15 * 60 * 1000L));
    }
}
