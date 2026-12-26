package com.example.splitwise.service;
import com.example.splitwise.model.*; import com.example.splitwise.repository.BalanceRepository;
import java.math.BigDecimal; import java.util.*;
public class BalanceService {
 private final BalanceRepository repo;
 public BalanceService(BalanceRepository repo){this.repo=repo;}
 public void updateBalances(Expense expense){
  Map<String,BigDecimal> net=new LinkedHashMap<>(); Map<String,User> users=new HashMap<>();
  User payer=expense.paidBy(); users.put(payer.getId(),payer); net.put(payer.getId(),expense.totalAmount());
  for(ExpenseSplit s:expense.splits()){User u=s.user();users.put(u.getId(),u);net.merge(u.getId(),s.amount().negate(),BigDecimal::add);}
  List<Map.Entry<String,BigDecimal>> debtors=new ArrayList<>(),creditors=new ArrayList<>();
  for(var e:net.entrySet()){int c=e.getValue().compareTo(BigDecimal.ZERO);if(c<0)debtors.add(e);else if(c>0)creditors.add(e);}
  int i=0,j=0;while(i<debtors.size()&&j<creditors.size()){
   var d=debtors.get(i);var c=creditors.get(j);BigDecimal transfer=d.getValue().abs().min(c.getValue());
   addOrUpdateBalance(expense.group(),users.get(d.getKey()),users.get(c.getKey()),transfer);
   d.setValue(d.getValue().add(transfer));c.setValue(c.getValue().subtract(transfer));
   if(d.getValue().signum()==0)i++;if(c.getValue().signum()==0)j++;
  }
 }
 private void addOrUpdateBalance(Group group,User debtor,User creditor,BigDecimal amount){
  BalanceKey key=new BalanceKey(group.getId(),debtor.getId(),creditor.getId());Optional<Balance> found=repo.findByKey(key);
  if(found.isEmpty()){repo.save(new Balance(group,debtor,creditor,amount));return;}
  Balance old=found.get();if(old.getFromUser().equals(debtor)){old.setAmount(old.getAmount().add(amount));repo.save(old);return;}
  int cmp=amount.compareTo(old.getAmount());
  if(cmp>0){old.setDirection(debtor,creditor);old.setAmount(amount.subtract(old.getAmount()));repo.save(old);}
  else if(cmp<0){old.setAmount(old.getAmount().subtract(amount));repo.save(old);}
  else repo.delete(key);
 }
 public void settleBalance(String groupId,String fromId,String toId,BigDecimal amount){
  if(amount==null||amount.signum()<=0||amount.scale()>2)throw new IllegalArgumentException("Invalid settlement amount");
  BalanceKey key=new BalanceKey(groupId,fromId,toId);Balance b=repo.findByKey(key).orElseThrow(()->new IllegalArgumentException("Balance not found"));
  if(!b.getFromUser().getId().equals(fromId)||!b.getToUser().getId().equals(toId))throw new IllegalArgumentException("Settlement direction mismatch");
  if(amount.compareTo(b.getAmount())>0)throw new IllegalArgumentException("Settlement exceeds debt");
  BigDecimal left=b.getAmount().subtract(amount);if(left.signum()==0)repo.delete(key);else{b.setAmount(left);repo.save(b);}
 }
 public List<Balance> getByUser(String id){return repo.findByUserId(id);}
 public List<Balance> getByGroup(String id){return repo.findByGroupId(id);}
 public List<Balance> getByUserAndGroup(String uid,String gid){return repo.findByUserIdAndGroupId(uid,gid);}
}
