package com.borrowbox.app.domain.payment;

import com.borrowbox.app.domain.exception.PaymentFailedException;

/**
 * Polymorphic payment contract for BorrowBox settlement and deposit refunds (SRS FR-33).
 */
public interface Payable {
    String pay(double amount, String reference) throws PaymentFailedException;

    String refund(double amount, String reference) throws PaymentFailedException;

    String getMethodName();
}
