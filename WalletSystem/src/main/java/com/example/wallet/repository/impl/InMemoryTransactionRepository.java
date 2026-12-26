package com.example.wallet.repository.impl;

import com.example.wallet.model.Transaction;
import com.example.wallet.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTransactionRepository implements TransactionRepository {

    private final Map<String, Transaction> transactions = new HashMap<>();

    @Override
    public void save(Transaction transaction) {
        transactions.put(transaction.getTransactionId(), transaction);
    }

    @Override
    public Optional<Transaction> findById(String transactionId) {
        return Optional.ofNullable(transactions.get(transactionId));
    }

    @Override
    public Optional<Transaction> findByIdempotencyKey(String key) {
        return transactions.values().stream()
                .filter(t -> key.equals(t.getIdempotencyKey()))
                .findFirst();
    }

    @Override
    public List<Transaction> findByTransferId(String transferId) {
        List<Transaction> result = new ArrayList<>();

        for (Transaction transaction : transactions.values()) {
            if (transferId != null &&
                    transferId.equals(transaction.getTransferId())) {
                result.add(transaction);
            }
        }

        return result;
    }

    @Override
    public List<Transaction> findByWalletId(String walletId) {
        List<Transaction> result = new ArrayList<>();

        for (Transaction transaction : transactions.values()) {
            if (transaction.getWalletId().equals(walletId)) {
                result.add(transaction);
            }
        }

        return result;
    }
}
