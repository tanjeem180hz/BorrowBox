package com.borrowbox.app;

import com.borrowbox.app.domain.SafetyAlertEngine;
import com.borrowbox.app.model.DamageReport;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for SafetyAlertEngine.
 */
public class SafetyAlertEngineTest {

    @Test
    public void testIsHighRiskDispute() {
        DamageReport report1 = new DamageReport();
        report1.setEstimatedLoss(600.0);
        report1.setIssueType("Damaged Gear");

        DamageReport report2 = new DamageReport();
        report2.setEstimatedLoss(100.0);
        report2.setIssueType("Minor Scratch");

        assertTrue(SafetyAlertEngine.isHighRiskDispute(report1));
        assertFalse(SafetyAlertEngine.isHighRiskDispute(report2));
        assertFalse(SafetyAlertEngine.isHighRiskDispute(null));
    }

    @Test
    public void testRequiresSafetyRestriction() {
        assertTrue(SafetyAlertEngine.requiresSafetyRestriction(35.0, 0));
        assertTrue(SafetyAlertEngine.requiresSafetyRestriction(80.0, 2));
        assertFalse(SafetyAlertEngine.requiresSafetyRestriction(85.0, 1));
    }

    @Test
    public void testFormatSafetyAlertTitleAndBanner() {
        String title = SafetyAlertEngine.formatSafetyAlertTitle("Damaged Gear");
        assertEquals("🚨 SAFETY ALERT: Damaged Gear", title);

        String banner = SafetyAlertEngine.formatEmergencyBanner("Knowledge Tower AB-4", "Scientific Calculator");
        assertEquals("URGENT REQUEST: Scientific Calculator needed at Knowledge Tower AB-4", banner);
    }
}
