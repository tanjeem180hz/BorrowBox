package com.borrowbox.app.domain;

import com.borrowbox.app.model.PriceUnit;
import java.util.Locale;

/**
 * Domain engine integrating Time (rental duration & overdue calculation),
 * QR Verification (handover tokens), and Payment Settlement (costs & receipts).
 */
public class RentalSettlementEngine {

    public static final double OVERDUE_FEE_PER_20_MINS = 10.0; // ৳10
    public static final long OVERDUE_INTERVAL_MILLIS = 20 * 60 * 1000L;

    // --- TIME COMPONENT ---

    /**
     * Calculates rental duration in milliseconds based on duration value and price unit.
     */
    public static long calculateDurationMillis(int durationValue, PriceUnit unit) {
        if (durationValue <= 0) {
            return 0L;
        }
        long millisPerUnit = (unit == PriceUnit.DAY) ? (24 * 60 * 60 * 1000L) : (60 * 60 * 1000L);
        return durationValue * millisPerUnit;
    }

    /**
     * Calculates overdue time in milliseconds past scheduled return deadline.
     */
    public static long calculateOverdueMillis(long scheduledEndMillis, long actualReturnMillis) {
        if (actualReturnMillis <= scheduledEndMillis || scheduledEndMillis <= 0) {
            return 0L;
        }
        return actualReturnMillis - scheduledEndMillis;
    }

    // --- QR COMPONENT ---

    /**
     * Generates a structured QR token string for rental handover.
     */
    public static String generateQrHandoverToken(long rentalId, long borrowerId) {
        return String.format(Locale.ROOT, "BB-R%d-B%d", rentalId, borrowerId);
    }

    /**
     * Verifies if a scanned QR code token matches the expected rental handover token.
     */
    public static boolean verifyQrToken(String scannedToken, String expectedToken) {
        if (scannedToken == null || expectedToken == null) {
            return false;
        }
        return scannedToken.trim().equalsIgnoreCase(expectedToken.trim());
    }

    // --- PAYMENT COMPONENT ---

    /**
     * Calculates total overdue late fee based on BorrowBox 20-minute interval policy.
     */
    public static double calculateOverdueLateFee(long overdueMillis) {
        if (overdueMillis <= 0) {
            return 0.0;
        }
        long intervals = (long) Math.ceil((double) overdueMillis / OVERDUE_INTERVAL_MILLIS);
        return intervals * OVERDUE_FEE_PER_20_MINS;
    }

    /**
     * Calculates total final settlement amount (Rental Fee + Security Deposit + Late Fee).
     */
    public static double calculateTotalSettlementAmount(double rentalFee, double deposit, double lateFee) {
        double safeRental = Math.max(0, rentalFee);
        double safeDeposit = Math.max(0, deposit);
        double safeLateFee = Math.max(0, lateFee);
        return safeRental + safeDeposit + safeLateFee;
    }

    /**
     * Generates a complete settlement receipt summary combining Time, QR Token, and Payment Details.
     */
    public static String generateSettlementReceipt(long rentalId, String qrToken, String paymentMethod, double totalAmount) {
        String safeToken = qrToken != null ? qrToken.trim() : "N/A";
        String safeMethod = paymentMethod != null ? paymentMethod.trim() : "Cash";
        return String.format(Locale.ROOT, "Receipt #%d | Token: %s | Method: %s | Total: ৳%.0f",
                rentalId, safeToken, safeMethod, Math.max(0, totalAmount));
    }
}
