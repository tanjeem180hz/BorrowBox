package com.borrowbox.utils;

import com.borrowbox.model.Student;

/**
 * Dynamic Trust Score calculation engine based on formula-driven algorithm (0-100 scale).
 * Part of Member 01 (User Authentication & Trust System) - Chandan Acharjee Himel (252-15-891)
 */
public class TrustScoreEngine {

    public enum PenaltyType {
        LATE_RETURN,
        DAMAGE_REPORTED,
        MISCONDUCT_REPORT,
        CANCELLATION_AFTER_APPROVAL
    }

    public enum RewardType {
        SUCCESSFUL_ON_TIME_RETURN,
        FIVE_STAR_REVIEW_RECEIVED,
        VERIFIED_ID_MAINTAINED
    }

    /**
     * Applies penalty to student's trust score.
     */
    public static void applyPenalty(Student student, PenaltyType penaltyType) {
        int currentScore = student.getTrustScore();
        int deduction = 0;

        switch (penaltyType) {
            case LATE_RETURN:
                deduction = 3;
                break;
            case DAMAGE_REPORTED:
                deduction = 15;
                break;
            case MISCONDUCT_REPORT:
                deduction = 20;
                break;
            case CANCELLATION_AFTER_APPROVAL:
                deduction = 5;
                break;
        }

        student.setTrustScore(currentScore - deduction);
    }

    /**
     * Applies reward/bonus to student's trust score.
     */
    public static void applyReward(Student student, RewardType rewardType) {
        int currentScore = student.getTrustScore();
        int bonus = 0;

        switch (rewardType) {
            case SUCCESSFUL_ON_TIME_RETURN:
                bonus = 2;
                break;
            case FIVE_STAR_REVIEW_RECEIVED:
                bonus = 1;
                break;
            case VERIFIED_ID_MAINTAINED:
                bonus = 5;
                break;
        }

        student.setTrustScore(currentScore + bonus);
    }

    /**
     * Returns a descriptive reliability badge string based on Trust Score.
     */
    public static String getReliabilityBadgeTitle(int score) {
        if (score >= 90) {
            return "Trusted Campus Peer ⭐⭐⭐";
        } else if (score >= 75) {
            return "Reliable Student 👍";
        } else if (score >= 50) {
            return "Moderate Standing ⚠️";
        } else {
            return "High Risk ❌";
        }
    }
}
