package com.retailcore.order;

import com.retailcore.common.OrderStatus;
import com.retailcore.common.ResourceNotFoundException;
import com.retailcore.inventory.InventoryService;
import com.retailcore.fulfilment.FulfilmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final FulfilmentService fulfilmentService;

    @Transactional
    public CustomerOrder create(CreateOrderRequest request) {
        CustomerOrder newOrder = new CustomerOrder(
                request.sku(),
                request.quantity());

        newOrder.setFulfilmentChannel(
                request.fulfilmentChannel());

        CustomerOrder order = orderRepository.saveAndFlush(newOrder);
        if (inventoryService.reserve(order.getId(), order.getSku(), order.getQuantity())) {
            order.setStatus(OrderStatus.CONFIRMED);
            fulfilmentService.start(order.getId());
            order.setStatus(OrderStatus.PROCESSING);
        } else
            order.setStatus(OrderStatus.REJECTED);
        return order;
    }

    @Transactional(readOnly = true)
    public CustomerOrder get(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> all() {
        return orderRepository.findAll();
    }

    @Transactional
    public CustomerOrder cancel(Long id) {

        CustomerOrder order = orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: " + id));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return order;
        }

        if (order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.REJECTED) {

            throw new IllegalStateException(
                    "Order cannot be cancelled in current state");
        }

        inventoryService.release(id);

        fulfilmentService.cancel(id);

        order.setStatus(OrderStatus.CANCELLED);

        return order;
    }
}
