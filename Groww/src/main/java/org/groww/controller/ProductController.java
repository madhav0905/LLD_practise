package org.groww.controller;

import org.groww.entity.Product;
import org.groww.service.ProductService;

import java.util.Optional;

public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    public Product addProduct(Product product) {
        return productService.addProduct(product);
    }

    public Product editProduct(Product product) {
        return productService.editProduct(product);
    }

    public Optional<Product> getProduct(String productId) {
        return productService.getProductDetails(productId);
    }
}
