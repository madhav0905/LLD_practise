package com.example.splitwise.model;
/** Pair is unordered in the key; debt direction lives in Balance. */
public record BalanceKey(String groupId,String user1Id,String user2Id) {
 public BalanceKey {
  if(groupId==null||user1Id==null||user2Id==null||user1Id.equals(user2Id))throw new IllegalArgumentException("Invalid key");
  if(user1Id.compareTo(user2Id)>0){String t=user1Id;user1Id=user2Id;user2Id=t;}
 }
}
