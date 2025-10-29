package com.example.delivery.infrastructure.order.jpa;

import com.example.delivery.domain.order.Order;
import com.example.delivery.domain.order.OrderId;
import com.example.delivery.infrastructure.courier.jpa.JpaCourierEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor
public class JpaOrderEntity {

    @Id
    private UUID id;

    private String name;
    private String description;
    private double totalPrice;
    private boolean active;

    @ManyToOne
    @JoinColumn(name = "courier_id")
    private JpaCourierEntity courier;

    public JpaOrderEntity(UUID id, String name, double totalPrice, String description, boolean active) {
        this.id = id;
        this.name = name;
        this.totalPrice = totalPrice;
        this.description = description;
        this.active = active;
    }


    public static JpaOrderEntity fromDomain(Order order) {
        return new JpaOrderEntity(
                order.getId().id(),
                order.getName(),
                order.getTotalPrice(),
                order.getDescription(),
                order.isActive()
        );
    }

    public Order toDomain() {
        return new Order(
                new OrderId(id),
                name,
                description,
                totalPrice,
                active
        );
    }

}
