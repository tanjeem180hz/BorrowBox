package com.borrowbox.app.domain.exception;

/**
 * Thrown on invalid credentials, suspended account, or temporary login lockout (SRS FR-04 / FR-07).
 */
public class AuthenticationException extends BorrowBoxException {
    public AuthenticationException(String message) {
        super(message);
    }
}
