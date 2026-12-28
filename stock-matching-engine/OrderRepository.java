package com.example.matching; import java.util.*; public interface OrderRepository {void save(Order o);void saveAll(List<Order> os);Optional<Order> findById(String id);List<Order> findAll();}
