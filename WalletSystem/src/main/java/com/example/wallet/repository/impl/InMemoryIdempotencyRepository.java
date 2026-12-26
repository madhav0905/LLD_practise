package com.example.wallet.repository.impl;

import com.example.wallet.enums.IdempotencyStatus;
import com.example.wallet.model.IdempotencyRecord;
import com.example.wallet.repository.IdempotencyRepository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryIdempotencyRepository
        implements IdempotencyRepository {

    private final ConcurrentMap<String, IdempotencyRecord> records =
            new ConcurrentHashMap<>();

    @Override
    public boolean claim(String key, String requestFingerprint) {
        IdempotencyRecord newRecord =
                new IdempotencyRecord(key, requestFingerprint);

        return records.putIfAbsent(key, newRecord) == null;
    }

    @Override
    public Optional<IdempotencyRecord> findByKey(String key) {
        return Optional.ofNullable(records.get(key));
    }

    @Override
    public void markCompleted(String key, String transactionId) {
        IdempotencyRecord record = getRequiredRecord(key);
        record.markCompleted(List.of(transactionId));
    }

    @Override
    public void markCompleted(
            String key,
            String firstTransactionId,
            String secondTransactionId
    ) {
        IdempotencyRecord record = getRequiredRecord(key);

        record.markCompleted(
                List.of(firstTransactionId, secondTransactionId)
        );
    }

    @Override
    public void markFailed(String key) {
        getRequiredRecord(key).markFailed();
    }

    private IdempotencyRecord getRequiredRecord(String key) {
        IdempotencyRecord record = records.get(key);

        if (record == null) {
            throw new IllegalArgumentException(
                    "Idempotency key not found: " + key
            );
        }

        return record;
    }
}
