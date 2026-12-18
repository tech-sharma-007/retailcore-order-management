package com.retailcore;

import com.retailcore.inventory.Inventory;
import com.retailcore.inventory.InventoryRepository;
import com.retailcore.inventory.InventoryService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class InventoryConcurrencyTest {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private InventoryService inventoryService;

    @Test
    void shouldPreventOverselling() throws Exception {

        String sku = "TEST-" + UUID.randomUUID();

        Long orderId1 = UUID.randomUUID().getMostSignificantBits()
                & Long.MAX_VALUE;

        Long orderId2 = UUID.randomUUID().getMostSignificantBits()
                & Long.MAX_VALUE;

        inventoryRepository.save(new Inventory(sku, 5));

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch start = new CountDownLatch(1);

        try {

            Future<Boolean> first = executor.submit(() -> {
                start.await();

                return inventoryService.reserve(
                        orderId1,
                        sku,
                        4);
            });

            Future<Boolean> second = executor.submit(() -> {
                start.await();

                return inventoryService.reserve(
                        orderId2,
                        sku,
                        4);
            });

            start.countDown();

            boolean result1 = first.get(10, TimeUnit.SECONDS);

            boolean result2 = second.get(10, TimeUnit.SECONDS);

            assertEquals(
                    1,
                    (result1 ? 1 : 0) + (result2 ? 1 : 0));

            Inventory inventory = inventoryRepository.findById(sku)
                    .orElseThrow();

            assertEquals(
                    1,
                    inventory.getAvailable());

        } finally {

            executor.shutdownNow();

        }
    }

    @Test
    void shouldNotReleaseInventoryTwice() {

        String sku = "RELEASE-" + UUID.randomUUID();
        Long orderId = System.nanoTime();

        inventoryRepository.save(new Inventory(sku, 10));

        boolean reserved = inventoryService.reserve(
                orderId, sku, 3);

        assertTrue(reserved);

        Inventory afterReservation = inventoryRepository.findById(sku).orElseThrow();

        assertEquals(7, afterReservation.getAvailable());

        inventoryService.release(orderId);

        Inventory afterFirstRelease = inventoryRepository.findById(sku).orElseThrow();

        assertEquals(10, afterFirstRelease.getAvailable());

        inventoryService.release(orderId);

        Inventory afterSecondRelease = inventoryRepository.findById(sku).orElseThrow();

        assertEquals(10, afterSecondRelease.getAvailable());
    }
}