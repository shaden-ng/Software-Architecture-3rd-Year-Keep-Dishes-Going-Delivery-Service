package com.example.delivery.infrastructure.payout.jpa;

import com.example.delivery.domain.Payout;
import com.example.delivery.domain.PayoutId;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.infrastructure.courier.jpa.JpaCourierEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payouts")
public class JpaPayoutEntity {

    @Id
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "courier_id")
    private JpaCourierEntity courier;

    private BigDecimal baseFee;
    private int durationMinutes;
    private BigDecimal amount;
    private LocalDateTime payoutTime;

    public JpaPayoutEntity(UUID id, JpaCourierEntity courier, BigDecimal baseFee,
                           int durationMinutes, BigDecimal amount, LocalDateTime payoutTime) {
        this.id = id;
        this.courier = courier;
        this.baseFee = baseFee;
        this.durationMinutes = durationMinutes;
        this.amount = amount;
        this.payoutTime = payoutTime;
    }

    protected JpaPayoutEntity() {
    }

    public static JpaPayoutEntity fromDomain(Payout payout, JpaCourierEntity courierEntity) {
        return new JpaPayoutEntity(
                payout.getPayoutId().id(),
                courierEntity,
                payout.getBaseFee(),
                payout.getDurationMinutes(),
                payout.getAmount(),
                payout.getPayoutTime()
        );
    }

    public Payout toDomain(Courier courier) {
        return new Payout(
                new PayoutId(id),
                courier,
                durationMinutes
        );
    }
}
