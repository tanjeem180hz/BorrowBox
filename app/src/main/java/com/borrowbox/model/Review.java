package com.borrowbox.model;

/**
 * Peer review and rating model for post-rental evaluation.
 * Part of Member 01 (User Authentication & Trust System) - Chandan Acharjee Himel (252-15-891)
 */
public class Review {
    private String reviewId;
    private String rentalId;
    private String reviewerId;
    private String targetUserId;
    private int rating; // 1 to 5 stars
    private String comment;
    private long timestamp;

    public Review() {
        this.timestamp = System.currentTimeMillis();
    }

    public Review(String reviewId, String rentalId, String reviewerId, String targetUserId, int rating, String comment) {
        this.reviewId = reviewId;
        this.rentalId = rentalId;
        this.reviewerId = reviewerId;
        this.targetUserId = targetUserId;
        this.rating = rating;
        this.comment = comment;
        this.timestamp = System.currentTimeMillis();
    }

    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public String getRentalId() {
        return rentalId;
    }

    public void setRentalId(String rentalId) {
        this.rentalId = rentalId;
    }

    public String getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(String reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(String targetUserId) {
        this.targetUserId = targetUserId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
