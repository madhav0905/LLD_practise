package org.groww.service.payment;

import java.math.BigDecimal;

public interface PaymentProcessor {
    boolean process(BigDecimal amount);
}
