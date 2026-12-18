package com.retailcore;

import com.retailcore.order.*;
import com.retailcore.inventory.*;
import com.retailcore.fulfilment.*;
import com.retailcore.common.OrderStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OrderLifecycleIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private FulfilmentService fulfilmentService;

    @Autowired
    private FulfilmentRepository fulfilmentRepository;

    @Test
    void shouldCompleteOrderLifecycle() {

        // Step 1: Create inventory
        String sku = "LIFECYCLE-" + UUID.randomUUID();

        inventoryRepository.save(
                new Inventory(sku, 10));

        // Step 2: Create order
        CustomerOrder order = orderService.create(
                new CreateOrderRequest(sku, 2));

        Long orderId = order.getId();

        // Step 3: Verify order processing
        assertEquals(
                OrderStatus.PROCESSING,
                order.getStatus());

        // Step 4: Verify inventory deduction
        assertEquals(
                8,
                inventoryRepository.findById(sku)
                        .orElseThrow()
                        .getAvailable());

        // Step 5: Ship order
        Fulfilment shipped = fulfilmentService.ship(orderId);

        assertEquals(
                FulfilmentStatus.SHIPPED,
                shipped.getStatus());

        assertEquals(
                OrderStatus.SHIPPED,
                orderService.get(orderId).getStatus());

        // Step 6: Deliver order
        Fulfilment delivered = fulfilmentService.deliver(orderId);

        assertEquals(
                FulfilmentStatus.DELIVERED,
                delivered.getStatus());

        assertEquals(
                OrderStatus.DELIVERED,
                orderService.get(orderId).getStatus());

        // Step 7: Verify inventory remains unchanged
        assertEquals(
                8,
                inventoryRepository.findById(sku)
                        .orElseThrow()
                        .getAvailable());

        // Step 8: Verify persisted fulfilment
        assertEquals(
                FulfilmentStatus.DELIVERED,
                fulfilmentRepository.findById(orderId)
                        .orElseThrow()
                        .getStatus());
    }
}