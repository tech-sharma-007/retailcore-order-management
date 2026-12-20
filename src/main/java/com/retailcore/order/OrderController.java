package com.retailcore.order;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder create(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(request);
    }

    @GetMapping("/{id}")
    public CustomerOrder get(@PathVariable Long id) {
        return orderService.get(id);
    }

    @GetMapping
    public List<CustomerOrder> all() {
        return orderService.all();
    }

    @PostMapping("/{id}/cancel")
    public CustomerOrder cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }
}
