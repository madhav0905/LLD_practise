package org.groww;

import org.groww.controller.InventoryController;
import org.groww.controller.OrderController;
import org.groww.controller.PaymentController;
import org.groww.controller.ProductController;
import org.groww.entity.Inventory;
import org.groww.entity.Order;
import org.groww.entity.OrderItem;
import org.groww.entity.Payment;
import org.groww.entity.Product;
import org.groww.enums.OrderStatus;
import org.groww.enums.PaymentMethod;
import org.groww.enums.PaymentStatus;
import org.groww.exception.InventoryNotSufficientException;
import org.groww.exception.InvalidInputException;
import org.groww.exception.OrderNotFoundException;
import org.groww.exception.PaymentFailedException;
import org.groww.exception.ProductNotFoundException;
import org.groww.repository.InMemoryInventoryRepository;
import org.groww.repository.InMemoryOrderRepository;
import org.groww.repository.InMemoryPaymentRepository;
import org.groww.repository.InMemoryProductRepository;
import org.groww.service.impl.InventoryServiceImpl;
import org.groww.service.impl.OrderServiceImpl;
import org.groww.service.impl.PaymentServiceImpl;
import org.groww.service.impl.ProductServiceImpl;
import org.groww.service.payment.MockPaymentProcessor;
import org.groww.service.payment.PaymentProcessorFactory;
import org.groww.validator.OrderValidator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderManagementMvcTest {
    @Test
    void controllerCreatesRetrievesAndCancelsOrderAcrossMultipleInventoryLocations() {
        Fixture fixture = new Fixture(true);
        fixture.products.addProduct(new Product("p1", "Laptop", "Laptop", new BigDecimal("50.00")));
        fixture.inventory.addInventory(new Inventory("warehouse-a", "p1", 1));
        fixture.inventory.addInventory(new Inventory("warehouse-b", "p1", 2));

        Order order = fixture.orders.createOrder(
                List.of(new OrderItem("p1", 1), new OrderItem("p1", 1)),
                PaymentMethod.CREDIT_CARD);

        assertEquals(new BigDecimal("100.00"), order.getTotalPrice());
        assertEquals(2, fixture.orders.getOrder(order.getId()).orElseThrow().getItems().size());
        assertEquals(1, fixture.inventory.getInventory("p1").stream()
                .mapToInt(Inventory::getStockLeft).sum());
        assertEquals(OrderStatus.CANCELLED, fixture.orders.cancelOrder(order.getId()).getStatus());
        assertEquals(OrderStatus.CANCELLED, fixture.orders.cancelOrder(order.getId()).getStatus());
        assertEquals(3, fixture.inventory.getInventory("p1").stream()
                .mapToInt(Inventory::getStockLeft).sum());
    }

    @Test
    void concurrentOrdersCannotOversellCombinedInventory() throws Exception {
        Fixture fixture = new Fixture(true);
        fixture.products.addProduct(new Product("p1", "Laptop", "Laptop", BigDecimal.TEN));
        fixture.inventory.addInventory(new Inventory("warehouse-a", "p1", 1));
        fixture.inventory.addInventory(new Inventory("warehouse-b", "p1", 1));
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> first = executor.submit(() -> tryOrder(fixture.orders, start));
            Future<Boolean> second = executor.submit(() -> tryOrder(fixture.orders, start));
            start.countDown();

            assertEquals(1, (first.get() ? 1 : 0) + (second.get() ? 1 : 0));
            assertEquals(0, fixture.inventory.getInventory("p1").stream()
                    .mapToInt(Inventory::getStockLeft).sum());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void validatesOrderAndReportsMissingProductsInventoryAndOrders() {
        Fixture fixture = new Fixture(true);
        assertThrows(InvalidInputException.class,
                () -> fixture.orders.createOrder(List.of(), PaymentMethod.UPI));
        assertThrows(InvalidInputException.class,
                () -> fixture.orders.createOrder(List.of(new OrderItem("p1", 0)), PaymentMethod.UPI));
        assertThrows(ProductNotFoundException.class,
                () -> fixture.orders.createOrder(List.of(new OrderItem("unknown", 1)), PaymentMethod.UPI));

        fixture.products.addProduct(new Product("p1", "Laptop", "Laptop", BigDecimal.TEN));
        fixture.inventory.addInventory(new Inventory("warehouse-a", "p1", 1));
        assertThrows(InventoryNotSufficientException.class,
                () -> fixture.orders.createOrder(List.of(new OrderItem("p1", 2)), PaymentMethod.UPI));
        assertThrows(InvalidInputException.class, () -> fixture.orders.cancelOrder(" "));
        assertThrows(OrderNotFoundException.class, () -> fixture.orders.cancelOrder("missing"));
        assertFalse(fixture.orders.getOrder("missing").isPresent());
    }

    @Test
    void productAndInventoryControllersValidateAndUpdateEntities() {
        Fixture fixture = new Fixture(true);
        Product product = new Product("p1", "Laptop", "Laptop", BigDecimal.TEN);
        fixture.products.addProduct(product);
        product.setPrice(new BigDecimal("12.50"));
        fixture.products.editProduct(product);
        assertEquals(new BigDecimal("12.50"), fixture.products.getProduct("p1").orElseThrow().getPrice());
        assertThrows(ProductNotFoundException.class,
                () -> fixture.products.editProduct(new Product("missing", "x", "x", BigDecimal.ONE)));
        assertThrows(InvalidInputException.class,
                () -> fixture.products.addProduct(new Product("", "x", "x", BigDecimal.ONE)));
        assertThrows(InvalidInputException.class,
                () -> fixture.products.addProduct(new Product("bad", "x", "x", new BigDecimal("-1"))));
        assertFalse(fixture.products.getProduct("missing").isPresent());

        Inventory generatedIdInventory = new Inventory(null, "p1", 3);
        fixture.inventory.addInventory(generatedIdInventory);
        assertNotNull(generatedIdInventory.getId());
        generatedIdInventory.setStockLeft(4);
        fixture.inventory.editInventory(generatedIdInventory);
        assertEquals(4, fixture.inventory.getInventory("p1").get(0).getStockLeft());
        assertThrows(InvalidInputException.class,
                () -> fixture.inventory.addInventory(new Inventory("bad", "p1", -1)));
        assertThrows(InvalidInputException.class,
                () -> fixture.inventory.addInventory(new Inventory("bad", " ", 1)));
    }

    @Test
    void paymentControllerProcessesSuccessAndReportsFailureAndInvalidInputs() {
        Fixture fixture = new Fixture(true);
        Payment payment = fixture.payments.addPayment(
                new Payment(null, BigDecimal.TEN, PaymentMethod.UPI, null, null));
        assertNotNull(payment.getId());
        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        assertEquals(PaymentStatus.SUCCESS, fixture.paymentService
                .processPayment(BigDecimal.TEN, PaymentMethod.UPI).getStatus());
        assertEquals(payment, fixture.payments.getPayment(payment.getId()).orElseThrow());
        assertEquals(PaymentStatus.FAILED, fixture.payments
                .editPaymentStatus(payment.getId(), PaymentStatus.FAILED).getStatus());
        assertThrows(InvalidInputException.class, () -> fixture.payments.addPayment(null));
        assertThrows(InvalidInputException.class,
                () -> fixture.payments.editPaymentStatus(payment.getId(), null));
        assertThrows(InvalidInputException.class,
                () -> fixture.payments.editPaymentStatus("missing", PaymentStatus.SUCCESS));
        assertFalse(fixture.payments.getPayment("missing").isPresent());
        assertThrows(InvalidInputException.class,
                () -> fixture.paymentService.processPayment(BigDecimal.ZERO, PaymentMethod.UPI));
        assertThrows(InvalidInputException.class,
                () -> fixture.paymentService.processPayment(BigDecimal.ONE, null));

        Fixture declined = new Fixture(false);
        assertThrows(PaymentFailedException.class,
                () -> declined.paymentService.processPayment(BigDecimal.ONE, PaymentMethod.UPI));
        assertFalse(new MockPaymentProcessor(() -> false).process(BigDecimal.ONE));
        assertTrue(new MockPaymentProcessor(() -> true).process(BigDecimal.ONE));
        assertFalse(new MockPaymentProcessor(() -> true).process(BigDecimal.ZERO));
        assertFalse(new MockPaymentProcessor(() -> true).process(null));
        assertTrue(new PaymentProcessorFactory().getProcessor(PaymentMethod.DEBIT_CARD) != null);
    }

    @Test
    void validatorsAndDependencyInjectionFailuresAreExplicit() {
        Fixture fixture = new Fixture(true);
        assertThrows(InvalidInputException.class, () -> fixture.products.addProduct(null));
        assertThrows(InvalidInputException.class,
                () -> fixture.products.addProduct(new Product("p", " ", "title", BigDecimal.ONE)));
        assertThrows(InvalidInputException.class,
                () -> fixture.products.addProduct(new Product("p", "name", "title", null)));
        assertThrows(InvalidInputException.class,
                () -> fixture.inventory.addInventory(null));
        assertThrows(InvalidInputException.class,
                () -> fixture.inventory.addInventory(new Inventory("i", null, 1)));
        assertThrows(InvalidInputException.class,
                () -> fixture.payments.addPayment(new Payment(null, null, PaymentMethod.UPI, null, null)));
        assertThrows(InvalidInputException.class,
                () -> new OrderValidator().validateCancel(null));

        PaymentServiceImpl missingProcessor = new PaymentServiceImpl(
                new InMemoryPaymentRepository(), new PaymentProcessorFactory(java.util.Map.of()));
        assertThrows(InvalidInputException.class,
                () -> missingProcessor.processPayment(BigDecimal.ONE, PaymentMethod.CREDIT_CARD));
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentProcessorFactory(java.util.Map.of()).getProcessor(PaymentMethod.UPI));
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentProcessorFactory().getProcessor(null));
    }

    private static boolean tryOrder(OrderController controller, CountDownLatch start) throws InterruptedException {
        start.await();
        try {
            controller.createOrder(List.of(new OrderItem("p1", 2)), PaymentMethod.CREDIT_CARD);
            return true;
        } catch (InventoryNotSufficientException expectedContention) {
            return false;
        }
    }

    private static class Fixture {
        private final InMemoryProductRepository productRepository = new InMemoryProductRepository();
        private final InMemoryInventoryRepository inventoryRepository = new InMemoryInventoryRepository();
        private final ProductController products = new ProductController(new ProductServiceImpl(productRepository));
        private final InventoryController inventory =
                new InventoryController(new InventoryServiceImpl(inventoryRepository));
        private final PaymentServiceImpl paymentService;
        private final PaymentController payments;
        private final OrderController orders;

        private Fixture(boolean paymentSucceeds) {
            InMemoryPaymentRepository paymentRepository = new InMemoryPaymentRepository();
            paymentService = new PaymentServiceImpl(
                    paymentRepository,
                    new PaymentProcessorFactory(new MockPaymentProcessor(() -> paymentSucceeds)));
            payments = new PaymentController(paymentService);
            orders = new OrderController(new OrderServiceImpl(
                    new InMemoryOrderRepository(),
                    productRepository,
                    inventoryRepository,
                    paymentService,
                    new OrderValidator()));
        }
    }
}
