package org.groww.controller;

import org.groww.entity.Payment;
import org.groww.enums.PaymentStatus;
import org.groww.service.PaymentService;

import java.util.Optional;

public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public Payment addPayment(Payment payment) {
        return paymentService.addPayment(payment);
    }

    public Payment editPaymentStatus(String paymentId, PaymentStatus status) {
        return paymentService.editPaymentStatus(paymentId, status);
    }

    public Optional<Payment> getPayment(String paymentId) {
        return paymentService.getPaymentDetails(paymentId);
    }
}
