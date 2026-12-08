package com.borrowbox.app;

import com.borrowbox.app.util.TimeFormatterUtils;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for TimeFormatterUtils.
 */
public class TimeFormatterUtilsTest {

    @Test
    public void testFormatRelativeTime() {
        long now = System.currentTimeMillis();

        assertEquals("Just now", TimeFormatterUtils.formatRelativeTime(now - 10000L, now));
        assertEquals("5m ago", TimeFormatterUtils.formatRelativeTime(now - 5 * 60 * 1000L, now));
        assertEquals("2h ago", TimeFormatterUtils.formatRelativeTime(now - 2 * 60 * 60 * 1000L, now));
        assertEquals("Yesterday", TimeFormatterUtils.formatRelativeTime(now - 24 * 60 * 60 * 1000L, now));
    }

    @Test
    public void testFormatRentalCountdown() {
        long millis = (3600 + 45 * 60 + 30) * 1000L;
        assertEquals("01h 45m 30s", TimeFormatterUtils.formatRentalCountdown(millis));
        assertEquals("00h 00m 00s", TimeFormatterUtils.formatRentalCountdown(0L));
    }

    @Test
    public void testCalculateOverdueMinutes() {
        long end = 1000000000000L;
        long now1 = end + 15 * 60 * 1000L; // 15 mins overdue
        long now2 = end - 5 * 60 * 1000L;  // Not overdue

        assertEquals(15L, TimeFormatterUtils.calculateOverdueMinutes(end, now1));
        assertEquals(0L, TimeFormatterUtils.calculateOverdueMinutes(end, now2));
    }
}
