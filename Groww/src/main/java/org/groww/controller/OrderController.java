package org.groww.controller;

import org.groww.entity.Order;
import org.groww.entity.OrderItem;
import org.groww.enums.PaymentMethod;
import org.groww.service.OrderService;

import java.util.List;
import java.util.Optional;

public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    public Order createOrder(List<OrderItem> items, PaymentMethod paymentMethod) {
        return orderService.createOrder(items, paymentMethod);
    }

    public Order cancelOrder(String orderId) {
        return orderService.cancelOrder(orderId);
    }

    public Optional<Order> getOrder(String orderId) {
        return orderService.getOrderDetails(orderId);
    }
}
