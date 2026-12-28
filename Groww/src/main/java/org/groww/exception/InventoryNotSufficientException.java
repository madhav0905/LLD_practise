package org.groww.exception;

public class InventoryNotSufficientException extends OrderManagementException {
    public InventoryNotSufficientException(String productId) {
        super("Insufficient inventory for product: " + productId);
    }
}
