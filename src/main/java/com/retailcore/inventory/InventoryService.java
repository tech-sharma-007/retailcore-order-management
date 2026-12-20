package com.retailcore.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.retailcore.common.ResourceNotFoundException;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public boolean reserve(Long orderId, String sku, int quantity) {
        if (reservationRepository.existsById(orderId))
            return true;
        var stock = inventoryRepository.lockBySku(sku);
        if (stock.isEmpty() || stock.get().getAvailable() < quantity)
            return false;
        stock.get().setAvailable(stock.get().getAvailable() - quantity);
        reservationRepository.save(new Reservation(orderId, sku, quantity));
        return true;
    }

    @Transactional
    public void release(Long orderId) {
        var found = reservationRepository.findById(orderId);
        if (found.isEmpty() || found.get().isReleased())
            return;
        var r = found.get();
        var stock = inventoryRepository.lockBySku(r.getSku()).orElseThrow();
        stock.setAvailable(stock.getAvailable() + r.getQuantity());
        r.setReleased(true);
    }

    @Transactional
    public Inventory adjustStock(String sku, int quantity) {

        Inventory stock = inventoryRepository.lockBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "SKU not found: " + sku));

        long updatedQuantity = (long) stock.getAvailable() + quantity;

        if (updatedQuantity < 0) {
            throw new IllegalStateException(
                    "Insufficient available inventory");
        }

        if (updatedQuantity > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Inventory quantity exceeds allowed limit");
        }

        stock.setAvailable((int) updatedQuantity);

        return stock;
    }

}
