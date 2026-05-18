package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private final String transactionId;
    private final String sourceAccountId;
    private final String destinationAccountId;
    private final BigDecimal amount;
    private final TransactionType type;
    private TransactionStatus status;
    private final LocalDateTime timestamp;
    private String failureReason;

    public Transaction(String sourceAccountId, String destinationAccountId, BigDecimal amount, TransactionType type) {
        this.transactionId = UUID.randomUUID().toString();
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.amount = amount;
        this.type = type;
        this.status = TransactionStatus.PENDING;
        this.timestamp = LocalDateTime.now();
    }

    public String getTransactionId() { return transactionId; }
    public String getSourceAccountId() { return sourceAccountId; }
    public String getDestinationAccountId() { return destinationAccountId; }
    public BigDecimal getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public TransactionStatus getStatus() { return status; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getFailureReason() { return failureReason; }

    public void setStatus(TransactionStatus status) { this.status = status; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s -> %s | Amount: %s | Status: %s %s",
                timestamp, transactionId, type, 
                sourceAccountId != null ? sourceAccountId : "SYS", 
                destinationAccountId != null ? destinationAccountId : "SYS", 
                amount, status,
                failureReason != null ? "(" + failureReason + ")" : "");
    }
}
