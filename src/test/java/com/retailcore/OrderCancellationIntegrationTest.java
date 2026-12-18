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
class OrderCancellationIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private FulfilmentRepository fulfilmentRepository;

    @Test
    void shouldCancelOrderAndRestoreInventory() {

        // Step 1: Create inventory
        String sku = "CANCEL-TEST-" + UUID.randomUUID();

        inventoryRepository.save(
                new Inventory(sku, 10));

        // Step 2: Create order
        CustomerOrder order = orderService.create(
                new CreateOrderRequest(sku, 3));

        Long orderId = order.getId();

        // Step 3: Verify order processing
        assertEquals(
                OrderStatus.PROCESSING,
                order.getStatus());

        // Step 4: Verify inventory reservation
        assertEquals(
                7,
                inventoryRepository.findById(sku)
                        .orElseThrow()
                        .getAvailable());

        // Step 5: Cancel order
        CustomerOrder cancelled = orderService.cancel(orderId);

        assertEquals(
                OrderStatus.CANCELLED,
                cancelled.getStatus());

        // Step 6: Verify inventory restoration
        assertEquals(
                10,
                inventoryRepository.findById(sku)
                        .orElseThrow()
                        .getAvailable());

        // Step 7: Verify fulfilment cancellation
        assertEquals(
                FulfilmentStatus.CANCELLED,
                fulfilmentRepository.findById(orderId)
                        .orElseThrow()
                        .getStatus());

        // Step 8: Cancel again
        orderService.cancel(orderId);

        // Step 9: Verify inventory remains unchanged
        assertEquals(
                10,
                inventoryRepository.findById(sku)
                        .orElseThrow()
                        .getAvailable());

        // Step 10: Verify persisted order status
        assertEquals(
                OrderStatus.CANCELLED,
                orderService.get(orderId).getStatus());
    }
}