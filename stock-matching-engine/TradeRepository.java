package com.example.matching; import java.util.List; public interface TradeRepository {void saveAll(List<Trade> ts);List<Trade> findAll();List<Trade> findByOrderId(String id);}
