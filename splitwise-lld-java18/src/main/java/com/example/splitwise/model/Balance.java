package com.example.splitwise.model;
import java.math.BigDecimal;
public class Balance {
 private final Group group; private User fromUser; private User toUser; private BigDecimal amount;
 public Balance(Group g,User from,User to,BigDecimal amount){if(from.equals(to)||amount==null||amount.signum()<=0)throw new IllegalArgumentException("Invalid balance");this.group=g;this.fromUser=from;this.toUser=to;this.amount=amount;}
 public Group getGroup(){return group;} public User getFromUser(){return fromUser;} public User getToUser(){return toUser;} public BigDecimal getAmount(){return amount;}
 public void setAmount(BigDecimal a){if(a==null||a.signum()<=0)throw new IllegalArgumentException("amount must be positive");amount=a;}
 public void setDirection(User from,User to){if(from.equals(to))throw new IllegalArgumentException();fromUser=from;toUser=to;}
 @Override public String toString(){return fromUser.getName()+" owes "+toUser.getName()+" "+amount;}
}
