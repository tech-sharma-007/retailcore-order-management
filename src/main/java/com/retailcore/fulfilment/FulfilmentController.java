package com.retailcore.fulfilment;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fulfilments")
@RequiredArgsConstructor
public class FulfilmentController {

    private final FulfilmentRepository fulfilmentRepository;
    private final FulfilmentService fulfilmentService;

    @GetMapping
    public List<Fulfilment> all() {
        return fulfilmentRepository.findAll();
    }

    @PostMapping("/{orderId}/ship")
    public Fulfilment ship(@PathVariable Long orderId) {
        return fulfilmentService.ship(orderId);
    }

    @PostMapping("/{orderId}/deliver")
    public Fulfilment deliver(@PathVariable Long orderId) {
        return fulfilmentService.deliver(orderId);
    }
}