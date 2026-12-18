package com.retailcore.order;
import jakarta.validation.constraints.*;
public record CreateOrderRequest(@NotBlank String sku,@Min(1) int quantity) {}
