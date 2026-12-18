package com.retailcore;

import com.retailcore.order.*;
import com.retailcore.inventory.InventoryService;
import com.retailcore.fulfilment.FulfilmentService;
import com.retailcore.common.OrderStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import java.util.Optional;

class OrderServiceTest {
    @Test
    void rejectsOrderWithoutStock() {
        var repo = mock(OrderRepository.class);
        var inventory = mock(InventoryService.class);
        var fulfilment = mock(FulfilmentService.class);
        when(repo.saveAndFlush(any(CustomerOrder.class))).thenAnswer(i -> i.getArgument(0));
        var service = new OrderService(repo, inventory, fulfilment);
        assertEquals(OrderStatus.REJECTED, service.create(new CreateOrderRequest("SKU-1", 2)).getStatus());
        verifyNoInteractions(fulfilment);
    }

    @Test
    void shouldCreateOrderSuccessfullyWhenStockAvailable() {

        // Arrange
        OrderRepository orderRepository = mock(OrderRepository.class);
        InventoryService inventoryService = mock(InventoryService.class);
        FulfilmentService fulfilmentService = mock(FulfilmentService.class);

        OrderService orderService = new OrderService(
                orderRepository,
                inventoryService,
                fulfilmentService);

        CreateOrderRequest request = new CreateOrderRequest("LAPTOP001", 2);

        when(orderRepository.saveAndFlush(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(inventoryService.reserve(
                any(),
                eq("LAPTOP001"),
                eq(2))).thenReturn(true);

        // Act
        CustomerOrder result = orderService.create(request);

        // Assert
        assertNotNull(result);

        assertEquals("LAPTOP001", result.getSku());

        assertEquals(2, result.getQuantity());

        assertEquals(OrderStatus.PROCESSING, result.getStatus());

        verify(inventoryService, times(1))
                .reserve(any(), eq("LAPTOP001"), eq(2));

        verify(fulfilmentService, times(1))
                .start(any());
    }

    @Test
    void shouldCancelOrderAndReleaseInventory() {

        // Arrange
        OrderRepository orderRepository = mock(OrderRepository.class);
        InventoryService inventoryService = mock(InventoryService.class);
        FulfilmentService fulfilmentService = mock(FulfilmentService.class);

        OrderService orderService = new OrderService(
                orderRepository,
                inventoryService,
                fulfilmentService);

        CustomerOrder order = new CustomerOrder("LAPTOP001", 2);
        order.setId(1L);
        order.setStatus(OrderStatus.PROCESSING);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        // Act
        CustomerOrder result = orderService.cancel(1L);

        // Assert
        assertEquals(OrderStatus.CANCELLED, result.getStatus());

        verify(inventoryService, times(1))
                .release(1L);

        verify(fulfilmentService, times(1))
                .cancel(1L);
    }

    @Test
    void shouldNotReleaseInventoryForAlreadyCancelledOrder() {

        // Arrange
        OrderRepository orderRepository = mock(OrderRepository.class);
        InventoryService inventoryService = mock(InventoryService.class);
        FulfilmentService fulfilmentService = mock(FulfilmentService.class);

        OrderService orderService = new OrderService(
                orderRepository,
                inventoryService,
                fulfilmentService);

        CustomerOrder order = new CustomerOrder("LAPTOP001", 2);
        order.setId(1L);
        order.setStatus(OrderStatus.CANCELLED);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        // Act
        CustomerOrder result = orderService.cancel(1L);

        // Assert
        assertEquals(OrderStatus.CANCELLED, result.getStatus());

        verify(inventoryService, never()).release(anyLong());

        verify(fulfilmentService, never()).cancel(anyLong());
    }

    @Test
    void shouldNotCancelShippedOrder() {

        // Arrange
        OrderRepository orderRepository = mock(OrderRepository.class);
        InventoryService inventoryService = mock(InventoryService.class);
        FulfilmentService fulfilmentService = mock(FulfilmentService.class);

        OrderService orderService = new OrderService(
                orderRepository,
                inventoryService,
                fulfilmentService);

        CustomerOrder order = new CustomerOrder("LAPTOP001", 2);
        order.setId(1L);
        order.setStatus(OrderStatus.SHIPPED);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        // Act and Assert
        assertThrows(
                IllegalStateException.class,
                () -> orderService.cancel(1L));

        assertEquals(OrderStatus.SHIPPED, order.getStatus());

        verify(inventoryService, never()).release(anyLong());

        verify(fulfilmentService, never()).cancel(anyLong());
    }

    @Test
    void shouldNotCancelDeliveredOrder() {

        OrderRepository orderRepository = mock(OrderRepository.class);
        InventoryService inventoryService = mock(InventoryService.class);
        FulfilmentService fulfilmentService = mock(FulfilmentService.class);

        OrderService orderService = new OrderService(
                orderRepository,
                inventoryService,
                fulfilmentService);

        CustomerOrder order = new CustomerOrder("LAPTOP001", 2);
        order.setId(1L);
        order.setStatus(OrderStatus.DELIVERED);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalStateException.class,
                () -> orderService.cancel(1L));

        assertEquals(OrderStatus.DELIVERED, order.getStatus());

        verify(inventoryService, never()).release(anyLong());
        verify(fulfilmentService, never()).cancel(anyLong());
    }

    @Test
    void shouldNotCancelRejectedOrder() {

        OrderRepository orderRepository = mock(OrderRepository.class);
        InventoryService inventoryService = mock(InventoryService.class);
        FulfilmentService fulfilmentService = mock(FulfilmentService.class);

        OrderService orderService = new OrderService(
                orderRepository,
                inventoryService,
                fulfilmentService);

        CustomerOrder order = new CustomerOrder("LAPTOP001", 2);
        order.setId(1L);
        order.setStatus(OrderStatus.REJECTED);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalStateException.class,
                () -> orderService.cancel(1L));

        assertEquals(OrderStatus.REJECTED, order.getStatus());

        verify(inventoryService, never()).release(anyLong());
        verify(fulfilmentService, never()).cancel(anyLong());
    }
}
