package com.example.matching;
import java.util.*;
public class PriceTimeMatchingService implements MatchingService {
 public MatchingResult match(Order incoming,OrderBook book){if(!incoming.getStockSymbol().equals(book.getStockSymbol()))throw new IllegalArgumentException("Symbol mismatch");List<Order> changed=new ArrayList<>();List<Trade> trades=new ArrayList<>();
 while(incoming.getRemainingQuantity()>0){Order resting;if(incoming.getOrderType()==OrderType.BUY){resting=book.getBestSellOrder();if(resting==null||incoming.getPrice().compareTo(resting.getPrice())<0)break;book.removeBestSellOrder();}else{resting=book.getBestBuyOrder();if(resting==null||incoming.getPrice().compareTo(resting.getPrice())>0)break;book.removeBestBuyOrder();}
 int q=Math.min(incoming.getRemainingQuantity(),resting.getRemainingQuantity());incoming.execute(q);resting.execute(q);changed.add(resting);Order buy=incoming.getOrderType()==OrderType.BUY?incoming:resting;Order sell=incoming.getOrderType()==OrderType.SELL?incoming:resting;trades.add(new Trade(UUID.randomUUID().toString(),incoming.getStockSymbol(),buy.getOrderId(),sell.getOrderId(),q,resting.getPrice(),System.currentTimeMillis()));
 if(resting.getRemainingQuantity()>0){if(resting.getOrderType()==OrderType.BUY)book.addBuyOrder(resting);else book.addSellOrder(resting);}}
 changed.add(incoming);return new MatchingResult(changed,trades);}
}
