package com.example.wallet.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;


public class WalletLockManager {

    private final ConcurrentHashMap<String, ReentrantLock> locks =
            new ConcurrentHashMap<>();

    public ReentrantLock getLock(String walletId) {
        return locks.computeIfAbsent(walletId, id -> new ReentrantLock());
    }
}
