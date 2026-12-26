package com.example.wallet.model;

import com.example.wallet.enums.TransactionStatus;
import com.example.wallet.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private final String transactionId;
    private final String idempotencyKey;
    private final String walletId;
    private final String transferId;
    private final TransactionType type;
    private final BigDecimal amount;
    private final TransactionStatus status;
    private final LocalDateTime createdAt;

    public Transaction(
            String transactionId,
            String idempotencyKey,
            String walletId,
            String transferId,
            TransactionType type,
            BigDecimal amount,
            TransactionStatus status
    ) {
        this.transactionId = transactionId;
        this.idempotencyKey = idempotencyKey;
        this.walletId = walletId;
        this.transferId = transferId;
        this.type = type;
        this.amount = amount;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getWalletId() {
        return walletId;
    }

    public String getTransferId() {
        return transferId;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
