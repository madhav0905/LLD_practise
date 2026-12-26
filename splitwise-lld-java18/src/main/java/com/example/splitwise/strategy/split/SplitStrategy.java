package com.example.splitwise.strategy.split;
import java.math.BigDecimal; import java.util.*;
public interface SplitStrategy {
 void validate(BigDecimal total,List<String> participantIds,Map<String,BigDecimal> values);
 Map<String,BigDecimal> calculateShares(BigDecimal total,List<String> participantIds,Map<String,BigDecimal> values);
}
