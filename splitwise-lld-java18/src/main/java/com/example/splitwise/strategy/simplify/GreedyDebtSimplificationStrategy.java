package com.example.splitwise.strategy.simplify;
import com.example.splitwise.model.*; import java.math.BigDecimal; import java.util.*;
public class GreedyDebtSimplificationStrategy implements DebtSimplificationStrategy {
 private static class Position {User user;BigDecimal net;Position(User u){user=u;net=BigDecimal.ZERO;}}
 public List<Balance> simplify(List<Balance> balances){
  if(balances.isEmpty())return List.of();Group group=balances.get(0).getGroup();Map<String,Position> map=new LinkedHashMap<>();
  for(Balance b:balances){if(!b.getGroup().getId().equals(group.getId()))throw new IllegalArgumentException("Use balances from one group");
   map.computeIfAbsent(b.getFromUser().getId(),x->new Position(b.getFromUser())).net=map.computeIfAbsent(b.getFromUser().getId(),x->new Position(b.getFromUser())).net.subtract(b.getAmount());
   map.computeIfAbsent(b.getToUser().getId(),x->new Position(b.getToUser())).net=map.computeIfAbsent(b.getToUser().getId(),x->new Position(b.getToUser())).net.add(b.getAmount());
  }
  List<Position> ds=new ArrayList<>(),cs=new ArrayList<>();for(Position p:map.values()){if(p.net.signum()<0){Position q=new Position(p.user);q.net=p.net.abs();ds.add(q);}else if(p.net.signum()>0){Position q=new Position(p.user);q.net=p.net;cs.add(q);}}
  ds.sort((a,b)->b.net.compareTo(a.net));cs.sort((a,b)->b.net.compareTo(a.net));List<Balance> result=new ArrayList<>();int i=0,j=0;
  while(i<ds.size()&&j<cs.size()){Position d=ds.get(i),c=cs.get(j);BigDecimal amount=d.net.min(c.net);result.add(new Balance(group,d.user,c.user,amount));d.net=d.net.subtract(amount);c.net=c.net.subtract(amount);if(d.net.signum()==0)i++;if(c.net.signum()==0)j++;}
  return List.copyOf(result);
 }
}
