package com.retailcore.fulfilment;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Fulfilment {

    @Id
    private Long orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FulfilmentStatus status;

    @Enumerated(EnumType.STRING)
    @Column
    private FulfilmentChannel channel;

    public Fulfilment(Long orderId, FulfilmentStatus status) {
        this(orderId, status, FulfilmentChannel.HOME_DELIVERY);
    }
}