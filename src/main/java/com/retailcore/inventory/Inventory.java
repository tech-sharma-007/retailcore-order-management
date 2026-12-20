package com.retailcore.inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Inventory {
    @Id
    private String sku;
    private int available;
    @Version
    private long version;

    public Inventory(String sku, int available) {
        this.sku = sku;
        this.available = available;
    }
}
