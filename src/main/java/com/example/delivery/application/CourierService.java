package com.example.delivery.application;

import com.example.delivery.api.dtos.*;
import com.example.delivery.domain.*;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.courier.CourierRepository;
import com.example.delivery.domain.order.Order;
import com.example.delivery.domain.order.OrderId;
import com.example.delivery.domain.order.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.util.*;
import java.util.stream.*;

@Service
@Transactional
public class CourierService {

    private final CourierRepository courierRepository;
    private final OrderRepository orderRepository;

    public CourierService(CourierRepository courierRepository, OrderRepository orderRepository) {
        this.courierRepository = courierRepository;
        this.orderRepository = orderRepository;
    }


    public Courier selfAssignOrder(CourierId courierId, OrderId orderId) {
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new IllegalArgumentException("Courier not found: " + courierId));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        if (courier.getActiveOrder() != null) {
            throw new IllegalStateException("Courier already has an active order");
        }

        boolean orderAssigned = orderRepository.existsByActiveOrder(orderId);
        if (orderAssigned) {
            throw new IllegalStateException("Order is already assigned to another courier");
        }

        courier.assignOrder(order);
        return courierRepository.save(courier);
    }


    public List<PayoutDto> getCompletedDeliveries(CourierId courierId) {
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new IllegalArgumentException("Courier not found: " + courierId));

        List<PayoutDto> result = new ArrayList<>();
        BigDecimal runningTotal = BigDecimal.ZERO;

        for (Payout payout : courier.getPayoutHistory()) {
            runningTotal = runningTotal.add(payout.getAmount());
            result.add(new PayoutDto(
                    payout.getPayoutId(),
                    payout.getCourier().getId(),
                    payout.getAmount(),
                    payout.getPayoutTime(),
                    runningTotal
            ));
        }
        return result;
    }

    public Courier clearActiveOrder(CourierId courierId) {
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new IllegalArgumentException("Courier not found: " + courierId));

        Order completedOrder = courier.getActiveOrder();
        if (completedOrder != null) {
            completedOrder.markCompleted();

            long duration = completedOrder.getDurationMinutes();

            Payout payout = new Payout(new PayoutId(UUID.randomUUID()), courier, (int) duration);
            courier.addPayout(payout);

            courier.completeOrder();
        }

        return courierRepository.save(courier);
    }

}
