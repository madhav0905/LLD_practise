package org.groww.repository;

import org.groww.entity.Product;

import java.util.Collection;
import java.util.Optional;

public interface ProductRepository {
    Product save(Product product);
    Optional<Product> findById(String id);
    Collection<Product> findAll();
}
