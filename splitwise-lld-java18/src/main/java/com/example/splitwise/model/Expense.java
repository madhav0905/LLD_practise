package com.example.splitwise.model;
import java.math.BigDecimal; import java.util.*;
public record Expense(String id, Group group, User createdBy, User paidBy, BigDecimal totalAmount, SplitType splitType, List<ExpenseSplit> splits) {
 public Expense { splits=List.copyOf(splits); }
}
