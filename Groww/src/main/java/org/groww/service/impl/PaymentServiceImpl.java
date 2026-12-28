package org.groww.service.impl;

import org.groww.entity.Payment;
import org.groww.enums.PaymentMethod;
import org.groww.enums.PaymentStatus;
import org.groww.exception.InvalidInputException;
import org.groww.exception.PaymentFailedException;
import org.groww.repository.PaymentRepository;
import org.groww.service.PaymentService;
import org.groww.service.payment.PaymentProcessorFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository repository;
    private final PaymentProcessorFactory processorFactory;

    public PaymentServiceImpl(PaymentRepository repository, PaymentProcessorFactory processorFactory) {
        this.repository = repository;
        this.processorFactory = processorFactory;
    }

    @Override
    public Payment addPayment(Payment payment) {
        if (payment == null || payment.getAmount() == null) {
            throw new InvalidInputException("Payment amount is required");
        }
        if (payment.getId() == null) {
            payment.setId(UUID.randomUUID().toString());
        }
        if (payment.getCreatedAt() == null) {
            payment.setCreatedAt(LocalDateTime.now());
        }
        if (payment.getStatus() == null) {
            payment.setStatus(PaymentStatus.PENDING);
        }
        return repository.save(payment);
    }

    @Override
    public Payment editPaymentStatus(String paymentId, PaymentStatus status) {
        Payment payment = repository.findById(paymentId)
                .orElseThrow(() -> new InvalidInputException("Payment not found: " + paymentId));
        if (status == null) {
            throw new InvalidInputException("Payment status is required");
        }
        payment.setStatus(status);
        return repository.save(payment);
    }

    @Override
    public Optional<Payment> getPaymentDetails(String paymentId) {
        return repository.findById(paymentId);
    }

    @Override
    public Payment processPayment(BigDecimal amount, PaymentMethod method) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidInputException("Payment amount must be greater than zero");
        }
        if (method == null) {
            throw new InvalidInputException("Payment method is required");
        }
        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
        payment.setAmount(amount);
        payment.setMethod(method);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setStatus(PaymentStatus.PENDING);

        boolean success;
        try {
            success = processorFactory.getProcessor(method).process(amount);
        } catch (IllegalArgumentException exception) {
            throw new InvalidInputException(exception.getMessage());
        }
        if (!success) {
            payment.setStatus(PaymentStatus.FAILED);
            repository.save(payment);
            throw new PaymentFailedException("mock payment declined");
        }

        payment.setStatus(PaymentStatus.SUCCESS);
        return repository.save(payment);
    }
}
