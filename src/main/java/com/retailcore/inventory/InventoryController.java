package com.retailcore.inventory;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import com.retailcore.common.ResourceNotFoundException;

import java.util.List;


@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryRepository inventoryRepository;
    private final InventoryService inventoryService;

    @PostMapping
    public Inventory create(@RequestBody Inventory input) {

        if (input.getSku() == null || input.getSku().isBlank()) {
            throw new IllegalArgumentException(
                    "SKU cannot be blank");
        }

        if (input.getAvailable() < 0) {
            throw new IllegalArgumentException(
                    "Stock cannot be negative");
        }

        if (inventoryRepository.existsById(input.getSku())) {
            throw new IllegalStateException(
                    "Inventory already exists for SKU: "
                            + input.getSku());
        }

        return inventoryRepository.save(
                new Inventory(
                        input.getSku(),
                        input.getAvailable()));
    }

    @GetMapping
    public List<Inventory> all() {
        return inventoryRepository.findAll();
    }

    @GetMapping("/{sku}")
    public Inventory get(@PathVariable String sku) {

        return inventoryRepository.findById(sku)
                .orElseThrow(() -> new ResourceNotFoundException("SKU not found: " + sku));
    }

    @PutMapping("/{sku}/adjust")
    public Inventory adjustStock(
            @PathVariable String sku,
            @RequestParam int quantity) {

        return inventoryService.adjustStock(sku, quantity);
    }
}