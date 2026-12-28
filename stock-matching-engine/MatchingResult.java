package com.example.matching;
import java.util.List;
public record MatchingResult(List<Order> updatedOrders,List<Trade> trades){public MatchingResult{updatedOrders=List.copyOf(updatedOrders);trades=List.copyOf(trades);}}
