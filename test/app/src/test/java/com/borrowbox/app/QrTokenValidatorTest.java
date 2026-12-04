package com.borrowbox.app;

import com.borrowbox.app.util.QrTokenValidator;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for QrTokenValidator.
 */
public class QrTokenValidatorTest {

    @Test
    public void testValidTokenFormat() {
        assertTrue(QrTokenValidator.isValidTokenFormat("BB-R101-B5"));
        assertFalse(QrTokenValidator.isValidTokenFormat("INVALID-TOKEN"));
        assertFalse(QrTokenValidator.isValidTokenFormat(null));
    }

    @Test
    public void testExtractRentalId() {
        assertEquals(101L, QrTokenValidator.extractRentalId("BB-R101-B5"));
        assertEquals(-1L, QrTokenValidator.extractRentalId("INVALID"));
    }
}
