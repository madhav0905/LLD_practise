package com.example.wallet.repository;

import com.example.wallet.model.Transaction;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    void save(Transaction transaction);
    Optional<Transaction> findById(String transactionId);
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
    List<Transaction> findByTransferId(String transferId);
    List<Transaction> findByWalletId(String walletId);
}
