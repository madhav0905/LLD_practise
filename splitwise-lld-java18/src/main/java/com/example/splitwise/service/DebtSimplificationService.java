package com.example.splitwise.service;
import com.example.splitwise.model.Balance; import com.example.splitwise.repository.BalanceRepository; import com.example.splitwise.strategy.simplify.DebtSimplificationStrategy; import java.util.List;
public class DebtSimplificationService {
 private final BalanceRepository repo; private final DebtSimplificationStrategy strategy;
 public DebtSimplificationService(BalanceRepository repo,DebtSimplificationStrategy strategy){this.repo=repo;this.strategy=strategy;}
 /** Returns proposed transfers only; original balances are not changed. */
 public List<Balance> simplifyDebts(String groupId){return strategy.simplify(repo.findByGroupId(groupId));}
}
