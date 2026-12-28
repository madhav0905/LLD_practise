package org.groww.service;

import org.groww.entity.Payment;
import org.groww.enums.PaymentMethod;
import org.groww.enums.PaymentStatus;

import java.math.BigDecimal;
import java.util.Optional;

public interface PaymentService {
    Payment addPayment(Payment payment);
    Payment editPaymentStatus(String paymentId, PaymentStatus status);
    Optional<Payment> getPaymentDetails(String paymentId);
    Payment processPayment(BigDecimal amount, PaymentMethod method);

    default Payment add(Payment payment) {
        return addPayment(payment);
    }

    default Payment edit(String paymentId, PaymentStatus status) {
        return editPaymentStatus(paymentId, status);
    }
}
