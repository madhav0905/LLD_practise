package org.groww.service;

import org.groww.entity.Product;

import java.util.Optional;

public interface ProductService {
    Product addProduct(Product product);
    Product editProduct(Product product);
    Optional<Product> getProductDetails(String productId);

    default Product add(Product product) {
        return addProduct(product);
    }

    default Product edit(Product product) {
        return editProduct(product);
    }
}
