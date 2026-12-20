package com.retailcore.fulfilment;

import com.retailcore.common.OrderStatus;
import com.retailcore.order.CustomerOrder;
import com.retailcore.order.OrderRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.retailcore.common.ResourceNotFoundException;


@Service
@RequiredArgsConstructor
public class FulfilmentService {

    private final FulfilmentRepository fulfilmentRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public void start(Long orderId) {

        if (fulfilmentRepository.existsById(orderId)) {
            return;
        }

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: " + orderId));

        FulfilmentChannel channel = order.getFulfilmentChannel();

        if (channel == null) {
            channel = FulfilmentChannel.HOME_DELIVERY;
        }

        fulfilmentRepository.save(
                new Fulfilment(
                        orderId,
                        FulfilmentStatus.PROCESSING,
                        channel));
    }

    @Transactional
    public void cancel(Long orderId) {

        fulfilmentRepository.findById(orderId)
                .ifPresent(fulfilment -> fulfilment.setStatus(
                        FulfilmentStatus.CANCELLED));
    }

    @Transactional
    public Fulfilment ship(Long orderId) {

        CustomerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found"));

        Fulfilment fulfilment = fulfilmentRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fulfilment not found"));

        if (fulfilment.getStatus() != FulfilmentStatus.PROCESSING
                || order.getStatus() != OrderStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Only processing orders can be shipped");
        }

        fulfilment.setStatus(FulfilmentStatus.SHIPPED);
        order.setStatus(OrderStatus.SHIPPED);

        return fulfilment;
    }

    @Transactional
    public Fulfilment deliver(Long orderId) {

        CustomerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found"));

        Fulfilment fulfilment = fulfilmentRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fulfilment not found"));

        if (fulfilment.getStatus() != FulfilmentStatus.SHIPPED
                || order.getStatus() != OrderStatus.SHIPPED) {
            throw new IllegalStateException(
                    "Only shipped orders can be delivered");
        }

        fulfilment.setStatus(FulfilmentStatus.DELIVERED);
        order.setStatus(OrderStatus.DELIVERED);

        return fulfilment;
    }
}