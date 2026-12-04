package com.borrowbox.app.domain.exception;

/**
 * Thrown when a QR handover/return token is malformed, expired, or already used (SRS FR-27).
 */
public class TokenInvalidException extends BorrowBoxException {
    public TokenInvalidException(String message) {
        super(message);
    }
}
