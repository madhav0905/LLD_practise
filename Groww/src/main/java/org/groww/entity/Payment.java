package org.groww.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.groww.enums.PaymentMethod;
import org.groww.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    private String id;
    private BigDecimal amount;
    private PaymentMethod method;
    private LocalDateTime createdAt;
    private PaymentStatus status;

    public BigDecimal getTotalAmount() {
        return amount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.amount = totalAmount;
    }
}
