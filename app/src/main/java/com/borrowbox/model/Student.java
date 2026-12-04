package com.borrowbox.model;

/**
 * Student domain class extending abstract User.
 * Part of Member 01 (User Authentication & Trust System) - Chandan Acharjee Himel (252-15-891)
 */
public class Student extends User {
    private String studentId;
    private String university;
    private String department;
    private String batch;
    private String semester;
    private int trustScore;
    private int completedSessions;
    private double starRating;
    private String avatarUrl;
    private boolean phoneVisible;
    private boolean verifiedIdBadge;

    public Student() {
        super();
        this.university = "Daffodil International University";
        this.trustScore = 80; // Starting baseline trust score
        this.completedSessions = 0;
        this.starRating = 5.0;
        this.phoneVisible = false; // Default privacy setting
        this.verifiedIdBadge = true;
    }

    public Student(String userId, String fullName, String email, String phone,
                   String studentId, String department, String batch, String semester) {
        super(userId, fullName, email, phone);
        this.studentId = studentId;
        this.university = "Daffodil International University";
        this.department = department;
        this.batch = batch;
        this.semester = semester;
        this.trustScore = 80;
        this.completedSessions = 0;
        this.starRating = 5.0;
        this.phoneVisible = false;
        this.verifiedIdBadge = true;
    }

    // Encapsulated Getters and Setters
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        this.university = university;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getTrustScore() {
        return trustScore;
    }

    public void setTrustScore(int trustScore) {
        // Clamp trust score between 0 and 100
        if (trustScore > 100) {
            this.trustScore = 100;
        } else if (trustScore < 0) {
            this.trustScore = 0;
        } else {
            this.trustScore = trustScore;
        }
    }

    public int getCompletedSessions() {
        return completedSessions;
    }

    public void setCompletedSessions(int completedSessions) {
        this.completedSessions = completedSessions;
    }

    public double getStarRating() {
        return starRating;
    }

    public void setStarRating(double starRating) {
        this.starRating = starRating;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public boolean isPhoneVisible() {
        return phoneVisible;
    }

    public void setPhoneVisible(boolean phoneVisible) {
        this.phoneVisible = phoneVisible;
    }

    public boolean isVerifiedIdBadge() {
        return verifiedIdBadge;
    }

    public void setVerifiedIdBadge(boolean verifiedIdBadge) {
        this.verifiedIdBadge = verifiedIdBadge;
    }

    /**
     * Determines if the student qualifies for the "Trusted Campus Peer" badge.
     * Requirement: Trust Score >= 90 AND completedSessions >= 10.
     */
    public boolean isTrustedCampusPeer() {
        return this.trustScore >= 90 && this.completedSessions >= 10;
    }
}
