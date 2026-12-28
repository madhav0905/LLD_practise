package com.example.matching;
import java.math.BigDecimal;
public record Stock(String symbol, String companyName, BigDecimal referencePrice) {
 public Stock { if(symbol==null||companyName==null||referencePrice==null||referencePrice.signum()<=0) throw new IllegalArgumentException("Invalid stock"); }
}
