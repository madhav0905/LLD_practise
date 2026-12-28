package com.example.matching;
import java.math.BigDecimal;
import java.util.Objects;
public class Order {
 private final String orderId,userId,stockSymbol; private final OrderType orderType; private final int quantity; private int remainingQuantity; private final BigDecimal price; private final long timestamp,sequenceNumber; private OrderStatus status=OrderStatus.OPEN;
 public Order(String orderId,String userId,String stockSymbol,OrderType orderType,int quantity,BigDecimal price,long timestamp,long sequenceNumber){this.orderId=Objects.requireNonNull(orderId);this.userId=Objects.requireNonNull(userId);this.stockSymbol=Objects.requireNonNull(stockSymbol);this.orderType=Objects.requireNonNull(orderType);if(quantity<=0||price==null||price.signum()<=0)throw new IllegalArgumentException("Quantity and price must be positive");this.quantity=quantity;this.remainingQuantity=quantity;this.price=price;this.timestamp=timestamp;this.sequenceNumber=sequenceNumber;}
 public void execute(int q){if(status==OrderStatus.CANCELLED||q<=0||q>remainingQuantity)throw new IllegalArgumentException("Invalid execution");remainingQuantity-=q;status=remainingQuantity==0?OrderStatus.FILLED:OrderStatus.PARTIALLY_FILLED;}
 public void cancel(){if(status==OrderStatus.FILLED||status==OrderStatus.CANCELLED)throw new IllegalStateException("Cannot cancel order");status=OrderStatus.CANCELLED;}
 public String getOrderId(){return orderId;} public String getUserId(){return userId;} public String getStockSymbol(){return stockSymbol;} public OrderType getOrderType(){return orderType;} public int getQuantity(){return quantity;} public int getRemainingQuantity(){return remainingQuantity;} public int getExecutedQuantity(){return quantity-remainingQuantity;} public BigDecimal getPrice(){return price;} public long getTimestamp(){return timestamp;} public long getSequenceNumber(){return sequenceNumber;} public OrderStatus getStatus(){return status;}
 public String toString(){return orderId+" "+orderType+" "+stockSymbol+" price="+price+" remaining="+remainingQuantity+" status="+status;}
}
