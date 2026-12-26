package com.example.splitwise.model;
import java.math.BigDecimal;
public record ExpenseSplit(User user, BigDecimal amount) {}
