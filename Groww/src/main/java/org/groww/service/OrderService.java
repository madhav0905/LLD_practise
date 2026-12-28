package org.groww.service;

import org.groww.entity.Order;
import org.groww.entity.OrderItem;
import org.groww.enums.PaymentMethod;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order createOrder(List<OrderItem> items, PaymentMethod paymentMethod);
    Order cancelOrder(String orderId);
    Optional<Order> getOrderDetails(String orderId);

    default Order createOrder(List<OrderItem> items) {
        return createOrder(items, PaymentMethod.CREDIT_CARD);
    }
}
