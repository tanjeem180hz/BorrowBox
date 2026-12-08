package com.borrowbox.app.domain.exception;

/**
 * Thrown when user-supplied form or request input fails validation (SRS FR-02 / FR-09).
 */
public class InvalidInputException extends BorrowBoxException {
    public InvalidInputException(String message) {
        super(message);
    }
}
