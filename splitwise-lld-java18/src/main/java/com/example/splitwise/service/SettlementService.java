package com.example.splitwise.service;
import java.math.BigDecimal;
public class SettlementService {
 private final BalanceService balances;
 public SettlementService(BalanceService balances){this.balances=balances;}
 public void settle(String groupId,String debtorId,String creditorId,BigDecimal amount){balances.settleBalance(groupId,debtorId,creditorId,amount);}
}
