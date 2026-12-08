package com.borrowbox.app;

import com.borrowbox.app.domain.RentalSettlementEngine;
import com.borrowbox.app.model.PriceUnit;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for RentalSettlementEngine combining Time, QR Token, and Payment.
 */
public class RentalSettlementEngineTest {

    @Test
    public void testTimeDurationAndOverdueCalculation() {
        // 2 hours duration = 2 * 3600 * 1000 ms
        long durationMillis = RentalSettlementEngine.calculateDurationMillis(2, PriceUnit.HOUR);
        assertEquals(7200000L, durationMillis);

        // 1 day duration = 24 * 3600 * 1000 ms
        long dayDuration = RentalSettlementEngine.calculateDurationMillis(1, PriceUnit.DAY);
        assertEquals(86400000L, dayDuration);

        // Overdue time
        long scheduledEnd = 1000000L;
        long actualReturn = 1000000L + 25 * 60 * 1000L; // 25 mins late
        assertEquals(1500000L, RentalSettlementEngine.calculateOverdueMillis(scheduledEnd, actualReturn));
    }

    @Test
    public void testQrHandoverTokenGenerationAndVerification() {
        String token = RentalSettlementEngine.generateQrHandoverToken(101L, 5L);
        assertEquals("BB-R101-B5", token);

        assertTrue(RentalSettlementEngine.verifyQrToken("BB-R101-B5", "BB-R101-B5"));
        assertTrue(RentalSettlementEngine.verifyQrToken(" bb-r101-b5 ", "BB-R101-B5"));
        assertFalse(RentalSettlementEngine.verifyQrToken("INVALID-TOKEN", "BB-R101-B5"));
        assertFalse(RentalSettlementEngine.verifyQrToken(null, "BB-R101-B5"));
    }

    @Test
    public void testPaymentSettlementAndReceiptFormatting() {
        // Overdue late fee for 25 mins (2 started 20-min intervals = ৳20)
        long overdueMillis = 25 * 60 * 1000L;
        double lateFee = RentalSettlementEngine.calculateOverdueLateFee(overdueMillis);
        assertEquals(20.0, lateFee, 0.001);

        // Total settlement
        double total = RentalSettlementEngine.calculateTotalSettlementAmount(40.0, 200.0, lateFee);
        assertEquals(260.0, total, 0.001);

        // Receipt
        String receipt = RentalSettlementEngine.generateSettlementReceipt(101L, "BB-R101-B5", "bKash", total);
        assertEquals("Receipt #101 | Token: BB-R101-B5 | Method: bKash | Total: ৳260", receipt);
    }
}
