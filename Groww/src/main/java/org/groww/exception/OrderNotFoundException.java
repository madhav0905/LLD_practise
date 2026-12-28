package org.groww.exception;

public class OrderNotFoundException extends OrderManagementException {
    public OrderNotFoundException(String orderId) {
        super("Order not found: " + orderId);
    }
}
