package com.example.delivery.domain.order;

import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;


@Entity
@Getter
public class Order {

    private final OrderId id;
    private final String name;
    private final String description;
    private final double totalPrice;
    private final boolean active;

    public Order(OrderId id, String name, String description, double totalPrice, boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.totalPrice = totalPrice;
        this.active = active;
    }

    public Order(OrderId id, String name, String description, double totalPrice) {
        this(id, name, description, totalPrice, true);
    }

    public boolean isActive() {
        return active;
    }
}
