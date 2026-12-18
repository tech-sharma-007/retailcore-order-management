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
class FulfilmentChannelIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private FulfilmentRepository fulfilmentRepository;

    @Test
    void shouldAssignMarketplaceChannel() {

        String sku = "MARKET-" + UUID.randomUUID();

        inventoryRepository.save(
                new Inventory(sku, 10));

        CustomerOrder order = orderService.create(
                new CreateOrderRequest(
                        sku,
                        2,
                        FulfilmentChannel.MARKETPLACE));

        assertEquals(
                OrderStatus.PROCESSING,
                order.getStatus());

        assertEquals(
                FulfilmentChannel.MARKETPLACE,
                order.getFulfilmentChannel());

        Fulfilment fulfilment = fulfilmentRepository.findById(order.getId())
                .orElseThrow();

        assertEquals(
                FulfilmentChannel.MARKETPLACE,
                fulfilment.getChannel());
    }

    @Test
    void shouldAssignClickAndCollectChannel() {

        String sku = "COLLECT-" + UUID.randomUUID();

        inventoryRepository.save(
                new Inventory(sku, 10));

        CustomerOrder order = orderService.create(
                new CreateOrderRequest(
                        sku,
                        2,
                        FulfilmentChannel.CLICK_AND_COLLECT));

        Fulfilment fulfilment = fulfilmentRepository.findById(order.getId())
                .orElseThrow();

        assertEquals(
                FulfilmentChannel.CLICK_AND_COLLECT,
                fulfilment.getChannel());
    }

    @Test
    void shouldUseDefaultHomeDeliveryChannel() {

        String sku = "HOME-" + UUID.randomUUID();

        inventoryRepository.save(
                new Inventory(sku, 10));

        CustomerOrder order = orderService.create(
                new CreateOrderRequest(sku, 2));

        Fulfilment fulfilment = fulfilmentRepository.findById(order.getId())
                .orElseThrow();

        assertEquals(
                FulfilmentChannel.HOME_DELIVERY,
                fulfilment.getChannel());
    }
}