package com.example.matching;
import java.util.Comparator; import java.util.PriorityQueue;
public class OrderBook {
 private final String stockSymbol; private final PriorityQueue<Order> buys=new PriorityQueue<>(Comparator.comparing(Order::getPrice).reversed().thenComparingLong(Order::getSequenceNumber)); private final PriorityQueue<Order> sells=new PriorityQueue<>(Comparator.comparing(Order::getPrice).thenComparingLong(Order::getSequenceNumber));
 public OrderBook(String symbol){stockSymbol=symbol;} public String getStockSymbol(){return stockSymbol;} public Order getBestBuyOrder(){return buys.peek();} public Order getBestSellOrder(){return sells.peek();} public Order removeBestBuyOrder(){return buys.poll();} public Order removeBestSellOrder(){return sells.poll();}
 public void addBuyOrder(Order o){check(o,OrderType.BUY);buys.offer(o);} public void addSellOrder(Order o){check(o,OrderType.SELL);sells.offer(o);} public boolean removeOrder(Order o){return o.getOrderType()==OrderType.BUY?buys.remove(o):sells.remove(o);} private void check(Order o,OrderType t){if(!stockSymbol.equals(o.getStockSymbol())||o.getOrderType()!=t)throw new IllegalArgumentException("Wrong order book side or symbol");}
}
