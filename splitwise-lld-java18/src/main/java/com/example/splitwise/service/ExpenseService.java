package com.example.splitwise.service;
import com.example.splitwise.model.*; import com.example.splitwise.repository.*; import com.example.splitwise.strategy.split.*;
import java.math.BigDecimal; import java.util.*;
public class ExpenseService {
 private final ExpenseRepository expenses; private final GroupRepository groups; private final UserRepository users; private final BalanceService balances;
 public ExpenseService(ExpenseRepository e,GroupRepository g,UserRepository u,BalanceService b){expenses=e;groups=g;users=u;balances=b;}
 public Expense addExpense(String groupId,String creatorId,String payerId,BigDecimal total,SplitType type,List<String> participantIds,Map<String,BigDecimal> values){
  Group group=groups.findById(groupId).orElseThrow(()->new IllegalArgumentException("Group not found"));
  User creator=user(creatorId),payer=user(payerId);member(group,creator);member(group,payer);
  if(participantIds==null||participantIds.isEmpty()||new HashSet<>(participantIds).size()!=participantIds.size())throw new IllegalArgumentException("Participants must be nonempty and unique");
  List<User> participants=new ArrayList<>();for(String id:participantIds){User u=user(id);member(group,u);participants.add(u);}
  SplitStrategy strategy=SplitStrategies.create(type);strategy.validate(total,participantIds,values);Map<String,BigDecimal> shares=strategy.calculateShares(total,participantIds,values);
  List<ExpenseSplit> splits=participants.stream().map(u->new ExpenseSplit(u,shares.get(u.getId()))).toList();
  Expense expense=new Expense(UUID.randomUUID().toString(),group,creator,payer,total.setScale(2),type,splits);
  balances.updateBalances(expense);expenses.save(expense);return expense;
 }
 private User user(String id){return users.findById(id).orElseThrow(()->new IllegalArgumentException("User not found: "+id));}
 private void member(Group g,User u){if(!g.hasMember(u.getId()))throw new IllegalArgumentException("User is not a group member: "+u.getId());}
}
