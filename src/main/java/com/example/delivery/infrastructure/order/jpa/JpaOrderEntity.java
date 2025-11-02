package com.example.delivery.infrastructure.order.jpa;

import com.example.delivery.domain.order.Order;
import com.example.delivery.domain.order.OrderId;
import com.example.delivery.infrastructure.courier.jpa.JpaCourierEntity;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "orders")
public class JpaOrderEntity {

    @Id
    private UUID id;

    private String name;
    private String description;
    private double totalPrice;
    private boolean active;
    private boolean pickedUp;
    private boolean completed;

    @ManyToOne
    @JoinColumn(name = "courier_id")
    private JpaCourierEntity courier;

    protected JpaOrderEntity() {}

    public JpaOrderEntity(UUID id, String name, double totalPrice, String description,
                          boolean active, boolean pickedUp, boolean completed) {
        this.id = id;
        this.name = name;
        this.totalPrice = totalPrice;
        this.description = description;
        this.active = active;
        this.pickedUp = pickedUp;
        this.completed = completed;
    }

    public static JpaOrderEntity fromDomain(Order order) {
        return new JpaOrderEntity(
                order.getId().id(),
                order.getName(),
                order.getTotalPrice(),
                order.getDescription(),
                order.isActive(),
                order.isPickedUp(),
                order.isCompleted()
        );
    }

    public Order toDomain() {
        Order domainOrder = new Order(
                new OrderId(id),
                name,
                description,
                totalPrice,
                active
        );

        if (pickedUp && active) {
            domainOrder.markPickedUp();
        }
        if (completed) {
            domainOrder.markCompleted();
        }

        return domainOrder;
    }



    public void setCourier(JpaCourierEntity courier) { this.courier = courier; }
    public void markPickedUp() { this.pickedUp = true; }
    public void markCompleted() { this.completed = true; }
}
