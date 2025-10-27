package com.example.delivery.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.jmolecules.ddd.annotation.Entity;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Getter
@AllArgsConstructor
public class Courier {

    @Id
    private CourierId courierId;
    private String naam;

    private BigDecimal totalPayouts;

    @OneToMany(mappedBy = "courier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payout> payoutHistory;

    @OneToOne
    @JoinColumn(name = "active_order_id")
    @Setter
    private Order activeOrder;

    protected Courier() {
    }

    public void addPayout(Payout payout) {
        this.payoutHistory.add(payout);
        this.totalPayouts = this.totalPayouts.add(payout.getAmount());
    }

    public void clearActiveOrder() {
        this.activeOrder = null;
    }
}
