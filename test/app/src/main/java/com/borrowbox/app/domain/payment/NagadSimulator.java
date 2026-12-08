package com.borrowbox.app.domain.payment;

import com.borrowbox.app.domain.exception.PaymentFailedException;
import java.util.UUID;

/**
 * Simulated Nagad payment gateway implementing Payable (SRS FR-33).
 */
public class NagadSimulator implements Payable {

    @Override
    public String pay(double amount, String reference) throws PaymentFailedException {
        if (amount <= 0) {
            throw new PaymentFailedException("Nagad payment amount must be positive.");
        }
        return "NGD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public String refund(double amount, String reference) throws PaymentFailedException {
        if (amount < 0) {
            throw new PaymentFailedException("Nagad refund amount cannot be negative.");
        }
        return "NGD-REF-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public String getMethodName() {
        return "Nagad";
    }
}
