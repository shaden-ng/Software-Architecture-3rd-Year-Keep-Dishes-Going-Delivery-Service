package com.example.delivery.domain.order;

import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Getter
public class Order {

    private final OrderId id;
    private final String name;
    private final String description;
    private final double totalPrice;
    private boolean active;

    private LocalDateTime assignedTime;
    private LocalDateTime completedTime;
    private boolean pickedUp;
    public boolean isCompleted() {
        return completedTime != null;
    }
    public void markPickedUp() {
        if (!active) throw new IllegalStateException("Order not active");
        this.pickedUp = true;
    }

    public boolean isPickedUp() {
        return pickedUp;
    }

    public Order(OrderId id, String name, String description, double totalPrice) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.totalPrice = totalPrice;
        this.active = true;
        this.assignedTime = null;
        this.completedTime = null;
    }

    public Order(OrderId id, String name, String description, double totalPrice, boolean active) {
        this(id, name, description, totalPrice);
        this.active = active;
    }

    public void markAssigned() {
        this.assignedTime = LocalDateTime.now();
        this.active = true;
    }

    public void markCompleted() {
        this.completedTime = LocalDateTime.now();
        this.active = false;
    }

    public void markCancelled() {
        this.pickedUp = false;
        this.completedTime = null;
        this.assignedTime = null;
        this.active = true;
    }


    public long getDurationMinutes() {
        if (assignedTime == null || completedTime == null) return 0;
        return Duration.between(assignedTime, completedTime).toMinutes();
    }

    public boolean isActive() {
        return active;
    }
}
