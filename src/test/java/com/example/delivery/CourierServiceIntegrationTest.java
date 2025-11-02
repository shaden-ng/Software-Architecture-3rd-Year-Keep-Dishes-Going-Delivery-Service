package com.example.delivery;

import com.example.delivery.api.dtos.PayoutDto;
import com.example.delivery.application.OrderService;
import com.example.delivery.application.PayoutService;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.courier.CourierRepository;
import com.example.delivery.domain.order.Order;
import com.example.delivery.domain.order.OrderId;
import com.example.delivery.domain.order.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private PayoutService payoutService;

    @Autowired
    private CourierRepository courierRepository;

    @Autowired
    private OrderRepository orderRepository;

    private Courier courier;
    private CourierId courierId;
    private Order order1;
    private Order order2;
    private Order order3;

    @BeforeEach
    void setUp() {
        courierId = new CourierId(UUID.randomUUID());
        courier = new Courier(courierId, "John Doe", BigDecimal.ZERO, List.of(), null);
        courierRepository.save(courier);

        order1 = new Order(new OrderId(UUID.randomUUID()), "Order 1", "Desc 1", 20.0);
        order2 = new Order(new OrderId(UUID.randomUUID()), "Order 2", "Desc 2", 15.0);
        order3 = new Order(new OrderId(UUID.randomUUID()), "Order 3", "Desc 3", 10.0);

        orderRepository.save(order1);
        orderRepository.save(order2);
        orderRepository.save(order3);

        // Complete first two orders
        orderService.selfAssignOrder(courierId, order1.getId());
        orderService.pickUpOrder(courierId);
        orderService.completeDelivery(courierId);

        orderService.selfAssignOrder(courierId, order2.getId());
        orderService.pickUpOrder(courierId);
        orderService.completeDelivery(courierId);
    }

    @Test
    void testCompletedDeliveriesWithRunningTotal() {
        List<PayoutDto> payouts = payoutService.getCompletedDeliveries(courierId);

        assertThat(payouts).hasSize(2);

        BigDecimal firstAmount = payouts.get(0).amount();
        BigDecimal secondAmount = payouts.get(1).amount();
        BigDecimal runningTotalFirst = payouts.get(0).runningTotal();
        BigDecimal runningTotalSecond = payouts.get(1).runningTotal();

        assertThat(runningTotalFirst).isEqualByComparingTo(firstAmount);
        assertThat(runningTotalSecond).isEqualByComparingTo(firstAmount.add(secondAmount));

        assertThat(payouts.get(0).courierId()).isEqualTo(courierId);
        assertThat(payouts.get(1).courierId()).isEqualTo(courierId);
    }


    @Test
    void testCannotCancelAfterPickup() {
        orderService.selfAssignOrder(courierId, order3.getId());
        orderService.pickUpOrder(courierId);

        assertThrows(IllegalStateException.class, () ->
                orderService.cancelAssignedOrder(courierId)
        );
    }

    @Test
    void testCannotPickupWithoutAssignment() {
        CourierId anotherCourierId = new CourierId(UUID.randomUUID());
        Courier anotherCourier = new Courier(anotherCourierId, "Jane", BigDecimal.ZERO, List.of(), null);
        courierRepository.save(anotherCourier);

        assertThrows(IllegalStateException.class, () ->
                orderService.pickUpOrder(anotherCourierId)
        );
    }

    @Test
    void testCannotCompleteWithoutPickup() {
        orderService.selfAssignOrder(courierId, order3.getId());

        assertThrows(IllegalStateException.class, () ->
                orderService.completeDelivery(courierId)
        );
    }
}
