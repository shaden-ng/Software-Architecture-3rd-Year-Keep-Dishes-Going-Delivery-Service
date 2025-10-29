package com.example.delivery.application;

import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.courier.CourierRepository;
import com.example.delivery.domain.order.Order;
import com.example.delivery.domain.order.OrderId;
import com.example.delivery.domain.order.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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




    public Courier clearActiveOrder(CourierId courierId) {
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new IllegalArgumentException("Courier not found: " + courierId));

        courier.completeOrder();
        return courierRepository.save(courier);
    }
}
