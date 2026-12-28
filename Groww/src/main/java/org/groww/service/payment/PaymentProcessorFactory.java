package org.groww.service.payment;

import org.groww.enums.PaymentMethod;

import java.util.EnumMap;
import java.util.Map;

public class PaymentProcessorFactory {
    private final Map<PaymentMethod, PaymentProcessor> processors;

    public PaymentProcessorFactory() {
        this(new MockPaymentProcessor());
    }

    public PaymentProcessorFactory(PaymentProcessor processor) {
        this(Map.of(
                PaymentMethod.CREDIT_CARD, processor,
                PaymentMethod.DEBIT_CARD, processor,
                PaymentMethod.NET_BANKING, processor,
                PaymentMethod.UPI, processor));
    }

    public PaymentProcessorFactory(Map<PaymentMethod, PaymentProcessor> processors) {
        this.processors = new EnumMap<>(PaymentMethod.class);
        this.processors.putAll(processors);
    }

    public PaymentProcessor getProcessor(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method is required");
        }
        PaymentProcessor processor = processors.get(method);
        if (processor == null) {
            throw new IllegalArgumentException("No processor configured for: " + method);
        }
        return processor;
    }
}
