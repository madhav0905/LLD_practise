package com.example.splitwise;
import com.example.splitwise.model.*; import com.example.splitwise.repository.memory.InMemoryRepositories; import com.example.splitwise.service.*; import com.example.splitwise.strategy.simplify.*; import org.junit.jupiter.api.Test; import java.math.BigDecimal; import java.util.*; import static org.junit.jupiter.api.Assertions.*;
class BalanceAndSimplificationTest {
 private BigDecimal m(String s){return new BigDecimal(s);}
 @Test void netOppositeBalancesAndSimplifyWithoutMutatingOriginal(){
  User a=new User("A","Alice"),b=new User("B","Bob"),c=new User("C","Charlie");Group g=new Group("G","Trip",a);g.addMember(b);g.addMember(c);
  var repo=new InMemoryRepositories.Balances();repo.save(new Balance(g,b,a,m("500.00")));repo.save(new Balance(g,c,b,m("300.00")));
  var service=new DebtSimplificationService(repo,new GreedyDebtSimplificationStrategy());var plan=service.simplifyDebts("G");
  assertEquals(2,plan.size());assertEquals(2,repo.findByGroupId("G").size());
  assertTrue(plan.stream().anyMatch(x->x.getFromUser().equals(b)&&x.getToUser().equals(a)&&x.getAmount().compareTo(m("200.00"))==0));
  assertTrue(plan.stream().anyMatch(x->x.getFromUser().equals(c)&&x.getToUser().equals(a)&&x.getAmount().compareTo(m("300.00"))==0));
 }
 @Test void settlementReducesDebt(){
  User a=new User("A","Alice"),b=new User("B","Bob");Group g=new Group("G","Trip",a);g.addMember(b);
  var repo=new InMemoryRepositories.Balances();repo.save(new Balance(g,b,a,m("700.00")));
  new SettlementService(new BalanceService(repo)).settle("G","B","A",m("300.00"));
  assertEquals(0,repo.findByGroupId("G").get(0).getAmount().compareTo(m("400.00")));
 }
}
