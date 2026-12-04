package com.borrowbox.app.domain.exception;

/**
 * Thrown when a product already has an active/pending booking or listing lock (SRS FR-12 / FR-20).
 */
public class SlotUnavailableException extends BorrowBoxException {
    public SlotUnavailableException(String message) {
        super(message);
    }
}
