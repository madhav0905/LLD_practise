package com.example.wallet.model;

public class TransferResult {
    private final Transaction debitTransaction;
    private final Transaction creditTransaction;

    public TransferResult(
            Transaction debitTransaction,
            Transaction creditTransaction
    ) {
        this.debitTransaction = debitTransaction;
        this.creditTransaction = creditTransaction;
    }

    public Transaction getDebitTransaction() {
        return debitTransaction;
    }

    public Transaction getCreditTransaction() {
        return creditTransaction;
    }
}
