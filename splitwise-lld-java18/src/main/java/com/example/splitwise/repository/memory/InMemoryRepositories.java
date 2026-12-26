package com.example.splitwise.repository.memory;
import com.example.splitwise.model.*; import com.example.splitwise.repository.*; import java.util.*;
public class InMemoryRepositories {
 public static class Users implements UserRepository {
  private final Map<String,User> data=new HashMap<>(); public void save(User u){data.put(u.getId(),u);} public Optional<User> findById(String id){return Optional.ofNullable(data.get(id));}
 }
 public static class Groups implements GroupRepository {
  private final Map<String,Group> data=new HashMap<>(); public void save(Group g){data.put(g.getId(),g);} public Optional<Group> findById(String id){return Optional.ofNullable(data.get(id));}
 }
 public static class Expenses implements ExpenseRepository {
  private final Map<String,Expense> data=new HashMap<>(); public void save(Expense e){data.put(e.id(),e);} public List<Expense> findByGroupId(String id){return data.values().stream().filter(e->e.group().getId().equals(id)).toList();}
 }
 public static class Balances implements BalanceRepository {
  private final Map<BalanceKey,Balance> data=new HashMap<>();
  public void save(Balance b){data.put(new BalanceKey(b.getGroup().getId(),b.getFromUser().getId(),b.getToUser().getId()),b);}
  public Optional<Balance> findByKey(BalanceKey k){return Optional.ofNullable(data.get(k));}
  public List<Balance> findByGroupId(String id){return data.values().stream().filter(b->b.getGroup().getId().equals(id)).toList();}
  public List<Balance> findByUserId(String id){return data.values().stream().filter(b->b.getFromUser().getId().equals(id)||b.getToUser().getId().equals(id)).toList();}
  public List<Balance> findByUserIdAndGroupId(String uid,String gid){return findByGroupId(gid).stream().filter(b->b.getFromUser().getId().equals(uid)||b.getToUser().getId().equals(uid)).toList();}
  public void delete(BalanceKey k){data.remove(k);}
 }
}
