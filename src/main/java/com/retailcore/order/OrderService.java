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
    private final OrderRepository repository;
    private final InventoryService inventory;
    private final FulfilmentService fulfilment;

    @Transactional
    public CustomerOrder create(CreateOrderRequest request) {
        CustomerOrder newOrder = new CustomerOrder(
                request.sku(),
                request.quantity());

        newOrder.setFulfilmentChannel(
                request.fulfilmentChannel());

        CustomerOrder order = repository.saveAndFlush(newOrder);
        if (inventory.reserve(order.getId(), order.getSku(), order.getQuantity())) {
            order.setStatus(OrderStatus.CONFIRMED);
            fulfilment.start(order.getId());
            order.setStatus(OrderStatus.PROCESSING);
        } else
            order.setStatus(OrderStatus.REJECTED);
        return order;
    }

    @Transactional(readOnly = true)
    public CustomerOrder get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> all() {
        return repository.findAll();
    }

    @Transactional
    public CustomerOrder cancel(Long id) {

        CustomerOrder order = repository.findByIdForUpdate(id)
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

        inventory.release(id);

        fulfilment.cancel(id);

        order.setStatus(OrderStatus.CANCELLED);

        return order;
    }
}
