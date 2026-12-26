package com.example.wallet.model;

import java.math.BigDecimal;

public class Wallet {
    private final String walletId;
    private final String userId;
    private BigDecimal balance;

    public Wallet(String walletId, String userId) {
        this.walletId = walletId;
        this.userId = userId;
        this.balance = BigDecimal.ZERO;
    }

    public String getWalletId() {
        return walletId;
    }

    public String getUserId() {
        return userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
