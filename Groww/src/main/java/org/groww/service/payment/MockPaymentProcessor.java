package org.groww.service.payment;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;

public class MockPaymentProcessor implements PaymentProcessor {
    private final BooleanSupplier paymentOutcome;

    public MockPaymentProcessor() {
        this(() -> ThreadLocalRandom.current().nextBoolean());
    }

    public MockPaymentProcessor(BooleanSupplier paymentOutcome) {
        this.paymentOutcome = paymentOutcome;
    }

    @Override
    public boolean process(BigDecimal amount) {
        return amount != null && amount.signum() > 0 && paymentOutcome.getAsBoolean();
    }
}
