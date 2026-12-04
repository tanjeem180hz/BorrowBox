package com.borrowbox.app.util;

/**
 * Utility for parsing and validating BorrowBox QR handover tokens.
 */
public final class QrTokenValidator {

    private QrTokenValidator() {
    }

    /**
     * Checks if a token matches the expected BorrowBox QR token pattern ("BB-R<rental_id>-B<borrower_id>").
     */
    public static boolean isValidTokenFormat(String token) {
        if (token == null) {
            return false;
        }
        String trimmed = token.trim();
        return trimmed.startsWith("BB-R") && trimmed.contains("-B");
    }

    /**
     * Extracts rental ID from a valid QR token, or returns -1 if invalid.
     */
    public static long extractRentalId(String token) {
        if (!isValidTokenFormat(token)) {
            return -1L;
        }
        try {
            String trimmed = token.trim();
            int rIndex = trimmed.indexOf("BB-R");
            int bIndex = trimmed.indexOf("-B");
            if (rIndex >= 0 && bIndex > rIndex + 4) {
                String idStr = trimmed.substring(rIndex + 4, bIndex);
                return Long.parseLong(idStr);
            }
        } catch (NumberFormatException ignored) {
        }
        return -1L;
    }
}
