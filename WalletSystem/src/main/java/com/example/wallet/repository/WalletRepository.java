package com.example.wallet.repository;

import com.example.wallet.model.Wallet;
import java.math.BigDecimal;
import java.util.Optional;

public interface WalletRepository {
    void save(Wallet wallet);
    Optional<Wallet> findById(String walletId);
    Optional<Wallet> findByUserId(String userId);
    void updateBalance(String walletId, BigDecimal newBalance);
}
