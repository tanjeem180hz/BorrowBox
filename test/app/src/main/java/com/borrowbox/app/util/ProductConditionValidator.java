package com.borrowbox.app.util;

import java.util.List;
import java.util.Locale;

/**
 * Utility for validating pre-rental and post-rental product condition checks,
 * damage detection in notes, and photo evidence completeness.
 */
public final class ProductConditionValidator {

    private static final String[] DAMAGE_KEYWORDS = {
            "scratch", "broken", "crack", "damage", "bent", "stain", "tear", "faulty", "missing"
    };

    private ProductConditionValidator() {
    }

    /**
     * Checks if notes contain any flags indicating item damage or defect.
     */
    public static boolean containsDamageFlag(String notes) {
        if (notes == null || notes.trim().isEmpty()) {
            return false;
        }
        String lower = notes.toLowerCase(Locale.ROOT);
        for (String keyword : DAMAGE_KEYWORDS) {
            if (lower.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Verifies if photo evidence has been provided.
     */
    public static boolean hasSufficientPhotos(List<String> photoUrls) {
        return photoUrls != null && !photoUrls.isEmpty();
    }

    /**
     * Generates a clean condition verification status string.
     */
    public static String formatVerificationSummary(String conditionGrade, int photoCount) {
        String safeGrade = conditionGrade != null ? conditionGrade.trim() : "Good";
        return String.format(Locale.ROOT, "%s Condition • %d Photo Evidence", safeGrade, Math.max(0, photoCount));
    }
}
