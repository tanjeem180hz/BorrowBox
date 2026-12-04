package com.borrowbox.app.domain.payment;

import com.borrowbox.app.domain.exception.PaymentFailedException;
import java.util.UUID;

/**
 * Cash handover settlement record implementing Payable (SRS FR-33).
 */
public class CashRecord implements Payable {

    @Override
    public String pay(double amount, String reference) throws PaymentFailedException {
        if (amount <= 0) {
            throw new PaymentFailedException("Cash payment amount must be positive.");
        }
        return "CSH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public String refund(double amount, String reference) throws PaymentFailedException {
        if (amount < 0) {
            throw new PaymentFailedException("Cash refund amount cannot be negative.");
        }
        return "CSH-REF-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public String getMethodName() {
        return "Cash Handover";
    }
}
