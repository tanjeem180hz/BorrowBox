package com.borrowbox.app.domain.payment;

/**
 * Itemised settlement invoice & receipt (SRS FR-35).
 */
public class PaymentReceipt {
    private final String transactionId;
    private final long rentalId;
    private final String method;
    private final int baseFee;
    private final int lateFee;
    private final int depositHeld;
    private final int depositRefunded;
    private final int finalAmountPaid;
    private final long timestamp;

    public PaymentReceipt(String transactionId, long rentalId, String method,
                          int baseFee, int lateFee, int depositHeld,
                          int depositRefunded, int finalAmountPaid, long timestamp) {
        this.transactionId = transactionId;
        this.rentalId = rentalId;
        this.method = method;
        this.baseFee = baseFee;
        this.lateFee = lateFee;
        this.depositHeld = depositHeld;
        this.depositRefunded = depositRefunded;
        this.finalAmountPaid = finalAmountPaid;
        this.timestamp = timestamp;
    }

    public String getTransactionId() { return transactionId; }
    public long getRentalId() { return rentalId; }
    public String getMethod() { return method; }
    public int getBaseFee() { return baseFee; }
    public int getLateFee() { return lateFee; }
    public int getDepositHeld() { return depositHeld; }
    public int getDepositRefunded() { return depositRefunded; }
    public int getFinalAmountPaid() { return finalAmountPaid; }
    public long getTimestamp() { return timestamp; }
}
