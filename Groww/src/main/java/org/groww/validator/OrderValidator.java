package org.groww.validator;

import org.groww.entity.Order;
import org.groww.entity.OrderItem;
import org.groww.exception.InvalidInputException;

import java.util.List;

public class OrderValidator {
    public void validateCreate(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new InvalidInputException("Order must contain at least one item");
        }
        items.forEach(item -> {
            if (item == null || item.getProductId() == null || item.getProductId().isBlank()) {
                throw new InvalidInputException("Each order item must have a product id");
            }
            if (item.getQuantity() <= 0) {
                throw new InvalidInputException("Item quantity must be greater than zero");
            }
        });
    }

    public void validateCancel(Order order) {
        if (order == null || order.getId() == null || order.getId().isBlank()) {
            throw new InvalidInputException("Order id is required");
        }
    }
}
