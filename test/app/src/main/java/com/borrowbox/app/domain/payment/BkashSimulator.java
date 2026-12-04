package com.borrowbox.app.domain.payment;

import com.borrowbox.app.domain.exception.PaymentFailedException;
import java.util.UUID;

/**
 * Simulated bKash payment gateway implementing Payable (SRS FR-33).
 */
public class BkashSimulator implements Payable {

    @Override
    public String pay(double amount, String reference) throws PaymentFailedException {
        if (amount <= 0) {
            throw new PaymentFailedException("bKash payment amount must be positive.");
        }
        return "BKH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public String refund(double amount, String reference) throws PaymentFailedException {
        if (amount < 0) {
            throw new PaymentFailedException("bKash refund amount cannot be negative.");
        }
        return "BKH-REF-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public String getMethodName() {
        return "bKash";
    }
}
