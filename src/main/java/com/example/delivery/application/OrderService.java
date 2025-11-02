package com.example.delivery.application;

import com.example.delivery.domain.*;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.courier.CourierRepository;
import com.example.delivery.domain.order.Order;
import com.example.delivery.domain.order.OrderId;
import com.example.delivery.domain.order.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private final CourierRepository courierRepository;
    private final OrderRepository orderRepository;

    public OrderService(CourierRepository courierRepository, OrderRepository orderRepository) {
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
        if (orderRepository.existsByActiveOrder(orderId)) {
            throw new IllegalStateException("Order is already assigned to another courier");
        }

        courier.assignOrder(order);
        order.markAssigned();
        return courierRepository.save(courier);
    }

    public Courier pickUpOrder(CourierId courierId) {
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new IllegalArgumentException("Courier not found: " + courierId));
        Order activeOrder = courier.getActiveOrder();

        if (activeOrder == null) throw new IllegalStateException("No active order to pick up");
        if (activeOrder.isPickedUp()) throw new IllegalStateException("Order already picked up");

        activeOrder.markPickedUp();
        orderRepository.save(activeOrder);
        return courierRepository.save(courier);
    }

    public Courier completeDelivery(CourierId courierId) {
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new IllegalArgumentException("Courier not found: " + courierId));
        Order activeOrder = courier.getActiveOrder();

        if (activeOrder == null) throw new IllegalStateException("No active order to complete");
        if (!activeOrder.isPickedUp()) throw new IllegalStateException("Cannot complete delivery before pickup");

        activeOrder.markCompleted();
        orderRepository.save(activeOrder);

        long duration = activeOrder.getDurationMinutes();
        Payout payout = new Payout(new PayoutId(UUID.randomUUID()), courier, (int) duration);
        courier.addPayout(payout);
        courier.completeOrder();
        return courierRepository.save(courier);
    }

    public Courier cancelAssignedOrder(CourierId courierId) {
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new IllegalArgumentException("Courier not found: " + courierId));
        Order activeOrder = courier.getActiveOrder();

        if (activeOrder == null) throw new IllegalStateException("No active order to cancel");
        if (activeOrder.isPickedUp()) throw new IllegalStateException("Cannot cancel order after pickup");

        activeOrder.markCancelled();
        orderRepository.save(activeOrder);
        courier.completeOrder();
        return courierRepository.save(courier);
    }

}

