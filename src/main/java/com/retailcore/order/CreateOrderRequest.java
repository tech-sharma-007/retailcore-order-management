package com.retailcore.order;

import com.retailcore.fulfilment.FulfilmentChannel;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(

        @NotBlank String sku,

        @Min(1) int quantity,

        FulfilmentChannel fulfilmentChannel

) {

    public CreateOrderRequest(String sku, int quantity) {
        this(sku, quantity, FulfilmentChannel.HOME_DELIVERY);
    }

    public CreateOrderRequest {

        if (fulfilmentChannel == null) {
            fulfilmentChannel = FulfilmentChannel.HOME_DELIVERY;
        }
    }
}