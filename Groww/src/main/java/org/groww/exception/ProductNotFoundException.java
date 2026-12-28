package org.groww.exception;

public class ProductNotFoundException extends OrderManagementException {
    public ProductNotFoundException(String productId) {
        super("Product not found: " + productId);
    }
}
