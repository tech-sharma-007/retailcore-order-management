package com.retailcore;

import com.retailcore.order.*;
import com.retailcore.inventory.*;
import com.retailcore.common.OrderStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConcurrentCancellationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Test
    void shouldPreventDuplicateInventoryRelease() throws Exception {

        String sku = "CANCEL-" + UUID.randomUUID();

        inventoryRepository.save(new Inventory(sku, 10));

        CustomerOrder order = orderService.create(
                new CreateOrderRequest(sku, 3));

        assertEquals(OrderStatus.PROCESSING, order.getStatus());

        assertEquals(
                7,
                inventoryRepository.findById(sku)
                        .orElseThrow()
                        .getAvailable());

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch start = new CountDownLatch(1);

        try {

            Future<CustomerOrder> first = executor.submit(() -> {
                start.await();
                return orderService.cancel(order.getId());
            });

            Future<CustomerOrder> second = executor.submit(() -> {
                start.await();
                return orderService.cancel(order.getId());
            });

            start.countDown();

            CustomerOrder result1 = first.get(10, TimeUnit.SECONDS);

            CustomerOrder result2 = second.get(10, TimeUnit.SECONDS);

            assertEquals(
                    OrderStatus.CANCELLED,
                    result1.getStatus());

            assertEquals(
                    OrderStatus.CANCELLED,
                    result2.getStatus());

            Inventory inventory = inventoryRepository.findById(sku)
                    .orElseThrow();

            assertEquals(10, inventory.getAvailable());

            assertEquals(
                    OrderStatus.CANCELLED,
                    orderService.get(order.getId()).getStatus());

        } finally {
            executor.shutdownNow();
        }
    }
}
