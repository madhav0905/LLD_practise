package org.groww;

import org.groww.controller.InventoryController;
import org.groww.controller.OrderController;
import org.groww.controller.ProductController;
import org.groww.entity.Inventory;
import org.groww.entity.Order;
import org.groww.entity.OrderItem;
import org.groww.entity.Product;
import org.groww.enums.PaymentMethod;
import org.groww.exception.InventoryNotSufficientException;
import org.groww.repository.InMemoryInventoryRepository;
import org.groww.repository.InMemoryOrderRepository;
import org.groww.repository.InMemoryPaymentRepository;
import org.groww.repository.InMemoryProductRepository;
import org.groww.repository.InventoryRepository;
import org.groww.repository.OrderRepository;
import org.groww.repository.PaymentRepository;
import org.groww.repository.ProductRepository;
import org.groww.service.InventoryService;
import org.groww.service.OrderService;
import org.groww.service.PaymentService;
import org.groww.service.ProductService;
import org.groww.service.impl.InventoryServiceImpl;
import org.groww.service.impl.OrderServiceImpl;
import org.groww.service.impl.PaymentServiceImpl;
import org.groww.service.impl.ProductServiceImpl;
import org.groww.service.payment.MockPaymentProcessor;
import org.groww.service.payment.PaymentProcessorFactory;
import org.groww.validator.OrderValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Main {
    public static void main(String[] args) throws Exception {
        // Composition root: replace repository or processor implementations here.
        ProductRepository productRepository = new InMemoryProductRepository();
        InventoryRepository inventoryRepository = new InMemoryInventoryRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        PaymentRepository paymentRepository = new InMemoryPaymentRepository();

        ProductService productService = new ProductServiceImpl(productRepository);
        InventoryService inventoryService = new InventoryServiceImpl(inventoryRepository);
        PaymentService paymentService = new PaymentServiceImpl(
                paymentRepository, new PaymentProcessorFactory(new MockPaymentProcessor(() -> true)));
        OrderService orderService = new OrderServiceImpl(
                orderRepository, productRepository, inventoryRepository,
                paymentService, new OrderValidator());

        ProductController productController = new ProductController(productService);
        InventoryController inventoryController = new InventoryController(inventoryService);
        OrderController orderController = new OrderController(orderService);

        productController.addProduct(new Product("p1", "Laptop", "Laptop", new BigDecimal("50000")));
        productController.addProduct(new Product("p2", "Laptop2", "Laptop2", new BigDecimal("40000")));
        inventoryController.addInventory(new Inventory("warehouse-1", "p1", 1));
        inventoryController.addInventory(new Inventory("warehouse-2", "p1", 1));
        inventoryController.addInventory(new Inventory("warehouse-3", "p2", 3));
        Order order = orderController.createOrder(
                List.of(new OrderItem("p2", 2)), PaymentMethod.CREDIT_CARD);

        System.out.println("Order created successfully with ID: " + order.getId());
        System.out.println("Details of order are as follows: " + order.toString());

       inventoryController.getInventory("p2").stream().forEach(inventory -> System.out.println(inventory.toString()));

        orderController.cancelOrder(order.getId());
        System.out.println("Order cancelled successfully with ID: " + order.getId());

   inventoryController.getInventory("p2").stream().forEach(inventory -> System.out.println(inventory.toString()));

        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> firstOrder = executor.submit(() -> tryCreateOrder(orderController, start));
            Future<Boolean> secondOrder = executor.submit(() -> tryCreateOrder(orderController, start));
            start.countDown();
            int successfulOrders = (firstOrder.get() ? 1 : 0) + (secondOrder.get() ? 1 : 0);
            int remainingUnits = inventoryController.getInventory("p1").stream()
                    .mapToInt(Inventory::getStockLeft)
                    .sum();
            System.out.printf("Concurrent order demo: %d order succeeded; %d unit(s) remain.%n",
                    successfulOrders, remainingUnits);
        } finally {
            executor.shutdownNow();
        }
    }

    private static boolean tryCreateOrder(OrderController controller, CountDownLatch start)
            throws InterruptedException {
        start.await();
        try {
            Order order = controller.createOrder(
                    List.of(new OrderItem("p1", 2)), PaymentMethod.CREDIT_CARD);
            System.out.println("Created order " + order.getId());
            return true;
        } catch (InventoryNotSufficientException expectedContention) {
            return false;
        }
    }
}
