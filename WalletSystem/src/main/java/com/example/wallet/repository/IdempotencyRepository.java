package com.example.wallet.repository;

import com.example.wallet.model.IdempotencyRecord;

import java.util.Optional;

public interface IdempotencyRepository {

    // Atomically claims a key. Returns true only for the first request.
    boolean claim(String key, String requestFingerprint);

    Optional<IdempotencyRecord> findByKey(String key);

    void markCompleted(String key, String transactionId);

    void markCompleted(String key, String firstTransactionId,
                       String secondTransactionId);

    void markFailed(String key);
}
