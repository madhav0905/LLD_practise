package org.groww.exception;

public class PaymentFailedException extends OrderManagementException {
    public PaymentFailedException(String reason) {
        super("Payment failed: " + reason);
    }
}
