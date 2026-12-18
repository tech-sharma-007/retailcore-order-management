package com.retailcore.fulfilment;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fulfilments")
@RequiredArgsConstructor
public class FulfilmentController {

    private final FulfilmentRepository repository;
    private final FulfilmentService service;

    @GetMapping
    public List<Fulfilment> all() {
        return repository.findAll();
    }

    @PostMapping("/{orderId}/ship")
    public Fulfilment ship(@PathVariable Long orderId) {
        return service.ship(orderId);
    }

    @PostMapping("/{orderId}/deliver")
    public Fulfilment deliver(@PathVariable Long orderId) {
        return service.deliver(orderId);
    }
}