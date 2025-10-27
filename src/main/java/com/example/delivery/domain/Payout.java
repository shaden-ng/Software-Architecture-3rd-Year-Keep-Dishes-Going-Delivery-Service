package com.example.delivery.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@AllArgsConstructor
public class Payout {
    @Id
    private PayoutId payoutId;

    @ManyToOne
    @JoinColumn(name = "courier_id")
    private Courier courier;

    private BigDecimal baseFee;
    private int durationMinutes;
    private BigDecimal amount;
    private LocalDateTime payoutTime;


    public Payout(PayoutId payoutId, Courier courier, int durationMinutes) {
        Assert.notNull(payoutId, "PayoutId must not be null");
        Assert.notNull(courier, "Courier must not be null");
        Assert.isTrue(durationMinutes >= 5 && durationMinutes <= 30,
                "Duration must be between 5 and 30 minutes");

        this.payoutId = payoutId;
        this.courier = courier;
        this.baseFee = BigDecimal.valueOf(3.00);
        this.durationMinutes = roundUpToNearestMinute(durationMinutes);
        this.amount = calculateAmount();
        this.payoutTime = LocalDateTime.now();
    }

    private int roundUpToNearestMinute(int duration) {
        return (int) Math.ceil(duration);
    }

    private BigDecimal calculateAmount() {
        BigDecimal timeRate = BigDecimal.valueOf(0.25);
        BigDecimal durationFee = timeRate.multiply(BigDecimal.valueOf(durationMinutes));
        return baseFee.add(durationFee).setScale(2, RoundingMode.HALF_UP);
    }
}

