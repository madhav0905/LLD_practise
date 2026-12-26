package com.example.wallet.service;

import com.example.wallet.model.Transaction;
import com.example.wallet.repository.TransactionRepository;

import java.util.List;

public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction getTransaction(String transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Transaction not found: " + transactionId));
    }

    public List<Transaction> getTransactionHistory(String walletId) {
        return transactionRepository.findByWalletId(walletId);
    }
}
