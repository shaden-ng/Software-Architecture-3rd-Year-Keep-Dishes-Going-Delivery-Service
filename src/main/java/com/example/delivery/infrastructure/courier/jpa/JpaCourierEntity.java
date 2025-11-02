package com.example.delivery.infrastructure.courier.jpa;

import com.example.delivery.domain.Payout;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.infrastructure.order.jpa.JpaOrderEntity;
import com.example.delivery.infrastructure.payout.jpa.JpaPayoutEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "couriers")
public class JpaCourierEntity {

    @Id
    private UUID id;

    private String name;
    private BigDecimal totalPayouts = BigDecimal.ZERO;

    @OneToMany(mappedBy = "courier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JpaPayoutEntity> payoutHistory = new ArrayList<>();

    @OneToOne
    @JoinColumn(name = "active_order_id")
    private JpaOrderEntity activeOrder;

    protected JpaCourierEntity() {}

    public JpaCourierEntity(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public static JpaCourierEntity fromDomain(Courier courier) {
        JpaCourierEntity entity = new JpaCourierEntity(courier.getId().id(), courier.getName());
        entity.totalPayouts = courier.getTotalPayouts();

        if (courier.getPayoutHistory() != null) {
            for (var payout : courier.getPayoutHistory()) {
                entity.payoutHistory.add(JpaPayoutEntity.fromDomain(payout, entity));
            }
        }

        entity.activeOrder = courier.getActiveOrder() != null
                ? JpaOrderEntity.fromDomain(courier.getActiveOrder())
                : null;

        return entity;
    }

    public Courier toDomain() {
        List<Payout> domainPayouts = new ArrayList<>();
        Courier domainCourier = new Courier(
                new CourierId(id),
                name,
                totalPayouts,
                domainPayouts,
                activeOrder != null ? activeOrder.toDomain() : null
        );

        for (JpaPayoutEntity payoutEntity : payoutHistory) {
            domainPayouts.add(payoutEntity.toDomain(domainCourier));
        }

        return domainCourier;
    }

    // JPA helper
    public void setActiveOrder(JpaOrderEntity activeOrder) { this.activeOrder = activeOrder; }
}
