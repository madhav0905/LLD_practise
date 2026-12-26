package com.example.splitwise.strategy.simplify;
import com.example.splitwise.model.Balance; import java.util.List;
public interface DebtSimplificationStrategy {List<Balance> simplify(List<Balance> balances);}
