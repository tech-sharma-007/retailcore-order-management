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

    public Fulfilment(Long orderId, FulfilmentStatus status) {
        this.orderId = orderId;
        this.status = status;
    }
}