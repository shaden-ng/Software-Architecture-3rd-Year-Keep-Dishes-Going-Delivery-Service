package com.example.delivery.domain.courier;

import com.example.delivery.domain.Payout;
import com.example.delivery.domain.order.Order;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@AllArgsConstructor
public class Courier {

    private final CourierId id;
    private final String name;
    private BigDecimal totalPayouts;
    private List<Payout> payoutHistory;
    private Order activeOrder;

    public void addPayout(Payout payout) {
        if (payout == null) throw new IllegalArgumentException("Payout cannot be null");
        this.payoutHistory.add(payout);
        this.totalPayouts = this.totalPayouts.add(payout.getAmount());
    }

    public void assignOrder(Order order) {
        if (this.activeOrder != null) throw new IllegalStateException("Courier already has an active order");
        this.activeOrder = order;
    }

    public void completeOrder() {
        this.activeOrder = null;
    }
}
