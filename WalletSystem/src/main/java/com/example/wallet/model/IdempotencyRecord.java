package com.example.wallet.model;

import com.example.wallet.enums.IdempotencyStatus;

import java.util.List;

public class IdempotencyRecord {

    private final String idempotencyKey;
    private final String requestFingerprint;

    private volatile IdempotencyStatus status;
    private volatile List<String> transactionIds;

    public IdempotencyRecord(
            String idempotencyKey,
            String requestFingerprint
    ) {
        this.idempotencyKey = idempotencyKey;
        this.requestFingerprint = requestFingerprint;
        this.status = IdempotencyStatus.IN_PROGRESS;
        this.transactionIds = List.of();
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getRequestFingerprint() {
        return requestFingerprint;
    }

    public IdempotencyStatus getStatus() {
        return status;
    }

    public List<String> getTransactionIds() {
        return transactionIds;
    }

    public void markCompleted(List<String> transactionIds) {
        this.transactionIds = List.copyOf(transactionIds);
        this.status = IdempotencyStatus.COMPLETED;
    }

    public void markFailed() {
        this.status = IdempotencyStatus.FAILED;
    }
}
