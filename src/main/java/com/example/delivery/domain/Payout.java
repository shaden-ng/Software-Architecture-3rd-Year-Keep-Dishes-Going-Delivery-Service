package com.example.delivery.domain;

import com.example.delivery.domain.courier.Courier;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
public class Payout {

    private final PayoutId payoutId;
    private final Courier courier;
    private final BigDecimal baseFee;
    private final int durationMinutes;
    private final BigDecimal amount;
    private final LocalDateTime payoutTime;

    public Payout(PayoutId payoutId, Courier courier, int durationMinutes) {
        Assert.notNull(payoutId, "PayoutId must not be null");
        Assert.notNull(courier, "Courier must not be null");
        Assert.isTrue(durationMinutes >= 5 && durationMinutes <= 30, "Duration must be between 5 and 30 minutes");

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
        return baseFee.add(durationFee).setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}
