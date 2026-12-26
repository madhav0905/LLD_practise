package com.example.splitwise.repository;
import com.example.splitwise.model.*; import java.util.*;
public interface BalanceRepository {
 void save(Balance b); Optional<Balance> findByKey(BalanceKey key);
 List<Balance> findByGroupId(String groupId); List<Balance> findByUserId(String userId);
 List<Balance> findByUserIdAndGroupId(String userId,String groupId); void delete(BalanceKey key);
}
