package com.example.matching;
import org.junit.jupiter.api.Test;import java.math.BigDecimal;import static org.junit.jupiter.api.Assertions.*;
class MatchingEngineTest{
 private StockMatchingEngine engine(){StockRepository s=new InMemoryStockRepository();s.save(new Stock("INFY","Infosys",new BigDecimal("1000")));return new StockMatchingEngine(new PriceTimeMatchingService(),new InMemoryOrderRepository(),new InMemoryTradeRepository(),s,new OrderValidationService());}
 private Order o(String id,OrderType t,int q,String p,long n){return new Order(id,id,"INFY",t,q,new BigDecimal(p),n,n);}
 @Test void partialFill(){var e=engine();e.placeOrder(o("S1",OrderType.SELL,40,"990",1));e.placeOrder(o("B1",OrderType.BUY,100,"1000",2));assertEquals(60,e.getOrder("B1").getRemainingQuantity());assertEquals(OrderStatus.PARTIALLY_FILLED,e.getOrder("B1").getStatus());assertEquals(1,e.getTradesByOrderId("B1").size());}
 @Test void noCross(){var e=engine();e.placeOrder(o("S1",OrderType.SELL,40,"1050",1));e.placeOrder(o("B1",OrderType.BUY,100,"990",2));assertTrue(e.getAllTrades().isEmpty());}
 @Test void priceBandRejects(){var e=engine();assertThrows(IllegalArgumentException.class,()->e.placeOrder(o("B1",OrderType.BUY,10,"1200.01",1)));}
 @Test void cancel(){var e=engine();e.placeOrder(o("B1",OrderType.BUY,100,"1000",1));e.cancelOrder("B1");assertEquals(OrderStatus.CANCELLED,e.getOrder("B1").getStatus());}
}
