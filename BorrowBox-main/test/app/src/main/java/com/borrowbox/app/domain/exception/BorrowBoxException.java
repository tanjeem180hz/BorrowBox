package com.borrowbox.app.domain.exception;

/**
 * Base checked/runtime exception for BorrowBox domain validation and business rule errors.
 */
public class BorrowBoxException extends RuntimeException {
    public BorrowBoxException(String message) {
        super(message);
    }

    public BorrowBoxException(String message, Throwable cause) {
        super(message, cause);
    }
}
