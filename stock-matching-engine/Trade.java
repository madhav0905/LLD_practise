package com.example.matching;
import java.math.BigDecimal;
public record Trade(String tradeId,String stockSymbol,String buyOrderId,String sellOrderId,int quantity,BigDecimal executionPrice,long timestamp) { public Trade { if(quantity<=0)throw new IllegalArgumentException("Trade quantity must be positive"); } }
