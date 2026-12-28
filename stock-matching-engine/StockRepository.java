package com.example.matching;import java.util.Optional;public interface StockRepository{Optional<Stock> findBySymbol(String symbol);void save(Stock stock);}
