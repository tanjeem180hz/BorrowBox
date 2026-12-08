package com.borrowbox.app.domain.exception;

/**
 * Thrown when payment settlement or deposit refund fails validation (SRS FR-34).
 */
public class PaymentFailedException extends BorrowBoxException {
    public PaymentFailedException(String message) {
        super(message);
    }
}
