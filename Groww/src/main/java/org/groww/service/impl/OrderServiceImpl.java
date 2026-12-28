package org.groww.service.impl;

import org.groww.entity.Inventory;
import org.groww.entity.Order;
import org.groww.entity.OrderItem;
import org.groww.entity.Payment;
import org.groww.entity.Product;
import org.groww.enums.OrderStatus;
import org.groww.exception.InventoryNotSufficientException;
import org.groww.exception.InvalidInputException;
import org.groww.exception.OrderNotFoundException;
import org.groww.exception.ProductNotFoundException;
import org.groww.enums.PaymentMethod;
import org.groww.repository.InventoryRepository;
import org.groww.repository.OrderRepository;
import org.groww.repository.ProductRepository;
import org.groww.service.OrderService;
import org.groww.service.PaymentService;
import org.groww.validator.OrderValidator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final PaymentService paymentService;
    private final OrderValidator validator;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ProductRepository productRepository,
                            InventoryRepository inventoryRepository,
                            PaymentService paymentService,
                            OrderValidator validator) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.paymentService = paymentService;
        this.validator = validator;
    }

    @Override
    public Order createOrder(List<OrderItem> items, PaymentMethod paymentMethod) {
        validator.validateCreate(items);
        Collection<String> productIds = items.stream()
                .map(OrderItem::getProductId)
                .distinct()
                .toList();
        return inventoryRepository.withProductLocks(
                productIds, () -> createOrderWhileLocked(items, paymentMethod));
    }

    private Order createOrderWhileLocked(List<OrderItem> items, PaymentMethod paymentMethod) {
        BigDecimal total = items.stream().map(item -> {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ProductNotFoundException(item.getProductId()));
            int available = inventoryRepository.findByProductId(item.getProductId()).stream()
                    .mapToInt(Inventory::getStockLeft)
                    .sum();
            if (available < items.stream()
                    .filter(orderItem -> orderItem.getProductId().equals(item.getProductId()))
                    .mapToInt(OrderItem::getQuantity)
                    .sum()) {
                throw new InventoryNotSufficientException(item.getProductId());
            }
            return product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        }).reduce(BigDecimal.ZERO, BigDecimal::add);

        Payment payment = paymentService.processPayment(total, paymentMethod);

        Map<String, Integer> requestedUnits = items.stream().collect(Collectors.groupingBy(
                OrderItem::getProductId, Collectors.summingInt(OrderItem::getQuantity)));
        requestedUnits.forEach(this::removeStock);

        Order order = new Order(
                UUID.randomUUID().toString(),
                new ArrayList<>(items),
                total,
                LocalDateTime.now(),
                OrderStatus.CREATED,
                payment.getId()
        );
        return orderRepository.save(order);
    }

    @Override
    public Order cancelOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidInputException("Order id is required");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        validator.validateCancel(order);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return order;
        }

        Collection<String> productIds = order.getItems().stream()
                .map(OrderItem::getProductId)
                .distinct()
                .toList();
        return inventoryRepository.withProductLocks(productIds, () -> {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                return order;
            }
            Map<String, Integer> restoredUnits = order.getItems().stream().collect(Collectors.groupingBy(
                    OrderItem::getProductId, Collectors.summingInt(OrderItem::getQuantity)));
            restoredUnits.forEach(this::restoreStock);
            order.setStatus(OrderStatus.CANCELLED);
            return orderRepository.save(order);
        });
    }

    @Override
    public Optional<Order> getOrderDetails(String orderId) {
        return orderRepository.findById(orderId);
    }

    private void removeStock(String productId, int quantity) {
        int remaining = quantity;
        for (Inventory inventory : inventoryRepository.findByProductId(productId)) {
            int taken = Math.min(inventory.getStockLeft(), remaining);
            inventory.setStockLeft(inventory.getStockLeft() - taken);
            inventoryRepository.save(inventory);
            remaining -= taken;
            if (remaining == 0) {
                return;
            }
        }
        throw new InventoryNotSufficientException(productId);
    }

    private void restoreStock(String productId, int quantity) {
        List<Inventory> inventories = inventoryRepository.findByProductId(productId);
        if (inventories.isEmpty()) {
            throw new InventoryNotSufficientException(productId);
        }
        Inventory inventory = inventories.get(0);
        inventory.setStockLeft(inventory.getStockLeft() + quantity);
        inventoryRepository.save(inventory);
    }
}
