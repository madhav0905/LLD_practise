package com.example.wallet.service;

import com.example.wallet.enums.IdempotencyStatus;
import com.example.wallet.enums.TransactionStatus;
import com.example.wallet.enums.TransactionType;
import com.example.wallet.model.*;
import com.example.wallet.repository.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final IdempotencyRepository idempotencyRepository;
    private final WalletLockManager walletLockManager;

    public WalletService(
            UserRepository userRepository,
            WalletRepository walletRepository,
            TransactionRepository transactionRepository,
            IdempotencyRepository idempotencyRepository,
            WalletLockManager walletLockManager) {

        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.idempotencyRepository = idempotencyRepository;
        this.walletLockManager = walletLockManager;
    }

    // ------------------------------------------------
    // CREATE WALLET
    // ------------------------------------------------

    public Wallet createWallet(String userId) {

        userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (walletRepository.findByUserId(userId).isPresent()) {
            throw new IllegalArgumentException(
                    "User already has a wallet");
        }

        Wallet wallet = new Wallet(
                UUID.randomUUID().toString(),
                userId
        );

        walletRepository.save(wallet);
        return wallet;
    }

    // ------------------------------------------------
    // GET BALANCE
    // ------------------------------------------------

    public BigDecimal getBalance(String walletId) {

        ReentrantLock lock = walletLockManager.getLock(walletId);
        lock.lock();

        try {
            return getWallet(walletId).getBalance();
        } finally {
            lock.unlock();
        }
    }

    // ------------------------------------------------
    // DEPOSIT
    // ------------------------------------------------

    public Transaction deposit(
            String walletId,
            BigDecimal amount,
            String idempotencyKey) {

        validateAmount(amount);
        validateIdempotencyKey(idempotencyKey);

        String fingerprint = createFingerprint(
                "DEPOSIT", walletId, amount);

        if (!idempotencyRepository.claim(
                idempotencyKey, fingerprint)) {

            return getExistingTransaction(
                    idempotencyKey, fingerprint);
        }

        ReentrantLock lock = walletLockManager.getLock(walletId);
        lock.lock();

        try {
            Wallet wallet = getWallet(walletId);

            BigDecimal newBalance =
                    wallet.getBalance().add(amount);

            walletRepository.updateBalance(walletId, newBalance);

            Transaction transaction = createTransaction(
                    idempotencyKey,
                    walletId,
                    null,
                    TransactionType.DEPOSIT,
                    amount
            );

            transactionRepository.save(transaction);

            idempotencyRepository.markCompleted(
                    idempotencyKey,
                    transaction.getTransactionId()
            );

            return transaction;

        } catch (RuntimeException e) {
            idempotencyRepository.markFailed(idempotencyKey);
            throw e;

        } finally {
            lock.unlock();
        }
    }

    // ------------------------------------------------
    // WITHDRAW
    // ------------------------------------------------

    public Transaction withdraw(
            String walletId,
            BigDecimal amount,
            String idempotencyKey) {

        validateAmount(amount);
        validateIdempotencyKey(idempotencyKey);

        String fingerprint = createFingerprint(
                "WITHDRAW", walletId, amount);

        if (!idempotencyRepository.claim(
                idempotencyKey, fingerprint)) {

            return getExistingTransaction(
                    idempotencyKey, fingerprint);
        }

        ReentrantLock lock = walletLockManager.getLock(walletId);
        lock.lock();

        try {
            Wallet wallet = getWallet(walletId);

            if (wallet.getBalance().compareTo(amount) < 0) {
                throw new IllegalArgumentException(
                        "Insufficient balance");
            }

            BigDecimal newBalance =
                    wallet.getBalance().subtract(amount);

            walletRepository.updateBalance(walletId, newBalance);

            Transaction transaction = createTransaction(
                    idempotencyKey,
                    walletId,
                    null,
                    TransactionType.WITHDRAW,
                    amount
            );

            transactionRepository.save(transaction);

            idempotencyRepository.markCompleted(
                    idempotencyKey,
                    transaction.getTransactionId()
            );

            return transaction;

        } catch (RuntimeException e) {
            idempotencyRepository.markFailed(idempotencyKey);
            throw e;

        } finally {
            lock.unlock();
        }
    }

    // ------------------------------------------------
    // TRANSFER
    // ------------------------------------------------

    public TransferResult transfer(
            String sourceWalletId,
            String destinationWalletId,
            BigDecimal amount,
            String idempotencyKey) {

        validateAmount(amount);
        validateIdempotencyKey(idempotencyKey);

        if (sourceWalletId.equals(destinationWalletId)) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same wallet");
        }

        String fingerprint = createFingerprint(
                "TRANSFER",
                sourceWalletId + ":" + destinationWalletId,
                amount
        );

        if (!idempotencyRepository.claim(
                idempotencyKey, fingerprint)) {

            return getExistingTransfer(
                    idempotencyKey, fingerprint);
        }

        // Acquire locks in sorted order to prevent deadlocks.
        String firstWalletId =
                sourceWalletId.compareTo(destinationWalletId) < 0
                        ? sourceWalletId : destinationWalletId;

        String secondWalletId =
                sourceWalletId.compareTo(destinationWalletId) < 0
                        ? destinationWalletId : sourceWalletId;

        ReentrantLock firstLock =
                walletLockManager.getLock(firstWalletId);

        ReentrantLock secondLock =
                walletLockManager.getLock(secondWalletId);

        firstLock.lock();

        try {
            secondLock.lock();

            try {
                Wallet sourceWallet = getWallet(sourceWalletId);
                Wallet destinationWallet =
                        getWallet(destinationWalletId);

                if (sourceWallet.getBalance().compareTo(amount) < 0) {
                    throw new IllegalArgumentException(
                            "Insufficient balance");
                }

                BigDecimal sourceNewBalance =
                        sourceWallet.getBalance().subtract(amount);

                BigDecimal destinationNewBalance =
                        destinationWallet.getBalance().add(amount);

                String transferId = UUID.randomUUID().toString();

                Transaction debitTransaction = createTransaction(
                        idempotencyKey,
                        sourceWalletId,
                        transferId,
                        TransactionType.TRANSFER_DEBIT,
                        amount
                );

                Transaction creditTransaction = createTransaction(
                        idempotencyKey,
                        destinationWalletId,
                        transferId,
                        TransactionType.TRANSFER_CREDIT,
                        amount
                );

                walletRepository.updateBalance(
                        sourceWalletId, sourceNewBalance);

                walletRepository.updateBalance(
                        destinationWalletId, destinationNewBalance);

                transactionRepository.save(debitTransaction);
                transactionRepository.save(creditTransaction);

                // Store BOTH transaction IDs for idempotent retries.
                idempotencyRepository.markCompleted(
                        idempotencyKey,
                        debitTransaction.getTransactionId(),
                        creditTransaction.getTransactionId()
                );

                return new TransferResult(
                        debitTransaction,
                        creditTransaction
                );

            } finally {
                secondLock.unlock();
            }

        } catch (RuntimeException e) {
            idempotencyRepository.markFailed(idempotencyKey);
            throw e;

        } finally {
            firstLock.unlock();
        }
    }

    // ------------------------------------------------
    // IDEMPOTENCY HELPERS
    // ------------------------------------------------

    private Transaction getExistingTransaction(
            String key,
            String fingerprint) {

        IdempotencyRecord existing =
                getValidatedRecord(key, fingerprint);

        String transactionId =
                existing.getTransactionIds().get(0);

        return transactionRepository.findById(transactionId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Original transaction not found"));
    }

    private TransferResult getExistingTransfer(
            String key,
            String fingerprint) {

        IdempotencyRecord existing =
                getValidatedRecord(key, fingerprint);

        List<String> transactionIds =
                existing.getTransactionIds();

        if (transactionIds.size() != 2) {
            throw new IllegalStateException(
                    "Original transfer transactions not found");
        }

        Transaction debit = transactionRepository
                .findById(transactionIds.get(0))
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Debit transaction not found"));

        Transaction credit = transactionRepository
                .findById(transactionIds.get(1))
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Credit transaction not found"));

        return new TransferResult(debit, credit);
    }

    private IdempotencyRecord getValidatedRecord(
            String key,
            String fingerprint) {

        IdempotencyRecord existing =
                idempotencyRepository.findByKey(key)
                        .orElseThrow();

        if (!existing.getRequestFingerprint().equals(fingerprint)) {
            throw new IllegalArgumentException(
                    "Idempotency key used for another request");
        }

        if (existing.getStatus() == IdempotencyStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Request is already being processed");
        }

        if (existing.getStatus() == IdempotencyStatus.FAILED) {
            throw new IllegalStateException(
                    "Previous request failed");
        }

        return existing;
    }

    private String createFingerprint(
            String operation,
            String walletDetails,
            BigDecimal amount) {

        return operation + ":" + walletDetails + ":"
                + amount.stripTrailingZeros().toPlainString();
    }

    // ------------------------------------------------
    // COMMON HELPERS
    // ------------------------------------------------

    private Wallet getWallet(String walletId) {

        return walletRepository.findById(walletId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Wallet not found: " + walletId));
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }
    }

    private void validateIdempotencyKey(String key) {

        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency key is required");
        }
    }

    private Transaction createTransaction(
            String key,
            String walletId,
            String transferId,
            TransactionType type,
            BigDecimal amount) {

        return new Transaction(
                UUID.randomUUID().toString(),
                key,
                walletId,
                transferId,
                type,
                amount,
                TransactionStatus.SUCCESS
        );
    }
}
