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
class IntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private PayoutService payoutService;

    @Autowired
    private CourierRepository courierRepository;

    @Autowired
    private OrderRepository orderRepository;

    private Courier courier1, courier2;
    private CourierId courierId1, courierId2;
    private Order order1, order2, order3, order4;

    @BeforeEach
    void setUp() {
        // Setup two couriers
        courierId1 = new CourierId(UUID.randomUUID());
        courierId2 = new CourierId(UUID.randomUUID());
        courier1 = new Courier(courierId1, "John Doe", BigDecimal.ZERO, List.of(), null);
        courier2 = new Courier(courierId2, "Jane Smith", BigDecimal.ZERO, List.of(), null);
        courierRepository.save(courier1);
        courierRepository.save(courier2);

        // Setup four orders
        order1 = new Order(new OrderId(UUID.randomUUID()), "Order 1", "Desc 1", 20.0);
        order2 = new Order(new OrderId(UUID.randomUUID()), "Order 2", "Desc 2", 15.0);
        order3 = new Order(new OrderId(UUID.randomUUID()), "Order 3", "Desc 3", 10.0);
        order4 = new Order(new OrderId(UUID.randomUUID()), "Order 4", "Desc 4", 5.0);
        orderRepository.save(order1);
        orderRepository.save(order2);
        orderRepository.save(order3);
        orderRepository.save(order4);

        // Complete first two orders with courier1
        orderService.selfAssignOrder(courierId1, order1.getId());
        orderService.pickUpOrder(courierId1);
        orderService.completeDelivery(courierId1);

        orderService.selfAssignOrder(courierId1, order2.getId());
        orderService.pickUpOrder(courierId1);
        orderService.completeDelivery(courierId1);
    }

    @Test
    void testCompletedDeliveriesWithRunningTotal() {
        List<PayoutDto> payouts = payoutService.getCompletedDeliveries(courierId1);
        assertThat(payouts).hasSize(2);

        BigDecimal firstAmount = payouts.get(0).amount();
        BigDecimal secondAmount = payouts.get(1).amount();
        BigDecimal runningTotalFirst = payouts.get(0).runningTotal();
        BigDecimal runningTotalSecond = payouts.get(1).runningTotal();

        assertThat(runningTotalFirst).isEqualByComparingTo(firstAmount);
        assertThat(runningTotalSecond).isEqualByComparingTo(firstAmount.add(secondAmount));
        assertThat(payouts.get(0).courierId()).isEqualTo(courierId1);
        assertThat(payouts.get(1).courierId()).isEqualTo(courierId1);
    }

    @Test
    void testCannotCancelAfterPickup() {
        orderService.selfAssignOrder(courierId1, order3.getId());
        orderService.pickUpOrder(courierId1);

        assertThrows(IllegalStateException.class, () ->
                orderService.cancelAssignedOrder(courierId1)
        );
    }

    @Test
    void testCannotPickupWithoutAssignment() {
        assertThrows(IllegalStateException.class, () ->
                orderService.pickUpOrder(courierId2)
        );
    }

    @Test
    void testCannotCompleteWithoutPickup() {
        orderService.selfAssignOrder(courierId1, order3.getId());

        assertThrows(IllegalStateException.class, () ->
                orderService.completeDelivery(courierId1)
        );
    }

    @Test
    void testCannotAssignSameOrderTwice() {
        assertThrows(IllegalStateException.class, () ->
                orderService.selfAssignOrder(courierId2, order1.getId())
        );
    }

    @Test
    void testAssignCancelAndReassign() {
        orderService.selfAssignOrder(courierId1, order3.getId());
        orderService.cancelAssignedOrder(courierId1);

        orderService.selfAssignOrder(courierId2, order3.getId());
        orderService.pickUpOrder(courierId2);
        orderService.completeDelivery(courierId2);

        List<PayoutDto> payoutsCourier2 = payoutService.getCompletedDeliveries(courierId2);
        assertThat(payoutsCourier2).hasSize(1);
        assertThat(payoutsCourier2.get(0).amount()).isEqualByComparingTo(BigDecimal.valueOf(order3.getTotalPrice()));
    }

    @Test
    void testMultipleOrdersForMultipleCouriers() {
        orderService.selfAssignOrder(courierId2, order4.getId());
        orderService.pickUpOrder(courierId2);
        orderService.completeDelivery(courierId2);

        List<PayoutDto> payoutsCourier1 = payoutService.getCompletedDeliveries(courierId1);
        List<PayoutDto> payoutsCourier2 = payoutService.getCompletedDeliveries(courierId2);

        assertThat(payoutsCourier1).hasSize(2);
        assertThat(payoutsCourier2).hasSize(1);

        BigDecimal totalCourier1 = payoutsCourier1.stream()
                .map(PayoutDto::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCourier2 = payoutsCourier2.stream()
                .map(PayoutDto::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(totalCourier1).isEqualByComparingTo(BigDecimal.valueOf(order1.getTotalPrice() + order2.getTotalPrice()));
        assertThat(totalCourier2).isEqualByComparingTo(BigDecimal.valueOf(order4.getTotalPrice()));
    }
}
