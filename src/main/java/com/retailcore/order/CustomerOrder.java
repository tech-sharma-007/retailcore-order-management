package com.retailcore.order;

import com.retailcore.common.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.retailcore.fulfilment.FulfilmentChannel;

@Entity
@Table(name = "customer_orders")
@Getter
@Setter
@NoArgsConstructor
public class CustomerOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String sku;
    private int quantity;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column
    private FulfilmentChannel fulfilmentChannel = FulfilmentChannel.HOME_DELIVERY;

    public CustomerOrder(String sku, int quantity) {
        this.sku = sku;
        this.quantity = quantity;
    }
}
