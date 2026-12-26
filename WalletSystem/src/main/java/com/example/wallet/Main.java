package com.example.wallet;

import com.example.wallet.model.*;
import com.example.wallet.repository.*;
import com.example.wallet.repository.impl.*;
import com.example.wallet.service.*;

import java.math.BigDecimal;
import java.util.UUID;

public class Main {

    public static void main(String[] args) {

        UserRepository userRepository = new InMemoryUserRepository();
        WalletRepository walletRepository = new InMemoryWalletRepository();
        TransactionRepository transactionRepository =
                new InMemoryTransactionRepository();

        IdempotencyRepository idempotencyRepository =
                new InMemoryIdempotencyRepository();

        UserService userService = new UserService(userRepository);

        WalletLockManager walletLockManager = new WalletLockManager();
        WalletService walletService = new WalletService(userRepository,
                walletRepository,
                transactionRepository,
                idempotencyRepository, walletLockManager);

        TransactionService transactionService =
                new TransactionService(transactionRepository);

        User madhav = userService.createUser("Madhav");
        User rahul = userService.createUser("Rahul");

        Wallet madhavWallet = walletService.createWallet(madhav.getUserId());
        Wallet rahulWallet = walletService.createWallet(rahul.getUserId());

        System.out.println("=== DEPOSIT ===");

        String depositKey = UUID.randomUUID().toString();

        Transaction first = walletService.deposit(
                madhavWallet.getWalletId(),
                new BigDecimal("1000"),
                depositKey
        );

        System.out.println("First transaction: " +
                first.getTransactionId());

        System.out.println("Balance: " +
                walletService.getBalance(madhavWallet.getWalletId()));

        System.out.println("\n=== IDEMPOTENCY RETRY ===");

        Transaction retry = walletService.deposit(
                madhavWallet.getWalletId(),
                new BigDecimal("1000"),
                depositKey
        );

        System.out.println("Retry transaction: " +
                retry.getTransactionId());

        System.out.println("Same transaction: " +
                first.getTransactionId().equals(retry.getTransactionId()));

        System.out.println("Balance after retry: " +
                walletService.getBalance(madhavWallet.getWalletId()));

        System.out.println("\n=== DIFFERENT AMOUNT, SAME KEY ===");

        try {
            walletService.deposit(
                    madhavWallet.getWalletId(),
                    new BigDecimal("5000"),
                    depositKey
            );
        } catch (Exception e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        System.out.println("\n=== WITHDRAW ===");

        walletService.withdraw(
                madhavWallet.getWalletId(),
                new BigDecimal("200"),
                UUID.randomUUID().toString()
        );

        System.out.println("Madhav balance: " +
                walletService.getBalance(madhavWallet.getWalletId()));

        System.out.println("\n=== TRANSFER ===");

        walletService.transfer(
                madhavWallet.getWalletId(),
                rahulWallet.getWalletId(),
                new BigDecimal("300"),
                UUID.randomUUID().toString()
        );

        System.out.println("Madhav balance: " +
                walletService.getBalance(madhavWallet.getWalletId()));

        System.out.println("Rahul balance: " +
                walletService.getBalance(rahulWallet.getWalletId()));

        System.out.println("\n=== TRANSACTION HISTORY ===");

        for (Transaction transaction :
                transactionService.getTransactionHistory(
                        madhavWallet.getWalletId())) {
            System.out.println(
                    transaction.getType() + " | " +
                    transaction.getAmount() + " | " +
                    transaction.getStatus()
            );
        }
    }
}
