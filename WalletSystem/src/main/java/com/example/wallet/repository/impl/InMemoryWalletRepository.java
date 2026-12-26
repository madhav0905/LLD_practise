package com.example.wallet.repository.impl;

import com.example.wallet.model.Wallet;
import com.example.wallet.repository.WalletRepository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryWalletRepository implements WalletRepository {

    private final Map<String, Wallet> wallets = new HashMap<>();

    @Override
    public void save(Wallet wallet) {
        wallets.put(wallet.getWalletId(), wallet);
    }

    @Override
    public Optional<Wallet> findById(String walletId) {
        return Optional.ofNullable(wallets.get(walletId));
    }

    @Override
    public Optional<Wallet> findByUserId(String userId) {
        return wallets.values()
                .stream()
                .filter(wallet -> wallet.getUserId().equals(userId))
                .findFirst();
    }

    @Override
    public void updateBalance(String walletId, BigDecimal newBalance) {
        Wallet wallet = wallets.get(walletId);

        if (wallet == null) {
            throw new IllegalArgumentException("Wallet not found: " + walletId);
        }

        wallet.setBalance(newBalance);
    }
}
