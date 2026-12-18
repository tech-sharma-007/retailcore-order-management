package com.retailcore.fulfilment;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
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
        this.orderId = orderId;
        this.status = status;
    }

    public Fulfilment(
            Long orderId,
            FulfilmentStatus status,
            FulfilmentChannel channel) {

        this.orderId = orderId;
        this.status = status;
        this.channel = channel;
    }
}